package com.example.edu_vk.presentation.appdetails

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.edu_vk.domain.model.App

@Composable
fun AppDetailsContent(
    content: AppDetailsState.Content,
    showcaseApps: List<App>,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onInstallClick: () -> Unit,
    onReadMoreClick: () -> Unit,
    onDeveloperClick: () -> Unit,
    onShowcaseAppClick: (String) -> Unit,
    onWishlistClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appDetails = content.appDetails
    val descriptionCollapsed = content.descriptionCollapsed

    Column(modifier.verticalScroll(rememberScrollState())) {
        //Log.d("WISHLIST", "UI: isInWishlist=${content.appDetails.isInWishlist}")
        AppDetailsToolbar(
            onBackClick = onBackClick,
            onShareClick = onShareClick,
            onWishlistClick = onWishlistClick,
            isInWishlist = content.appDetails.isInWishlist
        )

        Spacer(Modifier.height(8.dp))
        AppDetailsHeader(
            app = appDetails,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(10.dp))
        InstallButton(
            installState = content.installState,
            onClick = onInstallClick,
            modifier = Modifier.background(color = Color.Black)
        )

        Spacer(Modifier.height(12.dp))
        AppDescription(
            shortDescription = appDetails.shortDescription,
            fullDescription = appDetails.fullDescription,
            collapsed = descriptionCollapsed,
            onReadMoreClick = onReadMoreClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(16.dp))
        ShowcaseBlock(
            apps = showcaseApps,
            onAppClick = onShowcaseAppClick,
            modifier = Modifier)
    }
}

@Composable
fun InstallButton(
    installState: InstallState,
    onClick: () -> Unit,
    modifier: Modifier
) {
    Button(onClick = onClick, modifier = modifier) {
        when (installState) {
            is InstallState.NotInstalled -> Text("Установить")
            is InstallState.Installing -> Text("Отменить (${installState.progress}%)")
            is InstallState.Installed -> Text("Открыть")
        }
    }
}