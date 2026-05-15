package com.manekelsa.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.models.Worker
import com.manekelsa.app.repository.WorkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: WorkerRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _filterAvailableOnly = MutableStateFlow(false)

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    // Combine the realtime workers flow with our local search and filter states
    val workers: LiveData<List<Worker>> = combine(
        repository.getWorkersRealtime(),
        _searchQuery,
        _filterAvailableOnly
    ) { workerList, query, availableOnly ->
        workerList.filter { worker ->
            val matchesQuery = worker.skill.contains(query, ignoreCase = true)
            val matchesAvailability = if (availableOnly) worker.available else true
            matchesQuery && matchesAvailability
        }
    }
    .catch { e ->
        _error.postValue(e.message ?: "Failed to load workers")
    }
    .asLiveData()

    private val _ratingSuccess = MutableLiveData<Boolean>()
    val ratingSuccess: LiveData<Boolean> = _ratingSuccess

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterAvailableOnly(availableOnly: Boolean) {
        _filterAvailableOnly.value = availableOnly
    }

    fun toggleWorkerAvailability(workerId: String, isAvailable: Boolean) {
        viewModelScope.launch {
            val success = repository.updateWorkerAvailability(workerId, isAvailable)
            if (!success) {
                _error.postValue("Failed to update availability")
            }
        }
    }

    fun submitReview(workerId: String, rating: Float, comment: String, userId: String, userName: String) {
        viewModelScope.launch {
            val success = repository.submitReview(workerId, rating, comment, userId, userName)
            if (success) {
                _ratingSuccess.postValue(true)
            } else {
                _error.postValue("Failed to submit rating")
            }
        }
    }
}
