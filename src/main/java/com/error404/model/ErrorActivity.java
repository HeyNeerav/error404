package com.error404.model;

public class ErrorActivity {

    private int    id;
    private int    reportId;
    private String eventType;
    private String note;
    private String occurredAt;
    private String errorCode;
    private String reportTitle;

    public ErrorActivity() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getOccurredAt() { return occurredAt; }
    public void setOccurredAt(String occurredAt) { this.occurredAt = occurredAt; }

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public String getReportTitle() { return reportTitle; }
    public void setReportTitle(String reportTitle) { this.reportTitle = reportTitle; }

    @Override
    public String toString() {
        return "[" + occurredAt + "] " + eventType
                + (note != null ? ": " + note : "");
    }
}
