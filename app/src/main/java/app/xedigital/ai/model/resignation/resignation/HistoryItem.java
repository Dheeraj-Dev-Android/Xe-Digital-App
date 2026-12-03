package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HistoryItem {

    @SerializedName("at")
    private String at;

    @SerializedName("toStatus")
    private String toStatus;

    @SerializedName("by")
    private String by;

    @SerializedName("byRole")
    private String byRole;

    @SerializedName("clearance")
    private List<Object> clearance;

    @SerializedName("action")
    private String action;

    @SerializedName("byName")
    private String byName;

    @SerializedName("_id")
    private String id;

    @SerializedName("revocationReason")
    private String revocationReason;

    @SerializedName("finalLastDay")
    private String finalLastDay;

    public String getAt() {
        return at;
    }

    public String getToStatus() {
        return toStatus;
    }

    public String getBy() {
        return by;
    }

    public String getByRole() {
        return byRole;
    }

    public List<Object> getClearance() {
        return clearance;
    }

    public String getAction() {
        return action;
    }

    public String getByName() {
        return byName;
    }

    public String getId() {
        return id;
    }

    public String getRevocationReason() {
        return revocationReason;
    }

    public String getFinalLastDay() {
        return finalLastDay;
    }
}