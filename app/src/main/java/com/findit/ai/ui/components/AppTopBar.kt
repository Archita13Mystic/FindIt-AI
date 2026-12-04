
package com.findit.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    userName: String,
    showBackButton: Boolean = true,
    onBack: () -> Unit = {},
    onHome: (() -> Unit)? = null,
    onMyClaims: (() -> Unit)? = null,
    onClaimRequests: (() -> Unit)? = null,
    onReportItem: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null
) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }

    TopAppBar(
        title = {
            Text(
                text = title,
                color = WarmCream,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Lavender
                    )
                }
            }
        },
        actions = {
            Box {
                Box(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(40.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(
                                    Lavender,
                                    DeepPlum
                                )
                            ),
                            shape = CircleShape
                        )
                        .clickable {
                            menuExpanded = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.firstOrNull()
                            ?.uppercase() ?: "U",
                        color = DeepCharcoal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = {
                        menuExpanded = false
                    },
                    modifier = Modifier.background(JetBlack)
                ) {
                    if (onHome != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Home",
                                    color = WarmCream
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onHome()
                            }
                        )
                    }

                    if (onMyClaims != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "My Claims",
                                    color = WarmCream
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onMyClaims()
                            }
                        )
                    }

                    if (onClaimRequests != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Claim Requests",
                                    color = WarmCream
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onClaimRequests()
                            }
                        )
                    }

                    if (onReportItem != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Report an Item",
                                    color = WarmCream
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onReportItem()
                            }
                        )
                    }

                    if (onSignOut != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Sign Out",
                                    color = SecondaryText
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onSignOut()
                            }
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = JetBlack,
            titleContentColor = WarmCream,
            navigationIconContentColor = Lavender,
            actionIconContentColor = Lavender
        )
    )
}
