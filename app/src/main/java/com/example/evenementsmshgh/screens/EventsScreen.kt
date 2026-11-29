package com.example.evenementsmshgh.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.evenementsmshgh.R
import com.example.evenementsmshgh.data.Event
import com.example.evenementsmshgh.viewmodel.EventsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    navController: NavController,
    viewModel: EventsViewModel
) {
    val events by viewModel.events.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.events))
                },
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate("profile")
                        }
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = stringResource(R.string.profile)
                        )
                    }

                    IconButton(
                        onClick = {
                            navController.navigate("searchCriteria")
                        }
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.search_criteria)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Button(
                onClick = {
                    val event = Event(
                        id = "1",
                        name = "Jazz Festival",
                        date = "2026-12-15",
                        venue = "Centre Bell",
                        city = "Montréal"
                    )
                    viewModel.add(event)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.test_event))
            }

            LazyColumn {
                items(items = events) { event ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectedEvent.value = event
                                navController.navigate("eventDetails")
                            }
                            .padding(12.dp)
                    ) {
                        Text(
                            text = event.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )

                        Text(text = event.date)

                        Text(text = "${event.venue}, ${event.city}")
                    }

                    HorizontalDivider()
                }
            }
        }
    }
}