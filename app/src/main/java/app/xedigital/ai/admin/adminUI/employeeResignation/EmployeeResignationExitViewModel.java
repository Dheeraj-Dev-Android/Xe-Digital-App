package app.xedigital.ai.admin.adminUI.employeeResignation;

import android.app.Application;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.xedigital.ai.admin.adminUI.employeeResignation.repository.AdminResignationRepository;
import app.xedigital.ai.model.resignation.context.ContextResponse;
import app.xedigital.ai.model.resignation.resignation.DepartmentsItem;
import app.xedigital.ai.model.resignation.resignation.EmployeeDetails;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawRequest;

public class EmployeeResignationExitViewModel extends AndroidViewModel {

    private final AdminResignationRepository repository;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isActionLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<String> actionSuccessMessage = new MutableLiveData<>(null);
    private final MutableLiveData<ContextResponse> contextLiveData = new MutableLiveData<>(null);

    private final List<ItemsItem> masterList = new ArrayList<>();
    private final MutableLiveData<List<DepartmentsItem>> departmentsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MediatorLiveData<List<ItemsItem>> filteredResignations = new MediatorLiveData<>();

    private String currentSearchQuery = "";
    private String currentDepartmentFilter = "";
    private String currentStatusFilter = "";

    public EmployeeResignationExitViewModel(@NonNull Application application) {
        super(application);
        this.repository = new AdminResignationRepository(application);
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getIsActionLoading() {
        return isActionLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getActionSuccessMessage() {
        return actionSuccessMessage;
    }

    public LiveData<ContextResponse> getContextLiveData() {
        return contextLiveData;
    }

    public LiveData<List<DepartmentsItem>> getDepartmentsLiveData() {
        return departmentsLiveData;
    }

    public LiveData<List<ItemsItem>> getFilteredResignations() {
        return filteredResignations;
    }

    public void loadData(boolean isRefresh) {
        if (!isRefresh) {
            isLoading.setValue(true);
        }

        // Parallel Request 1: Context
        repository.fetchContext().observeForever(contextResponse -> {
            if (contextResponse != null && contextResponse.isSuccess()) {
                contextLiveData.postValue(contextResponse);
            }
        });

        // Parallel Request 2: Resignation List
        repository.fetchResignations().observeForever(response -> {
            isLoading.setValue(false);
            if (response != null && response.isSuccess() && response.getData() != null) {
                masterList.clear();
                if (response.getData().getItems() != null) {
                    masterList.addAll(response.getData().getItems());
                }
                if (response.getData().getDepartments() != null) {
                    departmentsLiveData.postValue(response.getData().getDepartments());
                }
                applyFilters();
            } else {
                errorMessage.setValue("Failed to retrieve resignation list.");
            }
        });
    }

    public void updateResignationStatus(String resignationId, String action, String finalLastDay) {
        if (TextUtils.isEmpty(resignationId)) {
            errorMessage.setValue("Invalid resignation ID.");
            return;
        }

        isActionLoading.setValue(true);

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction(action);
        if (!TextUtils.isEmpty(finalLastDay)) {
            request.setFinalLastDay(finalLastDay);
        }

        repository.updateResignationStatus(resignationId, request).observeForever(response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                String message = "Resignation successfully " + ("approve".equalsIgnoreCase(action) ? "approved." : "rejected.");
                actionSuccessMessage.setValue(message);
                loadData(true);
            } else {
                String error = "Failed to " + ("approve".equalsIgnoreCase(action) ? "approve" : "reject") + " resignation. Please try again.";
                errorMessage.setValue(error);
            }
        });
    }

