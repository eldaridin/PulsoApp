package com.example.pulsoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsoapp.model.PulsoTab
import com.example.pulsoapp.ui.theme.CardWhite
import com.example.pulsoapp.ui.theme.LimePrimary
import com.example.pulsoapp.ui.theme.LimeSoftSurface
import com.example.pulsoapp.ui.theme.TextPrimary
import com.example.pulsoapp.ui.theme.TextSecondary

@Composable
fun PulsoBottomBar(
    selectedTab: PulsoTab,
    onTabSelected: (PulsoTab) -> Unit,
    onAddClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(color = CardWhite, shadowElevation = 8.dp, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TabItem(
                label = "Inicio",
                selected = selectedTab == PulsoTab.INICIO,
                icon = { Icon(Icons.Outlined.Home, contentDescription = "Inicio", tint = it) },
                onClick = { onTabSelected(PulsoTab.INICIO) },
            )

            if (onAddClick != null) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(LimePrimary)
                        .clickable(onClick = onAddClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Add,
                        contentDescription = "Nuevo gasto",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(56.dp))
            }

            TabItem(
                label = "Historial",
                selected = selectedTab == PulsoTab.HISTORIAL,
                icon = { Icon(Icons.Outlined.History, contentDescription = "Historial", tint = it) },
                onClick = { onTabSelected(PulsoTab.HISTORIAL) },
            )
        }
    }
}

@Composable
private fun TabItem(
    label: String,
    selected: Boolean,
    icon: @Composable (Color) -> Unit,
    onClick: () -> Unit,
) {
    val tint = if (selected) TextPrimary else TextSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) LimeSoftSurface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        icon(tint)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = tint)
    }
}
