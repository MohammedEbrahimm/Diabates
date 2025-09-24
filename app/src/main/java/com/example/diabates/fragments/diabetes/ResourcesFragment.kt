package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.activity.addCallback
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.data.TypeRequest
import com.example.diabates.databinding.FragmentResourcesBinding
import com.example.diabates.room.BasicUserInformation
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import com.example.diabates.viewmodels.RecordViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ResourcesFragment : Fragment(R.layout.fragment_resources) {
    @Inject
    lateinit var userPreferences: UserPreferences
    private val recordViewModel: RecordViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private var loadedUser: BasicUserInformation? = null
    private lateinit var binding: FragmentResourcesBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentResourcesBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // calculateInsulinResistance()
        // infoAbout()
        // checki()
        val userId = userPreferences.getUserId()
        if (userId != null) {
            recordViewModel.getUserById(userId) { user ->
                if (user != null) {
                    loadedUser = user

                    if (user.first_time_Record != 0) {
                        binding.edBmi.visibility = View.GONE
                        binding.edHbA1c.visibility = View.GONE
                        binding.labelBmi.visibility = View.GONE
                        binding.labelHbA1c.visibility = View.GONE
                    }

                    if (user.gender?.lowercase() == "male") {
                        binding.switchPregnant.visibility = View.GONE
                    }

                    binding.btnSubmitDiabetesType.setOnClickListener {
                        submitValues(user)
                    }
                } else {
                    Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                }
            }
        }

        observeResult()

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_resourcesFragment_to_homeFragment)
        }


    }

    private fun observeResult() {
        authViewModel.typeResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                   binding.btnSubmitDiabetesType.startAnimation()
                }
                is Resource.Success -> {
                    binding.btnSubmitDiabetesType.revertAnimation()
                    val type = result.data?.data ?: "Unknown"
                    showResultDialog(type)
                    Toast.makeText(requireContext(), "Success: ${result.data?.message}", Toast.LENGTH_LONG).show()

                    binding.edBmi.text.clear()
                    binding.edHoma.text.clear()
                    binding.edGlucose.text.clear()
                    binding.edCPeptide.text.clear()
                    binding.edInsulin.text.clear()
                    binding.edHbA1c.text.clear()
                    binding.switchGad.isChecked = false
                    binding.switchFamilyHistory.isChecked = false
                    binding.switchPregnant.isChecked = false


                }

                is Resource.Error -> {
                    binding.btnSubmitDiabetesType.revertAnimation()
                    Log.e("RECORD_RESPONSE", "Error: ${result.message}")
                    Toast.makeText(requireContext(), "Error: ${result.message}", Toast.LENGTH_SHORT).show()
                }

                is Resource.Unspecified -> Unit
            }
        }
    }

    private fun submitValues(user: BasicUserInformation) {
        val userId = userPreferences.getUserId()
        if (userId != null) {
            viewLifecycleOwner.lifecycleScope.launch{

                recordViewModel.getUserById(userId) { user ->
                    if (user != null) {
                        val insulin = binding.edInsulin.text.toString().toIntOrNull() ?: 0
                        val glucose = binding.edGlucose.text.toString().toIntOrNull() ?: 0
                        val homaIr = binding.edHoma.text.toString().toIntOrNull() ?: 0
                        val cPeptide = binding.edCPeptide.text.toString().toIntOrNull() ?: 0
                        val familyHistory = binding.switchFamilyHistory.isChecked
                        val pregnant = binding.switchPregnant.isChecked
                        val gadAntibodies = binding.switchGad.isChecked

                        val hba1c = if (user.first_time_Record != 0) user.HbA1c_level
                        else binding.edHbA1c.text.toString().toIntOrNull()


                        val bmi = if (user.first_time_Record != 0 ) user.bmi
                        else binding.edBmi.text.toString().toDoubleOrNull()

                        if (hba1c == null || bmi == null) {
                            Toast.makeText(requireContext(), "Please enter valid HbA1c and BMI", Toast.LENGTH_SHORT).show()
                            return@getUserById
                        }
                        val request = user.patient_id?.let {
                            TypeRequest(
                                User_id = it,
                                insulin = insulin,
                                glucose = glucose,
                                hba1c = hba1c,
                                bmi = bmi,
                                homa_ir = homaIr,
                                family_history = familyHistory,
                                pregnant = pregnant,
                                c_peptide = cPeptide,
                                gad_antibodies = gadAntibodies
                            )

                        }
                        val token = "Bearer ${userPreferences.getToken()}"
                        if (request != null) {
                            authViewModel.diabetesType(request, token)
                        }

                        if (hba1c != null && bmi != null){
                            val request = TypeRequest(
                                User_id = userId,
                                insulin = insulin,
                                glucose = glucose,
                                hba1c = hba1c,
                                bmi = bmi,
                                homa_ir = homaIr,
                                family_history = familyHistory,
                                pregnant = pregnant,
                                c_peptide = cPeptide,
                                gad_antibodies = gadAntibodies
                            )
                            val token = "Bearer ${userPreferences.getToken()}"
                            authViewModel.diabetesType(request, token)
                        }


                    } else {
                        Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                    }



                }
            }
        }

    }
    private fun showResultDialog(type: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Diabetes Type Result")
            .setMessage("The system predicts your diabetes type is: $type")
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()

    }

}

