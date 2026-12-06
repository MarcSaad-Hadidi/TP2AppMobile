package com.example.evenementsmshgh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.evenementsmshgh.firebase.AuthViewModel
import com.example.evenementsmshgh.firebase.UserViewModel
import com.example.evenementsmshgh.screens.AuthScreen
import com.example.evenementsmshgh.screens.EventsScreen
import com.example.evenementsmshgh.screens.EventDetailsScreen
import com.example.evenementsmshgh.screens.ProfileScreen
import com.example.evenementsmshgh.screens.SearchCriteriaScreen
import com.example.evenementsmshgh.ui.theme.EvenementsMSHGHTheme
import com.example.evenementsmshgh.viewmodel.EventsViewModel
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import com.example.evenementsmshgh.screens.FavoritesScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val windowSizeClass =
                currentWindowAdaptiveInfoV2().windowSizeClass

            val wideLayout =
                windowSizeClass.isWidthAtLeastBreakpoint(600)

            EvenementsMSHGHTheme {
                EventsNav(wideLayout)
            }
        }
    }
}

@Composable
fun EventsNav(wideLayout: Boolean) {
    val authViewModel: AuthViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val currentUser by authViewModel.currentUser.collectAsState()
    val viewModel: EventsViewModel = viewModel()

    LaunchedEffect(currentUser?.uid) {
        viewModel.changeUser(currentUser?.uid ?: "")

        if (currentUser == null ||
            userViewModel.profile.value?.uid != currentUser?.uid
        ) {
            userViewModel.loadProfile()
        }
    }

    if (currentUser == null) {
        AuthScreen(authViewModel, wideLayout)
    } else {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "eventsList"
        ) {
            composable("eventsList") {
                EventsScreen(
                    navController,
                    viewModel,
                    userViewModel,
                    authViewModel,
                    wideLayout
                )
            }

            composable("eventDetails") {
                EventDetailsScreen(
                    navController,
                    viewModel,
                    userViewModel,
                    authViewModel,
                    wideLayout
                )
            }

            composable("searchCriteria") {
                SearchCriteriaScreen(
                    navController,
                    userViewModel,
                    wideLayout
                )
            }

            composable("profile") {
                ProfileScreen(
                    navController,
                    authViewModel,
                    userViewModel,
                    wideLayout
                )
            }

            composable("favorites") {
                FavoritesScreen(
                    navController,
                    viewModel,
                    userViewModel,
                    authViewModel,
                    wideLayout
                )
            }

            composable("favoriteDetails") {
                EventDetailsScreen(
                    navController,
                    viewModel,
                    userViewModel,
                    authViewModel,
                    wideLayout,
                    fromFavorites = true
                )
            }
        }
    }
}