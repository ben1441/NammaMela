package com.example.nammamela.ui.seatmap

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nammamela.ui.theme.NammaMelaTheme

@Composable
fun SeatTile(
    seatId: String,
    isBooked: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = NammaMelaTheme.colors

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "seatScale"
    )

    val bgColor by animateColorAsState(
        targetValue = when {
            isBooked -> colors.surfaceSecondary
            isSelected -> colors.primary
            else -> colors.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "seatBg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isBooked -> colors.border
            isSelected -> colors.primary
            else -> colors.border
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "seatBorder"
    )

    val textColor = when {
        isBooked -> colors.border
        isSelected -> Color.White
        else -> colors.textSecondary
    }

    Box(
        modifier = modifier
            .height(40.dp)
            .scale(scale)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .then(
                if (!isBooked) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isBooked) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Booked",
                modifier = Modifier.size(14.dp),
                tint = colors.border
            )
        } else {
            Text(
                seatId,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}
