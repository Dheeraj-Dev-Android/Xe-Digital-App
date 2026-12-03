package app.xedigital.ai.model.resignation.withdrawResignation;

import com.google.gson.annotations.SerializedName;

public class ResignationWithdrawRequest {

    @SerializedName("action")
    private String action;

    @SerializedName("revocationReason")
    private String revocationReason;

    @SerializedName("finalLastDay")
    private String finalLastDay;

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getRevocationReason() {
        return revocationReason;
    }

    public void setRevocationReason(String revocationReason) {
        this.revocationReason = revocationReason;
    }

    public void setFinalLastDay(String finalLastDay) {
    }
}