package com.manekelsa.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.R
import com.manekelsa.app.models.EmergencyRequest
import com.manekelsa.app.models.Profession
import com.manekelsa.app.repository.EmergencyRepository
import com.manekelsa.app.utils.Resource
import kotlinx.coroutines.launch

class EmergencyViewModel(private val repository: EmergencyRepository) : ViewModel() {

    private val _professions = MutableLiveData<List<Profession>>()
    val professions: LiveData<List<Profession>> = _professions

    private val _requestStatus = MutableLiveData<Resource<Unit>>()
    val requestStatus: LiveData<Resource<Unit>> = _requestStatus

    init {
        loadProfessions()
    }

    private fun loadProfessions() {
        // Automatically populating the 30 professions as requested
        val list = listOf(
            Profession("1", "Maid", android.R.drawable.ic_menu_myplaces, "General housework"),
            Profession("2", "Cook", android.R.drawable.ic_menu_recent_history, "Food preparation"),
            Profession("3", "Babysitter", android.R.drawable.ic_menu_view, "Child care"),
            Profession("4", "Driver", android.R.drawable.ic_menu_directions, "Personal driving"),
            Profession("5", "Electrician", android.R.drawable.ic_menu_manage, "Electrical repairs"),
            Profession("6", "Plumber", android.R.drawable.ic_menu_add, "Plumbing fixes"),
            Profession("7", "Carpenter", android.R.drawable.ic_menu_edit, "Furniture work"),
            Profession("8", "Cleaner", android.R.drawable.ic_menu_delete, "Deep cleaning"),
            Profession("9", "Security Guard", android.R.drawable.ic_lock_lock, "Premise security"),
            Profession("10", "Gardener", android.R.drawable.ic_menu_today, "Garden maintenance"),
            Profession("11", "Painter", android.R.drawable.ic_menu_gallery, "Wall painting"),
            Profession("12", "Laundry Worker", android.R.drawable.ic_menu_sort_by_size, "Clothes care"),
            Profession("13", "AC Technician", android.R.drawable.ic_menu_compass, "AC repair"),
            Profession("14", "Refrigerator Technician", android.R.drawable.ic_menu_save, "Fridge repair"),
            Profession("15", "Water Purifier Technician", android.R.drawable.ic_menu_slideshow, "RO service"),
            Profession("16", "Home Nurse", android.R.drawable.ic_menu_call, "Medical assistance"),
            Profession("17", "Elder Care Assistant", android.R.drawable.ic_menu_info_details, "Senior support"),
            Profession("18", "Housekeeper", android.R.drawable.ic_menu_agenda, "Full home management"),
            Profession("19", "Delivery Helper", android.R.drawable.ic_menu_send, "Package handling"),
            Profession("20", "Construction Worker", android.R.drawable.ic_menu_preferences, "General labor"),
            Profession("21", "Mason", android.R.drawable.ic_menu_crop, "Brickwork"),
            Profession("22", "Tile Worker", android.R.drawable.ic_menu_sort_alphabetically, "Flooring"),
            Profession("23", "Welder", android.R.drawable.ic_menu_share, "Metal work"),
            Profession("24", "Mechanic", android.R.drawable.ic_menu_search, "Vehicle repair"),
            Profession("25", "Internet Technician", android.R.drawable.ic_menu_help, "Wi-Fi setup"),
            Profession("26", "CCTV Technician", android.R.drawable.ic_menu_camera, "Security cams"),
            Profession("27", "Pest Control Worker", android.R.drawable.ic_menu_close_clear_cancel, "Pest removal"),
            Profession("28", "Tailor", android.R.drawable.ic_menu_slideshow, "Stitching"),
            Profession("29", "Beautician", android.R.drawable.ic_menu_search, "Personal care"),
            Profession("30", "Pet Caretaker", android.R.drawable.ic_menu_myplaces, "Pet care")
        )
        _professions.value = list
    }

    fun sendEmergencyRequest(userId: String, profession: String) {
        _requestStatus.value = Resource.Loading()
        viewModelScope.launch {
            val request = EmergencyRequest(userId = userId, profession = profession)
            val success = repository.sendEmergencyRequest(request)
            if (success) {
                _requestStatus.value = Resource.Success(Unit)
            } else {
                _requestStatus.value = Resource.Error("Failed to send request")
            }
        }
    }
}

class EmergencyViewModelFactory(private val repository: EmergencyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EmergencyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EmergencyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
