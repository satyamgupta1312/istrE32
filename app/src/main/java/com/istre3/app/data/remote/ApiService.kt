package com.istre3.app.data.remote

import com.istre3.app.data.remote.dto.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────
    @POST("auth/app-login")
    suspend fun login(@Body body: AppLoginRequest): AuthResponse

    @POST("auth/refresh")
    suspend fun refreshToken(@Body body: RefreshRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest): MessageResponse

    @GET("auth/me")
    suspend fun me(): UserResponse

    @GET("auth/attendance-today")
    suspend fun getAttendanceToday(): AttendanceTodayResponse

    @POST("auth/daily-check-in")
    suspend fun dailyCheckIn(@Body body: DailyCheckInRequest): Response<Unit>

    // ── Rider Tasks ──────────────────────────────────
    @GET("rider/tasks")
    suspend fun getRiderTasks(): List<TaskResponse>

    @GET("rider/tasks/{id}")
    suspend fun getRiderTask(@Path("id") id: String): TaskResponse

    @PUT("rider/tasks/{id}/accept")
    suspend fun acceptTask(@Path("id") id: String): Response<Unit>

    @PUT("rider/tasks/{id}/reject")
    suspend fun rejectTask(@Path("id") id: String, @Body body: RejectRequest): Response<Unit>

    @PUT("rider/tasks/{id}/status")
    suspend fun updateTaskStatus(
        @Path("id") id: String,
        @Body body: UpdateTaskStatusRequest,
    ): Response<Unit>

    // ── Rider Hub Drop ──────────────────────────────
    @POST("rider/hub-drop")
    suspend fun hubDrop(@Body body: BagScanRequest): Response<Unit>

    // ── Rider Batch Hub Drop ───────────────────────
    @POST("rider/hub-drop-batch")
    suspend fun hubDropBatch(@Body body: BatchPickupRequest): Response<Unit>

    // ── Rider Batch Pickup ──────────────────────────
    @POST("rider/batch-pickup")
    suspend fun batchPickup(@Body body: BatchPickupRequest): Response<Unit>

    // ── Rider Profile & Online ──────────────────────
    @GET("rider/profile")
    suspend fun getRiderProfile(): RiderProfileResponse

    @PUT("rider/profile")
    suspend fun updateRiderProfile(@Body body: UpdateProfileRequest): RiderProfileResponse

    @PUT("rider/online")
    suspend fun setOnline(@Body body: OnlineRequest): Response<Unit>

    // ── Rider Earnings ──────────────────────────────
    @GET("rider/earnings")
    suspend fun getEarnings(): EarningsResponse

    @GET("rider/earnings/history")
    suspend fun getEarningsHistory(@Query("months") months: Int = 6): EarningsHistoryResponse

    // ── Rider Location ──────────────────────────────
    @POST("rider/location")
    suspend fun sendLocation(@Body body: LocationBatchRequest): Response<Unit>

    // ── File Upload ─────────────────────────────────
    @Multipart
    @POST("files/upload")
    suspend fun uploadPhoto(
        @Part file: MultipartBody.Part,
        @Part("orderId") orderId: RequestBody,
        @Part("type") type: RequestBody,
    ): Response<Unit>

    // ── Rider Bags ──────────────────────────────────
    @POST("rider/bags/scan")
    suspend fun scanBag(@Body body: BagScanRequest): BagScanResponse

    @POST("rider/bags/return")
    suspend fun returnBag(@Body body: BagScanRequest): Response<Unit>

    // ── Hub Operations ──────────────────────────────
    @GET("hub/dashboard")
    suspend fun getHubDashboard(@Query("hubId") hubId: String? = null): HubDashboardResponse

    @GET("hub/orders")
    suspend fun getHubOrders(
        @Query("hubId") hubId: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): HubOrdersResponse

    @PUT("hub/orders/{orderId}/items/{itemId}/status")
    suspend fun updateItemStatus(
        @Path("orderId") orderId: String,
        @Path("itemId") itemId: String,
        @Body body: UpdateItemStatusRequest,
    ): Response<Unit>

    @PUT("hub/orders/{orderId}/submit")
    suspend fun submitOrder(@Path("orderId") orderId: String): Response<Unit>

    @GET("hub/zone-a")
    suspend fun getZoneA(@Query("hubId") hubId: String? = null): List<ZoneBagResponse>

    @GET("hub/zone-b")
    suspend fun getZoneB(@Query("hubId") hubId: String? = null): List<ZoneBagResponse>

    @POST("hub/check-in")
    suspend fun hubCheckIn(@Body body: CheckInRequest): Response<Unit>

    @GET("hub/staff")
    suspend fun getHubStaff(@Query("hubId") hubId: String? = null): List<StaffResponse>

    @POST("hub/staff/scan-bag")
    suspend fun hubScanBag(@Body body: BagScanRequest): BagScanResponse

    // ── Notifications ───────────────────────────────
    @GET("notifications")
    suspend fun getNotifications(
        @Query("skip") skip: Int = 0,
        @Query("take") take: Int = 20,
    ): NotificationListResponse

    @PUT("notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String): Response<Unit>

    @PUT("notifications/read-all")
    suspend fun markAllRead(): Response<Unit>

    @PUT("notifications/fcm-token")
    suspend fun updateFcmToken(@Body body: FcmTokenRequest): Response<Unit>
}
