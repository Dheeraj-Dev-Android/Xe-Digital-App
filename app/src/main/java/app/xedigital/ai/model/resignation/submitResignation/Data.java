package app.xedigital.ai.model.resignation.submitResignation;

import com.google.gson.annotations.SerializedName;

public class Data {

    @SerializedName("id")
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