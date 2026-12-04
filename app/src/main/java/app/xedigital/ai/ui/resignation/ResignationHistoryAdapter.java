package app.xedigital.ai.ui.resignation;

import android.content.Context;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import app.xedigital.ai.R;
import app.xedigital.ai.databinding.ItemResignationCardBinding;
import app.xedigital.ai.model.resignation.resignation.EmployeeDetails;
import app.xedigital.ai.model.resignation.resignation.HistoryItem;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;

public class ResignationHistoryAdapter extends ListAdapter<ItemsItem, ResignationHistoryAdapter.ViewHolder> {

    private static final DiffUtil.ItemCallback<ItemsItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<ItemsItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull ItemsItem oldItem, @NonNull ItemsItem newItem) {
            String oldId = oldItem.getId();
            String newId = newItem.getId();
            return oldId != null && oldId.equals(newId);
        }

        @Override
        public boolean areContentsTheSame(@NonNull ItemsItem oldItem, @NonNull ItemsItem newItem) {
            String oldStatus = oldItem.getStatus();
            String newStatus = newItem.getStatus();
            boolean oldOpen = oldItem.isOpen();
            boolean newOpen = newItem.isOpen();
            return oldOpen == newOpen && oldItem.isCanDecideRevocation() == newItem.isCanDecideRevocation() && Objects.equals(oldStatus, newStatus);
        }
    };

    private final OnRevokeActionListener revokeActionListener;
    private final Set<Integer> expandedPositions = new HashSet<>();
    private final Set<Integer> revokeBoxOpenPositions = new HashSet<>();
    private final Map<Integer, String> draftComments = new HashMap<>();

    // Master list containing all items fetched from backend
    private final List<ItemsItem> masterList = new ArrayList<>();
    private String currentFilterStatus = "ALL";

    public ResignationHistoryAdapter(OnRevokeActionListener revokeActionListener) {
        super(DIFF_CALLBACK);
        this.revokeActionListener = revokeActionListener;
    }

    public void setHistoryList(List<ItemsItem> list) {
        this.masterList.clear();
        if (list != null) {
            this.masterList.addAll(list);
        }
        applyCurrentFilter();
    }

    public void filterByStatus(String status) {
        this.currentFilterStatus = (status != null) ? status : "ALL";
        applyCurrentFilter();
    }

    public int getFilteredCount() {
        return getCurrentList() != null ? getCurrentList().size() : 0;
    }

    private void applyCurrentFilter() {
        List<ItemsItem> filteredList = new ArrayList<>();
        if ("ALL".equalsIgnoreCase(currentFilterStatus)) {
            filteredList.addAll(masterList);
        } else {
            for (ItemsItem item : masterList) {
                if (item != null && item.getStatus() != null && item.getStatus().trim().equalsIgnoreCase(currentFilterStatus.trim())) {
                    filteredList.add(item);
                }
            }
        }
        submitList(filteredList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemResignationCardBinding binding = ItemResignationCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ItemsItem item = getItem(position);
        Context context = holder.itemView.getContext();

        if (item == null) {
            return;
        }

        // ==============================================================
        // 1. Employee Name & ID
        // ==============================================================
        EmployeeDetails employeeDetails = item.getEmployeeDetails();
        String empName = (employeeDetails != null && !TextUtils.isEmpty(employeeDetails.getName())) ? employeeDetails.getName() : (!TextUtils.isEmpty(item.getEmployeeName()) ? item.getEmployeeName() : "Employee");

        String empCode = (employeeDetails != null && !TextUtils.isEmpty(employeeDetails.getEmployeeCode())) ? " (" + employeeDetails.getEmployeeCode() + ")" : "";
        holder.binding.tvEmployeeName.setText(empName + empCode);

        // ==============================================================
        // 2. Application Status Badge
        // ==============================================================
        String rawStatus = !TextUtils.isEmpty(item.getStatus()) ? item.getStatus().trim() : "SUBMITTED";
        holder.binding.tvStatusBadge.setText(rawStatus.toUpperCase(Locale.ROOT));

        int badgeColorRes;
        switch (rawStatus.toUpperCase(Locale.ROOT)) {
            case "APPROVED":
            case "COMPLETED":
                badgeColorRes = R.color.status_approved;
                break;
            case "REJECTED":
            case "CANCELLED":
            case "REVOKED":
            case "WITHDRAWN":
                badgeColorRes = R.color.status_rejected;
                break;
            case "REVOKE-REQUESTED":
                badgeColorRes = R.color.status_pending;
                break;
            case "CLEARANCE":
                badgeColorRes = R.color.colorPrimary;
                break;
            case "PENDING":
            case "IN_REVIEW":
            case "SUBMITTED":
            default:
                badgeColorRes = R.color.status_pending;
                break;
        }
        holder.binding.tvStatusBadge.setBackgroundColor(ContextCompat.getColor(context, badgeColorRes));

        // ==============================================================
        // 3. Submitted Date
        // ==============================================================
        holder.binding.tvSubmissionDate.setText(formatIsoDate(item.getCreatedAt()));

        // ==============================================================
        // 4. Request State & Dual Revocation Handling
        // ==============================================================
        boolean isOpen = item.isOpen();
        holder.binding.tvRequestOpenState.setText(isOpen ? "Open / Active" : "Closed / Inactive");
        holder.binding.tvRequestOpenState.setTextColor(ContextCompat.getColor(context, isOpen ? R.color.status_approved : R.color.text_tertiary));

        boolean isSubmitted = "submitted".equalsIgnoreCase(rawStatus);
        boolean isApproved = "approved".equalsIgnoreCase(rawStatus);
        boolean canRevoke = isOpen && (isSubmitted || isApproved);

        if (canRevoke) {
            holder.binding.btnRevokeResignation.setVisibility(View.VISIBLE);
            holder.binding.btnRevokeResignation.setText(isApproved ? "Request Revocation" : "Revoke Resignation");
            holder.binding.tvRevokeBoxTitle.setText("Reason for revocation");
            holder.binding.btnSubmitRevoke.setText(isApproved ? "SEND REVOCATION REQUEST" : "CONFIRM REVOCATION");
        } else {
            holder.binding.btnRevokeResignation.setVisibility(View.GONE);
            revokeBoxOpenPositions.remove(position);
        }

        // ==============================================================
        // 5. Expandable Full Details
        // ==============================================================
        String department = (employeeDetails != null && !TextUtils.isEmpty(employeeDetails.getDepartment())) ? employeeDetails.getDepartment() : "General";
        String designation = (employeeDetails != null && !TextUtils.isEmpty(employeeDetails.getDesignation())) ? employeeDetails.getDesignation() : "Staff";
        holder.binding.tvDepartmentRole.setText(department + " • " + designation);

        holder.binding.tvNoticeTiming.setText(!TextUtils.isEmpty(item.getNoticePeriodTiming()) ? item.getNoticePeriodTiming() : "Standard Notice");

        holder.binding.tvProposedDate.setText(formatIsoDate(item.getProposedLastDay()));

        holder.binding.tvFinalDate.setText(!TextUtils.isEmpty(item.getFinalLastDay()) ? formatIsoDate(item.getFinalLastDay()) : "Pending Confirmation");

        String managerName = (employeeDetails != null && !TextUtils.isEmpty(employeeDetails.getManagerName())) ? employeeDetails.getManagerName() : (!TextUtils.isEmpty(item.getManager()) ? item.getManager() : "Not Assigned");
        String managerEmail = (employeeDetails != null && !TextUtils.isEmpty(employeeDetails.getManagerEmail())) ? " (" + employeeDetails.getManagerEmail() + ")" : "";
        holder.binding.tvManagerDetails.setText(managerName + managerEmail);

        holder.binding.tvReason.setText(!TextUtils.isEmpty(item.getReason()) ? item.getReason() : "No reason specified.");

        List<HistoryItem> historyList = item.getHistory();
        if (historyList != null && !historyList.isEmpty()) {
            HistoryItem latest = historyList.get(historyList.size() - 1);
            String action = latest != null && !TextUtils.isEmpty(latest.getAction()) ? latest.getAction() : "UPDATED";
            String byName = latest != null && !TextUtils.isEmpty(latest.getByName()) ? latest.getByName() : "System";
            String byRole = latest != null && !TextUtils.isEmpty(latest.getByRole()) ? " (" + latest.getByRole() + ")" : "";
            holder.binding.tvLatestHistory.setText(action + " by " + byName + byRole);
        } else {
            holder.binding.tvLatestHistory.setText("No history log available");
        }

        // ==============================================================
        // 6. Expand / Collapse State Management
        // ==============================================================
        boolean isExpanded = expandedPositions.contains(position);
        holder.binding.layoutExpandableDetails.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.binding.tvExpandToggle.setText(isExpanded ? "View Less Details" : "View More Details");
        holder.binding.ivExpandArrow.setRotation(isExpanded ? 180f : 0f);

        View.OnClickListener toggleExpandListener = v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            if (expandedPositions.contains(currentPos)) {
                expandedPositions.remove(currentPos);
            } else {
                expandedPositions.add(currentPos);
            }
            TransitionManager.beginDelayedTransition(holder.binding.cardRoot);
            notifyItemChanged(currentPos);
        };

        holder.binding.cardRoot.setOnClickListener(toggleExpandListener);
        holder.binding.layoutToggleExpand.setOnClickListener(toggleExpandListener);

        // ==============================================================
        // 7. Revoke Inline Comment Box State & Actions
        // ==============================================================
        boolean isRevokeOpen = canRevoke && revokeBoxOpenPositions.contains(position);
        holder.binding.layoutRevokeCommentBox.setVisibility(isRevokeOpen ? View.VISIBLE : View.GONE);

        holder.binding.btnRevokeResignation.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            if (revokeBoxOpenPositions.contains(currentPos)) {
                revokeBoxOpenPositions.remove(currentPos);
            } else {
                revokeBoxOpenPositions.add(currentPos);
            }
            TransitionManager.beginDelayedTransition(holder.binding.cardRoot);
            notifyItemChanged(currentPos);
        });

        // Restore draft comment
        holder.removeTextWatcher();
        String draft = draftComments.get(position);
        holder.binding.etRevokeComment.setText(draft != null ? draft : "");

        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int currentPos = holder.getBindingAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    draftComments.put(currentPos, s != null ? s.toString() : "");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        holder.binding.etRevokeComment.addTextChangedListener(holder.textWatcher);

        // Cancel button
        holder.binding.btnCancelRevoke.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            revokeBoxOpenPositions.remove(currentPos);
            draftComments.remove(currentPos);
            holder.binding.etRevokeComment.setText("");
            TransitionManager.beginDelayedTransition(holder.binding.cardRoot);
            notifyItemChanged(currentPos);
        });

        // Submit Revocation button
        holder.binding.btnSubmitRevoke.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            String comment = holder.binding.etRevokeComment.getText() != null ? holder.binding.etRevokeComment.getText().toString().trim() : "";

            if (TextUtils.isEmpty(comment)) {
                holder.binding.etRevokeComment.setError("Please enter a revocation reason");
                holder.binding.etRevokeComment.requestFocus();
                return;
            }

            if (revokeActionListener != null) {
                revokeActionListener.onRevokeSubmit(item, comment);
            }
        });
    }

    private String formatIsoDate(String rawDate) {
        if (TextUtils.isEmpty(rawDate)) {
            return "N/A";
        }
        try {
            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            isoFormat.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            Date date = isoFormat.parse(rawDate);
            if (date != null) {
                SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.US);
                return displayFormat.format(date);
            }
        } catch (ParseException ignored) {
            try {
                SimpleDateFormat simpleIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date date = simpleIso.parse(rawDate);
                if (date != null) {
                    SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.US);
                    return displayFormat.format(date);
                }
            } catch (ParseException e) {
                return rawDate;
            }
        }
        return rawDate;
    }

    public interface OnRevokeActionListener {
        void onRevokeSubmit(@NonNull ItemsItem item, @NonNull String comment);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemResignationCardBinding binding;
        TextWatcher textWatcher;

        ViewHolder(ItemResignationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void removeTextWatcher() {
            if (textWatcher != null) {
                binding.etRevokeComment.removeTextChangedListener(textWatcher);
                textWatcher = null;
            }
        }
    }
}