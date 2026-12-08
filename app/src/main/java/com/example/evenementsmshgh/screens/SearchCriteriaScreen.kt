package com.example.evenementsmshgh.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.evenementsmshgh.R
import com.example.evenementsmshgh.components.CriteriaDropdown
import com.example.evenementsmshgh.firebase.SearchCriteria
import com.example.evenementsmshgh.firebase.UserViewModel
import java.time.LocalDate
import java.time.format.DateTimeParseException
import com.example.evenementsmshgh.components.appBarColors
import com.example.evenementsmshgh.components.showUndoSnackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCriteriaScreen(
    navController: NavController,
    viewModel: UserViewModel,
    wideLayout: Boolean
) {
    val profile by viewModel.profile.collectAsState()
    val loading by viewModel.loading.collectAsState()

    val currentProfile = profile?.takeIf {
        it.uid == viewModel.auth.currentUser?.uid
    }

    var criteria by remember(currentProfile) {
        mutableStateOf(
            currentProfile?.criteria ?: SearchCriteria()
        )
    }

    var startDate by remember(currentProfile) {
        mutableStateOf(criteria.startDateTime.take(10))
    }

    var endDate by remember(currentProfile) {
        mutableStateOf(criteria.endDateTime.take(10))
    }

    val validDates = isValidDateRange(startDate, endDate)

    val countries = listOf(
        "CA" to stringResource(R.string.canada),
        "US" to stringResource(R.string.united_states),
        "FR" to stringResource(R.string.france)
    )

    val categories = listOf(
        "" to stringResource(R.string.all_categories),
        "Music" to stringResource(R.string.music),
        "Sports" to stringResource(R.string.sports),
        "Arts & Theatre" to stringResource(R.string.arts),
        "Film" to stringResource(R.string.film)
    )

    val languages = listOf(
        "*" to stringResource(R.string.all_languages),
        "fr" to stringResource(R.string.french),
        "en" to stringResource(R.string.english)
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedText = stringResource(R.string.criteria_saved)
    val errorText = stringResource(R.string.criteria_error)
    val undoLabel = stringResource(R.string.undo)
    val undoneText = stringResource(R.string.change_undone)
    var feedbackPending by remember { mutableStateOf(false) }

    val canEdit = !loading && !feedbackPending

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.search_criteria))
                },
                colors = appBarColors()
            )
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(
                    horizontal = if (wideLayout) 64.dp else 16.dp,
                    vertical = 16.dp
                )
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (currentProfile != null) {

                CriteriaDropdown(
                    label = stringResource(R.string.country),
                    value = criteria.countryCode,
                    options = countries,
                    onValueChange = {
                        criteria = criteria.copy(countryCode = it)
                    },
                    enabled = canEdit
                )

                CriteriaDropdown(
                    label = stringResource(R.string.category),
                    value = criteria.classificationName,
                    options = categories,
                    onValueChange = {
                        criteria = criteria.copy(classificationName = it)
                    },
                    enabled = canEdit
                )

                CriteriaDropdown(
                    label = stringResource(R.string.language),
                    value = criteria.locale,
                    options = languages,
                    onValueChange = {
                        criteria = criteria.copy(locale = it)
                    },
                    enabled = canEdit
                )

                OutlinedTextField(
                    value = criteria.city,
                    onValueChange = {
                        criteria = criteria.copy(city = it)
                    },
                    label = {
                        Text(stringResource(R.string.city))
                    },
                    enabled = canEdit,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = {
                        Text(stringResource(R.string.start_date))
                    },
                    enabled = canEdit,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = {
                        Text(stringResource(R.string.end_date))
                    },
                    enabled = canEdit,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!validDates) {
                    Text(
                        text = stringResource(R.string.invalid_dates),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        val oldCriteria = currentProfile.criteria
                        val userId = currentProfile.uid
                        feedbackPending = true

                        viewModel.updateCriteria(
                            criteria.copy(
                                city = criteria.city.trim(),
                                startDateTime = if (startDate.isBlank())
                                    ""
                                else
                                    "${startDate}T00:00:00Z",
                                endDateTime = if (endDate.isBlank())
                                    ""
                                else
                                    "${endDate}T23:59:59Z"
                            )
                        ) { success ->
                            scope.launch(Dispatchers.Main) {
                                if (success) {
                                    val undo = showUndoSnackbar(
                                        snackbarHostState,
                                        savedText,
                                        undoLabel
                                    )

                                    if (undo && viewModel.auth.currentUser?.uid == userId) {
                                        viewModel.updateCriteria(oldCriteria) { restored ->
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
                    enabled = canEdit && validDates,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.save))
                }

            } else if (!loading) {
                Text(stringResource(R.string.profile_error))

                Button(onClick = { viewModel.loadProfile() }) {
                    Text(stringResource(R.string.retry))
                }
            }

            if (loading) {
                CircularProgressIndicator()
            }

            Button(onClick = { navController.navigateUp() }) {
                Text(stringResource(R.string.back))
            }
        }
    }
}

private fun isValidDateRange(
    startDate: String,
    endDate: String
): Boolean {
    return try {
        val start = if (startDate.isBlank())
            null
        else
            LocalDate.parse(startDate)

        val end = if (endDate.isBlank())
            null
        else
            LocalDate.parse(endDate)

        start == null || end == null || !start.isAfter(end)
    } catch (e: DateTimeParseException) {
        false
    }
}