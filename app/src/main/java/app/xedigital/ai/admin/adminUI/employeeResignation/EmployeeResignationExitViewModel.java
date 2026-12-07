package app.xedigital.ai.admin.adminUI.employeeResignation;

import android.app.Application;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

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
    private final MutableLiveData<List<ItemsItem>> filteredResignations = new MutableLiveData<>(new ArrayList<>());

    // Multi-parameter filter state
    private String currentEmpNameFilter = "";
    private String currentDepartmentFilter = "";
    private String currentStatusFilter = "";
    private String currentEmpIdFilter = "";
    private String currentDesignationFilter = "";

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

    public void clearActionSuccessMessage() {
        actionSuccessMessage.setValue(null);
    }

    public void clearErrorMessage() {
        errorMessage.setValue(null);
    }

    /**
     * Self-detaching single-shot observer helper to prevent indefinite observeForever memory leaks.
     */
    private <T> void observeOnce(@NonNull LiveData<T> liveData, @NonNull Observer<T> observer) {
        liveData.observeForever(new Observer<T>() {
            @Override
            public void onChanged(T t) {
                liveData.removeObserver(this);
                observer.onChanged(t);
            }
        });
    }

    public void loadData(boolean isRefresh) {
        if (!isRefresh) {
            isLoading.setValue(true);
        }

        // Parallel Request 1: Context
        observeOnce(repository.fetchContext(), contextResponse -> {
            if (contextResponse != null && contextResponse.isSuccess()) {
                contextLiveData.postValue(contextResponse);
            }
        });

        // Parallel Request 2: Resignation List
        observeOnce(repository.fetchResignations(), response -> {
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

        observeOnce(repository.updateResignationStatus(resignationId, request), response -> {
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

        observeOnce(repository.updateResignationStatus(resignationId, request), response -> {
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

        observeOnce(repository.updateResignationStatus(resignationId, request), response -> {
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

        observeOnce(repository.updateResignationStatus(resignationId, request), response -> {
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

        observeOnce(repository.updateResignationStatus(resignationId, request), response -> {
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

        observeOnce(repository.updateResignationStatus(resignationId, request), response -> {
            isActionLoading.setValue(false);
            if (response != null && response.isSuccess()) {
                actionSuccessMessage.setValue("Revocation request declined. Resignation remains approved.");
                loadData(true);
            } else {
                errorMessage.setValue("Failed to decline revocation request. Please try again.");
            }
        });
    }

    // =========================================================================
    // MULTI-FIELD ADVANCED FILTERING
    // =========================================================================

    public void applyAdvancedFilter(@Nullable String empName, @Nullable String department, @Nullable String status, @Nullable String empId, @Nullable String designation) {
        this.currentEmpNameFilter = empName != null ? empName.trim().toLowerCase(Locale.ROOT) : "";
        this.currentDepartmentFilter = department != null ? department.trim() : "";
        this.currentStatusFilter = status != null ? status.trim() : "";
        this.currentEmpIdFilter = empId != null ? empId.trim().toLowerCase(Locale.ROOT) : "";
        this.currentDesignationFilter = designation != null ? designation.trim().toLowerCase(Locale.ROOT) : "";
        applyFilters();
    }

    public void clearAllFilters() {
        this.currentEmpNameFilter = "";
        this.currentDepartmentFilter = "";
        this.currentStatusFilter = "";
        this.currentEmpIdFilter = "";
        this.currentDesignationFilter = "";
        applyFilters();
    }

    public void setSearchQuery(String query) {
        this.currentEmpNameFilter = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        applyFilters();
    }

    public void setDepartmentFilter(String departmentName) {
        this.currentDepartmentFilter = departmentName != null ? departmentName.trim() : "";
        applyFilters();
    }

    public void setStatusFilter(String status) {
        this.currentStatusFilter = status != null ? status.trim() : "";
        applyFilters();
    }

    private void applyFilters() {
        List<ItemsItem> result = new ArrayList<>();

        for (ItemsItem item : masterList) {
            if (item == null) continue;

            EmployeeDetails empDetails = item.getEmployeeDetails();
            String name = (empDetails != null && empDetails.getName() != null) ? empDetails.getName().toLowerCase(Locale.ROOT) : (item.getEmployeeName() != null ? item.getEmployeeName().toLowerCase(Locale.ROOT) : "");
            String code = (empDetails != null && empDetails.getEmployeeCode() != null) ? empDetails.getEmployeeCode().toLowerCase(Locale.ROOT) : "";
            String designation = (empDetails != null && empDetails.getDesignation() != null) ? empDetails.getDesignation().toLowerCase(Locale.ROOT) : "";
            String department = (empDetails != null && empDetails.getDepartment() != null) ? empDetails.getDepartment() : "";
            String status = item.getStatus() != null ? item.getStatus() : "";

            // 1. Employee Name
            boolean matchesName = TextUtils.isEmpty(currentEmpNameFilter) || name.contains(currentEmpNameFilter);

            // 2. Employee ID
            boolean matchesId = TextUtils.isEmpty(currentEmpIdFilter) || code.contains(currentEmpIdFilter);

            // 3. Designation
            boolean matchesDesignation = TextUtils.isEmpty(currentDesignationFilter) || designation.contains(currentDesignationFilter);

            // 4. Department
            boolean matchesDepartment = TextUtils.isEmpty(currentDepartmentFilter) || currentDepartmentFilter.equalsIgnoreCase("All Departments") || currentDepartmentFilter.equalsIgnoreCase("All") || department.equalsIgnoreCase(currentDepartmentFilter);

            // 5. Status (Alias Tolerant)
            boolean matchesStatus = isStatusMatching(status, currentStatusFilter);

            if (matchesName && matchesId && matchesDesignation && matchesDepartment && matchesStatus) {
                result.add(item);
            }
        }

        filteredResignations.setValue(result);
    }

    private boolean isStatusMatching(@Nullable String rawStatus, @Nullable String filterStatus) {
        if (TextUtils.isEmpty(filterStatus) || filterStatus.equalsIgnoreCase("All") || filterStatus.equalsIgnoreCase("All statuses")) {
            return true;
        }
        if (rawStatus == null) return false;

        String s = rawStatus.trim().toUpperCase(Locale.ROOT).replace(" ", "_").replace("-", "_");
        String f = filterStatus.trim().toUpperCase(Locale.ROOT).replace(" ", "_").replace("-", "_");

        if (s.equals(f)) return true;

        switch (f) {
            case "SUBMITTED":
            case "PENDING":
                return s.equals("SUBMITTED") || s.equals("PENDING") || s.equals("IN_REVIEW") || s.equals("APPLIED");

            case "APPROVED":
            case "APPROVE":
                return s.equals("APPROVED") || s.equals("APPROVE") || s.equals("ACCEPTED");

            case "REVOKE_REQUESTED":
            case "REQUEST_REVOKE":
                return s.equals("REVOKE_REQUESTED") || s.equals("REQUEST_REVOKE") || s.equals("REVOKEREQUESTED");

            case "WITHDRAWN":
            case "CANCELLED":
            case "REVOKED":
                return s.equals("WITHDRAWN") || s.equals("WITHDRAW") || s.equals("CANCELLED") || s.equals("CANCELED") || s.equals("REVOKED");

            case "REJECTED":
            case "REJECT":
                return s.equals("REJECTED") || s.equals("REJECT");

            case "CLEARANCE":
            case "COMPLETED":
                return s.equals("CLEARANCE") || s.equals("COMPLETED");

            default:
                return s.contains(f) || f.contains(s);
        }
    }
}