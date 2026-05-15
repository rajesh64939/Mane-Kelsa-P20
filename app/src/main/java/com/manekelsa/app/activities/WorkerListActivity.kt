package com.manekelsa.app.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.manekelsa.app.adapters.WorkerAdapter
import com.manekelsa.app.databinding.ActivityWorkerListBinding
import com.manekelsa.app.firebase.FirebaseManager
import com.manekelsa.app.repository.EmergencyRepository
import com.manekelsa.app.repository.WorkerRepository
import com.manekelsa.app.utils.Resource
import com.manekelsa.app.viewmodels.EmergencyViewModel
import com.manekelsa.app.viewmodels.EmergencyViewModelFactory
import com.manekelsa.app.viewmodels.HomeViewModel
import com.manekelsa.app.viewmodels.HomeViewModelFactory

class WorkerListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerListBinding
    private lateinit var viewModel: HomeViewModel
    private lateinit var workerAdapter: WorkerAdapter
    private lateinit var firebaseManager: FirebaseManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val profession = intent.getStringExtra("PROFESSION") ?: ""
        binding.toolbar.title = "Emergency: $profession"
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        firebaseManager = FirebaseManager()
        val repository = WorkerRepository(firebaseManager.firestore, firebaseManager.storage)
        val factory = HomeViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]

        setupRecyclerView()
        setupObservers(profession)
    }

    private fun setupRecyclerView() {
        val emergencyRepository = EmergencyRepository(firebaseManager.firestore)
        val emergencyFactory = EmergencyViewModelFactory(emergencyRepository)
        val emergencyViewModel = ViewModelProvider(this, emergencyFactory)[EmergencyViewModel::class.java]

        workerAdapter = WorkerAdapter(
            onRateClick = { worker ->
                showRateDialog(worker)
            },
            onCallClicked = { phone ->
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phone")
                }
                startActivity(intent)
            },
            onEmergencyHire = { worker ->
                val userId = firebaseManager.auth.currentUser?.uid ?: "Anonymous"
                emergencyViewModel.sendEmergencyRequest(userId, worker.skill)
                Toast.makeText(this, "Requesting emergency ${worker.skill}...", Toast.LENGTH_SHORT).show()
            }
        )
        
        emergencyViewModel.requestStatus.observe(this) { resource ->
            if (resource is Resource.Success) {
                Toast.makeText(this, "Emergency Request Logged!", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.recyclerViewWorkers.apply {
            adapter = workerAdapter
            layoutManager = LinearLayoutManager(this@WorkerListActivity)
        }
    }

    private fun showRateDialog(worker: com.manekelsa.app.models.Worker) {
        val dialogView = android.view.LayoutInflater.from(this).inflate(com.manekelsa.app.R.layout.dialog_rate_worker, null)
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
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
            val userId = firebaseManager.auth.currentUser?.uid ?: ""
            val userName = "Anonymous User"

            if (rating > 0) {
                viewModel.submitReview(worker.id, rating, review, userId, userName)
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun setupObservers(profession: String) {
        binding.progressBar.visibility = View.VISIBLE
        viewModel.setSearchQuery(profession) // Filter by profession

        viewModel.workers.observe(this) { workers ->
            binding.progressBar.visibility = View.GONE
            if (workers.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.recyclerViewWorkers.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.recyclerViewWorkers.visibility = View.VISIBLE
                workerAdapter.submitList(workers)
            }
        }

        viewModel.ratingSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Thank you for your rating!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
