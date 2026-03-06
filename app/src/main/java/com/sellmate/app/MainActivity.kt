package com.sellmate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sellmate.app.data.local.entity.UserEntity
import com.sellmate.app.domain.model.UserRole
import com.sellmate.app.ui.navigation.SellmateNav
import com.sellmate.app.ui.theme.SellmateTheme
import com.sellmate.app.ui.viewmodel.AuthViewModel
import com.sellmate.app.ui.viewmodel.ArticleDetailViewModel
import com.sellmate.app.ui.viewmodel.CatalogViewModel
import com.sellmate.app.ui.viewmodel.LotViewModel
import com.sellmate.app.ui.viewmodel.SellmateViewModelFactory
import com.sellmate.app.ui.viewmodel.SettingsViewModel
import com.sellmate.app.ui.viewmodel.StatsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appContainer = (application as SellmateApp).container

        setContent {
            SellmateTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val factory = SellmateViewModelFactory(appContainer.repository)
                    val authViewModel: AuthViewModel = viewModel(factory = factory)
                    val catalogViewModel: CatalogViewModel = viewModel(factory = factory)
                    val articleDetailViewModel: ArticleDetailViewModel = viewModel(factory = factory)
                    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
                    val statsViewModel: StatsViewModel = viewModel(factory = factory)
                    val lotViewModel: LotViewModel = viewModel(factory = factory)

                    val isBootstrapped by authViewModel.isBootstrapped.collectAsStateWithLifecycle()
                    val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
                    val authError by authViewModel.error.collectAsStateWithLifecycle()

                    LaunchedEffect(Unit) {
                        authViewModel.bootstrap()
                    }

                    if (!isBootstrapped) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (authError == null) {
                                Text(if (isLoading) "Initialisation locale..." else "Préparation...")
                            } else {
                                androidx.compose.foundation.layout.Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = authError ?: "Erreur d'initialisation",
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                    Button(
                                        onClick = { authViewModel.bootstrap() },
                                        modifier = Modifier.padding(top = 10.dp)
                                    ) {
                                        Text("Réessayer")
                                    }
                                }
                            }
                        }
                    } else {
                        SellmateNav(
                            currentUser = localSessionAdmin(),
                            catalogViewModel = catalogViewModel,
                            articleDetailViewModel = articleDetailViewModel,
                            settingsViewModel = settingsViewModel,
                            statsViewModel = statsViewModel,
                            lotViewModel = lotViewModel
                        )
                    }
                }
            }
        }
    }
}

private fun localSessionAdmin(): UserEntity {
    return UserEntity(
        id = -1L,
        email = "session.locale@sellmate.local",
        passwordHash = "",
        passwordSalt = "",
        role = UserRole.ADMIN,
        createdAtEpochMs = 0L,
        isActive = true
    )
}
