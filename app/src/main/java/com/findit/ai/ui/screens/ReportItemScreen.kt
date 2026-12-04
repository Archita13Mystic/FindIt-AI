
package com.findit.ai.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.findit.ai.ui.components.AppTopBar
import com.findit.ai.ui.theme.DeepCharcoal
import com.findit.ai.ui.theme.DeepPlum
import com.findit.ai.ui.theme.DescriptionText
import com.findit.ai.ui.theme.FoundCoral
import com.findit.ai.ui.theme.JetBlack
import com.findit.ai.ui.theme.Lavender
import com.findit.ai.ui.theme.LostCoral
import com.findit.ai.ui.theme.SecondaryText
import com.findit.ai.ui.theme.SoftPink
import com.findit.ai.ui.theme.WarmCream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ReportItemDraft(
    val itemName: String,
    val status: String,
    val category: String,
    val location: String,
    val description: String,
    val imageUri: String? = null
)

@Composable
fun ReportItemScreen(
    onBack: () -> Unit,
    onSubmit: (ReportItemDraft) -> Unit,
    initialStatus: String = "Lost",
    userName: String = "User",
    onHome: () -> Unit,
    onMyClaims: () -> Unit,
    onClaimRequests: () -> Unit,
    onReportItem: () -> Unit,
    onSignOut: () -> Unit,
    isSubmitting: Boolean = false,
    submissionError: String? = null
) {
    var itemName by rememberSaveable {
        mutableStateOf("")
    }

    var selectedStatus by rememberSaveable(initialStatus) {
        mutableStateOf(initialStatus)
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf("Electronics")
    }

    var location by rememberSaveable {
        mutableStateOf("")
    }

    var description by rememberSaveable {
        mutableStateOf("")
    }

    var errorMessage by rememberSaveable {
        mutableStateOf("")
    }

    var selectedImageUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri?.toString()
    }

    val imageBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        key1 = selectedImageUri
    ) {
        value = if (selectedImageUri != null) {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver
                        .openInputStream(Uri.parse(selectedImageUri))
                        ?.use { inputStream ->
                            BitmapFactory.decodeStream(inputStream)
                        }
                        ?.asImageBitmap()
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val categories = listOf(
        "Electronics",
        "Accessories",
        "Documents",
        "Clothing",
        "Books",
        "Other"
    )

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
                    title = "Report an Item",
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
                    text = "Help reunite an item with its owner.",
                    color = DescriptionText,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                FormLabel("What would you like to report?")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusOption(
                        title = "Lost Item",
                        selected = selectedStatus == "Lost",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedStatus = "Lost"
                        }
                    )

                    StatusOption(
                        title = "Found Item",
                        selected = selectedStatus == "Found",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedStatus = "Found"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                FormLabel("Item Details")

                Spacer(modifier = Modifier.height(10.dp))

                FormTextField(
                    value = itemName,
                    onValueChange = {
                        itemName = it
                        errorMessage = ""
                    },
                    placeholder = "e.g. Black backpack",
                    label = "Item name"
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

                FormTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        errorMessage = ""
                    },
                    placeholder = "e.g. Central Library",
                    label = "Location"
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
                            text = "Add details such as colour, brand, identifying marks...",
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

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Item Photo (Optional)",
                    color = WarmCream,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Add a photo to help others identify the item.",
                    color = DescriptionText,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (imageBitmap != null) {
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
                        Image(
                            bitmap = imageBitmap!!,
                            contentDescription = "Selected item photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                } else if (selectedImageUri != null) {
                    Text(
                        text = "Unable to preview this image. You can choose another.",
                        color = LostCoral,
                        fontSize = 12.sp
                    )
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
                            text = if (selectedImageUri == null) {
                                "Choose Photo"
                            } else {
                                "Change Photo"
                            },
                            fontSize = 12.sp
                        )
                    }

                    if (selectedImageUri != null) {
                        Button(
                            onClick = {
                                selectedImageUri = null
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
                                text = "Remove Photo",
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                val displayedError =
                    submissionError?.takeIf { it.isNotBlank() } ?: errorMessage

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

                                onSubmit(
                                    ReportItemDraft(
                                        itemName = itemName.trim(),
                                        status = selectedStatus,
                                        category = selectedCategory,
                                        location = location.trim(),
                                        description = description.trim(),
                                        imageUri = selectedImageUri
                                    )
                                )
                            }
                        }
                    },
                    enabled = !isSubmitting,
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
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Lavender,
                                strokeWidth = 2.dp
                            )

                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Text(
                            text = if (isSubmitting) {
                                "Uploading & Submitting..."
                            } else {
                                "Submit Report"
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
private fun FormLabel(text: String) {
    Text(
        text = text,
        color = WarmCream,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold
    )

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    label: String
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

@Composable
private fun StatusOption(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accentColor = if (title == "Lost Item") {
        LostCoral
    } else {
        FoundCoral
    }

    Card(
        onClick = onClick,
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                DeepPlum
            } else {
                JetBlack
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) {
                accentColor
            } else {
                DeepPlum
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(
                        if (selected) accentColor else SecondaryText,
                        CircleShape
                    )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = title,
                color = if (selected) accentColor else WarmCream,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
