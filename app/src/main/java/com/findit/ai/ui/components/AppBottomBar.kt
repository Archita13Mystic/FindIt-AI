
package com.findit.ai.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.WarmCream

@Composable
fun AppBottomBar(
    currentScreen: String,
    onHome: () -> Unit,
    onBrowse: () -> Unit,
    onMyClaims: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit
) {
    NavigationBar(
        containerColor = JetBlack,
        contentColor = WarmCream
    ) {
        val itemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = Lavender,
            selectedTextColor = Lavender,
            unselectedIconColor = SecondaryText,
            unselectedTextColor = SecondaryText,
            indicatorColor = DeepPlum
        )

        NavigationBarItem(
            selected = currentScreen == "home",
            onClick = onHome,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home"
                )
            },
            label = {
                Text(
                    text = "Home",
                    fontSize = 10.sp,
                    fontWeight = if (currentScreen == "home") {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    }
                )
            },
            colors = itemColors
        )

        NavigationBarItem(
            selected = currentScreen == "listings",
            onClick = onBrowse,
            icon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Browse"
                )
            },
            label = {
                Text(
                    text = "Browse",
                    fontSize = 10.sp,
                    fontWeight = if (currentScreen == "listings") {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    }
                )
            },
            colors = itemColors
        )

        NavigationBarItem(
            selected = currentScreen == "my_claims",
            onClick = onMyClaims,
            icon = {
                Icon(
                    imageVector = Icons.Default.Assignment,
                    contentDescription = "My Claims"
                )
            },
            label = {
                Text(
                    text = "My Claims",
                    fontSize = 10.sp,
                    fontWeight = if (currentScreen == "my_claims") {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    }
                )
            },
            colors = itemColors
        )

        NavigationBarItem(
            selected = currentScreen == "messages",
            onClick = onMessages,
            icon = {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Messages"
                )
            },
            label = {
                Text(
                    text = "Messages",
                    fontSize = 10.sp,
                    fontWeight = if (currentScreen == "messages") {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    }
                )
            },
            colors = itemColors
        )

        NavigationBarItem(
            selected = currentScreen == "profile",
            onClick = onProfile,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile"
                )
            },
            label = {
                Text(
                    text = "Profile",
                    fontSize = 10.sp,
                    fontWeight = if (currentScreen == "profile") {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    }
                )
            },
            colors = itemColors
        )
    }
}
