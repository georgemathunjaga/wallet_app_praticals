sealed interface LoginEvent {
    data class CustomerIdChanged(val value: String) : LoginEvent
    data class PinChanged(val value: String) : LoginEvent
    object LoginClicked : LoginEvent
}
