package com.dogapp.view

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.dogapp.R
import com.dogapp.databinding.FragmentLoginBinding
import com.dogapp.viewmodel.SessionViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment(R.layout.fragment_login) {
    private val session: SessionViewModel by activityViewModels()
    private lateinit var prompt: BiometricPrompt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prompt =
            BiometricPrompt(
                this,
                ContextCompat.getMainExecutor(requireContext()),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        session.authenticated = true
                        if (findNavController().currentDestination?.id == R.id.loginFragment)
                            findNavController().navigate(R.id.login_to_home)
                    }

                    override fun onAuthenticationFailed() {
                        view?.let {
                            Snackbar.make(it, R.string.login_error, Snackbar.LENGTH_SHORT).show()
                        }
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (
                            errorCode !in
                                listOf(
                                    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                                    BiometricPrompt.ERROR_USER_CANCELED,
                                    BiometricPrompt.ERROR_CANCELED,
                                )
                        ) {
                            view?.let { Snackbar.make(it, errString, Snackbar.LENGTH_LONG).show() }
                        }
                    }
                },
            )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = DataBindingUtil.bind<FragmentLoginBinding>(view)!!
        binding.lifecycleOwner = viewLifecycleOwner
        binding.onFingerprintClick =
            View.OnClickListener {
                val status =
                    BiometricManager.from(requireContext())
                        .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                if (status == BiometricManager.BIOMETRIC_SUCCESS) {
                    prompt.authenticate(
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle(getString(R.string.auth_title))
                            .setSubtitle(getString(R.string.auth_subtitle))
                            .setNegativeButtonText(getString(R.string.cancel))
                            .setAllowedAuthenticators(
                                BiometricManager.Authenticators.BIOMETRIC_STRONG
                            )
                            .build()
                    )
                } else {
                    val message =
                        when (status) {
                            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> R.string.no_enrolled
                            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> R.string.no_sensor
                            else -> R.string.sensor_unavailable
                        }
                    val dialog =
                        MaterialAlertDialogBuilder(requireContext())
                            .setTitle(R.string.auth_title)
                            .setMessage(message)
                            .setNegativeButton(R.string.cancel, null)
                    if (status == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED)
                        dialog.setPositiveButton(R.string.auth_settings) { _, _ ->
                            startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                        }
                    dialog.show()
                }
            }
    }
}
