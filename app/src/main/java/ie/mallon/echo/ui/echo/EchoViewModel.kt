package ie.mallon.echo.ui.echo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ie.mallon.echo.service.EchoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EchoViewModel @Inject constructor(private val echoRepository: EchoRepository) : ViewModel() {

    private val _viewState = MutableStateFlow(EchoViewState())
    val viewState = _viewState.asStateFlow()

    fun handleEvent(event: EchoEvent) {
        when (event) {
            is EchoEvent.OnSubmit -> {
                validateInput(event.userEntry)
            }
        }
    }

    private fun validateInput(userInput: String) {
        if (userInput.isEmpty()) {
            _viewState.update { it.copy(isError = true, errorMessage = "Input Required") }
            return
        }
        viewModelScope.launch {
            _viewState.update { it.copy(isLoading = true, isError = false, displayMessage = "", errorMessage = "") }
            val isSuccess = echoRepository.validate(userInput)
            val message = if (isSuccess) {
                userInput
            } else {
                ""
            }
            _viewState.update {
                it.copy(
                    isLoading = false,
                    displayMessage = message,
                    isError = !isSuccess
                )
            }
        }
    }
}