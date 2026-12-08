package com.example.evenementsmshgh.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import com.example.evenementsmshgh.viewmodel.EventsViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import coil3.compose.AsyncImage
import com.example.evenementsmshgh.components.appBarColors
import com.example.evenementsmshgh.data.Event
import com.example.evenementsmshgh.firebase.AuthViewModel
import com.example.evenementsmshgh.firebase.UserViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.evenementsmshgh.components.showUndoSnackbar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    navController: NavController,
    viewModel: EventsViewModel,
    userViewModel: UserViewModel,
    authViewModel: AuthViewModel,
    wideLayout: Boolean,
    fromFavorites: Boolean = false
) {
    val event by viewModel.selectedEvent.collectAsState()

    val savedProfile by userViewModel.profile.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val loading by userViewModel.loading.collectAsState()

    val profile = savedProfile

    var favorite: Event? = null

    if (profile != null && profile.uid == currentUser?.uid) {
        for (savedEvent in profile.favorites) {
            if (savedEvent.id == event.id) {
                favorite = savedEvent
            }
        }
    }

    val isFavorite = favorite != null

    val displayedEvent = if (fromFavorites)
        favorite
    else
        event

    val canAccess = profile != null &&
            profile.uid == currentUser?.uid

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val linkError = stringResource(R.string.link_error)

    val addedText = stringResource(R.string.favorite_added)
    val removedText = stringResource(R.string.favorite_removed)
    val errorText = stringResource(R.string.favorites_error)
    val undoLabel = stringResource(R.string.undo)
    val undoneText = stringResource(R.string.change_undone)
    var feedbackPending by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.event_details))
                },
                colors = appBarColors()
            )
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            item {
                Button(onClick = { navController.navigateUp() }) {
                    Text(stringResource(R.string.back))
                }
            }

            if (profile != null &&
                canAccess &&
                displayedEvent != null &&
                displayedEvent.id != "" &&
                (fromFavorites ||
                        displayedEvent.cacheKey == viewModel.cacheKey(profile))
            ) {

                item {
                    Button(
                        onClick = {
                            val userId = profile.uid
                            val add = !isFavorite
                            val oldEvent = favorite ?: displayedEvent
                            feedbackPending = true

                            userViewModel.updateFavorite(
                                userId,
                                displayedEvent,
                                add
                            ) { success ->
                                scope.launch(Dispatchers.Main) {
                                    if (success) {
                                        val text = if (add)
                                            addedText
                                        else
                                            removedText

                                        val undo = showUndoSnackbar(
                                            snackbarHostState,
                                            text,
                                            undoLabel
                                        )

                                        if (undo && userViewModel.auth.currentUser?.uid == userId) {
                                            userViewModel.updateFavorite(
                                                userId,
                                                oldEvent,
                                                !add
                                            ) { restored ->
                                                scope.launch(Dispatchers.Main) {
                                                    snackbarHostState.showSnackbar(
                                                        if (restored) undoneText else errorText
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        snackbarHostState.showSnackbar(errorText)
                                    }

                                    feedbackPending = false
                                }
                            }
                        },
                        enabled = !loading && !feedbackPending,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isFavorite)
                                stringResource(R.string.remove_favorite)
                            else
                                stringResource(R.string.add_favorite)
                        )
                    }
                }

                item {
                    EventDetails(displayedEvent, wideLayout) {
                        try {
                            uriHandler.openUri(displayedEvent.url)
                        } catch (e: Exception) {
                            scope.launch(Dispatchers.Main) {
                                snackbarHostState.showSnackbar(linkError)
                            }
                        }
                    }
                }

            } else {

                item {
                    Text(
                        if (fromFavorites)
                            stringResource(R.string.favorite_not_selected)
                        else
                            stringResource(R.string.event_not_selected)
                    )
                }
            }
        }
    }
}

@Composable
fun EventDetails(
    event: Event,
    wideLayout: Boolean,
    onOpenLink: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (event.name != "")
                event.name
            else
                stringResource(R.string.not_available),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        if (wideLayout) {

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.weight(0.4f)) {
                    EventImage(event)
                }

                Box(modifier = Modifier.weight(0.6f)) {
                    EventInformation(event, onOpenLink)
                }
            }

        } else {
            EventImage(event)
            EventInformation(event, onOpenLink)
        }
    }
}

@Composable
fun EventImage(event: Event) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (event.image != "") {
            AsyncImage(
                model = event.image,
                contentDescription = event.name,
                modifier = Modifier
                    .size(220.dp)
                    .padding(12.dp)
            )
        } else {
            Text(stringResource(R.string.no_image))
        }
    }
}

@Composable
fun EventInformation(
    event: Event,
    onOpenLink: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {

        DetailField(
            stringResource(R.string.event_date),
            event.date
        )

        DetailField(
            stringResource(R.string.event_time),
            event.time
        )

        val status = when (event.status) {
            "onsale" -> stringResource(R.string.status_onsale)
            "offsale" -> stringResource(R.string.status_offsale)
            "canceled" -> stringResource(R.string.status_canceled)
            "postponed" -> stringResource(R.string.status_postponed)
            "rescheduled" -> stringResource(R.string.status_rescheduled)
            else -> event.status
        }

        DetailField(
            stringResource(R.string.event_status),
            status
        )

        DetailField(
            stringResource(R.string.category),
            event.category
        )

        DetailField(
            stringResource(R.string.genre),
            event.genre
        )

        HorizontalDivider()

        DetailField(
            stringResource(R.string.venue),
            event.venue
        )

        DetailField(
            stringResource(R.string.address),
            event.address
        )

        DetailField(
            stringResource(R.string.city),
            event.city
        )

        DetailField(
            stringResource(R.string.country),
            event.country
        )

        HorizontalDivider()

        val min = event.minPrice
        val max = event.maxPrice

        var price = when {
            min != null && max != null ->
                "$min - $max"

            min != null ->
                "${stringResource(R.string.from_price)} $min"

            max != null ->
                "${stringResource(R.string.up_to_price)} $max"

            else -> ""
        }

        if (price != "" && event.currency != "") {
            price = "$price ${event.currency}"
        }

        DetailField(
            stringResource(R.string.price),
            price
        )

        DetailField(
            stringResource(R.string.sale_start),
            event.saleStartDate
        )

        DetailField(
            stringResource(R.string.event_info),
            event.info
        )

        HorizontalDivider()

        if (event.url.startsWith("https://") ||
            event.url.startsWith("http://")
        ) {
            Button(
                onClick = onOpenLink,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.ticketmaster_link))
            }

            Text(
                text = event.url,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable { onOpenLink() }
                    .padding(8.dp)
            )
        } else {
            Text(stringResource(R.string.no_ticket_link))
        }
    }
}

@Composable
fun DetailField(
    label: String,
    value: String
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = if (value != "")
                value
            else
                stringResource(R.string.not_available)
        )
    }
}