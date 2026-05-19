package com.example.aplikasiloginuser.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aplikasiloginuser.data.repository.UserRepository
import com.example.aplikasiloginuser.model.UserEntity
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: UserRepository) : ViewModel() {

    private val _username = mutableStateOf("")
    val username: State<String> = _username

    private val _password = mutableStateOf("")
    val password: State<String> = _password

    private val _message = mutableStateOf("")
    val message: State<String> = _message

    private val _isSuccess = mutableStateOf(false)
    val isSuccess: State<Boolean> = _isSuccess

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    fun onUsernameChange(value: String) {
        _username.value = value
    }

    fun onPasswordChange(value: String) {
        _password.value = value
    }

    fun login(onLoginSuccess: (String) -> Unit) {
        if (_username.value.isEmpty() || _password.value.isEmpty()) {
            _message.value = "Username and password cannot be empty"
            _isSuccess.value = false
            return
        }

        if (_password.value.length < 6) {
            _message.value = "Password must be at least 6 characters"
            _isSuccess.value = false
            return
        }

        _isLoading.value = true
        _message.value = ""
        
        viewModelScope.launch {
            val user = repository.login(_username.value, _password.value)
            _isLoading.value = false
            if (user != null) {
                _message.value = "Login Successful"
                _isSuccess.value = true
                onLoginSuccess(_username.value)
            } else {
                _message.value = "Invalid Username or Password"
                _isSuccess.value = false
            }
        }
    }

    fun register() {
        if (_username.value.isEmpty() || _password.value.isEmpty()) {
            _message.value = "Username and password cannot be empty"
            _isSuccess.value = false
            return
        }

        _isLoading.value = true
        _message.value = ""

        viewModelScope.launch {
            val existingUser = repository.getUserByUsername(_username.value)
            if (existingUser != null) {
                _isLoading.value = false
                _message.value = "User already exists"
                _isSuccess.value = false
            } else {
                repository.insertUser(UserEntity(username = _username.value, password = _password.value))
                _isLoading.value = false
                _message.value = "Registration Successful"
                _isSuccess.value = true
            }
        }
    }
}

class LoginViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
