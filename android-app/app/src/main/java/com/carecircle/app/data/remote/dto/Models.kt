package com.carecircle.app.data.remote.dto

import com.google.gson.annotations.SerializedName

// Common API wrapper
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T?,
    @SerializedName("timestamp") val timestamp: String?
)

// User Data
data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    @SerializedName("role") val role: String, // 'senior', 'family_member', 'caregiver', 'admin'
    @SerializedName("profile_image_url") val profileImageUrl: String?,
    @SerializedName("preferred_language") val preferredLanguage: String = "en",
    @SerializedName("senior_mode_enabled") val seniorModeEnabled: Boolean = false,
    @SerializedName("blood_group") val bloodGroup: String?
)

data class AuthResponseData(
    @SerializedName("user") val user: UserDto,
    @SerializedName("family") val family: FamilySummaryDto?,
    @SerializedName("tokens") val tokens: TokenPairDto
)

data class TokenPairDto(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class FamilySummaryDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("invite_code") val inviteCode: String?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("members") val members: List<FamilyMemberDto>?
)

data class FamilyMemberDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("relationship") val relationship: String,
    @SerializedName("family_role") val familyRole: String,
    @SerializedName("is_primary_elderly") val isPrimaryElderly: Boolean,
    @SerializedName("profile_image_url") val profileImageUrl: String?
)

// Medicine & Schedule
data class MedicineDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("dosage") val dosage: String,
    @SerializedName("medicine_type") val medicineType: String,
    @SerializedName("instructions") val instructions: String?,
    @SerializedName("prescribing_doctor") val prescribingDoctor: String?,
    @SerializedName("before_after_food") val beforeAfterFood: String,
    @SerializedName("color_code") val colorCode: String = "#7134B5",
    @SerializedName("current_stock") val currentStock: Int = 0,
    @SerializedName("low_stock_threshold") val lowStockThreshold: Int = 5,
    @SerializedName("schedules") val schedules: List<MedicineScheduleDto>?
)

data class MedicineScheduleDto(
    @SerializedName("id") val id: String,
    @SerializedName("reminder_time") val reminderTime: String, // e.g. "08:00:00"
    @SerializedName("dose_quantity") val doseQuantity: String,
    @SerializedName("time_of_day") val timeOfDay: String
)

data class MedicineTodayItemDto(
    @SerializedName("log_id") val logId: String?,
    @SerializedName("medicine_id") val medicineId: String,
    @SerializedName("name") val name: String,
    @SerializedName("dosage") val dosage: String,
    @SerializedName("scheduled_for") val scheduledFor: String?,
    @SerializedName("reminder_time") val reminderTime: String?,
    @SerializedName("status") val status: String? = "pending", // 'pending', 'taken', 'snoozed', 'skipped'
    @SerializedName("before_after_food") val beforeAfterFood: String?,
    @SerializedName("time_of_day") val timeOfDay: String?
)

// Emergency SOS
data class EmergencyAlertDto(
    @SerializedName("id") val id: String,
    @SerializedName("family_id") val familyId: String,
    @SerializedName("elderly_id") val elderlyId: String,
    @SerializedName("elderly_name") val elderlyName: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("location_address") val locationAddress: String?,
    @SerializedName("status") val status: String,
    @SerializedName("trigger_time") val triggerTime: String
)

// Health Record
data class HealthRecordDto(
    @SerializedName("id") val id: String,
    @SerializedName("metric_type") val metricType: String,
    @SerializedName("metric_value") val metricValue: Float,
    @SerializedName("secondary_value") val secondaryValue: Float?,
    @SerializedName("unit") val unit: String,
    @SerializedName("meal_context") val mealContext: String?,
    @SerializedName("notes") val notes: String?,
    @SerializedName("recorded_at") val recordedAt: String
)

// Dashboard Overview
data class DashboardOverviewDto(
    @SerializedName("elderlyMembers") val elderlyMembers: List<UserDto>?,
    @SerializedName("selectedElderlyId") val selectedElderlyId: String?,
    @SerializedName("todayMedicines") val todayMedicines: List<MedicineTodayItemDto>?,
    @SerializedName("todayTasks") val todayTasks: List<CareTaskDto>?,
    @SerializedName("upcomingAppointments") val upcomingAppointments: List<AppointmentDto>?,
    @SerializedName("activeAlerts") val activeAlerts: List<EmergencyAlertDto>?
)

// Daily Care Task
data class CareTaskDto(
    @SerializedName("id") val id: String,
    @SerializedName("family_id") val familyId: String? = null,
    @SerializedName("elderly_id") val elderlyId: String? = null,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("category") val category: String = "routine",
    @SerializedName("scheduled_time") val scheduledTime: String = "09:00:00",
    @SerializedName("is_critical") val isCritical: Boolean = false,
    @SerializedName("assignment_id") val assignmentId: String? = null,
    @SerializedName("completion_status") val completionStatus: String = "pending", // 'pending', 'completed'
    @SerializedName("completed_at") val completedAt: String? = null
)

// Doctor Appointment
data class AppointmentDto(
    @SerializedName("id") val id: String,
    @SerializedName("family_id") val familyId: String? = null,
    @SerializedName("elderly_id") val elderlyId: String? = null,
    @SerializedName("elderly_name") val elderlyName: String? = null,
    @SerializedName("doctor_id") val doctorId: String? = null,
    @SerializedName("doctor_name") val doctorName: String,
    @SerializedName("specialization") val specialization: String? = null,
    @SerializedName("clinic_hospital") val clinicHospital: String? = null,
    @SerializedName("appointment_date") val appointmentDate: String,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("status") val status: String = "scheduled", // 'scheduled', 'completed', 'cancelled'
    @SerializedName("notes") val notes: String? = null
)
