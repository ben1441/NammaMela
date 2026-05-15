package com.example.nammamela.ui.manager

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammamela.ui.theme.NammaMelaTheme

@Composable
fun ManagerDashboardScreen(
    playTitle: String,
    playVenue: String,
    playDuration: String,
    playPosterUrl: String,
    onPlayTitleChange: (String) -> Unit,
    onPlayVenueChange: (String) -> Unit,
    onPlayDurationChange: (String) -> Unit,
    onPlayPosterUrlChange: (String) -> Unit,
    leadActorName: String,
    leadActorPhotoUrl: String,
    onLeadActorNameChange: (String) -> Unit,
    onLeadActorPhotoUrlChange: (String) -> Unit,
    comedianName: String,
    comedianPhotoUrl: String,
    onComedianNameChange: (String) -> Unit,
    onComedianPhotoUrlChange: (String) -> Unit,
    singerName: String,
    singerPhotoUrl: String,
    onSingerNameChange: (String) -> Unit,
    onSingerPhotoUrlChange: (String) -> Unit,
    publishLoading: Boolean,
    onPublish: () -> Unit
) {
    val colors = NammaMelaTheme.colors

    var headerVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { headerVisible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 56.dp, bottom = 120.dp)
    ) {
        // Header
        AnimatedVisibility(
            visible = headerVisible,
            enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                    slideInVertically(spring(stiffness = Spring.StiffnessLow)) { it / 3 }
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    "Dashboard",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    letterSpacing = (-0.5).sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Publish tonight's show details",
                    fontSize = 16.sp,
                    color = colors.textSecondary
                )
            }
        }

        // Show Details Section
        SectionHeader("Show Details")
        GroupedInputCard {
            FormTextField(value = playTitle, onValueChange = onPlayTitleChange, placeholder = "Title")
            FormDivider()
            FormTextField(value = playVenue, onValueChange = onPlayVenueChange, placeholder = "Venue")
            FormDivider()
            FormTextField(value = playDuration, onValueChange = onPlayDurationChange, placeholder = "Duration (e.g. 3 hours)")
            FormDivider()
            FormTextField(value = playPosterUrl, onValueChange = onPlayPosterUrlChange, placeholder = "Poster Image URL")
        }

        Spacer(Modifier.height(32.dp))

        // Cast Members Section
        SectionHeader("Cast Members")

        CastCard(
            label = "Lead Actor",
            name = leadActorName,
            photoUrl = leadActorPhotoUrl,
            onNameChange = onLeadActorNameChange,
            onPhotoUrlChange = onLeadActorPhotoUrlChange
        )
        Spacer(Modifier.height(16.dp))

        CastCard(
            label = "Comedian",
            name = comedianName,
            photoUrl = comedianPhotoUrl,
            onNameChange = onComedianNameChange,
            onPhotoUrlChange = onComedianPhotoUrlChange
        )
        Spacer(Modifier.height(16.dp))

        CastCard(
            label = "Singer",
            name = singerName,
            photoUrl = singerPhotoUrl,
            onNameChange = onSingerNameChange,
            onPhotoUrlChange = onSingerPhotoUrlChange
        )

        Spacer(Modifier.height(32.dp))

        // Publish Button
        Button(
            onClick = onPublish,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = Color.White,
                disabledContainerColor = colors.primary.copy(alpha = 0.5f)
            ),
            enabled = !publishLoading
        ) {
            if (publishLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    "Publish Show & Reset Seats",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = NammaMelaTheme.colors
    Text(
        title.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = colors.textSecondary,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun GroupedInputCard(content: @Composable () -> Unit) {
    val colors = NammaMelaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
    ) {
        content()
    }
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    val colors = NammaMelaTheme.colors
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(placeholder, color = colors.textSecondary)
        },
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = colors.primary,
            focusedTextColor = colors.onBackground,
            unfocusedTextColor = colors.onBackground
        ),
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp)
    )
}

@Composable
private fun FormDivider() {
    val colors = NammaMelaTheme.colors
    HorizontalDivider(color = colors.border, thickness = 0.5.dp)
}

@Composable
private fun CastCard(
    label: String,
    name: String,
    photoUrl: String,
    onNameChange: (String) -> Unit,
    onPhotoUrlChange: (String) -> Unit
) {
    val colors = NammaMelaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
    ) {
        // Label header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceSecondary)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground
            )
        }
        HorizontalDivider(color = colors.border, thickness = 0.5.dp)
        FormTextField(value = name, onValueChange = onNameChange, placeholder = "Name")
        HorizontalDivider(color = colors.border, thickness = 0.5.dp)
        FormTextField(value = photoUrl, onValueChange = onPhotoUrlChange, placeholder = "Photo URL")
    }
}
