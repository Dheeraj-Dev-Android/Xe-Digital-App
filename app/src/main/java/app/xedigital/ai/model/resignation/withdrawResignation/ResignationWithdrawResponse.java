package app.xedigital.ai.model.resignation.withdrawResignation;

import com.google.gson.annotations.SerializedName;

public class ResignationWithdrawResponse {

    @SerializedName("data")
    private Data data;

    @SerializedName("success")
    private boolean success;

    @SerializedName("statusCode")
    private int statusCode;

    public Data getData() {
        return data;
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatusCode() {
        return statusCode;
    }
}