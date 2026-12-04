package app.xedigital.ai.model.resignation.withdrawResignation;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ResignationWithdrawRequest {

    @SerializedName("action")
    private String action;

    @SerializedName("finalLastDay")
    private String finalLastDay;

    @SerializedName("revocationReason")
    private String revocationReason;

    @SerializedName("clearance")
    private List<String> clearance;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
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

    public List<String> getClearance() {
        return clearance;
    }

    public void setClearance(List<String> clearance) {
        this.clearance = clearance;
    }
}