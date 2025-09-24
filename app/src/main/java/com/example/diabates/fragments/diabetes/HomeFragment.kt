package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.databinding.FragmentHomeBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.viewmodels.RecordViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment(R.layout.fragment_home) {
    @Inject
    lateinit var userPreferences: UserPreferences
    private val recordViewModel: RecordViewModel by viewModels()

    private lateinit var binding: FragmentHomeBinding
    private var isExpanded1 = false
    private var isExpanded2 = false
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater)
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val userId = userPreferences.getUserId()
        if (userId != -1) {
            // ✅ Use ViewModel to fetch the user data
            if (userId != null) {
                recordViewModel.getUserById(userId) { user ->
                    if (user != null) {
                        binding.helloAmit.text = "Welcome, ${user.name}"
                    } else {
                        binding.helloAmit.text = "Welcome, User"
                    }
                }
            }
        } else {
            binding.helloAmit.text = "Welcome, User"
        }

        toProfileFragment()
        toCheckHealthy()
        toInsulinResistance()
        setupAboutSection()
        toModelOneFragment()
        toModelTwoFragment()
        toDetectTypeFragment()
        toBmi()
        toMealFragment()


    }

    private fun toMealFragment() {
        binding.tvInsulinMeal.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_mealPlanFragment)
        }
        binding.linearMeal.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_mealPlanFragment)

        }
    }

    private fun toBmi() {

        binding.tvInsulinBmi.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_BMIFragment)
        }
        binding.linearBmi.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_BMIFragment)

        }
    }

    private fun toDetectTypeFragment() {
        binding.model3.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_resourcesFragment)
        }
    }

    private fun toModelTwoFragment() {
        binding.model2.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_reportsFragment)
        }
    }

    private fun toModelOneFragment() {
        binding.model1.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_dashboardFragment)
        }
    }

    private fun toInsulinResistance() {
        binding.tvInsulinResistance.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_insulinResistanceFragment)
        }
        binding.linearResistance.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_insulinResistanceFragment)

        }
    }

    private fun toProfileFragment() {
        binding.profileButton.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
        }
    }
    private fun toCheckHealthy() {
        binding.model1.setOnClickListener {
            findNavController().navigate(R.id.dashboardFragment)
        }
    }

    private fun setupAboutSection() {
        binding.about1.setOnClickListener {
            isExpanded1 = !isExpanded1
            binding.about1.maxLines = if (isExpanded1) Int.MAX_VALUE else 3
        }

        binding.about2.setOnClickListener {
            isExpanded2 = !isExpanded2
            binding.about2.maxLines = if (isExpanded2) Int.MAX_VALUE else 3
        }
    }

}