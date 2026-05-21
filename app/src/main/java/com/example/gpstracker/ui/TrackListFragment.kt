package com.example.gpstracker.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.gpstracker.databinding.FragmentTrackListBinding

class TrackListFragment : Fragment() {
    private var _binding: FragmentTrackListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TrackListViewModel by viewModels()
    private lateinit var adapter: TrackAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTrackListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TrackAdapter(
            onTrackClick = { track ->
                findNavController().navigate(
                    TrackListFragmentDirections.actionTrackListFragmentToMapFragment(track.id)
                )
            },
            onDeleteClick = { track ->
                viewModel.deleteTrack(track)
            }
        )
        binding.recyclerView.adapter = adapter

        viewModel.tracks.observe(viewLifecycleOwner) { tracks ->
            adapter.submitList(tracks)
            binding.tvEmpty.visibility = if (tracks.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
