package app.xedigital.ai.ui.resignation;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import app.xedigital.ai.R;
import app.xedigital.ai.databinding.FragmentEmployeeResignationBinding;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;
import app.xedigital.ai.utills.CustomDialogHelper;

public class EmployeeResignationFragment extends Fragment {

    private FragmentEmployeeResignationBinding binding;
    private EmployeeResignationViewModel mViewModel;
    private ResignationHistoryAdapter adapter;
    private AlertDialog loadingDialog;

    // Silent backend context flag for enabling/disabling functionalities
    private boolean canSubmitResignation = false;

    public static EmployeeResignationFragment newInstance() {
        return new EmployeeResignationFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEmployeeResignationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(EmployeeResignationViewModel.class);

        setupRecyclerView();
        setupListeners();
        observeViewModel();

        mViewModel.loadResignationData(false);
    }

    private void setupRecyclerView() {
        adapter = new ResignationHistoryAdapter(this::handleRevokeResignationSubmit);
        binding.rvResignations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvResignations.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.swipeRefreshLayout.setColorSchemeColors(ContextCompat.getColor(requireContext(), R.color.colorPrimary));

        binding.swipeRefreshLayout.setOnRefreshListener(() -> mViewModel.loadResignationData(true));

        binding.btnRetry.setOnClickListener(v -> {
            binding.errorLayout.setVisibility(View.GONE);
            mViewModel.loadResignationData(true);
        });

        binding.btnWriteResignation.setOnClickListener(v -> handleWriteResignationClick());
        setupStatusFilterChips();
    }

    private void observeViewModel() {
        // 1. Shimmer & Refresh state
        mViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading == null) return;

