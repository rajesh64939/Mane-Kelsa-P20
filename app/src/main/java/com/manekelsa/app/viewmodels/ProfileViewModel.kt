package com.manekelsa.app.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.models.User
import com.manekelsa.app.repository.UserRepository
import com.manekelsa.app.utils.Resource
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: UserRepository) : ViewModel() {

    private val _user = MutableLiveData<Resource<User>>()
    val user: LiveData<Resource<User>> = _user

    private val _updateState = MutableLiveData<Resource<Unit>>()
    val updateState: LiveData<Resource<Unit>> = _updateState

    fun loadUserProfile(userId: String) {
        _user.value = Resource.Loading()
        viewModelScope.launch {
            val userProfile = repository.getUser(userId)
            if (userProfile != null) {
                _user.value = Resource.Success(userProfile)
            } else {
                _user.value = Resource.Error("Failed to load profile")
            }
        }
    }

    fun updateProfile(user: User, newImageUri: Uri? = null) {
        _updateState.value = Resource.Loading()
        viewModelScope.launch {
            try {
                var updatedUser = user
                if (newImageUri != null) {
                    val imageUrl = repository.uploadProfileImage(user.userId, newImageUri)
                    if (imageUrl != null) {
                        updatedUser = user.copy(profileImage = imageUrl)
                    } else {
                        _updateState.value = Resource.Error("Failed to upload image")
                        return@launch
                    }
                }
                
                val success = repository.updateProfile(updatedUser)
                if (success) {
                    _updateState.value = Resource.Success(Unit)
                    _user.value = Resource.Success(updatedUser)
                } else {
                    _updateState.value = Resource.Error("Failed to update profile")
                }
            } catch (e: Exception) {
                _updateState.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
}

class ProfileViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
