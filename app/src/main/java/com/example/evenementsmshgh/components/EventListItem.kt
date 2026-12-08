package com.example.evenementsmshgh.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.evenementsmshgh.R
import com.example.evenementsmshgh.data.Event

@Composable
fun EventListItem(
    event: Event,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (event.image != "") {
            AsyncImage(
                model = event.image,
                contentDescription = event.name,
                modifier = Modifier.size(88.dp)
            )
        } else {
            Box(modifier = Modifier.size(88.dp)) {
                Text(
                    stringResource(R.string.no_image),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = if (event.name != "")
                    event.name
                else
                    stringResource(R.string.not_available),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = if (event.date != "")
                    event.date
                else
                    stringResource(R.string.not_available),
                color = MaterialTheme.colorScheme.primary
            )

            if (event.venue != "") {
                Text(event.venue)
            }

            if (event.city != "") {
                Text(event.city)
            }

            if (event.venue == "" && event.city == "") {
                Text(stringResource(R.string.not_available))
            }
        }
    }
}