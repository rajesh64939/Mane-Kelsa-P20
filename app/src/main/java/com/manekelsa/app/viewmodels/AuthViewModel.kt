package com.manekelsa.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthResult
import com.manekelsa.app.repository.AuthRepository
import com.manekelsa.app.utils.Resource
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _authState = MutableLiveData<Resource<AuthResult>>()
    val authState: LiveData<Resource<AuthResult>> = _authState

    fun login(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = Resource.Error("Fields cannot be empty")
            return
        }
        
        _authState.value = Resource.Loading()
        viewModelScope.launch {
            try {
                val result = repository.login(email, password)
                _authState.value = Resource.Success(result)
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun register(email: String, password: String, confirmPass: String, name: String, phone: String, address: String) {
        if (email.isEmpty() || password.isEmpty() || confirmPass.isEmpty() || name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            _authState.value = Resource.Error("Fields cannot be empty")
            return
        }
        
        if (password.length < 6) {
            _authState.value = Resource.Error("Password must be at least 6 characters")
            return
        }
        
        if (password != confirmPass) {
            _authState.value = Resource.Error("Passwords do not match")
            return
        }

        _authState.value = Resource.Loading()
        viewModelScope.launch {
            try {
                val result = repository.register(email, password, name, phone, address)
                _authState.value = Resource.Success(result)
            } catch (e: Exception) {
                _authState.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
}
