package com.example.diabates.activities

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.AttributeSet
import android.view.View
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.diabates.R
import com.example.diabates.databinding.ActivityDiabetesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DiabetesActivity : AppCompatActivity() {
    val binding by lazy {
        ActivityDiabetesBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupNavControllerWithBottomNavigation()
    }

    private fun setupNavControllerWithBottomNavigation() {
        val navController = findNavController(R.id.shoppingHostFragment)
        binding.bottomNavigation.setupWithNavController(navController)
    }

    override fun onCreateView(name: String, context: Context, attrs: AttributeSet): View? {
        return super.onCreateView(name, context, attrs)
    }

}