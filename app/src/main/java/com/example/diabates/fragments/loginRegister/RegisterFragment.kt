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
import com.example.diabates.databinding.FragmentRegisterBinding
import com.example.diabates.room.BasicUserInformation
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import com.example.diabates.viewmodels.RecordViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class RegisterFragment : Fragment() {
    @Inject
    lateinit var userPreferences: UserPreferences
    private lateinit var binding: FragmentRegisterBinding
    private val recordViewModel: RecordViewModel by viewModels()
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvHaveAccount.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }

        binding.buttonRegisterRegister.setOnClickListener {
            registerUser()
        }

        observeRegisterState()// Setup the Gender Spinner
        setUpGenderSpinner()

    }

    private fun registerUser() {
        val name = binding.edFirstNameRegister.text.toString().trim()
        val email = binding.edEmailRegister.text.toString().trim()
        val password = binding.edPasswordRegister.text.toString().trim()
        val birthday = binding.edBirthdayRegister.text.toString().trim()
        val phone = binding.edPhoneRegister.text.toString().trim()
        val gender = binding.spinnerGender.selectedItem.toString()
        val lastName = binding.edLastNameRegister.text.toString().trim()

        if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty() && birthday.isNotEmpty() && phone.isNotEmpty()) {
            viewModel.registerUser(
                name,
                lastName,
                email,
                password,
                birthday,
                phone,
                gender
            )
        } else {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateAgeUsingCalendar(dobString: String): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dob = sdf.parse(dobString) ?: return 0

            val dobCalendar = Calendar.getInstance()
            dobCalendar.time = dob

            val today = Calendar.getInstance()

            var age = today.get(Calendar.YEAR) - dobCalendar.get(Calendar.YEAR)

            if (today.get(Calendar.DAY_OF_YEAR) < dobCalendar.get(Calendar.DAY_OF_YEAR)) {
                age--
            }

            age
        } catch (e: Exception) {
            0
        }
    }

    private fun observeRegisterState() {
        viewModel.registerState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.buttonRegisterRegister.startAnimation()

                is Resource.Success -> {
                    binding.buttonRegisterRegister.revertAnimation()

                    Toast.makeText(
                        requireContext(),
                        result.data?.user?.name ?: "Registered successfully!",
                        Toast.LENGTH_SHORT
                    ).show()



                    // Extract patient_id from EditText
                    val patientIdInput = result.data?.user?.id.toString().trim()
                    val patientId = patientIdInput.toIntOrNull() ?: 0

                    val userId = patientId
                    userId.let { userPreferences.saveUserId(userId) }


                    val name = result.data?.user?.name
                    val lastName = result.data?.user?.lastname
                    val phone = result.data?.user?.phone
                    val age = result.data?.user?.birthday?.let { calculateAgeUsingCalendar(it) }
                    val email = result.data?.user?.email
                    val gender = result.data?.user?.gender
                    val token = result.data?.token
                    token?.let {
                        userPreferences.saveToken(token)

                    }

                    // Create and store local user info
                    val basicUserInformation = lastName?.let {
                        BasicUserInformation(
                            patient_id= userId,
                            name =  name,
                            phone = phone,
                            gmail=  email,
                            gender= gender ,
                            age = age,
                            height = null,
                            weight = null,
                            lastname = it,
                            bmi = 0.0,
                            activity_level = null,
                            diabetes = null ,
                            HbA1c_level= null,
                            smoking_history = null,
                            first_time_Record = null,
                            modelTwoResult = null,
                            DiabetesType = null,
                            token = token,
                            CGM_or_manual = null
                        )
                    }

                    runBlocking {
                        if (basicUserInformation != null) {
                            recordViewModel.insertUserData(basicUserInformation)
                        }
                    }

                    // Clear fields
                    binding.edFirstNameRegister.text.clear()
                    binding.edBirthdayRegister.text.clear()
                    binding.edEmailRegister.text.clear()
                    binding.edPasswordRegister.text.clear()
                    binding.edPhoneRegister.text.clear()

                    // Navigate to basic info fragment
                    findNavController().navigate(R.id.action_registerFragment_to_basicUserInformationFragment)
                }

                is Resource.Error -> {
                    binding.buttonRegisterRegister.revertAnimation()
                    Toast.makeText(
                        requireContext(),
                        result.message ?: "Registration failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                else -> Unit
            }
        }
    }


    // Set up the Gender Spinner with predefined values
    private fun setUpGenderSpinner() {
        val genderArray = resources.getStringArray(R.array.gender)
        binding.spinnerGender.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, genderArray
        )
    }
}