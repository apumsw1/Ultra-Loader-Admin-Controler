package com.ultraloader.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ultraloader.admin.data.api.RetrofitClient
import com.ultraloader.admin.data.repository.UltraLoaderRepository
import com.ultraloader.admin.navigation.AppNavigation
import com.ultraloader.admin.security.SecureStorage
import com.ultraloader.admin.security.SessionManager
import com.ultraloader.admin.theme.UltraLoaderTheme
import com.ultraloader.admin.viewmodel.AdminViewModel
import com.ultraloader.admin.viewmodel.AuthViewModel
import com.ultraloader.admin.viewmodel.SubadminViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val secureStorage = SecureStorage(applicationContext)
        val sessionManager = SessionManager(secureStorage)
        val retrofitClient = RetrofitClient(sessionManager)
        val repository = UltraLoaderRepository(retrofitClient)

        val authViewModel = AuthViewModel(repository, sessionManager)
        val adminViewModel = AdminViewModel(repository)
        val subadminViewModel = SubadminViewModel(repository)

        setContent {
            UltraLoaderTheme {
                AppNavigation(
                    authViewModel = authViewModel,
                    adminViewModel = adminViewModel,
                    subadminViewModel = subadminViewModel
                )
            }
        }
    }
}
