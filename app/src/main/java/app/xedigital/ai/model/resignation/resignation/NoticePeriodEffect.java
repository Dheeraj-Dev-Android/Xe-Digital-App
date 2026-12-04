package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class NoticePeriodEffect {

    @SerializedName("leaveAdjustments")
    private List<LeaveAdjustmentsItem> leaveAdjustments;

    @SerializedName("applied")
    private boolean applied;

    @SerializedName("previousJoiningType")
    private String previousJoiningType;

    public List<LeaveAdjustmentsItem> getLeaveAdjustments() {
        return leaveAdjustments;
    }

    public void setLeaveAdjustments(List<LeaveAdjustmentsItem> leaveAdjustments) {
        this.leaveAdjustments = leaveAdjustments;
    }

    public boolean isApplied() {
        return applied;
    }

    public void setApplied(boolean applied) {
        this.applied = applied;
    }

    public String getPreviousJoiningType() {
        return previousJoiningType;
    }

    public void setPreviousJoiningType(String previousJoiningType) {
        this.previousJoiningType = previousJoiningType;
    }
}