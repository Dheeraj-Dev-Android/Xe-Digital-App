package app.xedigital.ai.admin.adminUI.employeeResignation.adapter;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.xedigital.ai.databinding.ItemAdminResignationCardBinding;
import app.xedigital.ai.model.resignation.resignation.EmployeeDetails;
import app.xedigital.ai.model.resignation.resignation.HistoryItem;
import app.xedigital.ai.model.resignation.resignation.ItemsItem;

public class AdminResignationAdapter extends RecyclerView.Adapter<AdminResignationAdapter.AdminResignationViewHolder> {

    private final List<ItemsItem> items = new ArrayList<>();
    private final Set<String> expandedItemIds = new HashSet<>();
    private final Map<String, String> selectedDates = new HashMap<>();
    private final Map<String, List<String>> userClearanceSelection = new HashMap<>();
    private final OnAdminDecisionListener decisionListener;

    public AdminResignationAdapter(OnAdminDecisionListener decisionListener) {
        this.decisionListener = decisionListener;
    }

    public void setItems(List<ItemsItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminResignationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminResignationCardBinding binding = ItemAdminResignationCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new AdminResignationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminResignationViewHolder holder, int position) {
        ItemsItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public interface OnAdminDecisionListener {
        void onApproveClicked(ItemsItem item, String selectedFinalDate);

        void onRejectClicked(ItemsItem item, String selectedFinalDate);

        void onStartClearanceClicked(ItemsItem item);

        void onSaveChecklistClicked(ItemsItem item, List<String> selectedClearance);

        void onCompleteExitClicked(ItemsItem item);

        void onApproveRevokeClicked(ItemsItem item);

        void onDeclineRevokeClicked(ItemsItem item);
    }

    class AdminResignationViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminResignationCardBinding binding;
        private final AdminResignationHistoryAdapter historyAdapter;

        public AdminResignationViewHolder(@NonNull ItemAdminResignationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Reusable nested adapter & layout manager initialized ONCE per ViewHolder
            Context context = itemView.getContext();
            this.historyAdapter = new AdminResignationHistoryAdapter();
            binding.rvActivityHistory.setLayoutManager(new LinearLayoutManager(context));
            binding.rvActivityHistory.setAdapter(historyAdapter);
            binding.rvActivityHistory.setNestedScrollingEnabled(false);
        }

        public void bind(ItemsItem item) {
            if (item == null) return;
            Context context = itemView.getContext();
            int currentPos = getBindingAdapterPosition();
            String itemId = item.getId() != null ? item.getId() : String.valueOf(currentPos);

            // 1. Employee Name & ID
            EmployeeDetails empDetails = item.getEmployeeDetails();
            String empName = (empDetails != null && !TextUtils.isEmpty(empDetails.getName()))
                    ? empDetails.getName()
                    : (!TextUtils.isEmpty(item.getEmployeeName()) ? item.getEmployeeName() : "Employee");
            String empCode = (empDetails != null && !TextUtils.isEmpty(empDetails.getEmployeeCode()))
                    ? empDetails.getEmployeeCode()
                    : "N/A";
            binding.tvEmployeeName.setText(empName);
            binding.tvEmployeeCode.setText(String.format("ID: %s", empCode));

            // 2. Status Badge
            String rawStatus = item.getStatus() != null ? item.getStatus().trim() : "submitted";
            String statusUpper = rawStatus.toUpperCase(Locale.ROOT);
            binding.tvStatusBadge.setText(statusUpper);
            applyStatusBadgeColor(binding.tvStatusBadge, statusUpper);

            // 3. Proposed & Final Last Day Summary
            String proposedDate = item.getProposedLastDay();
            binding.tvProposedLastDay.setText(formatDateToDisplay(proposedDate));
            String finalDate = item.getFinalLastDay();
            if (!TextUtils.isEmpty(finalDate)) {
                binding.layoutFinalDateSummary.setVisibility(View.VISIBLE);
                binding.tvFinalLastDaySummary.setText(formatDateToDisplay(finalDate));
            } else {
                binding.layoutFinalDateSummary.setVisibility(View.GONE);
            }

            // 4. Resignation Message (Inside Expandable Container)
            String reason = item.getReason();
            binding.tvResignationReason.setText(!TextUtils.isEmpty(reason) ? reason : "No resignation message provided.");

            // 5. Admin Decision Section (canDecide == true)
            boolean canDecide = item.isCanDecide();
            if (canDecide) {
                binding.layoutAdminDecisionSection.setVisibility(View.VISIBLE);
                if (!selectedDates.containsKey(itemId)) {
                    String initialDate = !TextUtils.isEmpty(finalDate) ? finalDate : proposedDate;
                    selectedDates.put(itemId, initialDate != null ? initialDate : getTodayDate());
                }
                String currentSelectedDate = selectedDates.get(itemId);
                binding.tvSelectedFinalDate.setText(formatDateToDisplay(currentSelectedDate));
                binding.btnPickFinalDate.setOnClickListener(v -> showDatePicker(context, itemId, currentSelectedDate));
                binding.btnApprove.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        decisionListener.onApproveClicked(item, selectedDates.get(itemId));
                    }
                });
                binding.btnReject.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        decisionListener.onRejectClicked(item, selectedDates.get(itemId));
                    }
                });
            } else {
                binding.layoutAdminDecisionSection.setVisibility(View.GONE);
            }

            // 6. Admin Revocation Decision Section (canDecideRevocation == true)
            boolean canDecideRevocation = item.isCanDecideRevocation();
            if (canDecideRevocation) {
                binding.layoutRevocationDecisionSection.setVisibility(View.VISIBLE);
                String revokeReason = extractRevocationReason(item);
                binding.tvRevocationReason.setText(!TextUtils.isEmpty(revokeReason) ? revokeReason : "No reason provided by employee.");
                binding.btnApproveRevoke.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        decisionListener.onApproveRevokeClicked(item);
                    }
                });
                binding.btnDeclineRevoke.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        decisionListener.onDeclineRevokeClicked(item);
                    }
                });
            } else {
                binding.layoutRevocationDecisionSection.setVisibility(View.GONE);
            }

            // 7. Expandable Employee Details
            if (empDetails != null) {
                binding.tvWorkEmail.setText(!TextUtils.isEmpty(empDetails.getEmail()) ? empDetails.getEmail() : "N/A");
                binding.tvPhone.setText(!TextUtils.isEmpty(empDetails.getPhone()) ? empDetails.getPhone() : "N/A");
                binding.tvDepartment.setText(!TextUtils.isEmpty(empDetails.getDepartment()) ? empDetails.getDepartment() : "N/A");
                binding.tvDesignation.setText(!TextUtils.isEmpty(empDetails.getDesignation()) ? empDetails.getDesignation() : "N/A");
                binding.tvManagerName.setText(!TextUtils.isEmpty(empDetails.getManagerName()) ? empDetails.getManagerName() : "N/A");
                binding.tvManagerEmail.setText(!TextUtils.isEmpty(empDetails.getManagerEmail()) ? empDetails.getManagerEmail() : "N/A");
            } else {
                binding.tvWorkEmail.setText("N/A");
                binding.tvPhone.setText("N/A");
                binding.tvDepartment.setText("N/A");
                binding.tvDesignation.setText("N/A");
                binding.tvManagerName.setText("N/A");
                binding.tvManagerEmail.setText("N/A");
            }

            // 8. Activity History (reuses pre-instantiated adapter)
            if (item.getHistory() != null) {
                historyAdapter.setHistoryList(item.getHistory());
            } else {
                historyAdapter.setHistoryList(new ArrayList<>());
            }

            // 9. Start Clearance Section (status == "approved" & open == true)
            boolean isApproved = "approved".equalsIgnoreCase(rawStatus);
            boolean isOpen = item.isOpen();
            if (isApproved && isOpen) {
                binding.layoutStartClearance.setVisibility(View.VISIBLE);
                int pendingEmails = item.getPendingEmails();
                binding.tvPendingEmails.setText(String.format(Locale.getDefault(), "Pending emails: %d", pendingEmails));
                binding.btnStartClearance.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        decisionListener.onStartClearanceClicked(item);
                    }
                });
            } else {
                binding.layoutStartClearance.setVisibility(View.GONE);
            }

            // 10. Clearance Checklist Section (status == "clearance" & open == true)
            boolean isClearance = "clearance".equalsIgnoreCase(rawStatus);
            if (isClearance && isOpen) {
                binding.layoutClearanceSection.setVisibility(View.VISIBLE);

                // Preserve user-selected checkboxes across scrolls
                List<String> activeClearance;
                if (userClearanceSelection.containsKey(itemId)) {
                    activeClearance = userClearanceSelection.get(itemId);
                } else {
                    activeClearance = item.getClearance() != null ? new ArrayList<>(item.getClearance()) : new ArrayList<>();
                    userClearanceSelection.put(itemId, activeClearance);
                }

                // Clear previous listeners before updating checked state
                binding.cbHandover.setOnCheckedChangeListener(null);
                binding.cbAssets.setOnCheckedChangeListener(null);
                binding.cbAccess.setOnCheckedChangeListener(null);
                binding.cbPayroll.setOnCheckedChangeListener(null);

                binding.cbHandover.setChecked(activeClearance.contains("handover"));
                binding.cbAssets.setChecked(activeClearance.contains("assets"));
                binding.cbAccess.setChecked(activeClearance.contains("access"));
                binding.cbPayroll.setChecked(activeClearance.contains("payroll"));

                // Update state map on user check toggle
                binding.cbHandover.setOnCheckedChangeListener((btn, isChecked) -> updateClearanceSelection(itemId, "handover", isChecked));
                binding.cbAssets.setOnCheckedChangeListener((btn, isChecked) -> updateClearanceSelection(itemId, "assets", isChecked));
                binding.cbAccess.setOnCheckedChangeListener((btn, isChecked) -> updateClearanceSelection(itemId, "access", isChecked));
                binding.cbPayroll.setOnCheckedChangeListener((btn, isChecked) -> updateClearanceSelection(itemId, "payroll", isChecked));

                binding.btnSaveChecklist.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        List<String> selected = userClearanceSelection.get(itemId);
                        decisionListener.onSaveChecklistClicked(item, selected != null ? selected : new ArrayList<>());
                    }
                });

                binding.btnCompleteExit.setOnClickListener(v -> {
                    if (decisionListener != null) {
                        decisionListener.onCompleteExitClicked(item);
                    }
                });
            } else {
                binding.layoutClearanceSection.setVisibility(View.GONE);
            }

            // 11. Expand / Collapse State Management
            boolean isExpanded = expandedItemIds.contains(itemId);
            binding.layoutExpandableContent.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            binding.ivExpandChevron.setRotation(isExpanded ? 180f : 0f);
            binding.tvToggleText.setText(isExpanded ? "Hide Details & Activity History" : "View Details & Activity History");
            binding.layoutToggleDetails.setOnClickListener(v -> {
                if (expandedItemIds.contains(itemId)) {
                    expandedItemIds.remove(itemId);
                    binding.layoutExpandableContent.setVisibility(View.GONE);
                    binding.ivExpandChevron.animate().rotation(0f).setDuration(200).start();
                    binding.tvToggleText.setText("View Details & Activity History");
                } else {
                    expandedItemIds.add(itemId);
                    binding.layoutExpandableContent.setVisibility(View.VISIBLE);
                    binding.ivExpandChevron.animate().rotation(180f).setDuration(200).start();
                    binding.tvToggleText.setText("Hide Details & Activity History");
                }
            });
        }

        private void updateClearanceSelection(String itemId, String key, boolean isChecked) {
            List<String> list = userClearanceSelection.get(itemId);
            if (list == null) {
                list = new ArrayList<>();
                userClearanceSelection.put(itemId, list);
            }
            if (isChecked && !list.contains(key)) {
                list.add(key);
            } else if (!isChecked) {
                list.remove(key);
            }
        }

        private String extractRevocationReason(ItemsItem item) {
            if (item == null || item.getHistory() == null || item.getHistory().isEmpty()) {
                return null;
            }
            List<HistoryItem> history = item.getHistory();
            for (int i = history.size() - 1; i >= 0; i--) {
                HistoryItem h = history.get(i);
                if (h != null && !TextUtils.isEmpty(h.getRevocationReason())) {
                    return h.getRevocationReason();
                }
            }
            return null;
        }

        private void showDatePicker(Context context, String itemId, String currentDate) {
            Calendar calendar = Calendar.getInstance();
            if (!TextUtils.isEmpty(currentDate)) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    Date date = sdf.parse(currentDate);
                    if (date != null) calendar.setTime(date);
                } catch (ParseException ignored) {
                }
            }
            DatePickerDialog dialog = new DatePickerDialog(context, (view, year, month, dayOfMonth) -> {
                String pickedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                selectedDates.put(itemId, pickedDate);
                binding.tvSelectedFinalDate.setText(formatDateToDisplay(pickedDate));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        }

        private void applyStatusBadgeColor(View badgeView, String status) {
            int color;
            switch (status) {
                case "APPROVED":
                    color = Color.parseColor("#10B981");
                    break;
                case "REJECTED":
                    color = Color.parseColor("#EF4444");
                    break;
                case "SUBMITTED":
                    color = Color.parseColor("#3B82F6");
                    break;
                case "REVOKE-REQUESTED":
                    color = Color.parseColor("#F59E0B");
                    break;
                case "CLEARANCE":
                    color = Color.parseColor("#06B6D4");
                    break;
                case "WITHDRAWN":
                default:
                    color = Color.parseColor("#6B7280");
                    break;
            }
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setCornerRadius(16f);
            drawable.setColor(color);
            badgeView.setBackground(drawable);
        }

        private String formatDateToDisplay(String rawDate) {
            if (TextUtils.isEmpty(rawDate)) return "N/A";
            try {
                SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date date = parser.parse(rawDate);
                if (date != null) {
                    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
                    return formatter.format(date);
                }
            } catch (ParseException ignored) {
            }
            return rawDate;
        }

        private String getTodayDate() {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            return sdf.format(new Date());
        }
    }
}