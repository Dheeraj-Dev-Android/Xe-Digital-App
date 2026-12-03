package app.xedigital.ai.api;

import app.xedigital.ai.model.AttandanceByManager.AttandanceByManagerResponse;
import app.xedigital.ai.model.AttendanceLog.AttendanceLogResponse;
import app.xedigital.ai.model.EmployeeByBusinessUnit.EmployeeByBusinessUnitResponse;
import app.xedigital.ai.model.MeetingRoomBookedSlotsResponse.MeetingRoomBookedSlotsResponse;
import app.xedigital.ai.model.ShortLeaveDetails.GetShortLeaveDetails;
import app.xedigital.ai.model.TeamLeave.TeamLeaveResponse;
import app.xedigital.ai.model.TeamMember.TeamMemberResponse;
import app.xedigital.ai.model.TeamTimesheetResponse.TeamTimesheetResponse;
import app.xedigital.ai.model.TeamUnderManagerResponse.TeamUnderManagerResponse;
import app.xedigital.ai.model.UpdateProfile.UpdateProfileImageResponse;
import app.xedigital.ai.model.addAttendance.AddAttendanceRequest;
import app.xedigital.ai.model.addAttendanceRequest.AddedAttendanceCancelRequest;
import app.xedigital.ai.model.addedAttendanceList.AddedAttendanceListResponse;
import app.xedigital.ai.model.allEmployee.AllEmployeeResponse;
import app.xedigital.ai.model.appliedLeaveDetails.AppliedLeaveDetailResponse;
import app.xedigital.ai.model.appliedLeaves.AppliedLeavesResponse;
import app.xedigital.ai.model.applyLeaves.ApplyLeaveRequest;
import app.xedigital.ai.model.approveClaim.ApproveClaimResponse;
import app.xedigital.ai.model.attendance.EmployeeAttendanceResponse;
import app.xedigital.ai.model.branch.UserBranchResponse;
import app.xedigital.ai.model.bucket.BucketRequest;
import app.xedigital.ai.model.bucket.BucketResponse;
import app.xedigital.ai.model.businessUnit.BusinessUnitResponse;
import app.xedigital.ai.model.cfRegularizeApproval.CfRegularizeApprovalResponse;
import app.xedigital.ai.model.claim.ExpenseRequest;
import app.xedigital.ai.model.claimLength.ClaimLengthResponse;
import app.xedigital.ai.model.claimLimit.ClaimDateLengthResponse;
import app.xedigital.ai.model.claimPrice.ClaimPriceResponse;
import app.xedigital.ai.model.claimSave.ClaimSaveRequest;
import app.xedigital.ai.model.claimSubmit.ClaimUpdateRequest;
import app.xedigital.ai.model.cmLeaveApprovalPending.CMLeavePendingResponse;
import app.xedigital.ai.model.dcrData.DcrDataResponse;
import app.xedigital.ai.model.dcrSubmit.DcrFormRequest;
import app.xedigital.ai.model.debitLeave.DebitLeaveRequest;
import app.xedigital.ai.model.deviceRegistration.DeviceDetailsResponse;
import app.xedigital.ai.model.deviceRegistration.DeviceRegistrationRequest;
import app.xedigital.ai.model.editClaim.EditClaimResponse;
import app.xedigital.ai.model.employeeClaim.EmployeeClaimResponse;
import app.xedigital.ai.model.employeeLeaveType.EmployeeLeaveTypeResponse;
import app.xedigital.ai.model.employeeOnboarding.EmployeeOnboardingResponse;
import app.xedigital.ai.model.faceAdd.AddFaceRequest;
import app.xedigital.ai.model.faceAdd.AddFaceResponse;
import app.xedigital.ai.model.getDocuments.DocumentListResponse;
import app.xedigital.ai.model.holiday.HolidayModelResponse;
import app.xedigital.ai.model.leaveApprovalPending.LeavePendingApprovalResponse;
import app.xedigital.ai.model.leaveType.LeaveTypeResponse;
import app.xedigital.ai.model.leaveUpdateStatus.LeaveUpdateRequest;
import app.xedigital.ai.model.leaves.LeavesResponse;
import app.xedigital.ai.model.login.LoginModelResponse;
import app.xedigital.ai.model.meetingRoom.MeetingRoomBookingRequest;
import app.xedigital.ai.model.meetingRoom.MeetingRoomResponse;
import app.xedigital.ai.model.policy.PolicyResponse;
import app.xedigital.ai.model.preApprovedVisitorRequest.PreApprovedVisitorRequest;
import app.xedigital.ai.model.profile.UserProfileResponse;
import app.xedigital.ai.model.regularize.RegularizeAttendanceRequest;
import app.xedigital.ai.model.regularizeApplied.RegularizeAppliedResponse;
import app.xedigital.ai.model.regularizeLimit.RegularizeLimitResponse;
import app.xedigital.ai.model.regularizeList.RegularizeApprovalResponse;
import app.xedigital.ai.model.regularizeUpdateStatus.RegularizeUpdateRequest;
import app.xedigital.ai.model.resignation.context.ContextResponse;
import app.xedigital.ai.model.resignation.resignation.ResignationResponse;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequest;
import app.xedigital.ai.model.resignation.submitResignation.ResignationRequestResponse;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawRequest;
import app.xedigital.ai.model.resignation.withdrawResignation.ResignationWithdrawResponse;
import app.xedigital.ai.model.shiftApplied.ShiftAppliedResponse;
import app.xedigital.ai.model.shiftApprovalList.ShiftApproveListResponse;
import app.xedigital.ai.model.shiftApprove.ShiftApproveRequest;
import app.xedigital.ai.model.shiftTime.ShiftTimeResponse;
import app.xedigital.ai.model.shiftUpdate.ShiftUpdateRequest;
import app.xedigital.ai.model.shifts.ShiftTypeResponse;
import app.xedigital.ai.model.updateAccommodationClaim.UpdateAccommodationRequest;
import app.xedigital.ai.model.updateFoodClaim.UpdateFoodRequest;
import app.xedigital.ai.model.updateMiscClaim.UpdateMiscRequest;
import app.xedigital.ai.model.updateTravelClaim.UpdateTravelRequest;
import app.xedigital.ai.model.uploadDocument.UploadDocumentRequest;
import app.xedigital.ai.model.usedLeave.UsedLeaveRequest;
import app.xedigital.ai.model.user.UserModelResponse;
import app.xedigital.ai.model.userProfileEmail.UserProfileByEmailResponse;
import app.xedigital.ai.model.visitorsDetails.VisitorsDetailsResponse;
import app.xedigital.ai.model.vms.GetVisitorsResponse;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface APIInterface {

    // =========================================================================
    // 1. AUTHENTICATION & DEVICE MANAGEMENT
    // =========================================================================

    @FormUrlEncoded
    @POST("authentication/login")
//    retrofit2.Call<LoginModelResponse> loginApi1(@Field("email") String email, @Field("password") String password);
    Call<LoginModelResponse> loginApi1(@Field("email") String email, @Field("password") String password,
                                       @Field("isEmployee") boolean isEmployee, @Field("versionCode") int versionCode, @Field("versionName") String versionName, @Field("platform") String platform);

    @POST("authentication/device/registration")
    Call<ResponseBody> registerDevice(@Header("Authorization") String token, @Body DeviceRegistrationRequest request);

    @GET("authentication/device/getDeviceDetails")
    Call<DeviceDetailsResponse> getDeviceDetails(@Header("Authorization") String token);


    // =========================================================================
    // 2. USER & PROFILE MANAGEMENT
    // =========================================================================

    //GET APIs
    @GET("users/profile/{userId}")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    retrofit2.Call<UserModelResponse> getUserData(@Path("userId") String id, @Header("Authorization") String authToken);

    @GET("employees/profile/{userId}")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    Call<UserProfileResponse> getUserProfile(@Path("userId") String id, @Header("Authorization") String authToken);

    @GET("employees/profile/email/{empEmail}")
    retrofit2.Call<UserProfileByEmailResponse> getUserProfileByEmail(@Path("empEmail") String empEmail, @Header("Authorization") String authToken);

    @GET("branches/profile/{branchId}")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    Call<UserBranchResponse> getBranchData(@Path("branchId") String id, @Header("Authorization") String authToken);

    //    PUT API
    @PUT("employees/profile/image/{userId}")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    retrofit2.Call<UpdateProfileImageResponse> updateProfileImage(@Header("Authorization") String token, @Path("userId") String userId, @Body RequestBody requestBody);

    @PUT("users/profile/{userId}")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    retrofit2.Call<ResponseBody> editUserProfile(@Path("userId") String id, @Header("Authorization") String authToken, @Body RequestBody requestBody);


    // =========================================================================
    // 3. COMPANY, HOLIDAYS & BUSINESS UNITS
    // =========================================================================

    @GET("holidays")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    Call<HolidayModelResponse> getHolidays(@Header("Authorization") String authToken);

    @GET("policies")
    retrofit2.Call<PolicyResponse> getPolicies(@Header("Authorization") String authToken);

    @GET("bus/getAll?active=true")
    Call<BusinessUnitResponse> getBusinessUnit(@Header("Authorization") String authToken);

    @GET("bus/empByBuId/{buId}")
    Call<EmployeeByBusinessUnitResponse> getEmployeesByBusinessUnit(@Header("Authorization") String authToken, @Path("buId") String buId);

    @GET("employees/allEmp?active=true")
    Call<AllEmployeeResponse> getAllEmployees(@Header("Authorization") String authToken);

    //    https://app.xedigital.ai/api/v1/employees/getOnBoardEmployeeById/63ec7ea3877d7f4417cc5a39
    @GET("employees/getOnBoardEmployeeById/{userId}")
    Call<EmployeeOnboardingResponse> getOnBoardEmployeeById(@Header("Authorization") String authToken, @Path("userId") String userId);


    // =========================================================================
    // 4. MANAGER & TEAM (REPORTING MANAGER)
    // =========================================================================

    //    Team Leave
    @GET("leaves/employees/leaves/{employeeId}")
    retrofit2.Call<TeamLeaveResponse> getTeamLeaves(@Header("Authorization") String authToken, @Path("employeeId") String employeeId);

    @GET("employees/attendancePunch/reportingManager")
    Call<AttandanceByManagerResponse> getAttendanceByManager(@Header("Authorization") String authToken, @Query("managerId") String managerId, @Query("start") String startDate, @Query("end") String endDate, @Query("employee") String employeeId);

    @GET("employees/reportingManager/{UserId}")
    Call<TeamMemberResponse> getEmployeesByManager(@Header("Authorization") String authToken, @Path("UserId") String managerId);

    @GET("employees/employeeUnderManager/{userId}")
    Call<TeamUnderManagerResponse> getEmployeesUnderManager(@Header("Authorization") String authToken, @Path("userId") String userId);

    @GET("employees/dcrDataForRM/{userId}")
    Call<TeamTimesheetResponse> getDcrDataForRM(@Header("Authorization") String authToken, @Path("userId") String userId);


    // =========================================================================
    // 5. ATTENDANCE & REGULARIZATION
    // =========================================================================

    @GET("employees/attendance/punch")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    Call<EmployeeAttendanceResponse> getAttendance(@Header("Authorization") String authToken, @Query("start") String startDate, @Query("end") String endDate, @Query("sorting") String sorting, @Query("employee") String employee, @Query("page") String page, @Query("limit") String limit, @Query("branch") String branch, @Query("prefix") String prefix);

    @GET("employees/attendance/punch/logs/{attendanceId}")
    retrofit2.Call<AttendanceLogResponse> getAttendanceLogs(@Header("Authorization") String authToken, @Path("attendanceId") String attendanceId, @Query("pDate") String pDate);

    @POST("employees/attendance/punch")
    retrofit2.Call<ResponseBody> AttendanceApi(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("employees/attendance/add/employee")
    retrofit2.Call<ResponseBody> AddAttendanceApi(@Header("Authorization") String token, @Body AddAttendanceRequest requestBody);

    @GET("employees/attendance/add/regularizeList")
    retrofit2.Call<AddedAttendanceListResponse> getAddedAttendance(@Header("Authorization") String authToken);

    @PUT("employees/addAttendance/regularize/applied/status/{attendanceId}")
    Call<ResponseBody> AddedAttendanceStatus(@Header("Authorization") String authToken, @Path("attendanceId") String attendanceId, @Body AddedAttendanceCancelRequest requestBody);

    @GET("employees/attendance/regularize/applied")
    retrofit2.Call<RegularizeAppliedResponse> getRegularizeApplied(@Header("Authorization") String authToken);

    @GET("employees/attendance/regularize/applied?start=&end=&employee=&page=&limit=&branch=&prefix=&rm=true")
    retrofit2.Call<RegularizeApprovalResponse> getRegularizeApproval(@Header("Authorization") String authToken);

    @POST("employees/attendance/punch/regularize/employee/{attendanceId}")
    Call<ResponseBody> RegularizeApi(@Header("Authorization") String authToken, @Path("attendanceId") String attendanceId, @Body RegularizeAttendanceRequest requestBody);

    @PUT("employees/attendance/regularize/applied/status/{attendanceId}")
    Call<ResponseBody> RegularizeAttendanceStatus(@Header("Authorization") String authToken, @Path("attendanceId") String attendanceId, @Body RegularizeUpdateRequest requestBody);

    //    https://app.xedigital.ai/api/v1/employees/getAttendenceRegularizationLimit
    @GET("employees/getAttendenceRegularizationLimit")
    Call<RegularizeLimitResponse> getAttendenceRegularizationLimit(@Header("Authorization") String authToken);

    @GET("employees/attendance/regularize/{userId}")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    retrofit2.Call<CfRegularizeApprovalResponse> getCFMRegularize(@Header("Authorization") String authToken, @Path("userId") String id);


    // =========================================================================
    // 6. LEAVES MANAGEMENT
    // =========================================================================

    @GET("leaves/employee")
    retrofit2.Call<LeavesResponse> getLeaves(@Header("Authorization") String authToken);

    @GET("leaves/applied")
    retrofit2.Call<AppliedLeavesResponse> getAppliedLeaves(@Header("Authorization") String authToken);

    @GET("leavetypes?active=true")
    retrofit2.Call<LeaveTypeResponse> getLeaveTypes(@Header("Authorization") String authToken);

    @GET("leaves/type/{leaveID}/employees/{employeeID}")
    retrofit2.Call<EmployeeLeaveTypeResponse> getEmployeeLeave(@Header("Authorization") String authToken, @Path("leaveID") String leaveID, @Path("employeeID") String employeeID);

    @GET("leavetypes/profile/{leaveID}")
    retrofit2.Call<ResponseBody> getLeaveTypeDetails(@Header("Authorization") String authToken, @Path("leaveID") String leaveID);

    @GET("leaves/unapproved/{leaveId}/employees/{employeeId}")
    retrofit2.Call<ResponseBody> getUnapprovedLeaves(@Header("Authorization") String authToken, @Path("leaveId") String leaveId, @Path("employeeId") String employeeId);

    @GET("leaves/applied/report/manager/{employeeId}")
    retrofit2.Call<LeavePendingApprovalResponse> getPendingApprovalLeaves(@Header("Authorization") String authToken, @Path("employeeId") String employeeId);

    //    https://app.xedigital.ai/api/v1/leaves/appliedLeaves?start=2026-08-31&end=2026-09-29&sorting=&employee=685bbf7b528dc12b11868484&page=&limit=&branch=&prefix=
    @GET("leaves/appliedLeaves")
    retrofit2.Call<AppliedLeaveDetailResponse> getAppliedLeavesWithFilters(@Header("Authorization") String authToken, @Query("start") String startDate, @Query("end") String endDate, @Query("sorting") String sorting, @Query("employee") String employee, @Query("page") String page, @Query("limit") String limit, @Query("branch") String branch, @Query("prefix") String prefix);

    //    Short Leave
    //    https://app.xedigital.ai/api/v1/employees/getShortLeaveDetails
    @GET("employees/getShortLeaveDetails")
    Call<GetShortLeaveDetails> getShortLeaveDetails(@Header("Authorization") String authToken);

    @GET("leaves/applied/report/crmanager/{employeeId}")
    Call<CMLeavePendingResponse> getPendingApprovalLeavesCR(@Header("Authorization") String authToken, @Path("employeeId") String employeeId);

    @POST("leaves/apply")
    retrofit2.Call<ResponseBody> LeavesApply(@Header("Authorization") String token, @Body ApplyLeaveRequest requestBody);

    @PUT("leaves/used/debit")
    retrofit2.Call<ResponseBody> LeavesUsedDebit(@Header("Authorization") String token, @Body DebitLeaveRequest requestBody);

    @PUT("leaves/used/count")
    retrofit2.Call<ResponseBody> LeavesUsedCount(@Header("Authorization") String token, @Body UsedLeaveRequest requestBody);

    @PUT("leaves/status/{managerId}")
    retrofit2.Call<ResponseBody> LeavesStatus(@Header("Authorization") String token, @Path("managerId") String managerId, @Body LeaveUpdateRequest requestBody);


    // =========================================================================
    // 7. CLAIMS & EXPENSES
    // =========================================================================

    @GET("claims/employee/claimLength")
    retrofit2.Call<ClaimLengthResponse> getClaimLength(@Header("Authorization") String authToken);

    //https://app.xedigital.ai/api/v1/employees/getClaimLimit
    @GET("employees/getClaimLimit")
    retrofit2.Call<ClaimDateLengthResponse> getClaimLimit(@Header("Authorization") String authToken);

    //    @GET("claims/employee/claim")
    //    https://app.xedigital.ai/api/v1/claims/getAll/claim
    @GET("claims/getAll/claim")
    retrofit2.Call<EmployeeClaimResponse> getClaims(@Header("Authorization") String authToken);

    //    @GET("claims/getAll/claim?start=&end=&employee=&page=&limit=&branch=&prefix=&rm=true")
    //    retrofit2.Call<ApproveClaimResponse> getClaimsForApproval(@Header("Authorization") String authToken);
    @GET("claims/getAll/claim")
    retrofit2.Call<ApproveClaimResponse> getClaimsForApproval(
            @Header("Authorization") String authToken,
            @Query("start") String start,
            @Query("end") String end,
            @Query("employee") String employee,
            @Query("page") Integer page,
            @Query("limit") Integer limit,
            @Query("branch") String branch,
            @Query("prefix") String prefix,
            @Query("rm") Boolean rm
    );

    @GET("claims/claimPrices")
    Call<ClaimPriceResponse> getClaimPrices(@Header("Authorization") String authToken);

    //    https://app.xedigital.ai/api/v1/claims/claim/6a7974c784d68811d00b9af9
    @GET("claims/claim/{claimId}")
    Call<EditClaimResponse> getClaimById(@Header("Authorization") String authToken, @Path("claimId") String claimId);

    // ── GET: Fetch claim by type for editing ──
    @GET("claims/travelById/{claimId}")
    Call<EditClaimResponse> getTravelClaimById(@Header("Authorization") String token, @Path("claimId") String claimId);

    @GET("claims/foodById/{claimId}")
    Call<EditClaimResponse> getFoodClaimById(@Header("Authorization") String token, @Path("claimId") String claimId);

    @GET("claims/accoById/{claimId}")
    Call<EditClaimResponse> getAccommodationClaimById(@Header("Authorization") String token, @Path("claimId") String claimId);

    @GET("claims/miscById/{claimId}")
    Call<EditClaimResponse> getMiscClaimById(@Header("Authorization") String token, @Path("claimId") String claimId);

    // ── PUT: Update claim by type ──
    @PUT("claims/update/travel/{claimId}")
    Call<ResponseBody> updateTravelClaim(@Header("Authorization") String token, @Path("claimId") String claimId, @Body ExpenseRequest request);

    @PUT("claims/update/food/{claimId}")
    Call<ResponseBody> updateFoodClaim(@Header("Authorization") String token, @Path("claimId") String claimId, @Body ExpenseRequest request);

    @PUT("claims/update/acc/{claimId}")
    Call<ResponseBody> updateAccommodationClaim(@Header("Authorization") String token, @Path("claimId") String claimId, @Body ExpenseRequest request);

    @PUT("claims/update/mis/{claimId}")
    Call<ResponseBody> updateMiscClaim(@Header("Authorization") String token, @Path("claimId") String claimId, @Body ExpenseRequest request);

    //Update Claim
    //    https://app.xedigital.ai/api/v1/claims/travelStatus/6ae47f882004cd46bc127a60
    @PUT("claims/travelStatus/{claimId}")
    Call<ResponseBody> updateTravelClaimStatus(@Header("Authorization") String token, @Path("claimId") String claimId, @Body UpdateTravelRequest request);

    //    https://app.xedigital.ai/api/v1/claims/accStatus/6ae47e39f734860f602ac967
    @PUT("claims/accStatus/{claimId}")
    Call<ResponseBody> updateAccommodationClaimStatus(@Header("Authorization") String token, @Path("claimId") String claimId, @Body UpdateAccommodationRequest request);

    //    https://app.xedigital.ai/api/v1/claims/foodStatus/6ae45f5bdf479010483fc0f9
    @PUT("claims/foodStatus/{claimId}")
    Call<ResponseBody> updateFoodClaimStatus(@Header("Authorization") String token, @Path("claimId") String claimId, @Body UpdateFoodRequest request);

    //    https://app.xedigital.ai/api/v1/claims/misStatus/6ae47e7bf734860f602ac968
    @PUT("claims/misStatus/{claimId}")
    Call<ResponseBody> updateMiscClaimStatus(@Header("Authorization") String token, @Path("claimId") String claimId, @Body UpdateMiscRequest request);

    //  POST APIs
    @POST("claims/food")
    retrofit2.Call<ResponseBody> FoodClaimApi(@Header("Authorization") String token, @Body ExpenseRequest foodRequest);

    @POST("claims/travel")
    retrofit2.Call<ResponseBody> TravelClaimApi(@Header("Authorization") String token, @Body ExpenseRequest travelRequest);

    @POST("claims/accommodation")
    retrofit2.Call<ResponseBody> AccommodationClaimApi(@Header("Authorization") String token, @Body ExpenseRequest accommodationRequest);

    @POST("claims/miscellaneous")
    retrofit2.Call<ResponseBody> MiscellaneousClaimApi(@Header("Authorization") String token, @Body ExpenseRequest miscellaneousRequest);

    @POST("claims")
    retrofit2.Call<ResponseBody> claimSubmit(@Header("Authorization") String token, @Body ClaimUpdateRequest requestBody);

    @POST("claims/save")
    retrofit2.Call<ResponseBody> claimSave(@Header("Authorization") String token, @Body ClaimSaveRequest requestBody);

    @PUT("claims/status/{id}")
    retrofit2.Call<ResponseBody> claimStatus(@Header("Authorization") String token, @Path("id") String id, @Body RequestBody requestBody);


    // =========================================================================
    // 8. SHIFTS MANAGEMENT
    // =========================================================================

    @GET("shifts/shift/shiftTypes")
    retrofit2.Call<ShiftTypeResponse> getShiftTypes(@Header("Authorization") String authToken);

    @GET("shifts/shiftType/{shiftId}")
    retrofit2.Call<ShiftTimeResponse> getShiftTime(@Header("Authorization") String authToken, @Path("shiftId") String shiftId);

    @GET("shifts/shiftChange/shiftApprovalRequest")
    retrofit2.Call<ShiftAppliedResponse> getShiftApplied(@Header("Authorization") String authToken);

    @GET("shifts/shiftChange/shiftApprovalRequest?startTime=&endTime=&employee=&page=&limit=&branch=&prefix=&rm=true")
    retrofit2.Call<ShiftApproveListResponse> getShiftApprovalList(@Header("Authorization") String authToken);

    @POST("shifts/shiftChange")
    retrofit2.Call<ResponseBody> ShiftChange(@Header("Authorization") String token, @Body ShiftUpdateRequest requestBody);

    @PUT("shifts/shift/applied/status/{shiftId}")
    retrofit2.Call<ResponseBody> UpdateShiftStatus(@Header("Authorization") String token, @Path("shiftId") String shiftId, @Body ShiftApproveRequest requestBody);


    // =========================================================================
    // 9. FACE RECOGNITION & VISITORS (VMS)
    // =========================================================================

    @GET("visitors?start=&end=&type=&department=&employee=&page=&limit=&branch=&prefix=")
    retrofit2.Call<GetVisitorsResponse> getVisitors(@Header("Authorization") String authToken);

    @GET("visitors/detail/{contact}")
    retrofit2.Call<VisitorsDetailsResponse> getVisitorDetail(@Path("contact") String contact, @Header("Authorization") String authToken);

    @POST("face/recognize")
    retrofit2.Call<ResponseBody> FaceRecognitionApi(@Body RequestBody requestBody);

    @POST("employees/face")
    retrofit2.Call<ResponseBody> FaceDetailApi(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("/face/recognize")
    retrofit2.Call<ResponseBody> VmsFaceRecognitionApi(@Header("Authorization") String authToken, @Body RequestBody requestBody);

    @POST("face/add")
    retrofit2.Call<AddFaceResponse> FaceAddApi(@Header("Authorization") String token, @Body AddFaceRequest requestBody);

    @POST("visitors/face")
    retrofit2.Call<ResponseBody> VisitorFaceDetailApi(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("visitors/preapproved")
    retrofit2.Call<ResponseBody> PreApprovedVisitor(@Header("Authorization") String authToken, @Body PreApprovedVisitorRequest requestBody);


    // =========================================================================
    // 10. MEETING ROOMS
    // =========================================================================

    @GET("meetings/getAll")
    retrofit2.Call<MeetingRoomResponse> getMeetings(@Header("Authorization") String authToken);

    //    https://app.xedigital.ai/api/v1/meetings/meetingRoomBookedSlots/6a4c8bbb3bfce43a90de5748
    @GET("meetings/meetingRoomBookedSlots/{roomId}")
    Call<MeetingRoomBookedSlotsResponse> getMeetingRoomBookedSlots(@Header("Authorization") String authToken, @Path("roomId") String roomId);

    //    https://app.xedigital.ai/api/v1/meetings/meetingroomBooking
    @POST("meetings/meetingroomBooking")
    retrofit2.Call<ResponseBody> MeetingRoomBooking(@Header("Authorization") String token, @Body MeetingRoomBookingRequest requestBody);


    // =========================================================================
    // 11. DAILY CALL REPORT (DCR) / TIMESHEET
    // =========================================================================

    @GET("employees/dcrData")
    @Headers({"Content-Type: application/json", "Accept: application/json"})
    Call<DcrDataResponse> getEmployeeDcr(@Header("Authorization") String authToken, @Query("start") String startDate, @Query("end") String endDate, @Query("sorting") String sorting, @Query("employee") String employee, @Query("page") String page, @Query("limit") String limit, @Query("branch") String branch, @Query("prefix") String prefix);

    @POST("employees/dcr")
    retrofit2.Call<ResponseBody> DcrSubmit(@Header("Authorization") String token, @Body DcrFormRequest requestBody);


    // =========================================================================
    // 12. DOCUMENTS & MEDIA UPLOADS
    // =========================================================================

    @GET("employees/uploadDoc/list/{empId}")
    retrofit2.Call<DocumentListResponse> getDocList(@Header("Authorization") String authToken, @Path("empId") String empId);

    @POST("images/add/bucket")
    retrofit2.Call<BucketResponse> addBucket(@Header("Authorization") String token, @Body BucketRequest requestBody);

    @POST("images/add/bucket/claim")
    retrofit2.Call<ResponseBody> uploadImage(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimOne")
    retrofit2.Call<ResponseBody> uploadImage1(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimTwo")
    retrofit2.Call<ResponseBody> uploadImage2(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimThree")
    retrofit2.Call<ResponseBody> uploadImage3(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimFour")
    retrofit2.Call<ResponseBody> uploadImage4(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimFive")
    retrofit2.Call<ResponseBody> uploadImage5(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimSix")
    retrofit2.Call<ResponseBody> uploadImage6(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimSeven")
    retrofit2.Call<ResponseBody> uploadImage7(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimEight")
    retrofit2.Call<ResponseBody> uploadImage8(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/claimNine")
    retrofit2.Call<ResponseBody> uploadImage9(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("images/add/bucket/employeesdoc")
    retrofit2.Call<ResponseBody> uploadDoc(@Header("Authorization") String token, @Body RequestBody requestBody);

    @POST("employees/uploadDoc")
    retrofit2.Call<ResponseBody> uploadDocument(@Header("Authorization") String token, @Body UploadDocumentRequest requestBody);

    //    Employee Resignation
//    https://app.xedigital.ai/api/v1/resignations/context
    @GET("resignations/context")
    retrofit2.Call<ContextResponse> getResignationContext(@Header("Authorization") String authToken);

    //    https://app.xedigital.ai/api/v1/resignations
    @GET("resignations")
    retrofit2.Call<ResignationResponse> getResignationList(@Header("Authorization") String authToken);

    @POST("resignations")
    retrofit2.Call<ResignationRequestResponse> submitResignation(@Header("Authorization") String token, @Body ResignationRequest requestBody);

    //    https://app.xedigital.ai/api/v1/resignations/6b1118a07d239c475b245f51
    @PATCH("resignations/{resignationId}")
    retrofit2.Call<ResignationWithdrawResponse> updateResignation(@Header("Authorization") String token, @Path("resignationId") String resignationId, @Body ResignationWithdrawRequest requestBody);
}