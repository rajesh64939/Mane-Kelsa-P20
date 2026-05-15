package com.manekelsa.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.manekelsa.app.databinding.ProfessionItemBinding
import com.manekelsa.app.models.Profession

class ProfessionAdapter(private val onProfessionClick: (Profession) -> Unit) :
    ListAdapter<Profession, ProfessionAdapter.ProfessionViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProfessionViewHolder {
        val binding = ProfessionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProfessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProfessionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProfessionViewHolder(private val binding: ProfessionItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(profession: Profession) {
            binding.tvProfessionName.text = profession.name
            binding.ivProfessionIcon.setImageResource(profession.icon)
            
            binding.root.setOnClickListener {
                onProfessionClick(profession)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Profession>() {
        override fun areItemsTheSame(oldItem: Profession, newItem: Profession) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Profession, newItem: Profession) = oldItem == newItem
    }
}
