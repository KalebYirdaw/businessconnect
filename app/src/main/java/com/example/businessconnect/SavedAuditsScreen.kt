package com.example.businessconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.businessconnect.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedAuditsScreen(
    shelfViewModel: ShelfViewModel,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit
) {
    val items by shelfViewModel.savedItems.collectAsState(initial = emptyList())

    var search by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("All") }
    var toDelete by remember { mutableStateOf<SavedItem?>(null) }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    val filtered = items.filter { item ->
        val matchesGroup = group == "All" || item.group == group
        val q = search.trim()
        val matchesSearch = q.isBlank() ||
                item.title.contains(q, ignoreCase = true) ||
                item.store.contains(q, ignoreCase = true) ||
                item.details.any { it.contains(q, ignoreCase = true) }
        matchesGroup && matchesSearch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.background)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SAVED AUDITS",
                color = AppColors.text,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = AppColors.brightBlue)
            }
        }

        Text(
            text = "Everything you captured under shelf execution, pricing, competitors, relationship and other.",
            color = AppColors.secondaryText,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Search by store, type or note") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppColors.text,
                unfocusedTextColor = AppColors.text,
                focusedBorderColor = AppColors.brightBlue,
                unfocusedBorderColor = AppColors.border,
                focusedLabelColor = AppColors.brightBlue,
                unfocusedLabelColor = AppColors.secondaryText,
                cursorColor = AppColors.brightBlue
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (listOf("All") + SAVED_GROUPS).forEach { option ->
                val count = if (option == "All") items.size else items.count { it.group == option }
                FilterChip(
                    selected = group == option,
                    onClick = { group = option },
                    label = { Text("$option ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AppColors.primaryBlue,
                        selectedLabelColor = AppColors.onAccent,
                        containerColor = AppColors.cardBlack,
                        labelColor = AppColors.secondaryText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (items.isEmpty()) {
            SavedEmptyState(
                title = "NOTHING SAVED YET",
                message = "Audits you capture from the Home screen will appear here."
            )
        } else if (filtered.isEmpty()) {
            SavedEmptyState(
                title = "NO MATCHES",
                message = "Try a different search or filter."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { "${it.table}-${it.id}" }) { item ->
                    SavedCard(
                        item = item,
                        date = dateFormat.format(Date(item.capturedAt)),
                        onDelete = { toDelete = item }
                    )
                }
            }
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete this entry?") },
            text = { Text("\"${item.title}\" will be removed from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    shelfViewModel.deleteSaved(item)
                    toDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SavedCard(
    item: SavedItem,
    date: String,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.cardBlack)
            .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.group.uppercase(),
                    color = AppColors.brightBlue,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.title,
                    color = AppColors.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AppColors.secondaryText)
            }
        }

        Text(
            text = (if (item.store.isBlank()) "No store selected" else item.store) + "  •  " + date,
            color = AppColors.secondaryText,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        item.details.forEach { line ->
            Text(
                text = line,
                color = AppColors.text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
    }
}

@Composable
private fun SavedEmptyState(title: String, message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.cardBlack)
            .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Text(
            text = title,
            color = AppColors.text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            color = AppColors.secondaryText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
