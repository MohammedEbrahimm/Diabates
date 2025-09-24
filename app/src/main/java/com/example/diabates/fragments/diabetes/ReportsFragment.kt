package com.example.diabates.fragments.diabetes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.diabates.R
import com.example.diabates.databinding.FragmentReportsBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import com.example.diabates.viewmodels.RecordViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.utils.ColorTemplate
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class ReportsFragment : Fragment(R.layout.fragment_reports) {
    @Inject
    lateinit var userPreferences: UserPreferences
    private val recordViewModel: RecordViewModel by viewModels()

    private lateinit var binding: FragmentReportsBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentReportsBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = userPreferences.getUserId()
        if (userId != null) {
            lifecycleScope.launch {
                recordViewModel.getUserById(userId) { user ->
                    user?.let {
                        val choice = it.CGM_or_manual

                        if (choice == 1) {
                            // 1 = CGM
                            findNavController().navigate(R.id.action_reportsFragment_to_CGMFragment)
                        } else {
                            // 0 = Manual
                            findNavController().navigate(R.id.action_reportsFragment_to_manualPredictionFragment)

                        }
                    } ?: run {
                        Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(requireContext(), "User ID not found", Toast.LENGTH_SHORT).show()
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_reportsFragment_to_homeFragment)
        }

    }


    // Function to setup PieChart
//    private fun setupPieChart1(pieChart: PieChart) {
//        val entries = arrayListOf(
//            com.github.mikephil.charting.data.PieEntry(40f, "Risk"),
//            com.github.mikephil.charting.data.PieEntry(10f, "Safe")
//        )
//
//        val dataSet = PieDataSet(entries, "")
//        dataSet.setColors(*ColorTemplate.MATERIAL_COLORS)
//        dataSet.valueTextColor = android.graphics.Color.BLACK
//        dataSet.valueTextSize = 12f
//
//        val pieData = PieData(dataSet)
//        pieChart.data = pieData
//        pieChart.description.isEnabled = true
//        pieChart.description.text = "Result"
//        pieChart.centerText="Coma Probability"
//        pieChart.setHoleColor(android.graphics.Color.WHITE)
//        pieChart.setUsePercentValues(true)
//        pieChart.animateY(1400)
//    }
//    private fun setupPieChart2(pieChart: PieChart){
//        val entries = arrayListOf(
//            com.github.mikephil.charting.data.PieEntry(40f, "High"),
//            com.github.mikephil.charting.data.PieEntry(10f, "Normal")
//        )
//
//        val dataSet = PieDataSet(entries, "")
//        dataSet.setColors(*ColorTemplate.MATERIAL_COLORS)
//        dataSet.valueTextColor = android.graphics.Color.BLACK
//        dataSet.valueTextSize = 12f
//
//        val pieData = PieData(dataSet)
//        pieChart.data = pieData
//        pieChart.description.isEnabled = true
//        pieChart.description.text = "Result"
//        pieChart.centerText="Blood Sugar level"
//        pieChart.setHoleColor(android.graphics.Color.WHITE)
//        pieChart.setUsePercentValues(true)
//        pieChart.animateY(1400)
//    }
//    private fun setupPieChart3(pieChart: PieChart){
//        val entries = arrayListOf(
//            com.github.mikephil.charting.data.PieEntry(20f, "Low"),
//            com.github.mikephil.charting.data.PieEntry(10f, "Normal")
//        )
//
//        val dataSet = PieDataSet(entries, "")
//        dataSet.setColors(*ColorTemplate.MATERIAL_COLORS)
//        dataSet.valueTextColor = android.graphics.Color.BLACK
//        dataSet.valueTextSize = 12f
//
//        val pieData = PieData(dataSet)
//        pieChart.data = pieData
//        pieChart.description.isEnabled = true
//        pieChart.description.text = "Result"
//        pieChart.centerText="Low Blood Sugar"
//        pieChart.setHoleColor(android.graphics.Color.WHITE)
//        pieChart.setUsePercentValues(true)
//        pieChart.animateY(1400)
//    }
    /*private fun setupLineChart(lineChart: LineChart) {
        val entries = arrayListOf(
            Entry(0f, 3f),
            Entry(1f, 4f),
            Entry(2f, 2f),
            Entry(3f, 5f),
            Entry(4f, 1f)
        )

        val lineDataSet = LineDataSet(entries, "Blood Sugar Trends")
        lineDataSet.color = android.graphics.Color.BLUE
        lineDataSet.lineWidth = 2f
        lineDataSet.setCircleColor(android.graphics.Color.RED)
        lineDataSet.circleRadius = 5f
        lineDataSet.valueTextColor = android.graphics.Color.BLACK
        lineDataSet.valueTextSize = 12f

        val lineData = LineData(lineDataSet)
        lineChart.data = lineData
        lineChart.description.isEnabled = false
        lineChart.legend.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.setDragEnabled(true)
        lineChart.setScaleEnabled(true)
        lineChart.animateX(1000)
    }*/



}