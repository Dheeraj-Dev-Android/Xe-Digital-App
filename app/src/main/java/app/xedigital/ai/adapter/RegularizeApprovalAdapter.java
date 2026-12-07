package app.xedigital.ai.adapter;

import static app.xedigital.ai.ui.regularize_attendance.PendingApprovalViewFragment.ARG_ATTENDANCE_ID;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.List;

import app.xedigital.ai.R;
import app.xedigital.ai.model.regularizeList.AttendanceRegularizeAppliedItem;
import app.xedigital.ai.ui.regularize_attendance.PendingApprovalAttendance;
import app.xedigital.ai.utills.DateTimeUtils;

public class RegularizeApprovalAdapter extends RecyclerView.Adapter<RegularizeApprovalAdapter.ViewHolder> {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final String authToken;
    private final String userId;
    private final Context context;
    private List<AttendanceRegularizeAppliedItem> items;

    public RegularizeApprovalAdapter(List<AttendanceRegularizeAppliedItem> items,
                                     String authToken,
                                     String userId,
                                     PendingApprovalAttendance pendingApprovalAttendance,
                                     Context context) {
        this.items = (items != null) ? items : new ArrayList<>();
        this.userId = userId;
        this.authToken = authToken;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.attendance_pending_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceRegularizeAppliedItem item = items.get(position);
        if (item == null) return;

        // Null-safe employee data handling
        if (item.getEmployee() != null) {
            String fullName = item.getEmployee().getFullname();
            holder.empName.setText(fullName != null ? fullName : "");

            String firstName = trim(item.getEmployee().getFirstname());
            String lastName = trim(item.getEmployee().getLastname());
            holder.empAvatar.setText(getInitials((firstName + " " + lastName).trim()));
        } else {
            holder.empName.setText("");
            holder.empAvatar.setText("?");
        }

        String formattedPunchDate = DateTimeUtils.getDayOfWeekAndDate(item.getPunchDate());
        holder.empPunchDate.setText(formattedPunchDate != null ? formattedPunchDate : "");

        String formattedAppliedDate = DateTimeUtils.getDayOfWeekAndDate(item.getAppliedDate());
        holder.appliedDate.setText(formattedAppliedDate != null ? formattedAppliedDate : "");

        String status = item.getStatus() != null ? item.getStatus() : "";
        holder.statusChip.setText(status);

        // Safe equals to avoid NullPointerException
        if ("Approved".equalsIgnoreCase(status)) {
            holder.statusChip.setChipBackgroundColor(
                    ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_approved)));
        } else if ("Unapproved".equalsIgnoreCase(status)) {
            holder.statusChip.setChipBackgroundColor(
                    ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_pending)));
        } else if ("Rejected".equalsIgnoreCase(status)) {
            holder.statusChip.setChipBackgroundColor(
                    ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_rejected)));
        }

        // Use getBindingAdapterPosition() to prevent IndexOutOfBoundsException during and after filtering
        holder.btn_viewAppliedAttendance.setOnClickListener(v -> {
            int currentPos = holder.getBindingAdapterPosition();
            if (currentPos != RecyclerView.NO_POSITION && currentPos < items.size()) {
                AttendanceRegularizeAppliedItem appliedAttendanceItem = items.get(currentPos);

                if (appliedAttendanceItem != null && appliedAttendanceItem.getId() != null) {
                    Bundle bundle = new Bundle();
                    bundle.putSerializable(ARG_ATTENDANCE_ID, appliedAttendanceItem);
                    try {
                        Navigation.findNavController(v).navigate(
                                R.id.action_nav_pendingApprovalFragment_to_nav_pendingApprovalViewFragment, bundle);
                    } catch (Exception e) {
                        Toast.makeText(v.getContext(), "Navigation error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(v.getContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(v.getContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    private String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        return (parts.length >= 2)
                ? ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase()
                : ("" + parts[0].charAt(0)).toUpperCase();
    }

    private String trim(String s) {
        return s != null ? s.trim() : "";
    }

    public void updateList(List<AttendanceRegularizeAppliedItem> newItems) {
        this.items = (newItems != null) ? new ArrayList<>(newItems) : new ArrayList<>();
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView empName;
        public TextView empAvatar;
        public TextView empEmail;
        public TextView empShift;
        public TextView empContact;
        public TextView empPunchDate;
        public TextView empPunchIn;
        public TextView empPunchOut;
        public TextView empPunchInAddress;
        public TextView empPunchOutAddress;
        public TextView appliedPunchIn;
        public TextView appliedPunchOut;
        public TextView appliedPunchInAddress;
        public TextView appliedPunchOutAddress;
        public TextView appliedDate;
        public TextView appliedStatus;
        public TextView appliedStatusUpdateBy;
        public TextView appliedStatusUpdateDate;
        public Button approveButton;
        public Button rejectButton;
        public Chip statusChip;
        public ShapeableImageView btn_viewAppliedAttendance;
        public MaterialCardView attendancePendingCard;

        public ViewHolder(View itemView) {
            super(itemView);
            empName = itemView.findViewById(R.id.empName);
            empAvatar = itemView.findViewById(R.id.empAvatar);
            empEmail = itemView.findViewById(R.id.empEmail);
            empContact = itemView.findViewById(R.id.empContact);
            empPunchDate = itemView.findViewById(R.id.empPunchDate);
            empShift = itemView.findViewById(R.id.empShift);
            empPunchIn = itemView.findViewById(R.id.empPunchIn);
            empPunchOut = itemView.findViewById(R.id.empPunchOut);
            empPunchInAddress = itemView.findViewById(R.id.empPunchInAddress);
            empPunchOutAddress = itemView.findViewById(R.id.empPunchOutAddress);
            appliedPunchIn = itemView.findViewById(R.id.appliedPunchIn);
            appliedPunchOut = itemView.findViewById(R.id.appliedPunchOut);
            appliedPunchInAddress = itemView.findViewById(R.id.appliedPunchInAddress);
            appliedPunchOutAddress = itemView.findViewById(R.id.appliedPunchOutAddress);
            appliedDate = itemView.findViewById(R.id.appliedDate);
            appliedStatus = itemView.findViewById(R.id.appliedStatus);
            appliedStatusUpdateBy = itemView.findViewById(R.id.appliedStatusUpdateBy);
            appliedStatusUpdateDate = itemView.findViewById(R.id.appliedStatusUpdateDate);
            attendancePendingCard = itemView.findViewById(R.id.attendancePendingCard);
            approveButton = itemView.findViewById(R.id.approve_button);
            rejectButton = itemView.findViewById(R.id.reject_button);
            statusChip = itemView.findViewById(R.id.statusChip);
            btn_viewAppliedAttendance = itemView.findViewById(R.id.btn_viewAppliedAttendance);
        }
    }
}