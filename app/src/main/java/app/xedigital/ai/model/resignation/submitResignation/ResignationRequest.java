package app.xedigital.ai.model.resignation.submitResignation;

import com.google.gson.annotations.SerializedName;

public class ResignationRequest {

    @SerializedName("proposedLastDay")
    private String proposedLastDay;

    @SerializedName("reason")
    private String reason;

    @SerializedName("personalEmail")
    private String personalEmail;

    public String getProposedLastDay() {
        return proposedLastDay;
    }

    public void setProposedLastDay(String proposedLastDay) {
        this.proposedLastDay = proposedLastDay;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPersonalEmail() {
        return personalEmail;
    }

    public void setPersonalEmail(String personalEmail) {
        this.personalEmail = personalEmail;
    }
}