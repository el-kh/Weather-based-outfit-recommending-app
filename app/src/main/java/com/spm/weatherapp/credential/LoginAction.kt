package com.spm.weatherapp.credential

sealed interface LoginAction {
    data class signUp(val result: SignUpResult): LoginAction
    data class onUsernameChange(val username: String): LoginAction
    data class onPasswordChange(val password: String): LoginAction
    data object onToggleIsRegister: LoginAction

    data class login(val result: SignUpResult): LoginAction
}