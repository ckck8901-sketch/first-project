package com.example.gpstracker.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gpstracker.data.db.TrackEntity
import com.example.gpstracker.databinding.ItemTrackBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class TrackAdapter(
    private val onTrackClick: (TrackEntity) -> Unit,
    private val onDeleteClick: (TrackEntity) -> Unit
) : ListAdapter<TrackEntity, TrackAdapter.TrackViewHolder>(TrackDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TrackViewHolder(private val binding: ItemTrackBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(track: TrackEntity) {
            binding.tvTrackName.text = track.name
            binding.tvStartTime.text = formatTime(track.startTime)
            binding.tvDuration.text = if (track.endTime != null) {
                formatDuration(track.endTime - track.startTime)
            } else {
                "追蹤中..."
            }
            binding.tvPointCount.text = "${track.pointCount} 個記錄點"
            binding.root.setOnClickListener { onTrackClick(track) }
            binding.btnDelete.setOnClickListener { onDeleteClick(track) }
        }

        private fun formatTime(timestamp: Long): String =
            SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(timestamp))

        private fun formatDuration(millis: Long): String {
            val hours = TimeUnit.MILLISECONDS.toHours(millis)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
            return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
        }
    }

    class TrackDiffCallback : DiffUtil.ItemCallback<TrackEntity>() {
        override fun areItemsTheSame(old: TrackEntity, new: TrackEntity) = old.id == new.id
        override fun areContentsTheSame(old: TrackEntity, new: TrackEntity) = old == new
    }
}
