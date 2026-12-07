package app.xedigital.ai.ui.regularize_attendance;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.List;

import app.xedigital.ai.R;
import app.xedigital.ai.adapter.RegularizeApprovalAdapter;
import app.xedigital.ai.api.APIClient;
import app.xedigital.ai.api.APIInterface;
import app.xedigital.ai.model.regularizeList.AttendanceRegularizeAppliedItem;
import app.xedigital.ai.model.regularizeList.RegularizeApprovalResponse;
import app.xedigital.ai.utills.CustomDialogHelper;
import app.xedigital.ai.utills.SecurePrefManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PendingApprovalAttendance extends Fragment implements PendingApprovalViewFragment.OnRegularizeApprovalActionListener {

    private static final String TAG = "PendingApproval";

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private String authToken;
    private String userId;
    private RecyclerView approvalRecyclerView;
    private RegularizeApprovalAdapter adapter;
    private APIInterface apiInterface;
    private ProgressBar loadingProgress;
    private TextView emptyStateText;
    private LinearLayout emptyStateContainer;
    private RegularizeApprovalResponse regularizeApprovalResponse;
    private SecurePrefManager prefManager;

    // Retain user's current filter selection across network loads
    private String currentFilter = "All";

    // Manage lifecycle of the in-flight network call
    private Call<RegularizeApprovalResponse> regularizeCall;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pending_approval_attendance, container, false);

        approvalRecyclerView = view.findViewById(R.id.approval_recycler_view);
        loadingProgress = view.findViewById(R.id.loadingProgress);
        emptyStateContainer = view.findViewById(R.id.emptyStateContainer);
        emptyStateText = view.findViewById(R.id.emptyStateText);
        ChipGroup chipGroup = view.findViewById(R.id.statusChipGroup);

        prefManager = SecurePrefManager.getInstance(requireContext());
        authToken = prefManager.getString("authToken", "");
        userId = prefManager.getString("userId", "");

        // Initialize adapter early with an empty list
        adapter = new RegularizeApprovalAdapter(new ArrayList<>(), authToken, userId, this, requireContext());
        approvalRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
        approvalRecyclerView.setAdapter(adapter);

        // Setup filter listener safely
        if (chipGroup != null) {
            chipGroup.setSingleSelection(true);
            chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.contains(R.id.chipAll)) {
                    filterLeaves("All");
                } else if (checkedIds.contains(R.id.chipApproved)) {
                    filterLeaves("Approved");
                } else if (checkedIds.contains(R.id.chipUnapproved)) {
                    filterLeaves("Unapproved");
                } else if (checkedIds.contains(R.id.chipRejected)) {
                    filterLeaves("Rejected");
                } else if (checkedIds.contains(R.id.chipCancelled)) {
                    filterLeaves("Cancelled");
                } else {
                    filterLeaves("All");
                }
            });
        }

        apiInterface = APIClient.getInstance().getRegularizeListApproval();
        getRegularizeApproval();

        return view;
    }

    private void filterLeaves(String status) {
        this.currentFilter = status != null ? status : "All";

        // Defensive checks against null adapter or data not yet loaded
        if (adapter == null) {
            return;
        }

        if (regularizeApprovalResponse == null
                || regularizeApprovalResponse.getData() == null
                || regularizeApprovalResponse.getData().getAttendanceRegularizeApplied() == null) {
            return;
        }

        List<AttendanceRegularizeAppliedItem> originalList = regularizeApprovalResponse.getData().getAttendanceRegularizeApplied();
        List<AttendanceRegularizeAppliedItem> filteredList = new ArrayList<>();

        if ("All".equalsIgnoreCase(currentFilter)) {
            filteredList.addAll(originalList);
        } else {
            for (AttendanceRegularizeAppliedItem item : originalList) {
                if (item != null && currentFilter.equalsIgnoreCase(item.getStatus())) {
                    filteredList.add(item);
                }
            }
        }

        adapter.updateList(filteredList);

        // Dynamically toggle empty state based on filter result
        if (filteredList.isEmpty()) {
            if (emptyStateContainer != null) {
                emptyStateContainer.setVisibility(View.VISIBLE);
            }
            if (approvalRecyclerView != null) {
                approvalRecyclerView.setVisibility(View.GONE);
            }
            if (emptyStateText != null) {
                if ("All".equalsIgnoreCase(currentFilter)) {
                    emptyStateText.setText("No Records Found.");
                } else {
                    emptyStateText.setText("No " + currentFilter + " records found.");
                }
            }
        } else {
            if (emptyStateContainer != null) {
                emptyStateContainer.setVisibility(View.GONE);
            }
            if (approvalRecyclerView != null) {
                approvalRecyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    private void getRegularizeApproval() {
        if (loadingProgress != null) {
            loadingProgress.setVisibility(View.VISIBLE);
        }

        // Cancel previous in-flight call if active
        if (regularizeCall != null && !regularizeCall.isCanceled()) {
            regularizeCall.cancel();
        }

        regularizeCall = apiInterface.getRegularizeApproval("jwt " + authToken);
        regularizeCall.enqueue(new Callback<RegularizeApprovalResponse>() {
            @Override
            public void onResponse(@NonNull Call<RegularizeApprovalResponse> call,
                                   @NonNull Response<RegularizeApprovalResponse> response) {
                if (!isAdded() || getContext() == null || getView() == null) {
                    return;
                }

                if (loadingProgress != null) {
                    loadingProgress.setVisibility(View.GONE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    regularizeApprovalResponse = response.body();
                    List<AttendanceRegularizeAppliedItem> items = null;
                    if (regularizeApprovalResponse.getData() != null) {
                        items = regularizeApprovalResponse.getData().getAttendanceRegularizeApplied();
                    }

                    if (items == null || items.isEmpty()) {
                        if (emptyStateContainer != null)
                            emptyStateContainer.setVisibility(View.VISIBLE);
                        if (approvalRecyclerView != null)
                            approvalRecyclerView.setVisibility(View.GONE);
                        if (emptyStateText != null) emptyStateText.setText("No Records Found.");

                        if (getContext() != null) {
                            CustomDialogHelper.showInfoDialog(requireContext(),
                                    "Attendance Regularization Approval List",
                                    "No Records Found.");
                        }
                    } else {
                        // Apply the currently selected filter to the newly loaded data
                        filterLeaves(currentFilter);
                    }
                } else {
                    if (emptyStateContainer != null)
                        emptyStateContainer.setVisibility(View.VISIBLE);
                    if (approvalRecyclerView != null) approvalRecyclerView.setVisibility(View.GONE);
                    if (emptyStateText != null)
                        emptyStateText.setText("Failed to load data. Please try again.");

                    if (getContext() != null) {
                        CustomDialogHelper.showErrorDialog(requireContext(),
                                "Error",
                                "Failed to load data. Please try again.");
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<RegularizeApprovalResponse> call, @NonNull Throwable t) {
                if (call.isCanceled() || !isAdded() || getContext() == null || getView() == null) {
                    return;
                }

                if (loadingProgress != null) {
                    loadingProgress.setVisibility(View.GONE);
                }
                if (emptyStateContainer != null) {
                    emptyStateContainer.setVisibility(View.VISIBLE);
                }
                if (approvalRecyclerView != null) {
                    approvalRecyclerView.setVisibility(View.GONE);
                }
                if (emptyStateText != null) {
                    emptyStateText.setText("Failed to load data. Please try again.");
                }

                Log.e(TAG, "API failure: " + t.getMessage());
                if (getContext() != null) {
                    CustomDialogHelper.showErrorDialog(requireContext(),
                            "Network Error",
                            "Unable to connect. Please check your internet connection.");
                }
            }
        });
    }

    @Override
    public void onApprove(AttendanceRegularizeAppliedItem item) {
        getRegularizeApproval();
    }

    @Override
    public void onReject(AttendanceRegularizeAppliedItem item) {
        getRegularizeApproval();
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.menu_regularize_attendance, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_cross_manager_attendance) {
            if (isAdded() && getActivity() != null) {
                NavHostFragment navHostFragment = (NavHostFragment) requireActivity().getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment_content_main);
                if (navHostFragment != null) {
                    NavController navController = navHostFragment.getNavController();
                    navController.navigate(R.id.action_nav_pendingApprovalFragment_to_nav_cross_approval_attendance);
                    Toast.makeText(getContext(), "Cross Approval", Toast.LENGTH_SHORT).show();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Cancel active network call
        if (regularizeCall != null && !regularizeCall.isCanceled()) {
            regularizeCall.cancel();
        }
        approvalRecyclerView = null;
        loadingProgress = null;
        emptyStateText = null;
        emptyStateContainer = null;
    }
}