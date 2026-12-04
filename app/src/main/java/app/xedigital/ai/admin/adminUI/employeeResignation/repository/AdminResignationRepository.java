package app.xedigital.ai.admin.adminUI.employeeResignation.repository;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import app.xedigital.ai.api.APIClient;
import app.xedigital.ai.api.APIInterface;
import app.xedigital.ai.model.resignation.context.ContextResponse;
import app.xedigital.ai.model.resignation.resignation.ResignationResponse;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawRequest;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawResponse;
import app.xedigital.ai.utills.SecurePrefManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminResignationRepository {

    private final APIInterface apiInterface;
    private final Context context;

    public AdminResignationRepository(Context context) {
        this.context = context.getApplicationContext();
        this.apiInterface = APIClient.getInstance().getApi();
    }

    private String getAuthToken() {
        String token = SecurePrefManager.getInstance(context.getApplicationContext()).getString("authToken", null);
        if (TextUtils.isEmpty(token)) {
            return null;
        }
        return "jwt " + token;
    }

    public LiveData<ContextResponse> fetchContext() {
        MutableLiveData<ContextResponse> liveData = new MutableLiveData<>();
        apiInterface.getResignationContext(getAuthToken()).enqueue(new Callback<ContextResponse>() {
            @Override
            public void onResponse(@NonNull Call<ContextResponse> call, @NonNull Response<ContextResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(response.body());
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ContextResponse> call, @NonNull Throwable t) {
                Log.e("AdminResignationRepo", "fetchContext onFailure error: ", t);
                liveData.postValue(null);
            }
        });
        return liveData;
    }

    public LiveData<ResignationResponse> fetchResignations() {
        MutableLiveData<ResignationResponse> liveData = new MutableLiveData<>();
        apiInterface.getResignationList(getAuthToken()).enqueue(new Callback<ResignationResponse>() {
            @Override
            public void onResponse(@NonNull Call<ResignationResponse> call, @NonNull Response<ResignationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(response.body());
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResignationResponse> call, @NonNull Throwable t) {
                Log.e("AdminResignationRepo", "fetchResignations onFailure error: ", t);
                liveData.postValue(null);
            }
        });
        return liveData;
    }

    public LiveData<ResignationWithdrawResponse> updateResignationStatus(String resignationId, ResignationWithdrawRequest request) {
        MutableLiveData<ResignationWithdrawResponse> liveData = new MutableLiveData<>();
        apiInterface.updateResignation(getAuthToken(), resignationId, request).enqueue(new Callback<ResignationWithdrawResponse>() {
            @Override
            public void onResponse(@NonNull Call<ResignationWithdrawResponse> call, @NonNull Response<ResignationWithdrawResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(response.body());
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResignationWithdrawResponse> call, @NonNull Throwable t) {
                Log.e("AdminResignationRepo", "updateResignationStatus onFailure error: ", t);
                liveData.postValue(null);
            }
        });
        return liveData;
    }
}