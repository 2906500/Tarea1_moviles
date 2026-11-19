package com.example.navigation.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.navigation.R
import com.example.navigation.databinding.FragmentRecuperacionBinding
import com.example.navigation.viewmodels.RecuperacionViewModel
import kotlinx.coroutines.launch

class RecuperacionFragment : Fragment() {

    private var _binding: FragmentRecuperacionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RecuperacionViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecuperacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.EmailRecuperacion.doAfterTextChanged { viewModel.cambiarEmail(it?.toString() ?: "") }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.estado.collect { estado ->
                    binding.btnRecuperar.isEnabled = estado.recuperarActivo
                    if (binding.EmailRecuperacion.text?.toString() != estado.email) binding.EmailRecuperacion.setText(estado.email)
                }
            }
        }

        binding.btnRecuperar.setOnClickListener {
            val email = viewModel.estado.value.email
            Toast.makeText(requireContext(), getString(R.string.msg_recuperacion_ok, email), Toast.LENGTH_LONG).show()
            findNavController().popBackStack()
        }
        binding.VolverLoginDesdeRecuperacion.setOnClickListener { findNavController().popBackStack() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}