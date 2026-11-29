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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    userViewModel: UserViewModel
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.profile))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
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
                enabled = !loading && currentProfile != null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    userViewModel.updateName(name)
                },
                enabled = !loading && currentProfile != null &&
                        name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.save))
            }

            if (loading) {
                CircularProgressIndicator()
            }

            message?.let {
                Text(
                    text = stringResource(it),
                    color = if (it == R.string.profile_error)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
                )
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