package com.dv.apna.feature.business.presentation.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.dv.apna.core.components.AppAsyncImage
import com.dv.apna.core.theme.bilingualText
import com.dv.apna.feature.home.presentation.component.rememberVoiceSearchLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.business.presentation.event.AddBusinessEvent
import com.dv.apna.feature.business.presentation.state.AddBusinessState
import com.dv.apna.feature.business.presentation.util.BusinessCategoryHierarchy
import java.net.URLEncoder

private val BrandGreen = Color(0xFF38C792)
private val BrandGreenDark = Color(0xFF2CA074)
private val LightGreenBg = Color(0xFFEFFAF6)
private val BorderGray = Color(0xFFD9D9D9)
private val TextDark = Color(0xFF1E232C)
private val TextMuted = Color(0xFF8391A1)

@Composable
fun AddBusinessScreen(
    state: AddBusinessState,
    onEvent: (AddBusinessEvent) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MintGradientStart, MintGradientMiddle, MintGradientEnd)))
    ) {
        val (bottomImage, mainContent) = createRefs()

        Image(
            painter = painterResource(id = R.drawable.iv_bottomview),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(bottomImage) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .constrainAs(mainContent) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        ) {
            AddBusinessTopBar(
                title = stringResource(id = R.string.add_business_title),
                onBackClick = onNavigateBack
            )

            if (state.isSubmittedSuccess) {
                SuccessSubmissionView(
                    state = state,
                    onSendWhatsApp = {
                        sendBusinessViaWhatsApp(context, state)
                    },
                    onGoBack = {
                        onEvent(AddBusinessEvent.ResetForm)
                        onNavigateBack()
                    }
                )
            } else {
                BusinessFormContent(
                    state = state,
                    onEvent = onEvent
                )
            }
        }
    }
}

@Composable
private fun AddBusinessTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.sdp(), vertical = 12.sdp()),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            modifier = Modifier
                .width(34.sdp())
                .height(46.sdp())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onBackClick() },
            shape = RoundedCornerShape(24.sdp()),
            color = LightGreenBg,
            border = BorderStroke(1.sdp(), BorderGray)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_left),
                    contentDescription = "Back",
                    modifier = Modifier.size(20.sdp()),
                    tint = Color.Black
                )
            }
        }

        Text(
            text = bilingualText(title),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.ssp()
            ),
            color = TextDark,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 46.sdp())
        )
    }
}

