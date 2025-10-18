package ie.mallon.echo.ui.echo

sealed class EchoEvent {
    data class OnSubmit(val userEntry: String) : EchoEvent()
}