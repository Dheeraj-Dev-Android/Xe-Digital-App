package app.xedigital.ai.admin.adminUI.employeeResignation;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import app.xedigital.ai.R;
import app.xedigital.ai.admin.adminUI.employeeResignation.adapter.AdminResignationAdapter;
import app.xedigital.ai.databinding.FragmentEmployeeResignationExitBinding;
import app.xedigital.ai.model.resignation.resignation.DepartmentsItem;
import app.xedigital.ai.model.resignation.resignation.EmployeeDetails;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;
import app.xedigital.ai.utills.CustomAlertDialog;

public class EmployeeResignationExitFragment extends Fragment implements AdminResignationAdapter.OnAdminDecisionListener {

    private final List<String> departmentList = new ArrayList<>();
    private FragmentEmployeeResignationExitBinding binding;
    private EmployeeResignationExitViewModel viewModel;
    private AdminResignationAdapter adapter;
    private ArrayAdapter<String> departmentSpinnerAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentEmployeeResignationExitBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(EmployeeResignationExitViewModel.class);

        setupRecyclerView();
        setupFilters();
        setupSwipeRefresh();
        observeViewModel();

        viewModel.loadData(false);
    }

    private void setupRecyclerView() {
        adapter = new AdminResignationAdapter(this);
        binding.rvResignations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvResignations.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
        binding.swipeRefreshLayout.setOnRefreshListener(() -> viewModel.loadData(true));
    }

    private void setupFilters() {
        // 1. Status Dropdown
        String[] statuses = new String[]{"All statuses", "Submitted", "Approved", "Rejected", "Withdrawn", "Revoke-Requested", "Clearance"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, statuses);
        binding.actvStatusFilter.setAdapter(statusAdapter);
        binding.actvStatusFilter.setText("All statuses", false);

        // 2. Department Dropdown
        departmentList.clear();
        departmentList.add("All departments");
        departmentSpinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, departmentList);
        binding.actvDepartmentFilter.setAdapter(departmentSpinnerAdapter);
        binding.actvDepartmentFilter.setText("All departments", false);

        // 3. Search Action Button Click
        binding.btnApplyFilter.setOnClickListener(v -> executeFilter());

        // 4. Clear Action Button Click
        binding.btnClearFilter.setOnClickListener(v -> {
            binding.etFilterEmpName.setText("");
            binding.etFilterEmpId.setText("");
            binding.etFilterDesignation.setText("");
            binding.actvDepartmentFilter.setText("All departments", false);
            binding.actvStatusFilter.setText("All statuses", false);
            viewModel.clearAllFilters();
        });

        // 5. Software Keyboard Search Action on Text Inputs
        binding.etFilterEmpName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                executeFilter();
                return true;
            }
            return false;
        });

        binding.etFilterEmpId.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                executeFilter();
                return true;
            }
            return false;
        });

        binding.etFilterDesignation.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                executeFilter();
                return true;
            }
            return false;
        });
    }

    private void executeFilter() {
        String empName = binding.etFilterEmpName.getText() != null ? binding.etFilterEmpName.getText().toString().trim() : "";
        String dept = binding.actvDepartmentFilter.getText() != null ? binding.actvDepartmentFilter.getText().toString().trim() : "";
        String status = binding.actvStatusFilter.getText() != null ? binding.actvStatusFilter.getText().toString().trim() : "";
        String empId = binding.etFilterEmpId.getText() != null ? binding.etFilterEmpId.getText().toString().trim() : "";
        String designation = binding.etFilterDesignation.getText() != null ? binding.etFilterDesignation.getText().toString().trim() : "";

        viewModel.applyAdvancedFilter(empName, dept, status, empId, designation);
    }

    private void observeViewModel() {
        // Loading State (Shimmer skeleton)
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding == null) return;
            if (Boolean.TRUE.equals(isLoading)) {
                binding.shimmerContainer.setVisibility(View.VISIBLE);
                binding.shimmerContainer.startShimmer();
                binding.rvResignations.setVisibility(View.GONE);
                binding.layoutEmptyState.setVisibility(View.GONE);
            } else {
                binding.shimmerContainer.stopShimmer();
                binding.shimmerContainer.setVisibility(View.GONE);
                binding.swipeRefreshLayout.setRefreshing(false);
            }
        });

        // Action Loading State
        viewModel.getIsActionLoading().observe(getViewLifecycleOwner(), isActionLoading -> {
            if (binding == null) return;
            binding.progressBarAction.setVisibility(Boolean.TRUE.equals(isActionLoading) ? View.VISIBLE : View.GONE);
        });

        // Context LiveData for Department Filter Permission
        viewModel.getContextLiveData().observe(getViewLifecycleOwner(), contextResponse -> {
            if (binding == null) return;
            if (contextResponse != null && contextResponse.getData() != null) {
                boolean canFilter = contextResponse.getData().isCanFilterResignations();
                binding.tilDepartmentFilter.setVisibility(canFilter ? View.VISIBLE : View.GONE);
            }
        });

        // Department List LiveData
        viewModel.getDepartmentsLiveData().observe(getViewLifecycleOwner(), departments -> {
            if (departments != null && !departments.isEmpty()) {
                departmentList.clear();
                departmentList.add("All departments");
                for (DepartmentsItem dept : departments) {
                    if (dept != null && !TextUtils.isEmpty(dept.getName())) {
                        departmentList.add(dept.getName());
                    }
                }
                departmentSpinnerAdapter.notifyDataSetChanged();
            }
        });

        // Filtered Resignations List
        viewModel.getFilteredResignations().observe(getViewLifecycleOwner(), items -> {
            if (binding == null) return;
            if (items != null && !items.isEmpty()) {
                binding.rvResignations.setVisibility(View.VISIBLE);
                binding.layoutEmptyState.setVisibility(View.GONE);
                adapter.setItems(items);
            } else {
                binding.rvResignations.setVisibility(View.GONE);
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
            }
        });

        // Success Alert Dialog with consumption check (prevents loop on rotation)
        viewModel.getActionSuccessMessage().observe(getViewLifecycleOwner(), message -> {
            if (!TextUtils.isEmpty(message) && isAdded() && getContext() != null) {
                new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.SUCCESS).setTitle("Success").setMessage(message).setPositiveButton("OK", null).show();
                viewModel.clearActionSuccessMessage();
            }
        });

        // Error Alert Dialog with consumption check (prevents loop on rotation)
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (!TextUtils.isEmpty(error) && isAdded() && getContext() != null) {
                new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.ERROR).setTitle("Error").setMessage(error).setPositiveButton("OK", null).show();
                viewModel.clearErrorMessage();
            }
        });
    }

    // ── Admin Decision Callbacks ──
    @Override
    public void onApproveClicked(ItemsItem item, String selectedFinalDate) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        EmployeeDetails emp = item.getEmployeeDetails();
        String name = emp != null && !TextUtils.isEmpty(emp.getName()) ? emp.getName() : "this employee";
        new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.WARNING).setTitle("Approve Resignation").setMessage("Are you sure you want to approve the resignation for " + name + " with final working day " + selectedFinalDate + "?").setPositiveButton("Approve", () -> viewModel.updateResignationStatus(item.getId(), "approve", selectedFinalDate)).setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onRejectClicked(ItemsItem item, String selectedFinalDate) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        EmployeeDetails emp = item.getEmployeeDetails();
        String name = emp != null && !TextUtils.isEmpty(emp.getName()) ? emp.getName() : "this employee";
        new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.WARNING).setTitle("Reject Resignation").setMessage("Are you sure you want to reject the resignation for " + name + "?").setPositiveButton("Reject", () -> viewModel.updateResignationStatus(item.getId(), "reject", selectedFinalDate)).setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onStartClearanceClicked(ItemsItem item) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        EmployeeDetails emp = item.getEmployeeDetails();
        String name = emp != null && !TextUtils.isEmpty(emp.getName()) ? emp.getName() : "this employee";
        new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.WARNING).setTitle("Start Clearance").setMessage("Are you sure you want to start the clearance process for " + name + "?").setPositiveButton("Start Clearance", () -> viewModel.startClearance(item.getId())).setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onSaveChecklistClicked(ItemsItem item, List<String> selectedClearance) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        viewModel.saveClearanceChecklist(item.getId(), selectedClearance);
    }

    @Override
    public void onCompleteExitClicked(ItemsItem item) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        EmployeeDetails emp = item.getEmployeeDetails();
        String name = emp != null && !TextUtils.isEmpty(emp.getName()) ? emp.getName() : "this employee";
        new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.WARNING).setTitle("Complete Exit").setMessage("Are you sure you want to finalize and complete the exit process for " + name + "?").setPositiveButton("Complete Exit", () -> viewModel.completeExit(item.getId())).setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onApproveRevokeClicked(ItemsItem item) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        EmployeeDetails emp = item.getEmployeeDetails();
        String name = emp != null && !TextUtils.isEmpty(emp.getName()) ? emp.getName() : "this employee";
        new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.WARNING).setTitle("Approve Revocation Request").setMessage("Are you sure you want to approve the revocation request for " + name + "? This will cancel the resignation and mark it as WITHDRAWN.").setPositiveButton("Approve Revoke", () -> viewModel.approveRevocation(item.getId())).setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onDeclineRevokeClicked(ItemsItem item) {
        if (item == null || TextUtils.isEmpty(item.getId())) return;
        EmployeeDetails emp = item.getEmployeeDetails();
        String name = emp != null && !TextUtils.isEmpty(emp.getName()) ? emp.getName() : "this employee";
        new CustomAlertDialog(requireContext()).setType(CustomAlertDialog.Type.WARNING).setTitle("Decline Revocation Request").setMessage("Are you sure you want to decline the revocation request for " + name + "? The resignation will remain APPROVED.").setPositiveButton("Decline Revoke", () -> viewModel.declineRevocation(item.getId())).setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}