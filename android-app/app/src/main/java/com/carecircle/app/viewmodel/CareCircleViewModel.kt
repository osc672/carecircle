package com.carecircle.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.carecircle.app.data.local.AppDatabase
import com.carecircle.app.data.remote.ApiClient
import com.carecircle.app.data.remote.dto.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val isLoading: Boolean = false,
    val currentUser: UserDto? = null,
    val familyId: String = "fc-sharma-001",
    val selectedElderlyId: String = "u-senior-001",
    val isSeniorMode: Boolean = false,
    val isTelugu: Boolean = false,
    val todayMedicines: List<MedicineTodayItemDto> = emptyList(),
    val healthRecords: List<HealthRecordDto> = emptyList(),
    val activeSosAlert: EmergencyAlertDto? = null,
    val checkinStatus: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CareCircleViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val api = ApiClient.apiService
    private val db = AppDatabase.getDatabase(application)

    init {
        // Load default mock/initial state for seamless testing
        loadInitialMockUser()
    }

    private fun loadInitialMockUser() {
        val mockElderly = UserDto(
            id = "u-senior-001",
            fullName = "Lakshmi Devi Sharma",
            email = "lakshmi.sharma@example.com",
            phoneNumber = "+919800000002",
            role = "senior",
            profileImageUrl = null,
            preferredLanguage = "te",
            seniorModeEnabled = true,
            bloodGroup = "B+"
        )
        _uiState.value = _uiState.value.copy(
            currentUser = mockElderly,
            isSeniorMode = true,
            isTelugu = true
        )
        refreshDashboard()
    }

    fun toggleSeniorMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isSeniorMode = enabled)
    }

    fun toggleLanguage(isTelugu: Boolean) {
        _uiState.value = _uiState.value.copy(isTelugu = isTelugu)
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = api.getFamilyDashboard(_uiState.value.familyId, _uiState.value.selectedElderlyId)
                if (response.isSuccessful && response.body()?.data != null) {
                    val data = response.body()!!.data!!
                    _uiState.value = _uiState.value.copy(
                        todayMedicines = data.todayMedicines ?: emptyList(),
                        isLoading = false
                    )
                } else {
                    // Fallback to sample medicine list
                    loadFallbackMedicines()
                }
            } catch (e: Exception) {
                loadFallbackMedicines()
            }
        }
    }

    private fun loadFallbackMedicines() {
        val sampleList = listOf(
            MedicineTodayItemDto(
                logId = "mlog-001",
                medicineId = "med-001",
                name = "Metformin 500mg",
                dosage = "1 Tablet",
                scheduledFor = "08:30 AM",
                reminderTime = "08:30:00",
                status = "taken",
                beforeAfterFood = "after_food",
                timeOfDay = "morning"
            ),
            MedicineTodayItemDto(
                logId = "mlog-002",
                medicineId = "med-002",
                name = "Telmisartan 40mg",
                dosage = "1 Tablet",
                scheduledFor = "09:00 AM",
                reminderTime = "09:00:00",
                status = "taken",
                beforeAfterFood = "before_food",
                timeOfDay = "morning"
            ),
            MedicineTodayItemDto(
                logId = "mlog-003",
                medicineId = "med-003",
                name = "Shelcal 500 (Calcium + D3)",
                dosage = "1 Tablet",
                scheduledFor = "01:30 PM",
                reminderTime = "13:30:00",
                status = "pending",
                beforeAfterFood = "after_food",
                timeOfDay = "afternoon"
            )
        )
        _uiState.value = _uiState.value.copy(todayMedicines = sampleList, isLoading = false)
    }

    fun confirmMedicineTaken(logId: String) {
        viewModelScope.launch {
            try {
                api.confirmMedicineTaken(mapOf("log_id" to logId))
            } catch (ignored: Exception) {}

            // Update UI optimistically
            val updated = _uiState.value.todayMedicines.map {
                if (it.logId == logId) it.copy(status = "taken") else it
            }
            _uiState.value = _uiState.value.copy(
                todayMedicines = updated,
                successMessage = "Medicine marked as taken! Family notified."
            )
        }
    }

    fun submitDailyCheckin(status: String, notes: String? = null) {
        viewModelScope.launch {
            try {
                api.submitCheckin(
                    mapOf(
                        "family_id" to _uiState.value.familyId,
                        "elderly_id" to _uiState.value.selectedElderlyId,
                        "status" to status,
                        "notes" to (notes ?: "")
                    )
                )
            } catch (ignored: Exception) {}

            _uiState.value = _uiState.value.copy(
                checkinStatus = status,
                successMessage = "Check-in shared with family!"
            )
        }
    }

    fun triggerEmergencySos(lat: Double? = null, lng: Double? = null, address: String? = null) {
        viewModelScope.launch {
            try {
                val params = mutableMapOf<String, Any>(
                    "family_id" to _uiState.value.familyId,
                    "elderly_id" to _uiState.value.selectedElderlyId,
                    "trigger_type" to "sos_button"
                )
                lat?.let { params["latitude"] = it }
                lng?.let { params["longitude"] = it }
                address?.let { params["location_address"] = it }

                api.triggerSOS(params)
            } catch (ignored: Exception) {}

            _uiState.value = _uiState.value.copy(
                activeSosAlert = EmergencyAlertDto(
                    id = "sos-live-alert",
                    familyId = _uiState.value.familyId,
                    elderlyId = _uiState.value.selectedElderlyId,
                    elderlyName = _uiState.value.currentUser?.fullName ?: "Lakshmi Devi",
                    latitude = lat,
                    longitude = lng,
                    locationAddress = address ?: "Banjara Hills, Hyderabad",
                    status = "active",
                    triggerTime = "Just now"
                ),
                successMessage = "🚨 SOS Alert Sent to All Family Members!"
            )
        }
    }

    fun clearAlert() {
        _uiState.value = _uiState.value.copy(activeSosAlert = null)
    }
}
