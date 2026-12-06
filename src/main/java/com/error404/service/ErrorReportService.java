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
        Map.entry("ERR-002", "Contact your calendar provider. Demand a full refund for the duplicate day."),
        Map.entry("ERR-003", "Force-quit unnecessary thoughts. Reboot after 8 hours of sleep.exe."),
        Map.entry("ERR-004", "No fix available. File a complaint with the space-time continuum."),
        Map.entry("ERR-005", "Install additional caffeine drivers. Consider an espresso firmware update."),
        Map.entry("ERR-006", "Reinstall reality. If problem persists, try sunglasses."),
        Map.entry("ERR-007", "Avoid humans until the next patch. Headphones are a valid workaround."),
        Map.entry("ERR-008", "Check coat pocket. Keys have a known bug where they park themselves there."),
        Map.entry("ERR-009", "Remove all snooze() calls from alarm handler. Consider cold water injection."),
        Map.entry("ERR-010", "Reboot motivation engine. Coffee injection may restore minimum viable ambition."),
        Map.entry("ERR-011", "Restart productivity daemon. If still unresponsive, try a walk outside."),
        Map.entry("ERR-012", "Contact your calendar. It knows exactly what happened."),
        Map.entry("ERR-013", "Close 47 unnecessary browser tabs. Defragment your thoughts overnight."),
        Map.entry("ERR-014", "Terminate the streaming session. Sleep.exe cannot run in the background."),
        Map.entry("ERR-015", "Disconnect from all human interfaces. Recharge in a quiet room for 2 hours."),
        Map.entry("ERR-016", "Unfortunately Monday.exe cannot be uninstalled. This is working as intended."),
        Map.entry("ERR-017", "Have you tried turning the router off, staring at it, and turning it on again?"),
        Map.entry("ERR-018", "Reinstall human firmware v2.0. The free upgrade is overdue."),
        Map.entry("ERR-019", "Have you tried starting the assignment? Early evidence suggests it helps."),
        Map.entry("ERR-020", "Install secondary caffeine driver. Upgrade to triple-shot configuration."),
        Map.entry("ERR-021", "Stop replaying that conversation from 2019. It resolved successfully. Mostly."),
        Map.entry("ERR-022", "Restart the universe. If unavailable, try blinking more frequently."),
        Map.entry("ERR-023", "Check under the sofa. Funds are known to migrate to inaccessible locations."),
        Map.entry("ERR-024", "Fix procrastination now. Do not schedule this task for tomorrow."),
        Map.entry("ERR-025", "Scheduled maintenance required. Reboot recommended after current crisis completes.")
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
        int timeId    = findCategoryId(cats, "Time");
        int motivId   = findCategoryId(cats, "Motivation");
        int humanId   = findCategoryId(cats, "Human Behaviour");
        int objectsId = findCategoryId(cats, "Objects");
        int realityId = findCategoryId(cats, "Reality");

        Object[][] samples = {
            { "ERR-001", "Motivation not found",
              "System attempted to locate drive.exe. File not found. Return value: null. All productivity tasks have been rescheduled to an unspecified future date.",
              motivId, "Major", "Investigating" },
            { "ERR-002", "Monday occurred twice this week",
              "Temporal calendar buffer has overflowed. Monday was experienced on both Monday and Tuesday. Users report the week felt 40% longer than the agreed specification.",
              timeId, "Critical", "Reported" },
            { "ERR-003", "Brain.exe stopped responding",
              "Process brain.exe consumed 100% of cognitive CPU for three hours then exited without a crash dump. A system restart via sleep.exe provided partial recovery.",
              realityId, "Critical", "Investigating" },
            { "ERR-004", "Weekend.bat completed too quickly",
              "Expected runtime: 48 hours. Observed runtime: approximately 11 minutes. Profiling indicates time dilates under conditions of enjoyment. Enjoyment has been suspended pending investigation.",
              timeId, "Major", "Reported" },
            { "ERR-005", "Coffee failed to initialise",
              "CaffeineLoader threw NullPointerException at startup. Dependent subsystems — consciousness, motor functions, and coherent speech — remain stuck at zero percent initialisation.",
              objectsId, "Reality Collapse", "Reported" },
            { "ERR-006", "Reality texture not loading",
              "Visual fidelity drops sharply before 09:00. The world appears washed out and blurry. Suspected conflict between sun.exe and the user's display drivers.",
              realityId, "Minor", "Reported" },
            { "ERR-007", "Social protocol stack overflow",
              "Casual greeting initiated a recursive loop: 'How are you?' → 'Fine, you?' → 'How are you?' Stack overflow at depth three. Interaction terminated without resolution.",
              humanId, "Minor", "Resolved" },
            { "ERR-008", "Keys.object not found in expected location",
              "Keys object was last confirmed at t-minus 15 minutes. All known memory addresses returned null. Full scan completed: object located in coat pocket, an unindexed memory region.",
              objectsId, "Major", "Resolved" },
            { "ERR-009", "Alarm event fired but sleep thread unresponsive",
              "AlarmEvent dispatched at 07:00. Registered listener confirmed. Sleep thread failed to dequeue the event. Root cause: snooze() invoked recursively eleven times.",
              timeId, "Major", "Investigating" },
            { "ERR-010", "Ambition underflow detected",
              "Variable 'ambition' decremented below minimum bound after a third consecutive Monday. Current value: -4. Valid range: 0 to 100. All dependent goals are now in an undefined state.",
              motivId, "Critical", "Reported" },
            { "ERR-011", "Motivation.exe not responding",
              "User attempted to launch productivity. Process loaded for 400ms then silently exited. No error code was produced. The task manager shows it was running — it just did not feel like it.",
              motivId, "Major", "Reported" },
            { "ERR-012", "Weekend disappeared unexpectedly",
              "48-hour weekend scheduled. Observed elapsed time: approximately 11 minutes. No log entries were generated during the missing period. The last commit was Saturday morning.",
              timeId, "Critical", "Reported" },
            { "ERR-013", "Brain RAM exceeded",
              "User attempted to hold seventeen simultaneous thoughts. Available cognitive memory: six slots. System began thrashing. Performance degraded to below-human levels. Close some thoughts.",
              realityId, "Major", "Investigating" },
            { "ERR-014", "Sleep.exe update pending",
              "System requested 8 hours of scheduled maintenance. User declined and selected 'one more episode.' Sleep.exe has now been deferred for six consecutive nights.",
              timeId, "Major", "Reported" },
            { "ERR-015", "Social battery at 0%",
              "Battery depleted following two hours of unanticipated human interaction. Device entered low-power mode. All non-essential communication has been queued for processing next week.",
              humanId, "Major", "Investigating" },
            { "ERR-016", "Monday.exe launched without permission",
              "Monday.exe started automatically at 00:00. No user consent was obtained. Weekend session was forcibly terminated. All requests to skip Monday have returned error 403: Forbidden.",
              timeId, "Critical", "Reported" },
            { "ERR-017", "Wi-Fi connected, internet not found",
              "Signal strength: excellent. Packets transmitted: confirmed. Web pages loaded: none. The router's status light is green, which is technically correct and entirely unhelpful.",
              objectsId, "Minor", "Reported" },
            { "ERR-018", "Common sense.dll missing",
              "Runtime attempted to load common_sense.dll. File not present on this system. Dependent decision-making modules are operating in degraded mode. Reinstallation source unknown.",
              humanId, "Critical", "Reported" },
            { "ERR-019", "Assignment deadline approaching",
              "Task was filed 29 days ago with status: Investigating. Zero progress commits recorded. Deadline now 6 hours away. Panic.exe has initialised successfully and is consuming all resources.",
              motivId, "Reality Collapse", "Reported" },
            { "ERR-020", "Coffee dependency unresolved",
              "User is unable to complete initialisation without an external caffeine source. This is a known architectural flaw. Attempts to refactor the dependency have been repeatedly deferred.",
              objectsId, "Major", "Investigating" },
            { "ERR-021", "Overthinking stack overflow",
              "A routine two-word text message generated 47 candidate interpretations. Stack depth exceeded safe limit. Execution halted while the user re-reads the message for the eleventh time.",
              humanId, "Major", "Reported" },
            { "ERR-022", "Reality texture pack not loaded",
              "World resolution appears insufficient. Colours are muted, edges are soft, and physics feels approximate. Restarting the universe is recommended. No ETA on the next stable release.",
              realityId, "Minor", "Reported" },
            { "ERR-023", "Bank balance entered stealth mode",
              "Account showed a positive balance yesterday. Balance is now undetectable. Last known transaction: food. Forensic accounting in progress. Early results point to subscriptions.",
              objectsId, "Critical", "Investigating" },
            { "ERR-024", "Procrastination loop detected",
              "User identified procrastination as a problem on day one. Task: fix procrastination. Priority: high. Status: deferred daily for 24 consecutive days. The irony is fully documented.",
              motivId, "Major", "Reported" },
            { "ERR-025", "Human.exe requires restart",
              "Multiple background processes detected: anxiety.thread, regret.daemon, unfinished_to_do.bat. CPU usage: 99%. All foreground tasks failing silently. A full restart is overdue.",
              realityId, "Critical", "Reported" }
        };

        int count = 0;
        for (Object[] s : samples) {
            ErrorReport r = new ErrorReport(
                    (String)  s[0], (String)  s[1], (String) s[2],
                    (Integer) s[3], (String)  s[4], (String) s[5]);
            reportRepo.insert(r);
            activityRepo.insertEvent(r.getId(), "Created",
                    "Sample report filed: " + r.getErrorCode());
            count++;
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
