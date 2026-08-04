package com.reflectionplatform.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.reflectionplatform.app.R

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PlaceholderScreen(
    @StringRes titleRes: Int,
    @StringRes actionLabelRes: Int,
    onAction: () -> Unit,
) {
    val title = stringResource(titleRes)

    Scaffold(topBar = { TopAppBar(title = { Text(title) }) }) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(R.string.placeholder_message, title))
            Button(onClick = onAction, modifier = Modifier.padding(top = 16.dp)) {
                Text(stringResource(actionLabelRes))
            }
        }
    }
}
