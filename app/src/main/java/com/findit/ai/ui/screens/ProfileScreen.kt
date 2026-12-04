
package com.findit.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.theme.*

@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    isEmailVerified: Boolean,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onReportItem: () -> Unit,
    onUpdateName: (String) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var showEditNameDialog by remember {
        mutableStateOf(false)
    }

    var editedName by remember(userName) {
        mutableStateOf(userName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepCharcoal)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),

            topBar = {
                AppTopBar(
                    title = "My Profile",
                    userName = userName,
                    showBackButton = true,
                    onBack = onBack,
                    onHome = onBack,
                    onMyClaims = onMyClaims,
                    onClaimRequests = onClaimRequests,
                    onSignOut = onSignOut
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepCharcoal).padding(innerPadding)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                color = DeepPlum,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userName.firstOrNull()
                                ?.uppercase() ?: "U",
                            color = Lavender,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = userName,
                        color = WarmCream,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Only addition: Edit Name button
                    OutlinedButton(
                        onClick = {
                            editedName = userName
                            showEditNameDialog = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Lavender
                        )
                    ) {
                        Text(
                            text = "Edit Name",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = userEmail.ifBlank { "Email not available" },
                        color = DescriptionText,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isEmailVerified) {
                                    Color(0xFF263D35)
                                } else {
                                    Color(0xFF49303A)
                                },
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(
                                horizontal = 14.dp,
                                vertical = 7.dp
                            )
                    ) {
                        Text(
                            text = if (isEmailVerified) {
                                "✓ Verified Account"
                            } else {
                                "Email Not Verified"
                            },
                            color = if (isEmailVerified) {
                                Color(0xFF8BCF9B)
                            } else {
                                SoftPink
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = JetBlack
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Account Activities",
                            color = Lavender,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        ProfileAction(
                            title = "My Claims",
                            description = "View your submitted claims",
                            onClick = onMyClaims
                        )

                        Divider(color = DeepPlum)

                        ProfileAction(
                            title = "Claim Requests",
                            description = "Manage requests for your items",
                            onClick = onClaimRequests
                        )

                        Divider(color = DeepPlum)

                        ProfileAction(
                            title = "Report an Item",
                            description = "Report a lost or found item",
                            onClick = onReportItem
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftPink,
                        contentColor = DeepCharcoal
                    )
                ) {
                    Text(
                        text = "Sign Out",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )
                }
            }
        }
    }

    // Edit Name dialog
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = {
                showEditNameDialog = false
            },
            title = {
                Text("Edit Name")
            },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = {
                        editedName = it
                    },
                    label = {
                        Text("Your name")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newName = editedName.trim()

                        if (newName.isNotBlank()) {
                            if (newName != userName) {
                                onUpdateName(newName)
                            }
                            showEditNameDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        editedName = userName
                        showEditNameDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileAction(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = WarmCream,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = description,
                color = SecondaryText,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Lavender
            )
        ) {
            Text(
                text = "Open",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