@Composable
private fun BusinessFormContent(
    state: AddBusinessState,
    onEvent: (AddBusinessEvent) -> Unit
) {
    val scrollState = rememberScrollState()

    val mainCategories = state.mainCategories
    val subcategories = remember(state.selectedMainCategory, state.subcategoriesByMain) {
        state.subcategoriesByMain[state.selectedMainCategory].orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.sdp(), vertical = 8.sdp())
    ) {
        // Main Input Fields Card - Matching ServiceCard style
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.sdp()),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.sdp())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.sdp())
                    .background(LightGreenBg, RoundedCornerShape(8.sdp()))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.sdp())
                ) {
                    val nameVoicePrompt = stringResource(id = R.string.full_name_placeholder)
                    val launchVoiceName = rememberVoiceSearchLauncher(
                        prompt = nameVoicePrompt,
                        languageTag = "hi-IN"
                    ) { spoken ->
                        val updated = if (state.businessName.isBlank()) spoken else "${state.businessName.trimEnd()} $spoken"
                        onEvent(AddBusinessEvent.BusinessNameChanged(updated))
                    }

                    val addressVoicePrompt = stringResource(id = R.string.address_placeholder)
                    val launchVoiceAddress = rememberVoiceSearchLauncher(
                        prompt = addressVoicePrompt,
                        languageTag = "hi-IN"
                    ) { spoken ->
                        val updated = if (state.address.isBlank()) spoken else "${state.address.trimEnd()} $spoken"
                        onEvent(AddBusinessEvent.AddressChanged(updated))
                    }

                    val voicePrompt = stringResource(id = R.string.description_placeholder)
                    val launchVoiceDetails = rememberVoiceSearchLauncher(
                        prompt = voicePrompt,
                        languageTag = "hi-IN"
                    ) { spoken ->
                        val updated = if (state.description.isBlank()) {
                            spoken
                        } else {
                            "${state.description.trimEnd()} $spoken"
                        }.take(500)
                        onEvent(AddBusinessEvent.DescriptionChanged(updated))
                    }

                    // 1. Main Category Dropdown
                    CategoryDropdownField(
                        label = stringResource(id = R.string.category_label),
                        placeholder = stringResource(id = R.string.select_category_placeholder),
                        selectedCategory = state.selectedMainCategory,
                        categories = mainCategories,
                        onCategorySelected = { onEvent(AddBusinessEvent.MainCategorySelected(it)) }
                    )

                    // Sub-category Dropdown (Shown only if category has subcategories)
                    if (subcategories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.sdp()))

                        CategoryDropdownField(
                            label = stringResource(id = R.string.sub_category_label),
                            placeholder = stringResource(id = R.string.select_subcategory_placeholder),
                            selectedCategory = state.selectedSubCategory,
                            categories = subcategories,
                            onCategorySelected = { onEvent(AddBusinessEvent.SubCategorySelected(it)) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.sdp()))

                    // 2. Name (Single line + voice input)
                    FormField(
                        label = stringResource(id = R.string.full_name_label),
                        placeholder = stringResource(id = R.string.full_name_placeholder),
                        value = state.businessName,
                        onValueChange = { onEvent(AddBusinessEvent.BusinessNameChanged(it)) },
                        singleLine = true,
                        onVoiceClick = launchVoiceName
                    )

                    Spacer(modifier = Modifier.height(12.sdp()))

                    // 3. Village (Single line + voice input)
                    FormField(
                        label = stringResource(id = R.string.address_label),
                        placeholder = stringResource(id = R.string.address_placeholder),
                        value = state.address,
                        onValueChange = { onEvent(AddBusinessEvent.AddressChanged(it)) },
                        singleLine = true,
                        onVoiceClick = launchVoiceAddress
                    )

                    Spacer(modifier = Modifier.height(12.sdp()))

                    // 4. Phone Number (Single line)
                    FormField(
                        label = stringResource(id = R.string.mobile_number_label),
                        placeholder = stringResource(id = R.string.mobile_number_placeholder),
                        value = state.phoneNumber,
                        onValueChange = { onEvent(AddBusinessEvent.PhoneNumberChanged(it)) },
                        keyboardType = KeyboardType.Phone,
                        leadingText = "+91 ",
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.sdp()))

                    // 5. Details/Note (Multi line, max 500 chars + voice input)
                    FormField(
                        label = "Details/Note",
                        placeholder = stringResource(id = R.string.description_placeholder),
                        value = state.description,
                        onValueChange = { onEvent(AddBusinessEvent.DescriptionChanged(it.take(500))) },
                        singleLine = false,
                        minLines = 3,
                        maxChars = 500,
                        onVoiceClick = launchVoiceDetails
                    )

                    Spacer(modifier = Modifier.height(12.sdp()))

                    val photoPickerLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.PickVisualMedia()
                    ) { uri ->
                        if (uri != null) {
                            onEvent(AddBusinessEvent.ImageSelected(uri.toString()))
                        }
                    }

                    Text(
                        text = "Shop / Profile Photo (Optional)",
                        color = TextDark,
                        fontSize = 12.ssp(),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.sdp()))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !state.isLoading) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        shape = RoundedCornerShape(10.sdp()),
                        color = Color.White,
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        if (!state.selectedImageUri.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.sdp()),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppAsyncImage(
                                    model = state.selectedImageUri,
                                    contentDescription = "Selected photo",
                                    contentScale = ContentScale.Crop,
                                    loaderSize = 18.sdp(),
                                    modifier = Modifier
                                        .size(54.sdp())
                                        .clip(RoundedCornerShape(8.sdp()))
                                )
                                Spacer(modifier = Modifier.width(10.sdp()))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Photo selected",
                                        color = TextDark,
                                        fontSize = 12.ssp(),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Tap to change",
                                        color = BrandGreen,
                                        fontSize = 11.ssp()
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .size(28.sdp())
                                        .clickable(enabled = !state.isLoading) {
                                            onEvent(AddBusinessEvent.ImageSelected(null))
                                        },
                                    shape = CircleShape,
                                    color = Color(0xFFF3F4F6)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove photo",
                                            tint = TextMuted,
                                            modifier = Modifier.size(16.sdp())
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.sdp(), vertical = 14.sdp()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddAPhoto,
                                    contentDescription = null,
                                    tint = BrandGreen,
                                    modifier = Modifier.size(18.sdp())
                                )
                                Spacer(modifier = Modifier.width(8.sdp()))
                                Text(
                                    text = "Add shop or profile photo (Optional)",
                                    color = TextMuted,
                                    fontSize = 12.ssp(),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Error Message Display
                    if (state.errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.sdp()))
                        Text(
                            text = bilingualText(state.errorMessage.asString()),
                            color = Color(0xFFD32F2F),
                            fontSize = 11.ssp(),
                            lineHeight = 14.ssp(),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(18.sdp()))

                    // Submit Button - App theme pill shape and color
                    Button(
                        onClick = { onEvent(AddBusinessEvent.Submit) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.sdp()),
                        shape = RoundedCornerShape(27.sdp()),
                        contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandGreen,
                            contentColor = Color.White,
                            disabledContainerColor = BrandGreen.copy(alpha = 0.4f),
                            disabledContentColor = Color.White
                        ),
                        enabled = !state.isLoading
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.sdp()),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.sdp()))
                            Text(
                                text = bilingualText(stringResource(id = R.string.submitting)),
                                color = Color.White,
                                fontSize = 13.ssp(),
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = bilingualText(stringResource(id = R.string.submit_business)),
                                color = Color.White,
                                fontSize = 14.ssp(),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.sdp()))
    }
}

