package com.example.diabates.fragments.loginRegister

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.data.UserConstantsRequest
import com.example.diabates.databinding.FragmentBasicUserInformationBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import com.example.diabates.viewmodels.RecordViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class BasicUserInformationFragment : Fragment(R.layout.fragment_basic_user_information) {
    @Inject
    lateinit var userPreferences: UserPreferences
    private val recordViewModel: RecordViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var binding: FragmentBasicUserInformationBinding
    private var inputMode: Int = 0 // 0 = Manual, 1 = CGM

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentBasicUserInformationBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setUpSmokingHistorySpinner()
        setUpActivityLevelSpinner()

        val savedUserId = userPreferences.getUserId()
        binding.etUserId.text = savedUserId?.let { "$it" } ?: "N/A"

        binding.btnSubmit.setOnClickListener {
            validateAndSubmit()
        }

        observeConstantsStatus()
    }

    private fun observeConstantsStatus() {
        authViewModel.updateConstantsResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnSubmit.startAnimation()
                }
                is Resource.Success -> {
                    binding.btnSubmit.revertAnimation()
                    Toast.makeText(requireContext(), "Successful", Toast.LENGTH_SHORT).show()
                    findNavController().navigate(R.id.action_basicUserInformationFragment_to_loginFragment)
                }
                is Resource.Error -> {
                    binding.btnSubmit.revertAnimation()
                    Toast.makeText(requireContext(), "Error ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun validateAndSubmit() {
        val heightText = binding.etHeight.text.toString()
        val weightText = binding.etWeight.text.toString()

        val height = heightText.toDoubleOrNull()
        val weight = weightText.toDoubleOrNull()

        if (height == null || weight == null || height <= 0.0 || weight <= 0.0) {
            Toast.makeText(requireContext(), "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
            return
        }

        // ✅ Get switch value correctly at submit time
        val inputMode = if (binding.switchInputMode.isChecked) 1 else 0

        val bmi = weight / ((height / 100) * (height / 100))
        val userId = userPreferences.getUserId()

        if (userId != null) {
            runBlocking {
                recordViewModel.getUserById(userId) { user ->
                    user?.let {
                        val updatedUser = it.copy(
                            weight = weight,
                            height = height,
                            bmi = bmi,
                            CGM_or_manual = inputMode // ✅ Now updated correctly
                        )
                        recordViewModel.insertUserData(updatedUser)
                    }
                }
            }

            val token = "Bearer ${userPreferences.getToken()}"
            val smokingHistory = binding.edSmokingHistory.selectedItem.toString()
            val activityLevel = binding.edActvityLevel.selectedItemPosition + 1

            val request = UserConstantsRequest(
                userId, activityLevel, -1, smokingHistory
            )

            authViewModel.updateUserConstants(request, token)
        } else {
            Toast.makeText(requireContext(), "User ID not found. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setUpSmokingHistorySpinner() {
        val smokingHistory = resources.getStringArray(R.array.smokingHistory)
        binding.edSmokingHistory.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, smokingHistory
        )
    }

    private fun setUpActivityLevelSpinner() {
        val activityLevel = resources.getStringArray(R.array.activityLevel)
        binding.edActvityLevel.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, activityLevel
        )
    }
}
