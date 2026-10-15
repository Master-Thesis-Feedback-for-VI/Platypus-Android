package com.github.dayvil.platypus_android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.dayvil.platypus_android.R
import com.github.dayvil.platypus_android.ui.theme.PlatypusTheme

@Composable
fun PlatypusApp(viewModel: HomeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(uiState = uiState, onReload = viewModel::reload)
}

@Composable
fun HomeScreen(uiState: HomeUiState, onReload: () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.welcome_message))
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else if (uiState.name.isNotEmpty()) {
                Text(stringResource(R.string.sample_loaded, uiState.name))
                Text(uiState.json, style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = onReload, enabled = !uiState.isLoading) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Text(
                    stringResource(R.string.refresh_sample),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PlatypusTheme(dynamicColor = false) {
        HomeScreen(HomeUiState(name = "Platypus", json = """{"name":"Platypus"}"""), onReload = {})
    }
}
