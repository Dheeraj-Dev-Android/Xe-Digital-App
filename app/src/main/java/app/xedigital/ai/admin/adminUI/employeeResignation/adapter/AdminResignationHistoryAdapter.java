package app.xedigital.ai.admin.adminUI.employeeResignation.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import app.xedigital.ai.databinding.ItemAdminHistoryTimelineBinding;
import app.xedigital.ai.model.resignation.resignation.HistoryItem;

public class AdminResignationHistoryAdapter extends RecyclerView.Adapter<AdminResignationHistoryAdapter.HistoryViewHolder> {

    private final List<HistoryItem> historyList = new ArrayList<>();

    public void setHistoryList(List<HistoryItem> items) {
        historyList.clear();
        if (items != null) {
            historyList.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminHistoryTimelineBinding binding = ItemAdminHistoryTimelineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryItem item = historyList.get(position);
        boolean isLast = (position == historyList.size() - 1);
        holder.bind(item, isLast);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminHistoryTimelineBinding binding;

        public HistoryViewHolder(@NonNull ItemAdminHistoryTimelineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(HistoryItem item, boolean isLast) {
            if (item == null) return;

            binding.timelineLine.setVisibility(isLast ? View.GONE : View.VISIBLE);

            String action = item.getAction() != null ? item.getAction() : "";
            int dotColor;
            String actionTitle;

            switch (action.toLowerCase(Locale.ROOT)) {
                case "submitted":
                    dotColor = Color.parseColor("#3B82F6");
                    actionTitle = "Resignation Submitted";
                    break;
                case "approve":
                case "approved":
                    dotColor = Color.parseColor("#10B981");
                    actionTitle = "Resignation Approved";
                    break;
                case "reject":
                case "rejected":
                    dotColor = Color.parseColor("#EF4444");
                    actionTitle = "Resignation Rejected";
                    break;
                case "request-revoke":
                    dotColor = Color.parseColor("#F59E0B");
                    actionTitle = "Revocation Requested";
                    break;
                case "approve-revoke":
                    dotColor = Color.parseColor("#10B981");
                    actionTitle = "Revocation Approved";
                    break;
                case "decline-revoke":
                    dotColor = Color.parseColor("#EF4444");
                    actionTitle = "Revocation Declined";
                    break;
                case "withdraw":
                case "withdrawn":
                    dotColor = Color.parseColor("#6B7280");
                    actionTitle = "Resignation Withdrawn";
                    break;
                default:
                    dotColor = Color.parseColor("#5B5BFF");
                    actionTitle = capitalize(action);
                    break;
            }

            GradientDrawable dot = new GradientDrawable();
            dot.setShape(GradientDrawable.OVAL);
            dot.setColor(dotColor);
            binding.timelineDot.setBackground(dot);

            binding.tvTimelineAction.setText(actionTitle);
            binding.tvTimelineDate.setText(formatDateTime(item.getAt()));

            String actorName = item.getByName() != null ? item.getByName() : "User";
            String actorRole = item.getByRole() != null ? capitalize(item.getByRole()) : "";
            binding.tvTimelineActor.setText(String.format("By %s%s", actorName, actorRole.isEmpty() ? "" : " (" + actorRole + ")"));

            String remark = item.getRevocationReason();
            if (!TextUtils.isEmpty(remark)) {
                binding.tvTimelineRemark.setVisibility(View.VISIBLE);
                binding.tvTimelineRemark.setText(String.format("Remark: %s", remark));
            } else {
                binding.tvTimelineRemark.setVisibility(View.GONE);
            }
        }

        private String formatDateTime(String rawDate) {
            if (rawDate == null || rawDate.trim().isEmpty()) return "N/A";

            String[] parsePatterns = new String[]{
                    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                    "yyyy-MM-dd'T'HH:mm:ss'Z'",
                    "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                    "yyyy-MM-dd'T'HH:mm:ssXXX",
                    "yyyy-MM-dd HH:mm:ss"
            };

            for (String pattern : parsePatterns) {
                try {
                    SimpleDateFormat parser = new SimpleDateFormat(pattern, Locale.US);
                    parser.setTimeZone(TimeZone.getTimeZone("UTC"));
                    Date date = parser.parse(rawDate);
                    if (date != null) {
                        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
                        return formatter.format(date);
                    }
                } catch (ParseException ignored) {
                }
            }

            return rawDate;
        }

        private String capitalize(String text) {
            if (text == null || text.isEmpty()) return "";
            return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
        }
    }
}