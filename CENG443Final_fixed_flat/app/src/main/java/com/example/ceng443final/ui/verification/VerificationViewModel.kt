package com.example.ceng443final.ui.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ceng443final.data.ParticipantEntity
import com.example.ceng443final.repo.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class VerificationUiState(
    val userIdText: String = "",
    val foundParticipant: ParticipantEntity? = null,
    val notFound: Boolean = false,
    val message: String? = null
)

class VerificationViewModel(
    private val repo: ParticipantRepository
) : ViewModel() {

    private val _state = MutableStateFlow(VerificationUiState())
    val state: StateFlow<VerificationUiState> = _state.asStateFlow()

    fun setUserIdText(v: String) = _state.tryEmit(_state.value.copy(userIdText = v, message = null))

    fun verify() {
        val id = _state.value.userIdText.trim().toIntOrNull()
        if (id == null) {
            _state.tryEmit(_state.value.copy(message = "User ID must be an integer.", foundParticipant = null, notFound = false))
            return
        }

        viewModelScope.launch {
            val p = repo.getById(id)
            if (p == null) {
                _state.emit(_state.value.copy(foundParticipant = null, notFound = true, message = "Not found ❌"))
            } else {
                _state.emit(_state.value.copy(foundParticipant = p, notFound = false, message = "Verified ✅"))
            }
        }
    }
}

class VerificationViewModelFactory(
    private val repo: ParticipantRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return VerificationViewModel(repo) as T
    }
}
