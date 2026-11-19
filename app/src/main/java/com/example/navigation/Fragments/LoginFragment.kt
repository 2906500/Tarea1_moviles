package com.example.navigation.Fragments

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
import com.example.navigation.databinding.FragmentLoginBinding
import com.example.navigation.viewmodels.LoginEffect
import com.example.navigation.viewmodels.LoginUiEvent
import com.example.navigation.viewmodels.LoginUiState
import com.example.navigation.viewmodels.LoginViewModel
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Cada letra añadida o eliminada actualiza el estado en el ViewModel
        binding.Email.doOnTextChanged { text, _, _, _ ->
            viewModel.onEvent(LoginUiEvent.EmailChanged(text?.toString() ?: ""))
        }
        binding.Password.doOnTextChanged { text, _, _, _ ->
            viewModel.onEvent(LoginUiEvent.PasswordChanged(text?.toString() ?: ""))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect { render(it) } }
                launch { viewModel.effects.collect { handleEffect(it) } }
            }
        }

        binding.btnLogin.setOnClickListener { viewModel.onEvent(LoginUiEvent.Submit) }
        binding.Registro.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_registro)
        }
        binding.Recuperar.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_recuperacion)
        }
    }

    private fun render(state: LoginUiState) {
        // Restaura el texto (p. ej. al volver atrás) solo si difiere, para no mover el cursor
        if (binding.Email.text?.toString() != state.email) binding.Email.setText(state.email)
        if (binding.Password.text?.toString() != state.password) binding.Password.setText(state.password)

        // Errores con la propiedad `error` de TextInputLayout
        binding.tilEmail.error = state.emailError?.let { getString(it) }
        binding.tilPassword.error = state.passwordError?.let { getString(it) }
    }

    private fun handleEffect(effect: LoginEffect) {
        when (effect) {
            LoginEffect.Success -> {
                Toast.makeText(requireContext(), getString(R.string.msg_login_ok), Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_login_to_home)
            }
            is LoginEffect.ShowError ->
                Toast.makeText(requireContext(), getString(effect.messageRes), Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
