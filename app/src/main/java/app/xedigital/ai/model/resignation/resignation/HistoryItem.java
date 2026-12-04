package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class HistoryItem implements Serializable {

    @SerializedName("at")
    private String at;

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

    @SerializedName("toStatus")
    private String toStatus;

    @SerializedName("finalLastDay")
    private String finalLastDay;

    @SerializedName("revocationReason")
    private String revocationReason;

    public String getAt() {
        return at;
    }

    public void setAt(String at) {
        this.at = at;
    }

    public String getBy() {
        return by;
    }

    public void setBy(String by) {
        this.by = by;
    }

    public String getByRole() {
        return byRole;
    }

    public void setByRole(String byRole) {
        this.byRole = byRole;
    }

    public List<Object> getClearance() {
        return clearance;
    }

    public void setClearance(List<Object> clearance) {
        this.clearance = clearance;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getByName() {
        return byName;
    }

    public void setByName(String byName) {
        this.byName = byName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getToStatus() {
        return toStatus;
    }

    public void setToStatus(String toStatus) {
        this.toStatus = toStatus;
    }

    public String getFinalLastDay() {
        return finalLastDay;
    }

    public void setFinalLastDay(String finalLastDay) {
        this.finalLastDay = finalLastDay;
    }

    public String getRevocationReason() {
        return revocationReason;
    }

    public void setRevocationReason(String revocationReason) {
        this.revocationReason = revocationReason;
    }
}