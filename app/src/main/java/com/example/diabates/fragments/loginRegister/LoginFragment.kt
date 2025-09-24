package com.example.diabates.fragments.loginRegister

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.activities.DiabetesActivity
import com.example.diabates.databinding.FragmentLoginBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import com.example.diabates.viewmodels.RecordViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment(R.layout.fragment_login) {
    private lateinit var binding: FragmentLoginBinding
    private val viewModel by viewModels<AuthViewModel>()
    private val recordViewModel: RecordViewModel by viewModels()

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvDontHaveAccount.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.buttonLoginLogin.setOnClickListener {
            loginUser()
        }

        observeLoginState()
    }

    private fun observeLoginState() {
        lifecycleScope.launchWhenStarted {
            viewModel.loginState.collect { resource ->
                when (resource) {
                    is Resource.Loading -> binding.buttonLoginLogin.startAnimation()
                    is Resource.Success -> {
                        binding.buttonLoginLogin.revertAnimation()
                        Toast.makeText(requireContext(), "Login Successful!", Toast.LENGTH_SHORT)
                            .show()
                        resource.data?.user?.let { userRespose ->
                            val userId = userRespose.id
                            if (userId != null) {
                                // Update userRespose data if User ID is available
                                runBlocking {
                                    recordViewModel.getUserById(userId) { user ->
                                        user?.let {
                                            val updatedUser = it.copy(
                                                activity_level = userRespose.activity_level,
                                                diabetes = userRespose.diabetes,
                                                smoking_history = userRespose.smoking_history,
                                                first_time_Record = userRespose.first_time_Record,
                                                DiabetesType = userRespose.DiabetesType
                                            )
                                            recordViewModel.insertUserData(updatedUser)
                                        }
                                    }
                                }
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "User ID not found. Please try again.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        }
                        val token = resource.data?.token
                        if (!token.isNullOrEmpty()) {
                            userPreferences.saveToken(token)
                            Log.d("TOKEN_DEBUG", "Token saved: $token")
                        } else {
                            Log.e("TOKEN_ERROR", "Token is null or empty!")
                        }
                        resource.data?.user?.id?.let { userPreferences.saveUserId(it) }
                        Intent(requireActivity(), DiabetesActivity::class.java).also { intent ->
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        }
                    }

                    is Resource.Error -> {
                        binding.buttonLoginLogin.revertAnimation()
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT)
                            .show()

                    }

                    is Resource.Unspecified -> Unit
                }
            }
        }
    }

    private fun loginUser() {
        val email = binding.edEmailLogin.text.toString().trim()
        val password = binding.edPasswordLogin.text.toString().trim()

        if (email.isEmpty()) {
            binding.edEmailLogin.apply {
                requestFocus()
                error = "Email cannot be empty"
            }
        } else if (password.isEmpty()) {
            binding.edPasswordLogin.apply {
                requestFocus()
                error = "Enter the password"
            }
        } else {
            viewModel.loginUser(email, password)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater)
        return binding.root
    }
}
