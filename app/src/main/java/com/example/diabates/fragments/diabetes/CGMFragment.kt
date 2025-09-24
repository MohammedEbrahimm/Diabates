package com.example.diabates.fragments.diabetes
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.diabates.R
import androidx.navigation.fragment.findNavController
import com.example.diabates.databinding.FragmentCGMBinding
import com.example.diabates.room.UserPreferences
import com.example.diabates.utill.Resource
import com.example.diabates.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class CGMFragment : Fragment() {
    @Inject
    lateinit var userPreferences: UserPreferences
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var binding: FragmentCGMBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentCGMBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val token = userPreferences.getToken()
        if (!token.isNullOrEmpty()) {
            authViewModel.fetchCGMData("Bearer $token")
        }
        observeResult()
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            findNavController().navigate(R.id.action_CGMFragment_to_homeFragment)
        }
        binding.tvUseManual.setOnClickListener {
            findNavController().navigate(R.id.action_CGMFragment_to_manualPredictionFragment)

        }
    }

    private fun observeResult() {
        authViewModel.cgmResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressLoadingChart.visibility = View.VISIBLE
                }

                is Resource.Success -> {
                    binding.progressLoadingChart.visibility = View.GONE
                    result.data?.let { data ->
                        binding.tvCurrentGlucose.text = "Current Glucose: ${data.current_glucose}"
                        binding.tvPredictedGlucose.text = "Predicted Glucose: ${data.predicted_glucose}"
                        binding.tvTrend.text = "Trend: ${data.trend}"
                        binding.tvSuggestedAction.text = "Suggested Action: ${data.suggested_action}"
                        displayBase64Image(data.plot_image)
                    }
                }

                is Resource.Error -> {
                    binding.progressLoadingChart.visibility = View.GONE
                    Toast.makeText(context, result.message ?: "Error", Toast.LENGTH_SHORT).show()
                }

                else -> Unit
            }
        }
    }

    private fun displayBase64Image(base64Image: String) {
        binding.progressLoadingChart.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val base64Data = base64Image.substringAfter("base64,")
                val bitmap = withContext(Dispatchers.IO) {
                    val imageBytes = Base64.decode(base64Data, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                }
                binding.cgmLineChartImage.setImageBitmap(bitmap)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error loading chart image", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            } finally {
                binding.progressLoadingChart.visibility = View.GONE
            }
        }
    }
}