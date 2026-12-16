package com.error404.service;

import com.error404.database.Database;
import com.error404.model.Category;
import com.error404.model.ErrorActivity;
import com.error404.model.ErrorReport;
import com.error404.repository.CategoryRepository;
import com.error404.repository.ErrorActivityRepository;
import com.error404.repository.ErrorReportRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ErrorReportService {

    private final ErrorReportRepository   reportRepo;
    private final CategoryRepository      categoryRepo;
    private final ErrorActivityRepository activityRepo;

    public ErrorReportService() {
        this.reportRepo   = new ErrorReportRepository();
        this.categoryRepo = new CategoryRepository();
        this.activityRepo = new ErrorActivityRepository();
    }

    private static final Map<String, String> SUGGESTED_FIXES = Map.ofEntries(
        Map.entry("ERR-001", "Try turning the user off and on again. Avoid Mondays during restart."),
        Map.entry("ERR-005", "Install additional caffeine drivers. Consider an espresso firmware update."),
        Map.entry("ERR-007", "Avoid humans until the next patch. Headphones are a valid workaround.")
    );

    public static final String DEFAULT_FIX = "Have you tried turning it off and on again?";

    public String getSuggestedFix(ErrorReport report) {
        return SUGGESTED_FIXES.getOrDefault(report.getErrorCode(), DEFAULT_FIX);
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryRepo.findAll();
    }

    public void createReport(ErrorReport report) throws IllegalArgumentException, SQLException {
        validateReport(report);
        checkErrorCodeAvailable(report);

        Connection conn = Database.getConnection();
        conn.setAutoCommit(false);
        try {
            reportRepo.insert(report);
            activityRepo.insertEvent(report.getId(), "Created",
                    "Report filed: " + report.getErrorCode());
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<ErrorReport> getAllReports() throws SQLException {
        return reportRepo.findAll();
    }

    public List<ErrorReport> searchReports(String query) throws SQLException {
        if (query == null || query.isBlank()) return reportRepo.findAll();
        return reportRepo.findByTitleOrCode(query.trim());
    }

    public List<ErrorReport> filterReports(String severity, String status) throws SQLException {
        return reportRepo.findByFilters(severity, status);
    }

    public void updateReport(ErrorReport updatedReport) throws IllegalArgumentException, SQLException {
        validateReport(updatedReport);
        checkErrorCodeAvailable(updatedReport);

        Connection conn = Database.getConnection();
        conn.setAutoCommit(false);
        try {
            ErrorReport current = reportRepo.findById(updatedReport.getId());
            reportRepo.update(updatedReport);
            if (current != null && !current.getStatus().equals(updatedReport.getStatus())) {
                activityRepo.insertEvent(updatedReport.getId(), "Status Changed",
                        current.getStatus() + " → " + updatedReport.getStatus());
            } else {
                activityRepo.insertEvent(updatedReport.getId(), "Updated",
                        "Report details modified.");
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public void deleteReport(int id) throws SQLException {
        reportRepo.delete(id);
    }

    public ErrorReport getRandomReport() throws SQLException {
        return reportRepo.getRandom();
    }

    public ErrorReport getRandomReport(int excludeId) throws SQLException {
        return reportRepo.getRandomExcluding(excludeId);
    }

    public List<ErrorActivity> getActivityHistory(int reportId) throws SQLException {
        return activityRepo.findByReportId(reportId);
    }

    public int[] getDashboardStats() throws SQLException {
        return new int[]{
            reportRepo.countTotal(),
            reportRepo.countUnresolved(),
            reportRepo.countCritical()
        };
    }

    public void validateReport(ErrorReport report) throws IllegalArgumentException {
        if (report.getErrorCode() == null || report.getErrorCode().isBlank()) {
            throw new IllegalArgumentException(
                "ERROR CODE REQUIRED\nPlease enter an error code (e.g. ERR-001).");
        }
        if (!report.getErrorCode().matches("ERR-\\d{3}")) {
            throw new IllegalArgumentException(
                "INVALID ERROR CODE FORMAT\n"
                + "Error code must be ERR- followed by exactly three digits (e.g. ERR-001).\n"
                + "Got: \"" + report.getErrorCode() + "\"");
        }
        if (report.getTitle() == null || report.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                "TITLE REQUIRED\nEvery reality bug needs a name.");
        }
        if (report.getTitle().length() > 200) {
            throw new IllegalArgumentException(
                "TITLE TOO LONG\nMaximum 200 characters. Current: " + report.getTitle().length() + ".");
        }
        if (report.getDescription() != null && report.getDescription().length() > 1000) {
            throw new IllegalArgumentException(
                "DESCRIPTION TOO LONG\nMaximum 1000 characters. Current: " + report.getDescription().length() + ".");
        }
        if (report.getCategoryId() <= 0) {
            throw new IllegalArgumentException(
                "CATEGORY REQUIRED\nPlease select a category for this bug.");
        }
        if (!Arrays.asList(ErrorReport.SEVERITIES).contains(report.getSeverity())) {
            throw new IllegalArgumentException(
                "INVALID SEVERITY\nMust be one of: " + String.join(", ", ErrorReport.SEVERITIES) + ".");
        }
        if (!Arrays.asList(ErrorReport.STATUSES).contains(report.getStatus())) {
            throw new IllegalArgumentException(
                "INVALID STATUS\nMust be one of: " + String.join(", ", ErrorReport.STATUSES) + ".");
        }
    }

    public void checkErrorCodeAvailable(ErrorReport report) throws SQLException {
        int excludeId = (report.getId() > 0) ? report.getId() : 0;
        if (reportRepo.existsByErrorCode(report.getErrorCode(), excludeId)) {
            throw new IllegalArgumentException(
                "DUPLICATE ERROR CODE\n"
                + "The code " + report.getErrorCode() + " is already filed for another bug.\n"
                + "Every reality bug needs its own unique code.");
        }
    }

    public void seedSampleReports() throws SQLException {
        if (reportRepo.countTotal() > 0) {
            System.out.println("[Service] Sample reports already present. Seed skipped.");
            return;
        }

        List<Category> cats = categoryRepo.findAll();
        int motivId   = findCategoryId(cats, "Motivation");
        int humanId   = findCategoryId(cats, "Human Behaviour");
        int objectsId = findCategoryId(cats, "Objects");

        Object[][] samples = {
            { "ERR-001", "Motivation not found",
              "System attempted to locate drive.exe. File not found. Return value: null. All productivity tasks have been rescheduled to an unspecified future date.",
              motivId, "Major", "Investigating" },
            { "ERR-005", "Coffee failed to initialise",
              "CaffeineLoader threw NullPointerException at startup. Dependent subsystems — consciousness, motor functions, and coherent speech — remain stuck at zero percent initialisation.",
              objectsId, "Reality Collapse", "Reported" },
            { "ERR-007", "Social protocol stack overflow",
              "Casual greeting initiated a recursive loop: 'How are you?' → 'Fine, you?' → 'How are you?' Stack overflow at depth three. Interaction terminated without resolution.",
              humanId, "Minor", "Resolved" }
        };

        Connection conn = Database.getConnection();
        conn.setAutoCommit(false);
        int count = 0;
        try {
            for (Object[] s : samples) {
                ErrorReport r = new ErrorReport(
                        (String)  s[0], (String)  s[1], (String) s[2],
                        (Integer) s[3], (String)  s[4], (String) s[5]);
                reportRepo.insert(r);
                activityRepo.insertEvent(r.getId(), "Created",
                        "Sample report filed: " + r.getErrorCode());
                count++;
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
        System.out.println("[Service] Seeded " + count + " sample error reports.");
    }

    private int findCategoryId(List<Category> cats, String name) {
        return cats.stream()
                   .filter(c -> c.getName().equals(name))
                   .mapToInt(Category::getId)
                   .findFirst()
                   .orElseThrow(() -> new IllegalStateException(
                       "Seed data refers to category '" + name + "' which does not exist."));
    }
}
