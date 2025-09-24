package com.example.diabates.fragments.diabetes

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.diabates.R
import com.example.diabates.activities.DiabetesActivity
import com.example.diabates.activities.LoginRegisterActivity
import com.example.diabates.data.UserProfileResponse
import com.example.diabates.databinding.FragmentProfileBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.activity.addCallback
import androidx.navigation.fragment.findNavController

@AndroidEntryPoint
class ProfileFragment : Fragment(R.layout.fragment_profile) {
    @Inject
    lateinit var userPreferences: UserPreferences
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var binding: FragmentProfileBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load profile info
        getUserProfile()

        // Observe result
        observeProfile()

        // Logout button click
        binding.btnLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun performLogout() {
        // Clear saved preferences
        userPreferences.clear()

        Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()

        // Navigate to Login screen (example)
        Intent(requireActivity(), LoginRegisterActivity::class.java).also { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_profileFragment_to_homeFragment)
        }
    }

    private fun observeProfile() {

        authViewModel.userProfileResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressLoadingChart.visibility = View.VISIBLE

                }

                is Resource.Success -> {
                    val profile = result.data
                    if (profile != null) {
                        displayProfile(profile)
                    }
                    binding.progressLoadingChart.visibility = View.GONE

                }

                is Resource.Error -> {
                    Toast.makeText(
                        requireContext(),
                        "Error loading profile: ${result.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.progressLoadingChart.visibility = View.GONE

                }

                else -> {
                    binding.progressLoadingChart.visibility = View.GONE

                }
            }
        }
    }

    private fun displayProfile(profile: UserProfileResponse) {
        // Example fields mapping:
        binding.etFullName.setText("${profile.name} ${profile.lastname}")
        binding.etEmail.setText(profile.email)
        binding.etPhone.setText(profile.phone)
        binding.etGender.setText(profile.gender)
        binding.etBirthday.setText(profile.birthday)
        binding.etActivityLevel.setText("Level ${profile.activity_level}")
        binding.etSmokingHistory.setText(profile.smoking_history)
        binding.etDiabetes.setText(if (profile.diabetes == 1) "Yes" else "No")
        binding.etDiabetesType.setText(profile.DiabetesType)

    }

    private fun getUserProfile() {
        val token = userPreferences.getToken()
        if (!token.isNullOrEmpty()) {
            val authToken = "Bearer $token"
            authViewModel.getUserProfile(authToken)
        } else {
            Toast.makeText(requireContext(), "Token not found", Toast.LENGTH_SHORT).show()
        }
    }


}