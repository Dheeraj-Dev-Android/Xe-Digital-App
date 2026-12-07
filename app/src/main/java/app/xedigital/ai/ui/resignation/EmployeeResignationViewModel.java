package app.xedigital.ai.ui.resignation;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import app.xedigital.ai.model.resignation.context.ContextResponse;
import app.xedigital.ai.model.resignation.context.Data;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;
import app.xedigital.ai.model.resignation.resignation.ResignationResponse;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequest;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequestResponse;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawRequest;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawResponse;
import app.xedigital.ai.ui.resignation.repository.ResignationRepository;

public class EmployeeResignationViewModel extends AndroidViewModel {

    private final ResignationRepository repository;
    private final MutableLiveData<Data> contextData = new MutableLiveData<>();
    private final MutableLiveData<List<ItemsItem>> resignationItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isSubmitting = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isRevoking = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isEmptyState = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<SubmitEvent> submitEvent = new MutableLiveData<>(null);
    private final MutableLiveData<RevokeEvent> revokeEvent = new MutableLiveData<>(null);

    public EmployeeResignationViewModel(@NonNull Application application) {
        super(application);
        this.repository = new ResignationRepository(application.getApplicationContext());
    }

    public LiveData<Data> getContextData() {
        return contextData;
    }

    public LiveData<List<ItemsItem>> getResignationItems() {
        return resignationItems;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getIsSubmitting() {
        return isSubmitting;
    }

    public LiveData<Boolean> getIsRevoking() {
        return isRevoking;
    }

    public LiveData<Boolean> getIsEmptyState() {
        return isEmptyState;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<SubmitEvent> getSubmitEvent() {
        return submitEvent;
    }

    public LiveData<RevokeEvent> getRevokeEvent() {
        return revokeEvent;
    }

    // =========================================================================
    // Single-Event Clearing Methods (Prevents Duplicate Dialogs on Rotation)
    // =========================================================================
    public void clearErrorMessage() {
        errorMessage.setValue(null);
    }

    public void clearSubmitEvent() {
        submitEvent.setValue(null);
    }

    public void clearRevokeEvent() {
        revokeEvent.setValue(null);
    }

    // =========================================================================
    // Business Operations
    // =========================================================================
    public void loadResignationData() {
        loadResignationData(false);
    }

    public void loadResignationData(boolean isRefresh) {
        if (!isRefresh) {
            isLoading.setValue(true);
        }
        errorMessage.setValue(null);

        AtomicInteger pendingCalls = new AtomicInteger(2);

        // 1. Silent Context Call
        repository.fetchResignationContext(new ResignationRepository.ContextCallback() {
            @Override
            public void onSuccess(@NonNull ContextResponse response) {
                if (response.getData() != null) {
                    contextData.postValue(response.getData());
                }
                checkPending(pendingCalls);
            }

            @Override
            public void onError(@NonNull String error) {
                checkPending(pendingCalls);
            }
        });

        // 2. Resignation List Call
        repository.fetchResignationList(new ResignationRepository.ResignationListCallback() {
            @Override
            public void onSuccess(@NonNull ResignationResponse response) {
                List<ItemsItem> items = null;
                if (response.getData() != null) {
                    items = response.getData().getItems();
                }

                if (items != null && !items.isEmpty()) {
                    resignationItems.postValue(items);
                    isEmptyState.postValue(false);
                } else {
                    resignationItems.postValue(new ArrayList<>());
                    isEmptyState.postValue(true);
                }
                checkPending(pendingCalls);
            }

            @Override
            public void onError(@NonNull String error) {
                errorMessage.postValue(error);
                isEmptyState.postValue(true);
                checkPending(pendingCalls);
            }
        });
    }

    public void submitResignation(@NonNull ResignationRequest request) {
        isSubmitting.setValue(true);
        errorMessage.setValue(null);

        repository.submitResignation(request, new ResignationRepository.SubmitResignationCallback() {
            @Override
            public void onSuccess(@NonNull ResignationRequestResponse response) {
                isSubmitting.postValue(false);
                String status = (response.getData() != null && response.getData().getStatus() != null)
                        ? response.getData().getStatus()
                        : "SUBMITTED";
                submitEvent.postValue(new SubmitEvent(true, "Resignation submitted successfully (Status: " + status + ")."));
            }

            @Override
            public void onError(@NonNull String error) {
                isSubmitting.postValue(false);
                submitEvent.postValue(new SubmitEvent(false, error));
            }
        });
    }

    public void revokeResignation(@NonNull ItemsItem item, @NonNull String comment) {
        if (item.getId() == null) {
            errorMessage.setValue("Invalid resignation identifier.");
            return;
        }

        isRevoking.setValue(true);
        errorMessage.setValue(null);

        String currentStatus = item.getStatus() != null ? item.getStatus().trim().toLowerCase() : "";
        boolean isApproved = "approved".equalsIgnoreCase(currentStatus);
        String action = isApproved ? "request-revoke" : "withdraw";

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction(action);
        request.setRevocationReason(comment);

        repository.revokeResignation(item.getId(), request, new ResignationRepository.RevokeResignationCallback() {
            @Override
            public void onSuccess(@NonNull ResignationWithdrawResponse response) {
                isRevoking.postValue(false);
                String successMsg = isApproved
                        ? "Revocation request sent successfully for HR/Admin review."
                        : "Resignation application has been withdrawn successfully.";
                revokeEvent.postValue(new RevokeEvent(true, successMsg));
            }

            @Override
            public void onError(@NonNull String error) {
                isRevoking.postValue(false);
                revokeEvent.postValue(new RevokeEvent(false, error));
            }
        });
    }

    private void checkPending(AtomicInteger pendingCalls) {
        if (pendingCalls.decrementAndGet() <= 0) {
            isLoading.postValue(false);
        }
    }

    // =========================================================================
    // Event Data Carriers
    // =========================================================================
    public static class SubmitEvent {
        public final boolean isSuccess;
        public final String message;

        public SubmitEvent(boolean isSuccess, String message) {
            this.isSuccess = isSuccess;
            this.message = message;
        }
    }

    public static class RevokeEvent {
        public final boolean isSuccess;
        public final String message;

        public RevokeEvent(boolean isSuccess, String message) {
            this.isSuccess = isSuccess;
            this.message = message;
        }
    }
}