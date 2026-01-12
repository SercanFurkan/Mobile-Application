package com.example.ceng443final.ui.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ceng443final.data.ParticipantEntity
import com.example.ceng443final.repo.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val userIdText: String = "",
    val fullName: String = "",
    val title: String = "Prof.",
    val registrationType: Int = 1,
    val photoPath: String? = null,
    val message: String? = null
)

class RegistrationViewModel(
    private val repo: ParticipantRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegistrationUiState())
    val state: StateFlow<RegistrationUiState> = _state.asStateFlow()

    fun setUserIdText(v: String) = _state.tryEmit(_state.value.copy(userIdText = v, message = null))
    fun setFullName(v: String) = _state.tryEmit(_state.value.copy(fullName = v, message = null))
    fun setTitle(v: String) = _state.tryEmit(_state.value.copy(title = v, message = null))
    fun setRegistrationType(v: Int) = _state.tryEmit(_state.value.copy(registrationType = v, message = null))
    fun setPhotoPath(path: String?) = _state.tryEmit(_state.value.copy(photoPath = path, message = null))

    fun register() {
        val s = _state.value
        val id = s.userIdText.trim().toIntOrNull()
        if (id == null) {
            _state.tryEmit(s.copy(message = "User ID must be an integer."))
            return
        }
        if (s.fullName.trim().isEmpty()) {
            _state.tryEmit(s.copy(message = "Full Name is required."))
            return
        }
        if (s.photoPath.isNullOrBlank()) {
            _state.tryEmit(s.copy(message = "Please capture a profile photo."))
            return
        }

        viewModelScope.launch {
            try {
                repo.register(
                    ParticipantEntity(
                        userId = id,
                        fullName = s.fullName.trim(),
                        title = s.title,
                        registrationType = s.registrationType,
                        photoPath = s.photoPath
                    )
                )
                _state.emit(RegistrationUiState(message = "Registered successfully ✅"))
            } catch (e: Exception) {
                // Most common: UNIQUE constraint / duplicate ID
                _state.emit(s.copy(message = "Register failed: ${e.message}"))
            }
        }
    }
}

class RegistrationViewModelFactory(
    private val repo: ParticipantRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RegistrationViewModel(repo) as T
    }
}
