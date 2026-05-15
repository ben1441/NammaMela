package com.example.nammamela.ui.cast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.nammamela.data.model.CastMember
import com.example.nammamela.ui.theme.NammaMelaTheme
import com.example.nammamela.viewmodel.PlayViewModel
import kotlinx.coroutines.delay

@Composable
fun CastScreen(
    viewModel: PlayViewModel = viewModel()
) {
    val cast by viewModel.cast.collectAsStateWithLifecycle()
    val loading by viewModel.castLoading.collectAsStateWithLifecycle()
    val colors = NammaMelaTheme.colors

    if (loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = colors.primary,
                strokeWidth = 2.dp
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 64.dp, bottom = 120.dp)
    ) {
        // Header
        var headerVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { headerVisible = true }

        AnimatedVisibility(
            visible = headerVisible,
            enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                    slideInVertically(spring(stiffness = Spring.StiffnessLow)) { it / 3 }
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    "Cast",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    letterSpacing = (-0.5).sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tonight's performers",
                    fontSize = 16.sp,
                    color = colors.textSecondary
                )
            }
        }

        if (cast.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
                    .padding(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No cast announced yet.",
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Cast list card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.surface)
            ) {
                cast.forEachIndexed { index, member ->
                    CastMemberRow(
                        member = member,
                        index = index,
                        colors = colors
                    )
                    if (index < cast.lastIndex) {
                        HorizontalDivider(
                            color = colors.border.copy(alpha = 0.5f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(start = 76.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CastMemberRow(
    member: CastMember,
    index: Int,
    colors: com.example.nammamela.ui.theme.NammaMelaColors
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 50L)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                slideInVertically(spring(stiffness = Spring.StiffnessLow)) { it / 3 }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = member.photoUrl,
                contentDescription = member.name,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSecondary),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    member.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onBackground
                )
                Text(
                    member.role.replace("_", " "),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
            }
        }
    }
}
