package app.xedigital.ai.ui.resignation;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuItemCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;

import app.xedigital.ai.R;
import app.xedigital.ai.databinding.FragmentEmployeeResignationBinding;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;
import app.xedigital.ai.utills.CustomDialogHelper;

public class EmployeeResignationFragment extends Fragment implements MenuProvider {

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

        setupTopBarMenu();
        setupRecyclerView();
        setupListeners();
        observeViewModel();

        mViewModel.loadResignationData(false);

        // Show the tooltip popup when user opens this screen
        showMenuHintPopup();
    }

    /**
     * Registers the Top Bar Menu using AndroidX MenuHost API.
     */
    private void setupTopBarMenu() {
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_write_resignation, menu);

        MenuItem writeResignationItem = menu.findItem(R.id.action_write_resignation);
        if (writeResignationItem != null) {
            MenuItemCompat.setTooltipText(writeResignationItem, "Write a Resignation");
        }
    }

    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_write_resignation) {
            handleWriteResignationClick();
            return true;
        }
        return false;
    }

    /**
     * Automatically pops up the menu name / tooltip below the icon
     * when the employee navigates to this fragment.
     */
    private void showMenuHintPopup() {
        if (binding == null) return;

        binding.getRoot().postDelayed(() -> {
            if (!isAdded() || getActivity() == null) return;

            View actionItemView = getActivity().findViewById(R.id.action_write_resignation);
            if (actionItemView != null) {
                // Triggers native Action Bar tooltip popup directly under the icon
                actionItemView.performLongClick();
            } else {
                Toast.makeText(requireContext(), "Write a Resignation", Toast.LENGTH_SHORT).show();
            }
        }, 500);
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

        setupStatusFilterChips();
    }

    private void setupStatusFilterChips() {
        if (binding.chipGroupStatusFilter == null) return;

        Context context = requireContext();

        // Exact color mappings matching the card status badges
        int primaryColor = ContextCompat.getColor(context, R.color.colorPrimary);
        int approvedColor = ContextCompat.getColor(context, R.color.status_approved);
        int pendingColor = ContextCompat.getColor(context, R.color.status_pending);
        int rejectedColor = ContextCompat.getColor(context, R.color.status_rejected);

        // Apply color styling to chips
        styleChip(binding.chipFilterAll, primaryColor);
        styleChip(binding.chipFilterSubmitted, pendingColor);
        styleChip(binding.chipFilterApproved, approvedColor);
        styleChip(binding.chipFilterRevokeRequested, pendingColor);
        styleChip(binding.chipFilterWithdrawn, rejectedColor);
        styleChip(binding.chipFilterRejected, rejectedColor);
        styleChip(binding.chipFilterClearance, approvedColor);

        binding.chipGroupStatusFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                if (binding.chipFilterAll != null) {
                    binding.chipFilterAll.setChecked(true);
                }
                return;
            }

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
            } else if (selectedId == R.id.chipFilterClearance) {
                targetStatus = "clearance";
            } else {
                targetStatus = "ALL";
            }

            // Execute filter with completion callback to avoid premature empty state triggering
            if (adapter != null) {
                adapter.filterByStatus(targetStatus, this::updateFilterEmptyState);
            }
        });
    }

    private void styleChip(@Nullable Chip chip, @ColorInt int baseColor) {
        if (chip == null) return;

        int[][] states = new int[][]{new int[]{android.R.attr.state_checked}, new int[]{-android.R.attr.state_checked}};

        int uncheckedBg = Color.argb(35, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor));
        int[] bgColors = new int[]{baseColor, uncheckedBg};
        chip.setChipBackgroundColor(new ColorStateList(states, bgColors));

        int[] textColors = new int[]{Color.WHITE, baseColor};
        chip.setTextColor(new ColorStateList(states, textColors));

        int[] strokeColors = new int[]{Color.TRANSPARENT, baseColor};
        chip.setChipStrokeColor(new ColorStateList(states, strokeColors));
        chip.setChipStrokeWidth(2f);
    }

    private void observeViewModel() {
        // 1. Shimmer & Refresh state
        mViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading == null || binding == null) return;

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
        });

        // 3. Resignation Items
        mViewModel.getResignationItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null && adapter != null) {
                adapter.setHistoryList(items, this::updateFilterEmptyState);
            }
        });

        // 4. Master Empty State
        mViewModel.getIsEmptyState().observe(getViewLifecycleOwner(), isEmpty -> {
            if (isEmpty == null || binding == null) return;
            if (isEmpty) {
                binding.emptyStateLayout.setVisibility(View.VISIBLE);
                binding.rvResignations.setVisibility(View.GONE);
            }
        });

        // 5. Error Dialogs
        mViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error == null || error.trim().isEmpty() || !isAdded() || getContext() == null)
                return;

            if (binding != null && binding.contentScrollView.getVisibility() != View.VISIBLE) {
                binding.errorLayout.setVisibility(View.VISIBLE);
                binding.tvErrorMessage.setText(error);
            }

            CustomDialogHelper.showErrorDialog(requireContext(), "Exit Module Notice", error, "Close", null);
            mViewModel.clearErrorMessage();
        });

        // 6. Submitting State (Loading Dialog)
        mViewModel.getIsSubmitting().observe(getViewLifecycleOwner(), isSubmitting -> {
            if (isSubmitting != null && isSubmitting) {
                if (isAdded() && getContext() != null && loadingDialog == null) {
                    loadingDialog = CustomDialogHelper.showLoadingDialog(requireContext(), "Submitting resignation...");
                }
            } else if (loadingDialog != null) {
                dismissLoadingDialog();
            }
        });

        // 7. Submit Result
        mViewModel.getSubmitEvent().observe(getViewLifecycleOwner(), submitEvent -> {
            if (submitEvent == null || !isAdded() || getContext() == null) return;

            if (submitEvent.isSuccess) {
                CustomDialogHelper.showSuccessDialog(requireContext(), "Resignation Submitted", submitEvent.message, () -> mViewModel.loadResignationData(true));
            } else {
                CustomDialogHelper.showErrorDialog(requireContext(), "Submission Failed", submitEvent.message, "Dismiss", null);
            }
            mViewModel.clearSubmitEvent();
        });

        // 8. Revoking State (Loading Dialog)
        mViewModel.getIsRevoking().observe(getViewLifecycleOwner(), isRevoking -> {
            if (isRevoking != null && isRevoking) {
                if (isAdded() && getContext() != null && loadingDialog == null) {
                    loadingDialog = CustomDialogHelper.showLoadingDialog(requireContext(), "Processing revocation...");
                }
            } else if (loadingDialog != null) {
                dismissLoadingDialog();
            }
        });

        // 9. Revoke Result
        mViewModel.getRevokeEvent().observe(getViewLifecycleOwner(), revokeEvent -> {
            if (revokeEvent == null || !isAdded() || getContext() == null) return;

            if (revokeEvent.isSuccess) {
                CustomDialogHelper.showSuccessDialog(requireContext(), "Success", revokeEvent.message, () -> mViewModel.loadResignationData(true));
            } else {
                CustomDialogHelper.showErrorDialog(requireContext(), "Action Failed", revokeEvent.message, "Dismiss", null);
            }
            mViewModel.clearRevokeEvent();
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