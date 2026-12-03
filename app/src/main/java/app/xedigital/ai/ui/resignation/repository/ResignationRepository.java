package app.xedigital.ai.ui.resignation.repository;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import org.json.JSONObject;

import app.xedigital.ai.api.APIClient;
import app.xedigital.ai.api.APIInterface;
import app.xedigital.ai.model.resignation.context.ContextResponse;
import app.xedigital.ai.model.resignation.resignation.ResignationResponse;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequest;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequestResponse;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawRequest;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawResponse;
import app.xedigital.ai.utills.SecurePrefManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResignationRepository {

    private final Context appContext;

    public ResignationRepository(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    private String getAuthHeader() {
        String token = SecurePrefManager.getInstance(appContext).getString("authToken", null);
        if (TextUtils.isEmpty(token)) {
            return null;
        }
        return "jwt " + token;
    }

    public void fetchResignationContext(@NonNull ContextCallback callback) {
        String authHeader = getAuthHeader();
        if (TextUtils.isEmpty(authHeader)) {
            callback.onError("Authorization token not found. Please log in again.");
            return;
        }

        APIInterface api = APIClient.getInstance().getApi();
        if (api == null) {
            callback.onError("Network service unavailable. Please check your connection.");
            return;
        }

        api.getResignationContext(authHeader).enqueue(new Callback<ContextResponse>() {
            @Override
            public void onResponse(@NonNull Call<ContextResponse> call, @NonNull Response<ContextResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch resignation context (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ContextResponse> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network error occurred");
            }
        });
    }

    public void fetchResignationList(@NonNull ResignationListCallback callback) {
        String authHeader = getAuthHeader();
        if (TextUtils.isEmpty(authHeader)) {
            callback.onError("Authorization token not found. Please log in again.");
            return;
        }

        APIInterface api = APIClient.getInstance().getApi();
        if (api == null) {
            callback.onError("Network service unavailable. Please check your connection.");
            return;
        }

        api.getResignationList(authHeader).enqueue(new Callback<ResignationResponse>() {
            @Override
            public void onResponse(@NonNull Call<ResignationResponse> call, @NonNull Response<ResignationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch resignation records (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResignationResponse> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network error occurred");
            }
        });
    }

    public void submitResignation(@NonNull ResignationRequest request, @NonNull SubmitResignationCallback callback) {
        String authHeader = getAuthHeader();
        if (TextUtils.isEmpty(authHeader)) {
            callback.onError("Authorization token not found. Please log in again.");
            return;
        }

        APIInterface api = APIClient.getInstance().getApi();
        if (api == null) {
            callback.onError("Network service unavailable. Please check your connection.");
            return;
        }

        api.submitResignation(authHeader, request).enqueue(new Callback<ResignationRequestResponse>() {
            @Override
            public void onResponse(@NonNull Call<ResignationRequestResponse> call, @NonNull Response<ResignationRequestResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ResignationRequestResponse body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body);
                    } else {
                        callback.onError("Submission rejected by server. Code: " + body.getStatusCode());
                    }
                } else {
                    String errorMsg = "Failed to submit resignation (" + response.code() + ")";
                    try {
                        if (response.errorBody() != null) {
                            String errStr = response.errorBody().string();
                            JSONObject json = new JSONObject(errStr);
                            if (json.has("message")) {
                                errorMsg = json.optString("message", errorMsg);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResignationRequestResponse> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network error occurred while submitting resignation");
            }
        });
    }

    public void revokeResignation(@NonNull String resignationId, @NonNull ResignationWithdrawRequest request, @NonNull RevokeResignationCallback callback) {
        String authHeader = getAuthHeader();
        if (TextUtils.isEmpty(authHeader)) {
            callback.onError("Authorization token not found. Please log in again.");
            return;
        }

        if (TextUtils.isEmpty(resignationId)) {
            callback.onError("Invalid resignation record ID.");
            return;
        }

        APIInterface api = APIClient.getInstance().getApi();
        if (api == null) {
            callback.onError("Network service unavailable. Please check your connection.");
            return;
        }

        api.updateResignation(authHeader, resignationId, request).enqueue(new Callback<ResignationWithdrawResponse>() {
            @Override
            public void onResponse(@NonNull Call<ResignationWithdrawResponse> call, @NonNull Response<ResignationWithdrawResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ResignationWithdrawResponse body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body);
                    } else {
                        callback.onError("Revocation rejected by server. Code: " + body.getStatusCode());
                    }
                } else {
                    String errorMsg = "Failed to revoke resignation (" + response.code() + ")";
                    try {
                        if (response.errorBody() != null) {
                            String errStr = response.errorBody().string();
                            JSONObject json = new JSONObject(errStr);
                            if (json.has("message")) {
                                errorMsg = json.optString("message", errorMsg);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResignationWithdrawResponse> call, @NonNull Throwable t) {
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network error occurred while revoking resignation");
            }
        });
    }

    public interface ContextCallback {
        void onSuccess(@NonNull ContextResponse response);

        void onError(@NonNull String errorMessage);
    }

    public interface ResignationListCallback {
        void onSuccess(@NonNull ResignationResponse response);

        void onError(@NonNull String errorMessage);
    }

    public interface SubmitResignationCallback {
        void onSuccess(@NonNull ResignationRequestResponse response);

        void onError(@NonNull String errorMessage);
    }

    public interface RevokeResignationCallback {
        void onSuccess(@NonNull ResignationWithdrawResponse response);

        void onError(@NonNull String errorMessage);
    }
}