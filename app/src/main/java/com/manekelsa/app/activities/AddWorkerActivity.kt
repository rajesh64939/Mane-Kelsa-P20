package com.manekelsa.app.activities

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.manekelsa.app.databinding.ActivityAddWorkerBinding
import com.manekelsa.app.firebase.FirebaseManager
import com.manekelsa.app.repository.WorkerRepository
import com.manekelsa.app.utils.Resource
import com.manekelsa.app.viewmodels.AddWorkerViewModel
import com.manekelsa.app.viewmodels.AddWorkerViewModelFactory

class AddWorkerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddWorkerBinding
    private lateinit var viewModel: AddWorkerViewModel
    private var selectedImageUri: Uri? = null

    // Modern way to pick an image without requesting storage permissions
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivProfile.setImageURI(uri)
        } else {
            Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWorkerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val firebaseManager = FirebaseManager()
        val repository = WorkerRepository(firebaseManager.firestore, firebaseManager.storage)
        val factory = AddWorkerViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AddWorkerViewModel::class.java]

        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.btnSelectImage.setOnClickListener {
            importImage()
        }

        binding.btnSaveWorker.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val skill = binding.etSkill.text.toString().trim()
            val location = binding.etLocation.text.toString().trim()
            val experience = binding.etExperience.text.toString().trim()
            val dailyRate = binding.etDailyRate.text.toString().trim()
            val isAvailable = binding.switchAvailable.isChecked

            viewModel.addWorker(name, phone, skill, location, experience, dailyRate, isAvailable, selectedImageUri)
        }
    }

    private fun importImage() {
        pickMedia.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun setupObservers() {
        viewModel.addWorkerState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSaveWorker.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSaveWorker.isEnabled = true
                    Toast.makeText(this, "Worker added successfully!", Toast.LENGTH_SHORT).show()
                    finish() // Return to previous screen
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSaveWorker.isEnabled = true
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
