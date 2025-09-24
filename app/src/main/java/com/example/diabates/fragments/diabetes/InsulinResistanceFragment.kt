package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.databinding.FragmentResultBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class InsulinResistanceFragment: Fragment(R.layout.fragment_result){
     private lateinit var binding: FragmentResultBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentResultBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
         calculateInsulinResistance()
          infoAbout()

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_insulinResistanceFragment_to_homeFragment)
        }
    }
    private fun infoAbout() {
        // Show info for fasting glucose
        binding.glucoseInfoIcon.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("What is Fasting Glucose?")
                .setMessage("Fasting glucose is your blood sugar level after not eating for at least 8 hours. This value can be obtained from a blood test.")
                .setPositiveButton("Got it") { dialog, _ -> dialog.dismiss() }.show()
        }

        // Show info for fasting insulin
        binding.insulinInfoIcon.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle("What is Fasting Insulin?")
                .setMessage("Fasting insulin is the amount of insulin in your blood after fasting for 8 hours. This value is typically included in a lab report.")
                .setPositiveButton("Got it") { dialog, _ -> dialog.dismiss() }.show()
        }
    }

    private fun calculateInsulinResistance() {
        binding.submitButton.setOnClickListener {
            // Get user inputs
            val fastingGlucose = binding.fastingGlucoseInput.text.toString().toDoubleOrNull()
            val fastingInsulin = binding.fastingInsulinInput.text.toString().toDoubleOrNull()

            if (fastingGlucose != null && fastingInsulin != null) {
                // Calculate HOMA-IR (Insulin Resistance)
                val insulinResistance = (fastingGlucose * fastingInsulin) / 22.5

                // Interpret the risk level
                val riskLevel = when {
                    insulinResistance < 1.0 -> "Low Risk: Good insulin sensitivity."
                    insulinResistance in 1.0..2.9 -> "Moderate Risk: Normal insulin resistance."
                    insulinResistance >= 3.0 -> "High Risk: Possible insulin resistance. Seek advice."
                    else -> "Unable to determine risk."
                }

                // Display the result
                val resultText = "Insulin Resistance: %.2f\n$riskLevel".format(insulinResistance)
                binding.resultTextView.text = resultText // Show result in a TextView
                binding.fastingInsulinInput.text.clear()
                binding.fastingGlucoseInput.text.clear()
            } else {
                Toast.makeText(
                    context,
                    "Please enter valid values for fasting glucose and insulin.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            showResultDialog(true)
        }



    }
    private fun showResultDialog(isDiabetic: Boolean) {
        val builder = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Prediction Result")
            .setMessage(
                if (isDiabetic) {
                    "You may have Diabetes.\nPlease proceed to identify the type."
                } else {
                    "You are not diabetic based on the current data."
                }
            )
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }

        if (isDiabetic) {
            builder.setNeutralButton("Detect Type") { _, _ ->
                findNavController().navigate(R.id.action_insulinResistanceFragment_to_resourcesFragment)
            }
        }

        builder.show()
    }

}
