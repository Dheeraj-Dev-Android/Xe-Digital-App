package app.xedigital.ai.model.resignation.context;

import com.google.gson.annotations.SerializedName;

public class Data {

    @SerializedName("canFilterResignations")
    private boolean canFilterResignations;

    @SerializedName("isAdmin")
    private boolean isAdmin;

    @SerializedName("userId")
    private String userId;

    @SerializedName("canSubmit")
    private boolean canSubmit;

    public boolean isCanFilterResignations() {
        return canFilterResignations;
    }

    public boolean isIsAdmin() {
        return isAdmin;
    }

    public String getUserId() {
        return userId;
    }

    public boolean isCanSubmit() {
        return canSubmit;
    }
}