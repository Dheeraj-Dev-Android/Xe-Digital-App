package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

public class LeaveAdjustmentsItem {

    @SerializedName("amount")
    private double amount;

    @SerializedName("assignment")
    private String assignment;

    @SerializedName("_id")
    private String id;

    public double getAmount() {
        return amount;
    }

    public String getAssignment() {
        return assignment;
    }

    public String getId() {
        return id;
    }
}