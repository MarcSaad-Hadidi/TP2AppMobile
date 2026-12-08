package com.example.evenementsmshgh.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.evenementsmshgh.R
import com.example.evenementsmshgh.components.EventListItem
import com.example.evenementsmshgh.components.appBarColors
import com.example.evenementsmshgh.firebase.AuthViewModel
import com.example.evenementsmshgh.firebase.UserViewModel
import com.example.evenementsmshgh.viewmodel.EventsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    viewModel: EventsViewModel,
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    wideLayout: Boolean
) {
    val savedProfile by userViewModel.profile.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val loading by userViewModel.loading.collectAsState()

    val profile = savedProfile

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.favorites))
                },
                colors = appBarColors()
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(
                    horizontal = if (wideLayout) 32.dp else 16.dp
                )
        ) {

            Button(onClick = { navController.navigateUp() }) {
                Text(stringResource(R.string.back))
            }

            if (profile != null && profile.uid == currentUser?.uid) {

                if (profile.favorites.count() == 0) {
                    Text(stringResource(R.string.no_favorites))
                }

                LazyColumn {
                    items(items = profile.favorites) { event ->

                        EventListItem(
                            event = event,
                            onClick = {
                                viewModel.selectedEvent.value = event
                                navController.navigate("favoriteDetails")
                            }
                        )

                        HorizontalDivider()
                    }
                }

            } else if (loading) {
                Text(stringResource(R.string.loading_profile))
            } else {
                Text(stringResource(R.string.profile_error))

                Button(onClick = { userViewModel.loadProfile() }) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}