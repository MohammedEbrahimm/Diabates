package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.navigation.fragment.findNavController
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.diabates.R
import com.example.diabates.data.ManualMealInput
import com.example.diabates.databinding.FragmentManualInputBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ManualPredictionFragment : Fragment(R.layout.fragment_manual_input) {

    private lateinit var binding: FragmentManualInputBinding
    private val authViewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentManualInputBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnSubmitManual.setOnClickListener {
            predictManualRisk()
        }

        observePredictionResult()
        setupInfoDialogs()

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_manualPredictionFragment_to_homeFragment)
        }
        binding.tvUseCGM.setOnClickListener {
            findNavController().navigate(R.id.action_manualPredictionFragment_to_CGMFragment)

        }
    }

    private fun predictManualRisk() {
        val glucose = binding.etPreGlucose.text.toString().toFloatOrNull()
        val carbs = binding.etCarbs.text.toString().toFloatOrNull()
        val insulin = binding.etInsulinUnits.text.toString().toFloatOrNull()
        val activity = binding.etActivityMinutes.text.toString().toIntOrNull()
        val sleep = binding.etSleepHours.text.toString().toFloatOrNull()

        if (glucose == null || carbs == null || insulin == null || activity == null || sleep == null) {
            Toast.makeText(requireContext(), "Please enter valid values", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = userPreferences.getUserId()
        if (userId != null) {
            val request = ManualMealInput(
                userId = userId,
                pre_glucose = glucose,
                carbs_grams = carbs,
                insulin_units = insulin,
                activity_minutes_prev_hour = activity,
                sleep_hours_prev_night = sleep
            )

            val token = userPreferences.getToken()
            if (!token.isNullOrEmpty()) {
                binding.btnSubmitManual.startAnimation()
                authViewModel.predictManualRisk(request, "Bearer $token")
            }
        }
    }

    private fun observePredictionResult() {
        authViewModel.manualRiskResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    binding.btnSubmitManual.revertAnimation()
                    result.data?.risk?.let { showRiskDialog(it) }
                    binding.etCarbs.text.clear()
                    binding.etInsulinUnits.text.clear()
                    binding.etPreGlucose.text.clear()
                    binding.etActivityMinutes.text.clear()
                    binding.etSleepHours.text.clear()
                }
                is Resource.Error -> {
                    binding.btnSubmitManual.revertAnimation()
                    Toast.makeText(requireContext(), "Error: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> Unit
            }
        }
    }

    private fun showRiskDialog(risk: String) {
        val message = when (risk.lowercase()) {
            "low", "low (failsafe)" -> "Your risk is LOW. Consider monitoring regularly and consuming carbs if needed."
            "normal" -> "Your glucose level is NORMAL. Keep up the good work!"
            "high" -> "Your glucose level is HIGH. Please consult with your doctor if this persists."
            "coma" -> "CRITICAL: Coma risk detected. Seek medical help immediately!"
            else -> "Unexpected result. Please try again."
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Prediction Result")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun setupInfoDialogs() {
        binding.infoGlucose.setOnClickListener {
            showInfo("Pre-meal Glucose", "Enter your blood sugar level before eating (40 - 400 mg/dL).")
        }

        binding.infoCarbs.setOnClickListener {
            showInfo("Carbohydrates", "Enter how many grams of carbohydrates you consumed (0 - 250g).")
        }

        binding.infoInsulin.setOnClickListener {
            showInfo("Insulin Units", "Enter the number of insulin units taken (0 - 30 units).")
        }

        binding.infoActivity.setOnClickListener {
            showInfo("Physical Activity", "Enter how many minutes of activity you had in the last hour (0 - 180 mins).")
        }

        binding.infoSleep.setOnClickListener {
            showInfo("Sleep Hours", "Enter how many hours you slept last night (3 - 10 hours).")
        }
    }

    private fun showInfo(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}