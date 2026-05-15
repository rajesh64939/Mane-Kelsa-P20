package com.manekelsa.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.manekelsa.app.activities.WorkerListActivity
import com.manekelsa.app.adapters.ProfessionAdapter
import com.manekelsa.app.databinding.FragmentEmergencyBinding
import com.manekelsa.app.firebase.FirebaseManager
import com.manekelsa.app.repository.EmergencyRepository
import com.manekelsa.app.utils.Resource
import com.manekelsa.app.viewmodels.EmergencyViewModel
import com.manekelsa.app.viewmodels.EmergencyViewModelFactory

class EmergencyFragment : Fragment() {

    private var _binding: FragmentEmergencyBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: EmergencyViewModel
    private lateinit var professionAdapter: ProfessionAdapter
    private lateinit var firebaseManager: FirebaseManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEmergencyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseManager = FirebaseManager()
        val repository = EmergencyRepository(firebaseManager.firestore)
        val factory = EmergencyViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[EmergencyViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupSearch()
    }

    private fun setupRecyclerView() {
        professionAdapter = ProfessionAdapter { profession ->
            val intent = Intent(requireContext(), WorkerListActivity::class.java)
            intent.putExtra("PROFESSION", profession.name)
            startActivity(intent)
            
            // Also log the emergency request for analytics/backend tracking
            sendEmergencyRequest(profession.name)
        }
        
        binding.recyclerViewProfessions.apply {
            adapter = professionAdapter
            layoutManager = GridLayoutManager(requireContext(), 3)
        }
    }

    private fun setupObservers() {
        viewModel.professions.observe(viewLifecycleOwner) { professions ->
            professionAdapter.submitList(professions)
        }

        viewModel.requestStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressBar.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Emergency Request Sent Successfully!", Toast.LENGTH_LONG).show()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupSearch() {
        binding.searchProfession.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterProfessions(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterProfessions(newText)
                return true
            }
        })
    }

    private fun filterProfessions(query: String?) {
        val fullList = viewModel.professions.value ?: return
        if (query.isNullOrEmpty()) {
            professionAdapter.submitList(fullList)
        } else {
            val filtered = fullList.filter { it.name.contains(query, ignoreCase = true) }
            professionAdapter.submitList(filtered)
        }
    }

    private fun sendEmergencyRequest(profession: String) {
        val userId = firebaseManager.auth.currentUser?.uid ?: "Anonymous"
        viewModel.sendEmergencyRequest(userId, profession)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
