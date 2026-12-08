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
import com.example.evenementsmshgh.firebase.AuthViewModel
import com.example.evenementsmshgh.firebase.UserViewModel
import com.example.evenementsmshgh.components.appBarColors
import com.example.evenementsmshgh.components.showUndoSnackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel,
    wideLayout: Boolean
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val profile by userViewModel.profile.collectAsState()
    val loading by userViewModel.loading.collectAsState()

    val currentProfile = profile?.takeIf {
        it.uid == currentUser?.uid
    }

    var name by remember(currentProfile) {
        mutableStateOf(currentProfile?.name.orEmpty())
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedText = stringResource(R.string.profile_saved)
    val errorText = stringResource(R.string.profile_error)
    val undoLabel = stringResource(R.string.undo)
    val undoneText = stringResource(R.string.change_undone)
    var feedbackPending by remember { mutableStateOf(false) }

    val canEdit = !loading && currentProfile != null && !feedbackPending

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.profile))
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

            Text(text = currentUser?.email.orEmpty())

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = {
                    Text(stringResource(R.string.full_name))
                },
                enabled = canEdit,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (currentProfile != null) {
                        val oldName = currentProfile.name
                        val userId = currentProfile.uid
                        feedbackPending = true

                        userViewModel.updateName(name) { success ->
                            scope.launch(Dispatchers.Main) {
                                if (success) {
                                    val undo = showUndoSnackbar(
                                        snackbarHostState,
                                        savedText,
                                        undoLabel
                                    )

                                    if (undo && userViewModel.auth.currentUser?.uid == userId) {
                                        userViewModel.updateName(oldName) { restored ->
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
                    }
                },
                enabled = canEdit && name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save))
            }

            if (loading) {
                CircularProgressIndicator()
            }

            if (!loading && currentProfile == null) {
                Text(stringResource(R.string.profile_error))

                Button(onClick = { userViewModel.loadProfile() }) {
                    Text(stringResource(R.string.retry))
                }
            }

            HorizontalDivider()

            Button(
                onClick = { authViewModel.signOut() },
                enabled = !loading
            ) {
                Text(stringResource(R.string.sign_out))
            }

            Button(onClick = { navController.navigateUp() }) {
                Text(stringResource(R.string.back))
            }
        }
    }
}