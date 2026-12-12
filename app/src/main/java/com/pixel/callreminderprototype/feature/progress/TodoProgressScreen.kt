package com.pixel.callreminderprototype.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.TodoProgressChart
import com.pixel.callreminderprototype.domain.model.TodoProgressSummary
import com.pixel.callreminderprototype.feature.todo.TodoCardSurface

@Composable
fun TodoProgressScreen(
    summary: TodoProgressSummary,
    onBack: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val currentList = when (selectedTab) {
        0 -> summary.completed
        1 -> summary.pending
        else -> summary.missed
    }
    val currentStatus = when (selectedTab) {
        0 -> "Completed"
        1 -> "Pending"
        else -> "Missed"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text("Progress", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
        }

        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            TodoProgressChart(
                completedCount = summary.completed.size,
                pendingCount = summary.pending.size,
                missedCount = summary.missed.size,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = RemindoColors.CardWarmCream,
            contentColor = RemindoColors.NavBrown,
        ) {
            listOf(
                "Completed (${summary.completed.size})",
                "Pending (${summary.pending.size})",
                "Missed (${summary.missed.size})",
            ).forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    },
                )
            }
        }

        if (currentList.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                Text("No $currentStatus tasks", color = RemindoColors.InkMuted, fontWeight = FontWeight.SemiBold)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(currentList, key = { _, item -> item.id }) { _, item ->
                    TodoCardSurface(
                        item = item,
                        statusLabel = currentStatus,
                        tintByStatus = true,
                        strikeThrough = selectedTab == 0,
                    )
                }
            }
        }
    }
}
