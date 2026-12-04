package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ItemsItem {

    @SerializedName("employeeName")
    private String employeeName;

    @SerializedName("reason")
    private String reason;

    @SerializedName("manager")
    private String manager;

    @SerializedName("canDecide")
    private boolean canDecide;

    @SerializedName("noticePeriodTiming")
    private String noticePeriodTiming;

    @SerializedName("history")
    private List<HistoryItem> history;

    @SerializedName("employee")
    private String employee;

    @SerializedName("canDecideRevocation")
    private boolean canDecideRevocation;

    @SerializedName("noticePeriodEffect")
    private NoticePeriodEffect noticePeriodEffect;

    @SerializedName("pendingEmails")
    private Integer pendingEmails;

    @SerializedName("proposedLastDay")
    private String proposedLastDay;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("recipients")
    private List<String> recipients;

    @SerializedName("__v")
    private int v;

    @SerializedName("employeeDetails")
    private EmployeeDetails employeeDetails;

    @SerializedName("clearance")
    private List<String> clearance;

    @SerializedName("_id")
    private String id;

    @SerializedName("open")
    private boolean open;

    @SerializedName("status")
    private String status;

    @SerializedName("updatedAt")
    private String updatedAt;

    @SerializedName("finalLastDay")
    private String finalLastDay;

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public boolean isCanDecide() {
        return canDecide;
    }

    public void setCanDecide(boolean canDecide) {
        this.canDecide = canDecide;
    }

    public String getNoticePeriodTiming() {
        return noticePeriodTiming;
    }

    public void setNoticePeriodTiming(String noticePeriodTiming) {
        this.noticePeriodTiming = noticePeriodTiming;
    }

    public List<HistoryItem> getHistory() {
        return history;
    }

    public void setHistory(List<HistoryItem> history) {
        this.history = history;
    }

    public String getEmployee() {
        return employee;
    }

    public void setEmployee(String employee) {
        this.employee = employee;
    }

    public boolean isCanDecideRevocation() {
        return canDecideRevocation;
    }

    public void setCanDecideRevocation(boolean canDecideRevocation) {
        this.canDecideRevocation = canDecideRevocation;
    }

    public NoticePeriodEffect getNoticePeriodEffect() {
        return noticePeriodEffect;
    }

    public void setNoticePeriodEffect(NoticePeriodEffect noticePeriodEffect) {
        this.noticePeriodEffect = noticePeriodEffect;
    }

    public Integer getPendingEmails() {
        return pendingEmails;
    }

    public void setPendingEmails(Integer pendingEmails) {
        this.pendingEmails = pendingEmails;
    }

    public String getProposedLastDay() {
        return proposedLastDay;
    }

    public void setProposedLastDay(String proposedLastDay) {
        this.proposedLastDay = proposedLastDay;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getRecipients() {
        return recipients;
    }

    public void setRecipients(List<String> recipients) {
        this.recipients = recipients;
    }

    public int getV() {
        return v;
    }

    public void setV(int v) {
        this.v = v;
    }

    public EmployeeDetails getEmployeeDetails() {
        return employeeDetails;
    }

    public void setEmployeeDetails(EmployeeDetails employeeDetails) {
        this.employeeDetails = employeeDetails;
    }

    public List<String> getClearance() {
        return clearance;
    }

    public void setClearance(List<String> clearance) {
        this.clearance = clearance;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFinalLastDay() {
        return finalLastDay;
    }

    public void setFinalLastDay(String finalLastDay) {
        this.finalLastDay = finalLastDay;
    }
}