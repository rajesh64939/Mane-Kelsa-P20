package com.manekelsa.app.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.manekelsa.app.activities.AddWorkerActivity
import com.manekelsa.app.adapters.WorkerAdapter
import com.manekelsa.app.databinding.FragmentHomeBinding
import com.manekelsa.app.firebase.FirebaseManager
import com.manekelsa.app.repository.WorkerRepository
import com.manekelsa.app.viewmodels.HomeViewModel
import com.manekelsa.app.viewmodels.HomeViewModelFactory

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: HomeViewModel
    private lateinit var workerAdapter: WorkerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val firebaseManager = FirebaseManager()
        val repository = WorkerRepository(firebaseManager.firestore, firebaseManager.storage)
        val factory = HomeViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]

        fetchUserProfile(firebaseManager)
        setupRecyclerView()
        setupListeners()
        setupObservers()
    }

    private fun fetchUserProfile(firebaseManager: FirebaseManager) {
        val uid = firebaseManager.auth.currentUser?.uid ?: return
        firebaseManager.firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: "User"
                binding.tvWelcomeName.text = "Hello, $name!"
            }
            .addOnFailureListener {
                binding.tvWelcomeName.text = "Hello!"
            }
    }

    private fun setupRecyclerView() {
        workerAdapter = WorkerAdapter(
            onRateClick = { worker ->
                showRateDialog(worker)
            },
            onCallClicked = { phone ->
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phone")
                }
                startActivity(intent)
            }
        )
        
        binding.recyclerViewWorkers.apply {
            adapter = workerAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun showRateDialog(worker: com.manekelsa.app.models.Worker) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(com.manekelsa.app.R.layout.dialog_rate_worker, null)
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        val tvName = dialogView.findViewById<android.widget.TextView>(com.manekelsa.app.R.id.tvWorkerName)
        val ratingBar = dialogView.findViewById<android.widget.RatingBar>(com.manekelsa.app.R.id.ratingBar)
        val etReview = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(com.manekelsa.app.R.id.etReview)
        val btnSubmit = dialogView.findViewById<com.google.android.material.button.MaterialButton>(com.manekelsa.app.R.id.btnSubmit)

        tvName.text = worker.name

        btnSubmit.setOnClickListener {
            val rating = ratingBar.rating
            val review = etReview.text.toString().trim()
            val firebaseManager = FirebaseManager()
            val userId = firebaseManager.auth.currentUser?.uid ?: ""
            val userName = "Anonymous User" // In a real app, fetch this from profile

            if (rating > 0) {
                viewModel.submitReview(worker.id, rating, review, userId, userName)
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Please select a rating", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun setupListeners() {
        binding.fabAddWorker.setOnClickListener {
            startActivity(Intent(requireContext(), com.manekelsa.app.activities.AddWorkerActivity::class.java))
        }
        
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText ?: "")
                return true
            }
        })

        binding.switchAvailableOnly.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setFilterAvailableOnly(isChecked)
        }
    }

    private fun setupObservers() {
        binding.progressBar.visibility = View.VISIBLE

        viewModel.workers.observe(viewLifecycleOwner) { workers ->
            binding.progressBar.visibility = View.GONE
            
            // Update Dashboard Stats
            binding.tvTotalWorkers.text = workers.size.toString()
            binding.tvNearbyCount.text = workers.filter { it.available }.size.toString()

            if (workers.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.recyclerViewWorkers.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.recyclerViewWorkers.visibility = View.VISIBLE
                workerAdapter.submitList(workers)
            }
        }

        viewModel.ratingSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Thank you for your rating!", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            binding.progressBar.visibility = View.GONE
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