            if (isLoading) {
                if (!binding.swipeRefreshLayout.isRefreshing()) {
                    binding.shimmerContainer.setVisibility(View.VISIBLE);
                    binding.shimmerContainer.startShimmer();
                    binding.contentScrollView.setVisibility(View.GONE);
                }
                binding.errorLayout.setVisibility(View.GONE);
            } else {
                binding.shimmerContainer.stopShimmer();
                binding.shimmerContainer.setVisibility(View.GONE);
                binding.contentScrollView.setVisibility(View.VISIBLE);
                binding.swipeRefreshLayout.setRefreshing(false);
            }
        });

        // 2. Silent Context Data
        mViewModel.getContextData().observe(getViewLifecycleOwner(), contextData -> {
            if (contextData == null) return;
            this.canSubmitResignation = contextData.isCanSubmit();

            binding.btnWriteResignation.setEnabled(canSubmitResignation);
            binding.btnWriteResignation.setAlpha(canSubmitResignation ? 1.0f : 0.6f);
        });

        // 3. Resignation Items
        mViewModel.getResignationItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                adapter.setHistoryList(items);
                updateFilterEmptyState();
            }
        });

        // 4. Empty State
        mViewModel.getIsEmptyState().observe(getViewLifecycleOwner(), isEmpty -> {
            if (isEmpty == null) return;
            binding.emptyStateLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.rvResignations.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // 5. Error Dialogs
        mViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error == null || error.trim().isEmpty()) return;

            if (binding.contentScrollView.getVisibility() != View.VISIBLE) {
                binding.errorLayout.setVisibility(View.VISIBLE);
                binding.tvErrorMessage.setText(error);
            }

            CustomDialogHelper.showErrorDialog(requireContext(), "Exit Module Notice", error, "Close", null);
        });

        // 6. Submitting State (Loading Dialog)
        mViewModel.getIsSubmitting().observe(getViewLifecycleOwner(), isSubmitting -> {
            if (isSubmitting != null && isSubmitting) {
                loadingDialog = CustomDialogHelper.showLoadingDialog(requireContext(), "Submitting resignation...");
            } else if (loadingDialog != null) {
                dismissLoadingDialog();
            }
        });

        // 7. Submit Result (Success or Error dialogs)
        mViewModel.getSubmitEvent().observe(getViewLifecycleOwner(), submitEvent -> {
            if (submitEvent == null) return;

            if (submitEvent.isSuccess) {
                CustomDialogHelper.showSuccessDialog(requireContext(), "Resignation Submitted", submitEvent.message, () -> mViewModel.loadResignationData(true));
            } else {
                CustomDialogHelper.showErrorDialog(requireContext(), "Submission Failed", submitEvent.message, "Dismiss", null);
            }
        });

        // 8. Revoking State (Loading Dialog)
        mViewModel.getIsRevoking().observe(getViewLifecycleOwner(), isRevoking -> {
            if (isRevoking != null && isRevoking) {
                loadingDialog = CustomDialogHelper.showLoadingDialog(requireContext(), "Processing revocation...");
            } else if (loadingDialog != null) {
                dismissLoadingDialog();
            }
        });

        // 9. Revoke Result (Success or Error dialogs)
        mViewModel.getRevokeEvent().observe(getViewLifecycleOwner(), revokeEvent -> {
            if (revokeEvent == null) return;

            if (revokeEvent.isSuccess) {
                CustomDialogHelper.showSuccessDialog(requireContext(), "Success", revokeEvent.message, () -> mViewModel.loadResignationData(true));
            } else {
                CustomDialogHelper.showErrorDialog(requireContext(), "Action Failed", revokeEvent.message, "Dismiss", null);
            }
        });
    }

    private void setupStatusFilterChips() {
        if (binding.chipGroupStatusFilter == null) return;

        binding.chipGroupStatusFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;

            int selectedId = checkedIds.get(0);
            String targetStatus;

            if (selectedId == R.id.chipFilterSubmitted) {
                targetStatus = "submitted";
            } else if (selectedId == R.id.chipFilterApproved) {
                targetStatus = "approved";
            } else if (selectedId == R.id.chipFilterRevokeRequested) {
                targetStatus = "revoke-requested";
            } else if (selectedId == R.id.chipFilterWithdrawn) {
                targetStatus = "withdrawn";
            } else if (selectedId == R.id.chipFilterRejected) {
                targetStatus = "rejected";
            } else if (selectedId == R.id.chipFilterCompleted) {
                targetStatus = "completed";
            } else {
                targetStatus = "ALL";
            }

            if (adapter != null) {
                adapter.filterByStatus(targetStatus);
                updateFilterEmptyState();
            }
        });
    }

    private void updateFilterEmptyState() {
        if (adapter == null || binding == null) return;
        boolean isEmpty = adapter.getFilteredCount() == 0;
        if (binding.emptyStateLayout != null) {
            binding.emptyStateLayout.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }
        if (binding.rvResignations != null) {
            binding.rvResignations.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

    private void dismissLoadingDialog() {
        if (loadingDialog != null) {
            Context context = getContext();
            if (context != null) {
                CustomDialogHelper.dismissWithAnimation(context, loadingDialog);
            } else {
                loadingDialog.dismiss();
            }
            loadingDialog = null;
        }
    }

    private void handleWriteResignationClick() {
        if (!canSubmitResignation) {
            CustomDialogHelper.showInfoDialog(requireContext(), "Action Restricted", "You cannot submit a new resignation right now according to company policy or an active resignation request.");
            return;
        }

        WriteResignationBottomSheetFragment bottomSheet = WriteResignationBottomSheetFragment.newInstance(request -> mViewModel.submitResignation(request));
        bottomSheet.show(getChildFragmentManager(), WriteResignationBottomSheetFragment.TAG);
    }

    private void handleRevokeResignationSubmit(ItemsItem item, String comment) {
        if (item == null || item.getId() == null) {
            CustomDialogHelper.showErrorDialog(requireContext(), "Error", "Invalid resignation identifier.", "Close", null);
            return;
        }

        boolean isApproved = "approved".equalsIgnoreCase(item.getStatus());
        String title = isApproved ? "Request Revocation" : "Withdraw Resignation";
        String message = isApproved ? "Are you sure you want to send a revocation request to HR/Admin for this approved resignation?" : "Are you sure you want to withdraw this resignation application? This action cannot be undone.";
        String positiveText = isApproved ? "Send Request" : "Yes, Withdraw";

        CustomDialogHelper.showWarningDialog(requireContext(), title, message, positiveText, "Cancel", new CustomDialogHelper.OnWarningActionListener() {
            @Override
            public void onConfirm() {
                mViewModel.revokeResignation(item, comment);
            }

            @Override
            public void onCancel() {
                // User cancelled
            }
        });
    }

    @Override
    public void onDestroyView() {
        dismissLoadingDialog();
        if (binding != null) {
            binding.shimmerContainer.stopShimmer();
        }
        binding = null;
        super.onDestroyView();
    }
}