    public void startClearance(String resignationId) {
        if (TextUtils.isEmpty(resignationId)) {
            errorMessage.setValue("Invalid resignation ID.");
            return;
        }

        isActionLoading.setValue(true);

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction("start-clearance");

        repository.updateResignationStatus(resignationId, request).observeForever(response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                actionSuccessMessage.setValue("Clearance process started successfully.");
                loadData(true);
            } else {
                errorMessage.setValue("Failed to start clearance process. Please try again.");
            }
        });
    }

    public void saveClearanceChecklist(String resignationId, List<String> clearanceList) {
        if (TextUtils.isEmpty(resignationId)) {
            errorMessage.setValue("Invalid resignation ID.");
            return;
        }

        isActionLoading.setValue(true);

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction("save-clearance");
        request.setClearance(clearanceList != null ? clearanceList : new ArrayList<>());

        repository.updateResignationStatus(resignationId, request).observeForever(response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                actionSuccessMessage.setValue("Clearance checklist saved successfully.");
                loadData(true);
            } else {
                errorMessage.setValue("Failed to save clearance checklist. Please try again.");
            }
        });
    }

    public void completeExit(String resignationId) {
        if (TextUtils.isEmpty(resignationId)) {
            errorMessage.setValue("Invalid resignation ID.");
            return;
        }

        isActionLoading.setValue(true);

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction("complete");

        repository.updateResignationStatus(resignationId, request).observeForever(response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                actionSuccessMessage.setValue("Employee exit completed successfully.");
                loadData(true);
            } else {
                errorMessage.setValue("Failed to complete exit. Please try again.");
            }
        });
    }

    public void approveRevocation(String resignationId) {
        if (TextUtils.isEmpty(resignationId)) {
            errorMessage.setValue("Invalid resignation ID.");
            return;
        }

        isActionLoading.setValue(true);

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction("approve-revoke");

        repository.updateResignationStatus(resignationId, request).observeForever(response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                actionSuccessMessage.setValue("Revocation request approved. Resignation has been withdrawn.");
                loadData(true);
            } else {
                errorMessage.setValue("Failed to approve revocation request. Please try again.");
            }
        });
    }

    public void declineRevocation(String resignationId) {
        if (TextUtils.isEmpty(resignationId)) {
            errorMessage.setValue("Invalid resignation ID.");
            return;
        }

        isActionLoading.setValue(true);

        ResignationWithdrawRequest request = new ResignationWithdrawRequest();
        request.setAction("decline-revoke");

        repository.updateResignationStatus(resignationId, request).observeForever(response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                actionSuccessMessage.setValue("Revocation request declined. Resignation remains approved.");
                loadData(true);
            } else {
                errorMessage.setValue("Failed to decline revocation request. Please try again.");
            }
        });
    }

    public void setSearchQuery(String query) {
        this.currentSearchQuery = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        applyFilters();
    }

    public void setDepartmentFilter(String departmentName) {
        this.currentDepartmentFilter = departmentName != null ? departmentName.trim() : "";
        applyFilters();
    }

    public void setStatusFilter(String status) {
        this.currentStatusFilter = status != null ? status.trim().toLowerCase(Locale.ROOT) : "";
        applyFilters();
    }

    private void applyFilters() {
        List<ItemsItem> result = new ArrayList<>();

        for (ItemsItem item : masterList) {
            if (item == null) continue;

            EmployeeDetails empDetails = item.getEmployeeDetails();
            String name = empDetails != null && empDetails.getName() != null
                    ? empDetails.getName().toLowerCase(Locale.ROOT)
                    : (item.getEmployeeName() != null ? item.getEmployeeName().toLowerCase(Locale.ROOT) : "");
            String code = empDetails != null && empDetails.getEmployeeCode() != null
                    ? empDetails.getEmployeeCode().toLowerCase(Locale.ROOT)
                    : "";
            String designation = empDetails != null && empDetails.getDesignation() != null
                    ? empDetails.getDesignation().toLowerCase(Locale.ROOT)
                    : "";
            String department = empDetails != null && empDetails.getDepartment() != null
                    ? empDetails.getDepartment()
                    : "";
            String status = item.getStatus() != null ? item.getStatus().toLowerCase(Locale.ROOT) : "";

            boolean matchesSearch = TextUtils.isEmpty(currentSearchQuery)
                    || name.contains(currentSearchQuery)
                    || code.contains(currentSearchQuery)
                    || designation.contains(currentSearchQuery);

            boolean matchesDepartment = TextUtils.isEmpty(currentDepartmentFilter)
                    || currentDepartmentFilter.equalsIgnoreCase("All Departments")
                    || department.equalsIgnoreCase(currentDepartmentFilter);

            boolean matchesStatus = TextUtils.isEmpty(currentStatusFilter)
                    || currentStatusFilter.equalsIgnoreCase("All")
                    || status.equalsIgnoreCase(currentStatusFilter);

            if (matchesSearch && matchesDepartment && matchesStatus) {
                result.add(item);
            }
        }

        filteredResignations.setValue(result);
    }
}