@Composable
private fun FormField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingText: String? = null,
    maxChars: Int? = null,
    onVoiceClick: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = bilingualText(label),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.ssp()
            ),
            color = TextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(5.sdp()))

        val containerModifier = if (singleLine) {
            Modifier
                .fillMaxWidth()
                .height(40.sdp())
                .clip(RoundedCornerShape(10.sdp()))
                .background(Color.White)
                .border(1.sdp(), BorderGray, RoundedCornerShape(10.sdp()))
                .padding(horizontal = 12.sdp())
        } else {
            Modifier
                .fillMaxWidth()
                .heightIn(min = 80.sdp())
                .clip(RoundedCornerShape(10.sdp()))
                .background(Color.White)
                .border(1.sdp(), BorderGray, RoundedCornerShape(10.sdp()))
                .padding(horizontal = 12.sdp(), vertical = 10.sdp())
        }

        Box(
            modifier = containerModifier,
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
        ) {
            Row(
                modifier = if (singleLine) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                if (leadingText != null) {
                    Text(
                        text = leadingText,
                        color = BrandGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.ssp(),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(4.sdp()))
                }

                BasicTextField(
                    value = value,
                    onValueChange = { newValue ->
                        val capped = if (maxChars != null) newValue.take(maxChars) else newValue
                        onValueChange(capped)
                    },
                    singleLine = singleLine,
                    maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                    minLines = minLines,
                    cursorBrush = SolidColor(BrandGreen),
                    textStyle = TextStyle(
                        color = TextDark,
                        fontSize = 13.ssp(),
                        fontWeight = FontWeight.Normal
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    modifier = Modifier
                        .weight(1f)
                        .then(if (!singleLine && maxChars != null) Modifier.padding(bottom = 18.sdp()) else Modifier),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = bilingualText(placeholder),
                                    color = TextMuted,
                                    fontSize = 12.ssp(),
                                    maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = !singleLine
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                if (onVoiceClick != null) {
                    Spacer(modifier = Modifier.width(8.sdp()))
                    Surface(
                        modifier = Modifier
                            .size(28.sdp())
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onVoiceClick
                            ),
                        shape = CircleShape,
                        color = LightGreenBg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_mic_voice),
                                contentDescription = "Voice Input",
                                tint = BrandGreen,
                                modifier = Modifier.size(15.sdp())
                            )
                        }
                    }
                }
            }

            if (maxChars != null && !singleLine) {
                Text(
                    text = "${value.length}/$maxChars",
                    color = TextMuted,
                    fontSize = 10.ssp(),
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdownField(
    label: String,
    placeholder: String,
    selectedCategory: String,
    categories: List<String>,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = bilingualText(label),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.ssp()
            ),
            color = TextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(5.sdp()))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.sdp())
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                    .clip(RoundedCornerShape(10.sdp()))
                    .background(Color.White)
                    .border(1.sdp(), BorderGray, RoundedCornerShape(10.sdp()))
                    .padding(horizontal = 12.sdp()),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bilingualText(if (selectedCategory.isNotBlank()) selectedCategory else placeholder),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 12.ssp(),
                            color = if (selectedCategory.isBlank()) TextMuted else TextDark
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        softWrap = false,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.sdp()))

                    Icon(
                        painter = painterResource(id = R.drawable.arrow_left),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(16.sdp())
                            .rotate(if (expanded) 90f else -90f)
                    )
                }
            }

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .border(1.sdp(), BrandGreen, RoundedCornerShape(12.sdp())),
                containerColor = Color.White,
                shape = RoundedCornerShape(12.sdp())
            ) {
                categories.forEachIndexed { index, category ->
                    val isSelected = category == selectedCategory
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = bilingualText(category),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 12.ssp(),
                                        color = if (isSelected) BrandGreenDark else TextDark,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(8.sdp()))

                                // Radio Selection Indicator matching VillageSelector
                                Box(
                                    modifier = Modifier
                                        .size(16.sdp())
                                        .border(1.sdp(), BrandGreen, CircleShape)
                                        .padding(3.sdp())
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(BrandGreen, CircleShape)
                                        )
                                    }
                                }
                            }
                        },
                        onClick = {
                            onCategorySelected(category)
                            expanded = false
                        }
                    )
                    if (index < categories.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.sdp()),
                            thickness = 1.sdp(),
                            color = BrandGreen.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuccessSubmissionView(
    state: AddBusinessState,
    onSendWhatsApp: () -> Unit,
    onGoBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.sdp(), vertical = 24.sdp()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.sdp()),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.sdp())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.sdp())
                    .background(LightGreenBg, RoundedCornerShape(8.sdp()))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.sdp()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(56.sdp())
                    )

                    Spacer(modifier = Modifier.height(14.sdp()))

                    Text(
                        text = stringResource(id = R.string.business_submit_success_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.ssp()
                        ),
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.sdp()))

                    Text(
                        text = bilingualText(stringResource(id = R.string.business_submit_success_desc)),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.ssp(),
                            color = TextMuted
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.sdp()))

                    // WhatsApp Button - matching app pill shape
                    Button(
                        onClick = onSendWhatsApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.sdp()),
                        shape = RoundedCornerShape(27.sdp()),
                        contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.iv_whatsapp),
                                contentDescription = "WhatsApp",
                                modifier = Modifier.size(22.sdp())
                            )
                            Spacer(modifier = Modifier.width(8.sdp()))
                            Text(
                                text = bilingualText(stringResource(id = R.string.send_on_whatsapp)),
                                color = Color.White,
                                fontSize = 13.ssp(),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.sdp()))

                    // Home Button - matching app pill shape
                    OutlinedButton(
                        onClick = onGoBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.sdp()),
                        shape = RoundedCornerShape(27.sdp()),
                        contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp),
                        border = BorderStroke(1.sdp(), BrandGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandGreen)
                    ) {
                        Text(
                            text = bilingualText(stringResource(id = R.string.go_to_home)),
                            color = BrandGreen,
                            fontSize = 13.ssp(),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun sendBusinessViaWhatsApp(context: Context, state: AddBusinessState) {
    val categoryDisplay = if (state.selectedSubCategory.isNotBlank()) {
        "${state.selectedMainCategory} > ${state.selectedSubCategory}"
    } else {
        state.selectedMainCategory.ifBlank { state.selectedCategory }
    }

    val photoLine = if (!state.uploadedImageUrl.isNullOrBlank()) {
        "\n        🖼️ फोटो: ${state.uploadedImageUrl}"
    } else {
        ""
    }
    val message = """
        *नया व्यवसाय / सेवा पंजीकरण (Aapan Gaon App)*
        👤 नाम: ${state.contactName}
        🏪 दुकान/सेवा का नाम: ${state.businessName}
        📂 श्रेणी: $categoryDisplay
        📞 मोबाइल: ${state.phoneNumber}
        📍 पता/गांव: ${state.address}
        📝 विवरण: ${state.description.ifBlank { "लागू नहीं" }}$photoLine
    """.trimIndent()

    val adminNumber = "918418931780"
    val encoded = URLEncoder.encode(message, "UTF-8")
    val url = "https://api.whatsapp.com/send?phone=$adminNumber&text=$encoded"
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(Intent.createChooser(sendIntent, "WhatsApp"))
    }
}
