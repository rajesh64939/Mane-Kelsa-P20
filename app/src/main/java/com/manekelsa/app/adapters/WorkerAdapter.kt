package com.manekelsa.app.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.manekelsa.app.R
import com.manekelsa.app.databinding.ItemWorkerBinding
import com.manekelsa.app.models.Worker
import com.manekelsa.app.utils.ProfessionMapper

class WorkerAdapter(
    private val onRateClick: (Worker) -> Unit,
    private val onCallClicked: (String) -> Unit,
    private val onEmergencyHire: (Worker) -> Unit = {}
) : ListAdapter<Worker, WorkerAdapter.WorkerViewHolder>(WorkerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
        val binding = ItemWorkerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WorkerViewHolder(binding, onRateClick, onCallClicked, onEmergencyHire)
    }

    override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WorkerViewHolder(
        private val binding: ItemWorkerBinding,
        private val onRateClick: (Worker) -> Unit,
        private val onCallClicked: (String) -> Unit,
        private val onEmergencyHire: (Worker) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(worker: Worker) {
            binding.tvWorkerName.text = worker.name
            binding.tvWorkerSkill.text = worker.skill
            binding.tvExperience.text = "${worker.experience} Years Exp"
            
            // Rating binding
            binding.tvRatingValue.text = String.format("%.1f", worker.averageRating)
            binding.tvTotalRatings.text = "(${worker.totalRatings})"
            
            // Status binding
            binding.tvAvailabilityStatus.text = worker.availabilityStatus
            when (worker.availabilityStatus) {
                "Available" -> {
                    binding.viewStatusDot.setBackgroundResource(R.drawable.status_dot_green)
                    binding.tvAvailabilityStatus.setTextColor(Color.parseColor("#4CAF50"))
                }
                "Busy" -> {
                    binding.viewStatusDot.setBackgroundResource(R.drawable.status_dot_orange)
                    binding.tvAvailabilityStatus.setTextColor(Color.parseColor("#FF9800"))
                }
                else -> { // Not Available
                    binding.viewStatusDot.setBackgroundResource(R.drawable.status_dot_red)
                    binding.tvAvailabilityStatus.setTextColor(Color.parseColor("#F44336"))
                }
            }

            binding.tvCost.text = "₹${worker.dailyRate.toInt()}/day"

            binding.btnCall.setOnClickListener {
                if (worker.phone.isNotBlank()) {
                    onCallClicked(worker.phone)
                }
            }

            binding.btnRate.setOnClickListener {
                onRateClick(worker)
            }

            binding.btnEmergencyHire.setOnClickListener {
                onEmergencyHire(worker)
            }

            // Profile Image with fallback
            if (worker.imageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(worker.imageUrl)
                    .circleCrop()
                    .placeholder(ProfessionMapper.getProfessionDrawable(worker.skill))
                    .into(binding.ivWorkerProfile)
            } else {
                Glide.with(binding.root.context)
                    .load(ProfessionMapper.getProfessionDrawable(worker.skill))
                    .circleCrop()
                    .into(binding.ivWorkerProfile)
            }
        }
    }

    class WorkerDiffCallback : DiffUtil.ItemCallback<Worker>() {
        override fun areItemsTheSame(oldItem: Worker, newItem: Worker): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Worker, newItem: Worker): Boolean {
            return oldItem == newItem
        }
    }
}
