package com.manekelsa.app.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.manekelsa.app.R
import com.manekelsa.app.activities.LoginActivity
import com.manekelsa.app.databinding.FragmentProfileBinding
import com.manekelsa.app.firebase.FirebaseManager
import com.manekelsa.app.models.User
import com.manekelsa.app.repository.UserRepository
import com.manekelsa.app.utils.Resource
import com.manekelsa.app.viewmodels.ProfileViewModel
import com.manekelsa.app.viewmodels.ProfileViewModelFactory

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: ProfileViewModel
    private lateinit var firebaseManager: FirebaseManager
    private var currentUser: User? = null
    private var selectedImageUri: Uri? = null

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            Glide.with(this).load(uri).circleCrop().into(binding.ivProfileImage)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        firebaseManager = FirebaseManager()
        val repository = UserRepository(firebaseManager.firestore, firebaseManager.storage)
        val factory = ProfileViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProfileViewModel::class.java]

        setupListeners()
        setupObservers()
        
        firebaseManager.auth.currentUser?.uid?.let { uid ->
            viewModel.loadUserProfile(uid)
        }
    }

    private fun setupListeners() {
        binding.btnEditProfile.setOnClickListener {
            toggleEditMode(true)
        }

        binding.btnSaveProfile.setOnClickListener {
            saveProfileChanges()
        }

        binding.btnChangePhoto.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnLogout.setOnClickListener {
            firebaseManager.auth.signOut()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun setupObservers() {
        viewModel.user.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressBar.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    currentUser = resource.data
                    displayUserProfile(resource.data)
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.updateState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressBar.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    toggleEditMode(false)
                    Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun displayUserProfile(user: User?) {
        // Fallback to Auth email if Firestore email is missing
        val authEmail = firebaseManager.auth.currentUser?.email ?: ""
        
        if (user != null) {
            binding.etName.setText(user.name)
            binding.etEmail.setText(user.email.ifEmpty { authEmail })
            binding.etPhone.setText(user.phone)
            binding.etAddress.setText(user.address)

            if (user.profileImage.isNotEmpty()) {
                Glide.with(this)
                    .load(user.profileImage)
                    .placeholder(R.drawable.ic_logo_placeholder)
                    .circleCrop()
                    .into(binding.ivProfileImage)
            }
        } else {
            // Document missing, show at least the email
            binding.etEmail.setText(authEmail)
        }
    }

    private fun toggleEditMode(enabled: Boolean) {
        binding.tilName.isEnabled = enabled
        binding.tilPhone.isEnabled = enabled
        binding.tilAddress.isEnabled = enabled
        
        binding.etName.isEnabled = enabled
        binding.etPhone.isEnabled = enabled
        binding.etAddress.isEnabled = enabled
        
        // Email remains disabled as it's the primary account ID
        binding.tilEmail.isEnabled = false
        binding.etEmail.isEnabled = false
        
        binding.btnEditProfile.visibility = if (enabled) View.GONE else View.VISIBLE
        binding.btnSaveProfile.visibility = if (enabled) View.VISIBLE else View.GONE
        binding.btnChangePhoto.visibility = if (enabled) View.VISIBLE else View.GONE
        
        if (enabled) {
            Toast.makeText(requireContext(), "You can now edit your profile", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfileChanges() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val email = firebaseManager.auth.currentUser?.email ?: ""
        val uid = firebaseManager.auth.currentUser?.uid ?: return

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(requireContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        // Use existing currentUser or create a new one if it was missing from Firestore
        val userToSave = currentUser?.copy(
            name = name,
            phone = phone,
            address = address
        ) ?: User(
            userId = uid,
            name = name,
            email = email,
            phone = phone,
            address = address
        )

        viewModel.updateProfile(userToSave, selectedImageUri)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
