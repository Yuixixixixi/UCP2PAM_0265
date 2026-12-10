package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.TernakRepository
import com.example.ternakku.ui.navigation.AppNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.ui.viewmodel.TernakViewModel
import com.example.ternakku.ui.viewmodel.TernakViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.create(tokenManager)
        val repository = TernakRepository(apiService, tokenManager)

        setContent {
            TernakKUTheme {
                val vm: TernakViewModel = viewModel(factory = TernakViewModelFactory(repository))
                AppNavGraph(viewModel = vm)
            }
        }
    }
}