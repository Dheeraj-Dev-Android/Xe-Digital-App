package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class LeaveAdjustmentsItem implements Serializable {

    @SerializedName("amount")
    private double amount;

    @SerializedName("assignment")
    private String assignment;

    @SerializedName("_id")
    private String id;

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getAssignment() {
        return assignment;
    }

    public void setAssignment(String assignment) {
        this.assignment = assignment;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}