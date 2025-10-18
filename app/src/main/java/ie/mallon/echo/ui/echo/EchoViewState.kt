package ie.mallon.echo.ui.echo

data class EchoViewState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String = "",
    val displayMessage: String = ""
)