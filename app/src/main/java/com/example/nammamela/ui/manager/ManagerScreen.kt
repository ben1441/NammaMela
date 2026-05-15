package com.example.nammamela.ui.manager

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammamela.ui.theme.NammaMelaTheme
import com.example.nammamela.viewmodel.ManagerViewModel
import kotlinx.coroutines.delay

@Composable
fun ManagerScreen(
    viewModel: ManagerViewModel = viewModel()
) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val pin by viewModel.pin.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()

    val playTitle by viewModel.playTitle.collectAsStateWithLifecycle()
    val playVenue by viewModel.playVenue.collectAsStateWithLifecycle()
    val playDuration by viewModel.playDuration.collectAsStateWithLifecycle()
    val playPosterUrl by viewModel.playPosterUrl.collectAsStateWithLifecycle()

    val leadActor by viewModel.leadActor.collectAsStateWithLifecycle()
    val comedian by viewModel.comedian.collectAsStateWithLifecycle()
    val singer by viewModel.singer.collectAsStateWithLifecycle()

    val publishLoading by viewModel.publishLoading.collectAsStateWithLifecycle()
    val publishResult by viewModel.publishResult.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // We will use a custom Compose toast instead of Android Toast
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var isErrorToast by remember { mutableStateOf(false) }

    LaunchedEffect(publishResult) {
        publishResult?.let {
            toastMessage = it
            isErrorToast = it.contains("Error")
            delay(3000)
            toastMessage = null
            viewModel.clearPublishResult()
        }
    }

    val colors = NammaMelaTheme.colors

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isAuthenticated) {
            ManagerPinScreen(
                pin = pin,
                pinError = pinError,
                onPinChange = { viewModel.updatePin(it) },
                onSubmit = { viewModel.attemptLogin() }
            )
        } else {
            ManagerDashboardScreen(
                playTitle = playTitle,
                playVenue = playVenue,
                playDuration = playDuration,
                playPosterUrl = playPosterUrl,
                onPlayTitleChange = { viewModel.updatePlayTitle(it) },
                onPlayVenueChange = { viewModel.updatePlayVenue(it) },
                onPlayDurationChange = { viewModel.updatePlayDuration(it) },
                onPlayPosterUrlChange = { viewModel.updatePlayPosterUrl(it) },
                leadActorName = leadActor.name,
                leadActorPhotoUrl = leadActor.photoUrl,
                onLeadActorNameChange = { viewModel.updateLeadActor(name = it) },
                onLeadActorPhotoUrlChange = { viewModel.updateLeadActor(photoUrl = it) },
                comedianName = comedian.name,
                comedianPhotoUrl = comedian.photoUrl,
                onComedianNameChange = { viewModel.updateComedian(name = it) },
                onComedianPhotoUrlChange = { viewModel.updateComedian(photoUrl = it) },
                singerName = singer.name,
                singerPhotoUrl = singer.photoUrl,
                onSingerNameChange = { viewModel.updateSinger(name = it) },
                onSingerPhotoUrlChange = { viewModel.updateSinger(photoUrl = it) },
                publishLoading = publishLoading,
                onPublish = { viewModel.publishShow() }
            )
        }

        // Custom Toast Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isErrorToast) colors.danger else colors.success)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (isErrorToast) Icons.Filled.Close else Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        toastMessage ?: "",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
