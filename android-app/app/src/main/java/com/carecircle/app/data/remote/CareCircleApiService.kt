package com.carecircle.app.data.remote

import com.carecircle.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface CareCircleApiService {

    // 1. Auth & Profiles
    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<ApiResponse<AuthResponseData>>

    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, Any>): Response<ApiResponse<AuthResponseData>>

    @GET("api/auth/profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    // 2. Family Circles
    @POST("api/families")
    suspend fun createFamily(@Body body: Map<String, String>): Response<ApiResponse<Map<String, String>>>

    @POST("api/families/join")
    suspend fun joinFamily(@Body body: Map<String, String>): Response<ApiResponse<Map<String, Any>>>

    @GET("api/families/{id}/dashboard")
    suspend fun getFamilyDashboard(
        @Path("id") familyId: String,
        @Query("elderlyId") elderlyId: String? = null
    ): Response<ApiResponse<DashboardOverviewDto>>

    // 3. Medicines
    @GET("api/medicines")
    suspend fun getMedicines(
        @Query("family_id") familyId: String,
        @Query("elderly_id") elderlyId: String? = null
    ): Response<ApiResponse<List<MedicineDto>>>

    @POST("api/medicines/confirm-taken")
    suspend fun confirmMedicineTaken(@Body body: Map<String, String>): Response<ApiResponse<Map<String, Any>>>

    @POST("api/medicines/snooze")
    suspend fun snoozeMedicine(@Body body: Map<String, Any>): Response<ApiResponse<Map<String, Any>>>

    @POST("api/medicines/skip")
    suspend fun skipMedicine(@Body body: Map<String, String>): Response<ApiResponse<Map<String, Any>>>

    // 4. Emergency SOS
    @POST("api/emergency/sos")
    suspend fun triggerSOS(@Body body: Map<String, Any>): Response<ApiResponse<Map<String, Any>>>

    @POST("api/emergency/{id}/resolve")
    suspend fun resolveSOS(
        @Path("id") alertId: String,
        @Body body: Map<String, String> = emptyMap()
    ): Response<ApiResponse<Map<String, Any>>>

    // 5. Daily Check-in & Tasks
    @POST("api/daily-care/checkin")
    suspend fun submitCheckin(@Body body: Map<String, String>): Response<ApiResponse<Map<String, Any>>>

    @GET("api/daily-care/tasks")
    suspend fun getDailyTasks(
        @Query("family_id") familyId: String? = null,
        @Query("elderly_id") elderlyId: String? = null
    ): Response<ApiResponse<List<CareTaskDto>>>

    @POST("api/daily-care/tasks")
    suspend fun createTask(@Body body: Map<String, Any>): Response<ApiResponse<CareTaskDto>>

    @PUT("api/daily-care/tasks/{task_id}/status")
    suspend fun toggleTaskStatus(
        @Path("task_id") taskId: String,
        @Body body: Map<String, String> = emptyMap()
    ): Response<ApiResponse<Map<String, Any>>>

    // 5b. Doctor Appointments
    @GET("api/appointments")
    suspend fun getAppointments(
        @Query("family_id") familyId: String? = null,
        @Query("elderly_id") elderlyId: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<AppointmentDto>>>

    @POST("api/appointments")
    suspend fun createAppointment(@Body body: Map<String, Any>): Response<ApiResponse<AppointmentDto>>

    @PUT("api/appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") appointmentId: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Map<String, Any>>>

    // 6. Health Metrics
    @POST("api/health-records")
    suspend fun recordHealthMetric(@Body body: Map<String, Any>): Response<ApiResponse<Map<String, Any>>>

    @GET("api/health-records")
    suspend fun getHealthRecords(
        @Query("elderly_id") elderlyId: String,
        @Query("metric_type") metricType: String? = null
    ): Response<ApiResponse<Map<String, Any>>>

    // 7. Device Token Registration
    @POST("api/devices/register")
    suspend fun registerDevice(@Body body: Map<String, String>): Response<ApiResponse<Map<String, String>>>

    // 8. Admin Platform Management
    @GET("api/admin/overview")
    suspend fun getAdminOverview(): Response<ApiResponse<Map<String, Any>>>

    @GET("api/admin/users")
    suspend fun getAdminUsers(
        @Query("role") role: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<UserDto>>>

    @POST("api/admin/users")
    suspend fun adminCreateUser(@Body body: Map<String, Any>): Response<ApiResponse<UserDto>>

    @PUT("api/admin/users/{id}")
    suspend fun adminUpdateUser(
        @Path("id") userId: String,
        @Body body: Map<String, Any>
    ): Response<ApiResponse<Map<String, Any>>>

    @DELETE("api/admin/users/{id}")
    suspend fun adminDeleteUser(@Path("id") userId: String): Response<ApiResponse<Map<String, Any>>>

    @PUT("api/admin/users/{id}/status")
    suspend fun adminToggleUserStatus(
        @Path("id") userId: String,
        @Body body: Map<String, Any>
    ): Response<ApiResponse<Map<String, Any>>>
}
