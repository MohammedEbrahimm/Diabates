package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.data.NewRecordRequest
import com.example.diabates.databinding.FragmentDashboardBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import com.example.diabates.viewmodels.RecordViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    @Inject
    lateinit var userPreferences: UserPreferences

    private lateinit var binding: FragmentDashboardBinding
    private val recordViewModel: RecordViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentDashboardBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()

        binding.AnalyzeBtn.setOnClickListener {
            submitRecord()
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_dashboardFragment_to_homeFragment)
        }
    }

    private fun submitRecord() {
        val patientId = userPreferences.getUserId()
        if (patientId != null) {
            recordViewModel.getUserById(patientId) { user ->
                user?.let {
                    val height = it.height
                    val weight = it.weight
                    if (weight != null && height != null) {
                        val bmi = weight / ((height / 100) * (height / 100))
                        val hypertension = binding.edHypertension.text.toString().toIntOrNull() ?: 0
                        val heartDisease = binding.edHeartDisease.text.toString().toIntOrNull() ?: 0
                        val hbA1cLevel = binding.edHbA1cLevel.text.toString().toIntOrNull() ?: 0
                        val bloodGlucoseLevel = binding.edBloodGlucoseLevel.text.toString().toIntOrNull() ?: 0
                        val token = userPreferences.getToken()

                        if (!token.isNullOrEmpty()) {
                            val authToken = "Bearer $token"
                            val request = NewRecordRequest(
                                User_id = patientId,
                                bmi = bmi,
                                HbA1c_level = hbA1cLevel,
                                blood_glucose_level = bloodGlucoseLevel,
                                hypertension = hypertension,
                                heart_disease = heartDisease
                            )
                            authViewModel.createRecord(request, authToken)
                        } else {
                            Log.e("TOKEN_ERROR", "Token is missing!")
                        }
                    } else {
                        Toast.makeText(requireContext(), "Height or Weight missing!", Toast.LENGTH_SHORT).show()
                    }
                } ?: Toast.makeText(requireContext(), "User not found!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "User ID not found!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        authViewModel.recordResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.AnalyzeBtn.startAnimation()
                }

                is Resource.Success -> {
                    binding.AnalyzeBtn.revertAnimation()
                    val data = result.data
                    Log.d("RECORD_RESPONSE", data.toString())
                    Toast.makeText(requireContext(), "Success: ${data?.message}", Toast.LENGTH_LONG).show()

                    val diabetesResult = data?.data?.diabetes
                    if (diabetesResult != null) {
                        showResultDialog(diabetesResult)
                    } else {
                        Toast.makeText(requireContext(), "No prediction result", Toast.LENGTH_SHORT).show()
                    }

                    binding.edHypertension.text.clear()
                    binding.edHeartDisease.text.clear()
                    binding.edHbA1cLevel.text.clear()
                    binding.edBloodGlucoseLevel.text.clear()

                    data?.data?.User_id?.let { userId ->
                        recordViewModel.getUserById(userId) { user ->
                            val h = data.data.HbA1c_level
                            user?.let {
                                val updatedUser = it.copy(
                                    diabetes = diabetesResult,
                                    HbA1c_level = h,
                                    first_time_Record = 1
                                )
                                recordViewModel.insertUserData(updatedUser)
                            }
                        }
                    }
                }

                is Resource.Error -> {
                    binding.AnalyzeBtn.revertAnimation()
                    Log.e("RECORD_RESPONSE", result.message.toString())
                    Toast.makeText(requireContext(), "Error: ${result.message}", Toast.LENGTH_SHORT).show()
                }

                is Resource.Unspecified -> Unit
            }
        }
    }

    private fun showResultDialog(diabetesResult: Int) {
        val builder = AlertDialog.Builder(requireContext())
            .setTitle("Diagnosis Result")

        if (diabetesResult == 1) {
            builder.setMessage("The model predicts that you are diabetic.")
                .setPositiveButton("Detect Type") { dialog, _ ->
                    dialog.dismiss()
                    // TODO: Uncomment and implement navigation
                     findNavController().navigate(R.id.action_dashboardFragment_to_resourcesFragment)
                }
                .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
        } else {
            builder.setMessage("The model predicts that you are not diabetic.")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
        }

        builder.create().show()
    }
}