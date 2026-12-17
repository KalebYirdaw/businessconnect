package com.example.businessconnect

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.businessconnect.ui.theme.AppColors

class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val MAIN_TABS = listOf(
    NavTab("dashboard", "Home", Icons.Default.Home),
    NavTab("recentBusinesses", "Recent", Icons.Default.History),
    NavTab("existingBusinesses", "Existing", Icons.Default.Storefront),
    NavTab("businessMap", "Map", Icons.Default.Map),
    NavTab("savedAudits", "Saved", Icons.Default.Bookmarks)
)

val MAIN_TAB_ROUTES = MAIN_TABS.map { it.route }.toSet()

@Composable
fun AppBottomBar(
    current: String,
    onSelect: (String) -> Unit
) {
    NavigationBar(
        containerColor = AppColors.cardBlack,
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .border(
                width = 1.dp,
                color = AppColors.border,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            )
    ) {
        MAIN_TABS.forEach { tab ->
            val isSelected = current == tab.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = {
                    Text(
                        tab.label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppColors.brightBlue,
                    selectedTextColor = AppColors.brightBlue,
                    indicatorColor = AppColors.brightBlue.copy(alpha = 0.18f),
                    unselectedIconColor = AppColors.secondaryText,
                    unselectedTextColor = AppColors.secondaryText
                )
            )
        }
    }
}
