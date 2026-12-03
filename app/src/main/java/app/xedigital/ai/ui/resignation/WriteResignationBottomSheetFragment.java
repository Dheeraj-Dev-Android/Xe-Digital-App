package app.xedigital.ai.ui.resignation;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import app.xedigital.ai.R;
import app.xedigital.ai.databinding.LayoutBottomSheetWriteResignationBinding;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequest;

public class WriteResignationBottomSheetFragment extends BottomSheetDialogFragment {

    public static final String TAG = "WriteResignationBottomSheetFragment";
    private LayoutBottomSheetWriteResignationBinding binding;
    private OnResignationSubmitListener submitListener;
    private Calendar selectedCalendar;
    private String selectedApiDateString = null;

    public static WriteResignationBottomSheetFragment newInstance(OnResignationSubmitListener listener) {
        WriteResignationBottomSheetFragment fragment = new WriteResignationBottomSheetFragment();
        fragment.submitListener = listener;
        return fragment;
    }

    @Override
    public int getTheme() {
        return R.style.TransparentBottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = LayoutBottomSheetWriteResignationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupDatePicker();
        setupCharacterCounter();
        setupActionButtons();
    }

    private void setupDatePicker() {
        binding.layoutProposedDateSelector.setOnClickListener(v -> {
            Calendar minDateCalendar = Calendar.getInstance();
            int year = (selectedCalendar != null) ? selectedCalendar.get(Calendar.YEAR) : minDateCalendar.get(Calendar.YEAR);
            int month = (selectedCalendar != null) ? selectedCalendar.get(Calendar.MONTH) : minDateCalendar.get(Calendar.MONTH);
            int day = (selectedCalendar != null) ? selectedCalendar.get(Calendar.DAY_OF_MONTH) : minDateCalendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    requireContext(),
                    (view, pickedYear, pickedMonth, pickedDay) -> {
                        selectedCalendar = Calendar.getInstance();
                        selectedCalendar.set(Calendar.YEAR, pickedYear);
                        selectedCalendar.set(Calendar.MONTH, pickedMonth);
                        selectedCalendar.set(Calendar.DAY_OF_MONTH, pickedDay);

                        // 1. User Display Format (e.g., 31 Dec 2026)
                        SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.US);
                        binding.tvSelectedProposedDate.setText(displayFormat.format(selectedCalendar.getTime()));

                        // 2. Exact Backend Format required by API (e.g., 2026-12-31)
                        SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                        selectedApiDateString = apiFormat.format(selectedCalendar.getTime());
                    },
                    year, month, day
            );

            // Cannot select a date before tomorrow
            minDateCalendar.add(Calendar.DAY_OF_YEAR, 1);
            datePickerDialog.getDatePicker().setMinDate(minDateCalendar.getTimeInMillis());
            datePickerDialog.show();
        });
    }

    private void setupCharacterCounter() {
        binding.etResignationMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int currentLength = (s != null) ? s.length() : 0;
                binding.tvCharCounter.setText(String.format(Locale.US, "%d / %s characters", currentLength, "2,000"));
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupActionButtons() {
        binding.btnCancel.setOnClickListener(v -> dismiss());

        binding.btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void validateAndSubmit() {
        // 1. Proposed Last Day
        if (TextUtils.isEmpty(selectedApiDateString)) {
            binding.tvSelectedProposedDate.setError("Please select your proposed last working day");
            binding.layoutProposedDateSelector.requestFocus();
            return;
        }

        // 2. Personal Email (Optional)
        String personalEmail = (binding.etPersonalEmail.getText() != null)
                ? binding.etPersonalEmail.getText().toString().trim()
                : "";

        if (!TextUtils.isEmpty(personalEmail) && !Patterns.EMAIL_ADDRESS.matcher(personalEmail).matches()) {
            binding.tilPersonalEmail.setError("Please enter a valid email address");
            binding.etPersonalEmail.requestFocus();
            return;
        } else {
            binding.tilPersonalEmail.setError(null);
        }

        // 3. Resignation Message
        String message = (binding.etResignationMessage.getText() != null)
                ? binding.etResignationMessage.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(message)) {
            binding.tilResignationMessage.setError("Resignation message cannot be empty");
            binding.etResignationMessage.requestFocus();
            return;
        } else {
            binding.tilResignationMessage.setError(null);
        }

        ResignationRequest request = new ResignationRequest();
        request.setProposedLastDay(selectedApiDateString); // Formatted as YYYY-MM-DD
        request.setReason(message);
        if (!TextUtils.isEmpty(personalEmail)) {
            request.setPersonalEmail(personalEmail);
        }

        if (submitListener != null) {
            submitListener.onSubmit(request);
        }
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public interface OnResignationSubmitListener {
        void onSubmit(@NonNull ResignationRequest request);
    }
}