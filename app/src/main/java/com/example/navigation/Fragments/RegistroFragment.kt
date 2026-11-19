package com.example.navigation.Fragments

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.navigation.R
import com.example.navigation.databinding.FragmentRegistroBinding
import com.example.navigation.viewmodels.RegistroEffect
import com.example.navigation.viewmodels.RegistroUiEvent
import com.example.navigation.viewmodels.RegistroUiState
import com.example.navigation.viewmodels.RegistroViewModel
import kotlinx.coroutines.launch

/** Pantalla de Registro: admite vertical y horizontal (layout / layout-land). */
class RegistroFragment : Fragment() {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!
    // El ViewModel sobrevive a la rotación: conserva lo escrito
    private val viewModel: RegistroViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Cada letra añadida o eliminada actualiza el estado en el ViewModel
        binding.Nombre.doOnTextChanged { text, _, _, _ ->
            viewModel.onEvent(RegistroUiEvent.NombreChanged(text?.toString() ?: ""))
        }
        binding.EmailRegistro.doOnTextChanged { text, _, _, _ ->
            viewModel.onEvent(RegistroUiEvent.EmailChanged(text?.toString() ?: ""))
        }
        binding.PasswordRegistro.doOnTextChanged { text, _, _, _ ->
            viewModel.onEvent(RegistroUiEvent.PasswordChanged(text?.toString() ?: ""))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect { render(it) } }
                launch { viewModel.effects.collect { handleEffect(it) } }
            }
        }

        binding.btnRegistrar.setOnClickListener { viewModel.onEvent(RegistroUiEvent.Submit) }
        binding.VolverLogin.setOnClickListener { findNavController().popBackStack() }
    }

    private fun render(state: RegistroUiState) {
        // Restaura los datos tras girar la pantalla (solo escribe si difiere)
        if (binding.Nombre.text?.toString() != state.nombre) binding.Nombre.setText(state.nombre)
        if (binding.EmailRegistro.text?.toString() != state.email) binding.EmailRegistro.setText(state.email)
        if (binding.PasswordRegistro.text?.toString() != state.password) binding.PasswordRegistro.setText(state.password)

        // Errores con la propiedad `error` de TextInputLayout
        binding.tilNombre.error = state.nombreError?.let { getString(it) }
        binding.tilEmailRegistro.error = state.emailError?.let { getString(it) }
        binding.tilPasswordRegistro.error = state.passwordError?.let { getString(it) }
    }

    private fun handleEffect(effect: RegistroEffect) {
        when (effect) {
            RegistroEffect.Success -> {
                Toast.makeText(requireContext(), getString(R.string.msg_registro_ok), Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            is RegistroEffect.ShowError ->
                Toast.makeText(requireContext(), getString(effect.messageRes), Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    override fun onPause() {
        super.onPause()
        requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
