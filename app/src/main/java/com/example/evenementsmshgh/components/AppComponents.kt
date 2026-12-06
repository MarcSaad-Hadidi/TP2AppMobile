package com.example.evenementsmshgh.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import com.example.evenementsmshgh.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun appBarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.primary,
    titleContentColor = MaterialTheme.colorScheme.onPrimary,
    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
)

@Composable
fun FeedbackSnackbar(
    snackbarHostState: SnackbarHostState,
    message: Int?,
    allowUndo: Boolean = false,
    onResult: (Boolean) -> Unit
) {
    val text = if (message != null)
        stringResource(message)
    else
        ""

    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(message, allowUndo) {
        if (message != null) {
            val result = if (allowUndo) {
                snackbarHostState.showSnackbar(
                    message = text,
                    actionLabel = undoLabel,
                    withDismissAction = true,
                    duration = SnackbarDuration.Indefinite
                )
            } else {
                snackbarHostState.showSnackbar(text)
            }

            when (result) {
                SnackbarResult.ActionPerformed -> onResult(true)
                SnackbarResult.Dismissed -> onResult(false)
            }
        }
    }
}