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
import com.example.evenementsmshgh.components.FeedbackSnackbar
import com.example.evenementsmshgh.components.appBarColors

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
    val message by userViewModel.message.collectAsState()

    val currentProfile = profile?.takeIf {
        it.uid == currentUser?.uid
    }

    var name by remember(currentProfile) {
        mutableStateOf(currentProfile?.name.orEmpty())
    }

    val previousName by userViewModel.previousName.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val feedback = if (!loading) message else null

    val canEdit = !loading &&
            currentProfile != null &&
            previousName == null

    FeedbackSnackbar(
        snackbarHostState,
        feedback,
        feedback == R.string.profile_saved && previousName != null
    ) { undo ->
        if (userViewModel.message.value == feedback) {
            userViewModel.finishNameFeedback(undo)
        }
    }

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
                    userViewModel.updateName(name)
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