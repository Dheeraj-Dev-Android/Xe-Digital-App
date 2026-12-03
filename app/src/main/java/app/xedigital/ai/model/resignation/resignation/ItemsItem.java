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
    private List<Object> clearance;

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

    public String getReason() {
        return reason;
    }

    public String getManager() {
        return manager;
    }

    public boolean isCanDecide() {
        return canDecide;
    }

    public String getNoticePeriodTiming() {
        return noticePeriodTiming;
    }

    public List<HistoryItem> getHistory() {
        return history;
    }

    public String getEmployee() {
        return employee;
    }

    public boolean isCanDecideRevocation() {
        return canDecideRevocation;
    }

    public NoticePeriodEffect getNoticePeriodEffect() {
        return noticePeriodEffect;
    }

    public String getProposedLastDay() {
        return proposedLastDay;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public List<String> getRecipients() {
        return recipients;
    }

    public int getV() {
        return v;
    }

    public EmployeeDetails getEmployeeDetails() {
        return employeeDetails;
    }

    public List<Object> getClearance() {
        return clearance;
    }

    public String getId() {
        return id;
    }

    public boolean isOpen() {
        return open;
    }

    public String getStatus() {
        return status;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public String getFinalLastDay() {
        return finalLastDay;
    }
}