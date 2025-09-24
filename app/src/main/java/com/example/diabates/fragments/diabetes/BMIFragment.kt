package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.databinding.FragmentBmiBinding

class BMIFragment : Fragment(R.layout.fragment_bmi) {

    private var _binding: FragmentBmiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBmiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupInfoIcons()

        binding.submitButton.setOnClickListener {
            calculateBMI()
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_BMIFragment_to_homeFragment)
        }

    }

    private fun calculateBMI() {
        val weightText = binding.fastingGlucoseInput.text.toString()
        val heightText = binding.fastingInsulinInput.text.toString()

        val weight = weightText.toDoubleOrNull()
        val height = heightText.toDoubleOrNull()

        if (weight != null && height != null && height > 0) {
            val bmi = weight / ((height / 100) * (height / 100))

            val riskLevel = when {
                bmi < 18.5 -> "Underweight"
                bmi in 18.5..24.9 -> "Normal weight"
                bmi in 25.0..29.9 -> "Overweight"
                bmi >= 30.0 -> "Obesity"
                else -> "Unknown"
            }

            val resultText = "BMI: %.2f\nRisk Level: %s".format(bmi, riskLevel)
            binding.resultTextView.text = resultText
        } else {
            Toast.makeText(requireContext(), "Please enter valid values for weight and height", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupInfoIcons() {
        binding.glucoseInfoIcon.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Weight (kg)")
                .setMessage("Please enter your current weight in kilograms (kg).")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        binding.insulinInfoIcon.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Height (cm)")
                .setMessage("Please enter your height in centimeters (cm).")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
