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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EvenementsMSHGHTheme {
                EventsNav()
            }
        }
    }
}

@Composable
fun EventsNav() {
    val authViewModel: AuthViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val currentUser by authViewModel.currentUser.collectAsState()

    LaunchedEffect(currentUser?.uid) {
        userViewModel.loadProfile()
    }

    if (currentUser == null) {
        AuthScreen(authViewModel)
    } else {
        val viewModel: EventsViewModel = viewModel()
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = "eventsList"
        ) {
            composable("eventsList") {
                EventsScreen(navController, viewModel)
            }

            composable("eventDetails") {
                EventDetailsScreen(navController, viewModel)
            }

            composable("searchCriteria") {
                SearchCriteriaScreen(navController, userViewModel)
            }

            composable("profile") {
                ProfileScreen(
                    navController,
                    authViewModel,
                    userViewModel
                )
            }
        }
    }
}