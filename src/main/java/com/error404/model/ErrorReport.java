package com.error404.model;

public class ErrorReport {

    private int    id;
    private String errorCode;
    private String title;
    private String description;
    private int    categoryId;
    private String categoryName;
    private String severity;
    private String status;
    private String createdAt;

    public static final String[] SEVERITIES = {
        "Minor", "Major", "Critical", "Reality Collapse"
    };

    public static final String[] STATUSES = {
        "Reported", "Investigating", "Resolved"
    };

    public ErrorReport() {}

    public ErrorReport(String errorCode, String title, String description,
                       int categoryId, String severity, String status) {
        this.errorCode   = errorCode;
        this.title       = title;
        this.description = description;
        this.categoryId  = categoryId;
        this.severity    = severity;
        this.status      = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "[" + errorCode + "] " + title + " (" + severity + ")";
    }
}
