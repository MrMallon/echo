package ie.mallon.echo.ui.echo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ie.mallon.echo.R

@Composable
fun EchoScreen() {
    val viewmodel: EchoViewModel = hiltViewModel()
    val viewState by viewmodel.viewState.collectAsState()
    Scaffold { paddingValues ->
        EchoView(
            modifier = Modifier.padding(paddingValues),
            viewState = viewState,
            handleEvent = viewmodel::handleEvent
        )
    }
}

@Composable
private fun EchoView(
    modifier: Modifier,
    viewState: EchoViewState,
    handleEvent: (EchoEvent) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.echo_item_spacing))) {
            UserInputView(viewState.isError, viewState.isLoading, viewState.errorMessage) { userInput ->
                handleEvent(EchoEvent.OnSubmit(userInput))
                keyboardController?.hide()
            }
            ValidationView(
                isLoading = viewState.isLoading,
                isError = viewState.isError,
                displayMessage = viewState.displayMessage
            )
        }
    }
}

@Composable
private fun ValidationView(
    isLoading: Boolean,
    displayMessage: String,
    isError: Boolean
) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (isLoading) {
            CircularProgressIndicator(Modifier)
        }
        if (!isError) {
            Text(
                displayMessage,
                modifier = Modifier,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UserInputView(isError: Boolean, isLoading: Boolean, errorMessage: String, onSubmit: (String) -> Unit) {
    val (userInput, setUserInput) = rememberSaveable { mutableStateOf("") }
    Column(
        Modifier.padding(dimensionResource(R.dimen.user_input_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.user_input_spacing)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = userInput,
            onValueChange = setUserInput,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = {
                if (isLoading) {
                    return@KeyboardActions
                }
                onSubmit(userInput)
            }),
            isError = isError,
            supportingText = {
                if(isError) {
                    Text(errorMessage.ifEmpty { stringResource(R.string.error_message) })
                }
            }
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (isLoading) {
                    return@Button
                }
                onSubmit(userInput)
            },
            content = {
                Text(stringResource(R.string.submit))
            }
        )
    }
}
