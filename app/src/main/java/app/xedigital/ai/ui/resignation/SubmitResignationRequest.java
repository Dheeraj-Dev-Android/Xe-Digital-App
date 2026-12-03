package app.xedigital.ai.model.resignation;

import com.google.gson.annotations.SerializedName;

public class SubmitResignationRequest {

    @SerializedName("proposedLastDay")
    private final String proposedLastDay;

    @SerializedName("personalEmail")
    private final String personalEmail;

    @SerializedName("reason")
    private final String reason;

    public SubmitResignationRequest(String proposedLastDay, String personalEmail, String reason) {
        this.proposedLastDay = proposedLastDay;
        this.personalEmail = personalEmail;
        this.reason = reason;
    }

    public String getProposedLastDay() {
        return proposedLastDay;
    }

    public String getPersonalEmail() {
        return personalEmail;
    }

    public String getReason() {
        return reason;
    }
}