package com.spm.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spm.weatherapp.domain.User
import com.spm.weatherapp.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: UserRepository
) : ViewModel() {
    private val _userState = MutableStateFlow<UserState>(UserState.Loading)
    val userState = _userState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = repository.getUserFromDb()
            if (user != null)
                _userState.value = UserState.Success(user)
            else
                _userState.value = UserState.Failed
        }
    }
}

sealed class UserState {
    data object Loading : UserState()
    data class Success(val user: User) : UserState()
    data object Failed : UserState()
}