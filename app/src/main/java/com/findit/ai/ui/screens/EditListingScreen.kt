
package com.findit.ai.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import coil.compose.AsyncImage
import com.findit.ai.domain.model.Listing
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DescriptionText
import com.findit.ai.ui.theme.FoundCoral
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.LostCoral
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.WarmCream

@Composable
fun EditListingScreen(
    listing: Listing,
    userName: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onReportItem: () -> Unit,
    onSignOut: () -> Unit,
    onSave: (Listing, Uri?, Boolean) -> Unit,
    isSaving: Boolean = false,
    saveError: String? = null
) {
    var itemName by rememberSaveable(listing.id) {
        mutableStateOf(listing.itemName)
    }

    var selectedStatus by rememberSaveable(listing.id) {
        mutableStateOf(listing.status)
    }

    var selectedCategory by rememberSaveable(listing.id) {
        mutableStateOf(listing.category)
    }

    var location by rememberSaveable(listing.id) {
        mutableStateOf(listing.location)
    }

    var description by rememberSaveable(listing.id) {
        mutableStateOf(listing.description)
    }

    var selectedImageUri by rememberSaveable(listing.id) {
        mutableStateOf<String?>(null)
    }

    var removeExistingImage by rememberSaveable(listing.id) {
        mutableStateOf(false)
    }

    var errorMessage by rememberSaveable(listing.id) {
        mutableStateOf("")
    }

    val categories = listOf(
        "Electronics",
        "Accessories",
        "Documents",
        "Clothing",
        "Books",
        "Other"
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri.toString()
            removeExistingImage = false
        }
    }

    val displayedImage = when {
        selectedImageUri != null -> selectedImageUri
        removeExistingImage -> null
        listing.imageUrl.isNotBlank() -> listing.imageUrl
        else -> null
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
                    title = "Edit Listing",
                    userName = userName,
                    showBackButton = true,
                    onBack = onBack,
                    onHome = onHome,
                    onMyClaims = onMyClaims,
                    onClaimRequests = onClaimRequests,
                    onReportItem = onReportItem,
                    onSignOut = onSignOut
                )
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 30.dp)
            ) {

                Text(
                    text = "Update your item details.",
                    color = DescriptionText,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                FormSectionTitle("What would you like to report?")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Lost", "Found").forEach { status ->
                        val selected = selectedStatus.equals(
                            status,
                            ignoreCase = true
                        )

                        val accentColor = if (status == "Lost") {
                            LostCoral
                        } else {
                            FoundCoral
                        }

                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedStatus = status
                            },
                            label = {
                                Text(
                                    if (status == "Lost") "Lost Item"
                                    else "Found Item",
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = DeepPlum,
                                selectedBorderColor = accentColor
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepPlum,
                                selectedLabelColor = accentColor,
                                containerColor = JetBlack,
                                labelColor = DescriptionText
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                FormSectionTitle("Item Details")

                Spacer(modifier = Modifier.height(12.dp))

                EditFormTextField(
                    value = itemName,
                    onValueChange = {
                        itemName = it
                        errorMessage = ""
                    },
                    label = "Item name",
                    placeholder = "e.g. Black backpack"
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Category",
                    color = DescriptionText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                            },
                            label = {
                                Text(
                                    text = category,
                                    fontSize = 12.sp
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == category,
                                borderColor = DeepPlum,
                                selectedBorderColor = Lavender
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepPlum,
                                selectedLabelColor = Lavender,
                                containerColor = JetBlack,
                                labelColor = DescriptionText
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                EditFormTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        errorMessage = ""
                    },
                    label = "Location",
                    placeholder = "e.g. Central Library"
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Description",
                    color = DescriptionText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    placeholder = {
                        Text(
                            "Add details such as colour, brand, identifying marks...",
                            color = SecondaryText
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        cursorColor = Lavender,
                        focusedBorderColor = Lavender,
                        unfocusedBorderColor = DeepPlum,
                        focusedContainerColor = JetBlack,
                        unfocusedContainerColor = JetBlack
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                FormSectionTitle("Item Photo")

                Text(
                    text = "Replace your existing photo or remove it.",
                    color = DescriptionText,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (displayedImage != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = JetBlack
                        ),
                        border = BorderStroke(
                            1.dp,
                            DeepPlum
                        )
                    ) {
                        AsyncImage(
                            model = displayedImage,
                            contentDescription = "Item photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = JetBlack
                        ),
                        border = BorderStroke(
                            1.dp,
                            DeepPlum
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No photo selected",
                                color = SecondaryText,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            imagePickerLauncher.launch("image/*")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepPlum,
                            contentColor = Lavender
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (displayedImage == null) {
                                "Choose Photo"
                            } else {
                                "Change Photo"
                            },
                            fontSize = 12.sp
                        )
                    }

                    if (displayedImage != null) {
                        Button(
                            onClick = {
                                selectedImageUri = null
                                removeExistingImage = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF472B3B),
                                contentColor = LostCoral
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Remove Photo",
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                val displayedError =
                    saveError?.takeIf { it.isNotBlank() } ?: errorMessage

                if (displayedError.isNotBlank()) {
                    Text(
                        text = displayedError,
                        color = LostCoral,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        when {
                            itemName.isBlank() -> {
                                errorMessage = "Please enter the item name."
                            }

                            location.isBlank() -> {
                                errorMessage = "Please enter the location."
                            }

                            else -> {
                                errorMessage = ""

                                onSave(
                                    listing.copy(
                                        itemName = itemName.trim(),
                                        status = selectedStatus,
                                        category = selectedCategory,
                                        location = location.trim(),
                                        description = description.trim()
                                    ),
                                    selectedImageUri?.let {
                                        Uri.parse(it)
                                    },
                                    removeExistingImage
                                )
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Lavender,
                        contentColor = DeepCharcoal,
                        disabledContainerColor = DeepPlum,
                        disabledContentColor = SecondaryText
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Lavender,
                                strokeWidth = 2.dp
                            )

                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Text(
                            text = if (isSaving) {
                                "Saving Changes..."
                            } else {
                                "Save Changes"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSectionTitle(text: String) {
    Text(
        text = text,
        color = WarmCream,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold
    )

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun EditFormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    Column {
        Text(
            text = label,
            color = DescriptionText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    color = SecondaryText
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = WarmCream,
                unfocusedTextColor = WarmCream,
                cursorColor = Lavender,
                focusedBorderColor = Lavender,
                unfocusedBorderColor = DeepPlum,
                focusedContainerColor = JetBlack,
                unfocusedContainerColor = JetBlack
            )
        )
    }
}
