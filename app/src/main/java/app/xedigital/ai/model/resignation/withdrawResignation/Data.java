package app.xedigital.ai.model.resignation.withdrawResignation;

import com.google.gson.annotations.SerializedName;

public class Data {

    @SerializedName("_id")
    private String id;

    @SerializedName("status")
    private String status;

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }
}