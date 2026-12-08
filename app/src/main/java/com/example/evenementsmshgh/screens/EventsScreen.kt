package com.example.evenementsmshgh.screens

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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.evenementsmshgh.R
import com.example.evenementsmshgh.data.Event
import com.example.evenementsmshgh.viewmodel.EventsViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.remember
import com.example.evenementsmshgh.components.CriteriaDropdown
import com.example.evenementsmshgh.components.EventListItem
import com.example.evenementsmshgh.components.appBarColors
import com.example.evenementsmshgh.firebase.AuthViewModel
import com.example.evenementsmshgh.firebase.UserViewModel
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    navController: NavController,
    viewModel: EventsViewModel,
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    wideLayout: Boolean
) {
    val events by viewModel.events.collectAsState()

    val loading by viewModel.loading.collectAsState()
    val message by viewModel.message.collectAsState()
    val requestCacheKey by viewModel.requestCacheKey.collectAsState()
    val query by viewModel.query.collectAsState()
    val sort by viewModel.sort.collectAsState()

    val profile by userViewModel.profile.collectAsState()
    val profileLoading by userViewModel.loading.collectAsState()
    val profileMessage by userViewModel.message.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val savedProfile = profile

    val currentProfile =
        if (savedProfile != null && savedProfile.uid == currentUser?.uid)
            savedProfile
        else
            null

    val key = if (currentProfile != null)
        viewModel.cacheKey(currentProfile)
    else
        ""

    val visibleEvents = mutableListOf<Event>()

    for (event in events) {
        if (event.cacheKey == key) {
            visibleEvents.add(event)
        }
    }

    val results = searchEvents(visibleEvents, query)
    val sortedEvents = sortEvents(results, sort)

    val currentMessage =
        if (currentProfile != null && requestCacheKey == key && !loading)
            message
        else
            null

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val missingKeyText = stringResource(R.string.missing_api_key)
    val eventsErrorText = stringResource(R.string.events_error)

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

                    IconButton(
                        onClick = {
                            navController.navigate("favorites")
                        }
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = stringResource(R.string.favorites)
                        )
                    }
                },
                colors = appBarColors()
            )
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        floatingActionButton = {
            if (currentProfile != null &&
                !loading &&
                !profileLoading
            ) {
                FloatingActionButton(
                    onClick = {
                        viewModel.refresh(currentProfile) { errorId ->
                            scope.launch(Dispatchers.Main) {
                                val text = if (errorId == R.string.missing_api_key)
                                    missingKeyText
                                else
                                    eventsErrorText

                                snackbarHostState.showSnackbar(text)
                            }
                        }
                    }
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh_events)
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            if (currentProfile == null) {

                if (!profileLoading &&
                    profileMessage == R.string.profile_error
                ) {
                    Text(stringResource(R.string.profile_error))

                    Button(onClick = { userViewModel.loadProfile() }) {
                        Text(stringResource(R.string.retry))
                    }
                } else {
                    Text(stringResource(R.string.loading_profile))
                }

            } else {

                LazyColumn {
                    item {
                        if (wideLayout) {
                            Row(modifier = Modifier.fillMaxWidth()) {

                                Box(
                                    modifier = Modifier
                                        .weight(0.55f)
                                        .padding(end = 8.dp)
                                ) {
                                    EventSearchField(query) {
                                        viewModel.query.value = it
                                    }
                                }

                                Box(
                                    modifier = Modifier.weight(0.45f)
                                ) {
                                    EventSortField(sort) {
                                        viewModel.sort.value = it
                                    }
                                }
                            }

                        } else {
                            EventSearchField(query) {
                                viewModel.query.value = it
                            }

                            EventSortField(sort) {
                                viewModel.sort.value = it
                            }
                        }
                    }

                    item {
                        if (loading) {
                            Text(
                                stringResource(R.string.loading_events),
                                modifier = Modifier.padding(8.dp)
                            )
                        } else if (currentMessage == R.string.no_events) {
                            Text(
                                stringResource(R.string.no_events),
                                modifier = Modifier.padding(8.dp)
                            )
                        } else if (visibleEvents.count() == 0) {
                            Text(
                                stringResource(R.string.refresh_hint),
                                modifier = Modifier.padding(8.dp)
                            )
                        } else if (results.count() == 0) {
                            Text(
                                stringResource(R.string.no_search_results),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    items(items = sortedEvents) { event ->

                        EventListItem(
                            event = event,
                            onClick = {
                                viewModel.selectedEvent.value = event
                                navController.navigate("eventDetails")
                            }
                        )

                        HorizontalDivider()
                    }

                    item {
                        Box(modifier = Modifier.size(88.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EventSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = {
            Text(stringResource(R.string.search_events))
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}

@Composable
fun EventSortField(
    sort: String,
    onSortChange: (String) -> Unit
) {
    val options = listOf(
        "default" to stringResource(R.string.sort_default),
        "date_asc" to stringResource(R.string.sort_date_asc),
        "date_desc" to stringResource(R.string.sort_date_desc),
        "name_asc" to stringResource(R.string.sort_name_asc),
        "name_desc" to stringResource(R.string.sort_name_desc)
    )

    CriteriaDropdown(
        label = stringResource(R.string.sort_by),
        value = sort,
        options = options,
        onValueChange = onSortChange
    )
}

private fun searchEvents(
    events: List<Event>,
    query: String
): List<Event> {
    val keyword = query.trim()
    val results = mutableListOf<Event>()

    for (event in events) {
        if (keyword == "" ||
            event.name.contains(keyword, ignoreCase = true) ||
            event.venue.contains(keyword, ignoreCase = true) ||
            event.city.contains(keyword, ignoreCase = true) ||
            event.category.contains(keyword, ignoreCase = true) ||
            event.genre.contains(keyword, ignoreCase = true)
        ) {
            results.add(event)
        }
    }

    return results
}

private fun sortEvents(
    events: List<Event>,
    sort: String
): List<Event> {
    return when (sort) {
        "date_asc" ->
            events.sortedBy { "${it.date} ${it.time}" }

        "date_desc" ->
            events.sortedByDescending { "${it.date} ${it.time}" }

        "name_asc" ->
            events.sortedBy { it.name.lowercase() }

        "name_desc" ->
            events.sortedByDescending { it.name.lowercase() }

        else -> events
    }
}