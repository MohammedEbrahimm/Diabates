package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.diabates.R
import com.example.diabates.data.DayMealPlanResponse
import com.example.diabates.databinding.FragmentMealPlanBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.activity.addCallback
import androidx.navigation.fragment.findNavController
@AndroidEntryPoint
class MealPlanFragment : Fragment(R.layout.fragment_meal_plan) {

    private lateinit var binding: FragmentMealPlanBinding
    private val viewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var userPreferences: UserPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentMealPlanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val token = userPreferences.getToken()
        if (!token.isNullOrEmpty()) {
            viewModel.getWeeklyMealPlan("Bearer $token")
        }

        observeViewModel()

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_mealPlanFragment_to_homeFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.mealPlanResponse.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressLoadingMeal.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    val days = result.data
                    days?.let {
                        populateMealPlanUI(it)
                    }
                    binding.progressLoadingMeal.visibility = View.GONE

                }
                is Resource.Error -> {
                    binding.progressLoadingMeal.visibility = View.GONE
                    Toast.makeText(requireContext(), result.message ?: "Error", Toast.LENGTH_SHORT).show()
                }
                else -> Unit
            }
        }
    }

    private fun populateMealPlanUI(data: Map<String, DayMealPlanResponse>) {

        val inflater = LayoutInflater.from(requireContext())
        binding.mealContainer.removeAllViews()

        for ((day, plan) in data) {
            // Day Header
            val dayHeader = TextView(requireContext()).apply {
                text = "📅 $day - Total Calories: ${plan.total_calories}"
                setTextAppearance(android.R.style.TextAppearance_Material_Medium)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.darkBlueText))
                setPadding(0, 16, 0, 8)
            }
            binding.mealContainer.addView(dayHeader)

            // Add CardView for each meal
            for ((time, meal) in plan.meals) {
                val mealCard = inflater.inflate(R.layout.meal_item, binding.mealContainer, false)
                mealCard.findViewById<TextView>(R.id.tvMealTime).text = "🍽 $time"
                mealCard.findViewById<TextView>(R.id.tvMealName).text = meal.Meal_name.trim()
                mealCard.findViewById<TextView>(R.id.tvCalories).text = "🔥 Calories: ${meal.calories}"
                binding.mealContainer.addView(mealCard)
            }
        }
    }
}
