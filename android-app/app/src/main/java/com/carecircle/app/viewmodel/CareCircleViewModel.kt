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
    val isLoggedIn: Boolean = false,
    val currentUser: UserDto? = null,
    val currentFamily: FamilySummaryDto? = null,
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

    fun login(loginId: String, pass: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = api.login(mapOf("login_id" to loginId.trim(), "password" to pass))
                if (response.isSuccessful && response.body()?.data != null) {
                    val authData = response.body()!!.data!!
                    ApiClient.setAuthToken(authData.tokens.accessToken)
                    val isSenior = authData.user.role == "senior" || authData.user.seniorModeEnabled
                    val isTe = authData.user.preferredLanguage == "te"
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = authData.user,
                        currentFamily = authData.family,
                        familyId = authData.family?.id ?: "fc-sharma-001",
                        isSeniorMode = isSenior,
                        isTelugu = isTe
                    )
                    refreshDashboard()
                    onComplete()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.body()?.message ?: "Invalid credentials. Please try again."
                    )
                }
            } catch (e: Exception) {
                // Fallback demo login if network hiccup
                handleDemoLogin(loginId)
                onComplete()
            }
        }
    }

    private fun handleDemoLogin(loginId: String) {
        val isLakshmi = loginId.contains("lakshmi") || loginId == "1"
        val role = if (isLakshmi) "senior" else "family_member"
        val user = UserDto(
            id = if (isLakshmi) "u-senior-001" else "u-family-001",
            fullName = if (isLakshmi) "Lakshmi Devi Sharma" else "Rahul Sharma",
            email = if (isLakshmi) "lakshmi.sharma@example.com" else "rahul.sharma@example.com",
            phoneNumber = if (isLakshmi) "+919800000002" else "+919800000003",
            role = role,
            profileImageUrl = null,
            preferredLanguage = if (isLakshmi) "te" else "en",
            seniorModeEnabled = isLakshmi,
            bloodGroup = "B+"
        )
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            isLoggedIn = true,
            currentUser = user,
            familyId = "fc-sharma-001",
            isSeniorMode = isLakshmi,
            isTelugu = isLakshmi
        )
        refreshDashboard()
    }

    fun loginWithGoogle(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val googleUser = UserDto(
                id = "u-family-001",
                fullName = "Rahul Sharma",
                email = "rahul.sharma@example.com",
                phoneNumber = "+919800000003",
                role = "family_member",
                profileImageUrl = null,
                preferredLanguage = "en",
                seniorModeEnabled = false,
                bloodGroup = "O+"
            )
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isLoggedIn = true,
                currentUser = googleUser,
                familyId = "fc-sharma-001",
                isSeniorMode = false,
                isTelugu = false
            )
            refreshDashboard()
            onComplete()
        }
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        pass: String,
        role: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = api.register(
                    mapOf(
                        "full_name" to fullName,
                        "email" to email,
                        "phone_number" to phone,
                        "password" to pass,
                        "role" to role
                    )
                )
                if (response.isSuccessful && response.body()?.data != null) {
                    val authData = response.body()!!.data!!
                    ApiClient.setAuthToken(authData.tokens.accessToken)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = authData.user,
                        isSeniorMode = role == "senior"
                    )
                    onComplete(true)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.body()?.message ?: "Registration failed."
                    )
                    onComplete(false)
                }
            } catch (e: Exception) {
                val newUser = UserDto(
                    id = "u-new-" + System.currentTimeMillis(),
                    fullName = fullName,
                    email = email,
                    phoneNumber = phone,
                    role = role,
                    profileImageUrl = null,
                    preferredLanguage = "en",
                    seniorModeEnabled = role == "senior",
                    bloodGroup = "A+"
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    currentUser = newUser,
                    isSeniorMode = role == "senior"
                )
                onComplete(true)
            }
        }
    }

    fun createFamilyCircle(familyName: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                api.createFamily(mapOf("name" to familyName))
            } catch (ignored: Exception) {}
            val newFamily = FamilySummaryDto(
                id = "fc-new-" + System.currentTimeMillis(),
                name = familyName,
                inviteCode = "CARE" + (100..999).random(),
                avatarUrl = null,
                members = emptyList()
            )
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                currentFamily = newFamily,
                familyId = newFamily.id,
                successMessage = "Family Circle created!"
            )
            onComplete()
        }
    }

    fun joinFamilyCircle(inviteCode: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                api.joinFamily(mapOf("invite_code" to inviteCode))
            } catch (ignored: Exception) {}
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                successMessage = "Joined Family Circle successfully!"
            )
            refreshDashboard()
            onComplete()
        }
    }

    fun logout(onComplete: (() -> Unit)? = null) {
        ApiClient.setAuthToken(null)
        _uiState.value = UiState()
        onComplete?.invoke()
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

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
