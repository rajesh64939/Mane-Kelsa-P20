package com.manekelsa.app.viewmodels

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.models.Worker
import com.manekelsa.app.repository.WorkerRepository
import com.manekelsa.app.utils.Resource
import kotlinx.coroutines.launch

class AddWorkerViewModel(private val repository: WorkerRepository) : ViewModel() {

    private val _addWorkerState = MutableLiveData<Resource<Boolean>>()
    val addWorkerState: LiveData<Resource<Boolean>> = _addWorkerState

    fun addWorker(
        name: String,
        phone: String,
        skill: String,
        location: String,
        experienceStr: String,
        dailyRateStr: String,
        isAvailable: Boolean,
        imageUri: Uri?
    ) {
        if (name.isBlank() || phone.isBlank() || skill.isBlank() || location.isBlank() || experienceStr.isBlank() || dailyRateStr.isBlank()) {
            _addWorkerState.value = Resource.Error("All fields must be filled")
            return
        }

        val experience = experienceStr.toIntOrNull()
        val dailyRate = dailyRateStr.toDoubleOrNull()
        if (experience == null || dailyRate == null) {
            _addWorkerState.value = Resource.Error("Experience and Daily Rate must be valid numbers")
            return
        }

        _addWorkerState.value = Resource.Loading()
        
        viewModelScope.launch {
            val worker = Worker(
                name = name,
                phone = phone,
                skill = skill,
                address = location,
                experience = experience,
                dailyRate = dailyRate,
                available = isAvailable,
                availabilityStatus = if (isAvailable) "Available" else "Not Available"
            )
            
            val success = repository.addWorker(worker, imageUri)
            if (success) {
                _addWorkerState.value = Resource.Success(true)
            } else {
                _addWorkerState.value = Resource.Error("Failed to add worker")
            }
        }
    }
}
