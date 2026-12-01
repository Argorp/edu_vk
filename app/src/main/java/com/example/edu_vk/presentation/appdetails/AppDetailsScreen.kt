package com.example.edu_vk.presentation.appdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AppDetailsScreen(
    appId: String,
    onBackClick: () -> Unit,
    onShowcaseAppClick: (String) -> Unit,
    viewModel: AppDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val showcaseApps by viewModel.showcaseApps.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(appId) {
        viewModel.load(appId)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is AppDetailsEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
    ) { contentPadding ->
        when (val currentState = state) {
            is AppDetailsState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is AppDetailsState.Error -> {
                Text(
                    "Приложение не найдено",
                    modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp),
                )
            }

            is AppDetailsState.Content -> {
                AppDetailsContent(
                    content = currentState,
                    showcaseApps = showcaseApps,
                    onBackClick = onBackClick,
                    onShareClick = { },
                    onInstallClick = {viewModel.onInstallClick()},
                    onReadMoreClick = { viewModel.expandDescription() },
                    onDeveloperClick = { },
                    onShowcaseAppClick = onShowcaseAppClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(contentPadding),
                    onWishlistClick = {viewModel.toggleWishlist()}
                )
            }
        }
    }
}