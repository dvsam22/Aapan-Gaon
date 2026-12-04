package com.dv.apna.feature.profile.presentation.screen

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dv.apna.R
import com.dv.apna.core.components.SegmentedSpinner
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthOtpFilledBg
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.home.presentation.component.ProfileAvatarWithCamera
import com.dv.apna.feature.profile.presentation.effect.EditProfileEffect
import com.dv.apna.feature.profile.presentation.event.EditProfileEvent
import com.dv.apna.feature.profile.presentation.state.EditProfileState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun EditProfileScreen(
    state: EditProfileState,
    onEvent: (EditProfileEvent) -> Unit,
    effect: Flow<EditProfileEffect>,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val configuration = LocalConfiguration.current
    val fontFamily = if (configuration.locales[0].language == "hi") NotoSansHindi else Poppins
    var genderMenuExpanded by remember { mutableStateOf(false) }

    val genderOptions = listOf(
        stringResource(id = R.string.gender_male),
        stringResource(id = R.string.gender_female),
        stringResource(id = R.string.gender_other)
    )

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onEvent(EditProfileEvent.AvatarSelected(uri.toString()))
        }
    }

    LaunchedEffect(Unit) {
        effect.collectLatest { editEffect ->
            when (editEffect) {
                EditProfileEffect.ProfileSaved -> {
                    Toast.makeText(
                        context,
                        context.getString(R.string.profile_updated_msg),
                        Toast.LENGTH_SHORT
                    ).show()
                    onNavigateBack()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Image(
            painter = painterResource(id = R.drawable.iv_bottomview),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.sdp())
        ) {
            Spacer(modifier = Modifier.height(10.sdp()))

            // Top Header: Mint pill back button + Centered "Edit Profile"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.sdp()),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    modifier = Modifier
                        .width(34.sdp())
                        .height(46.sdp())
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onNavigateBack
                        ),
                    shape = RoundedCornerShape(24.sdp()),
                    color = AuthOtpFilledBg,
                    border = BorderStroke(1.dp, Color(0xFFD9D9D9))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_left),
                            contentDescription = stringResource(id = R.string.back),
                            modifier = Modifier.size(20.sdp()),
                            tint = Color.Black
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.edit_profile),
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.ssp(),
                        color = Color.Black
                    ),
                    maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 46.sdp())
                )
            }

            Spacer(modifier = Modifier.height(22.sdp()))

            // Centered Profile Avatar + Floating Camera Badge matching Figma Group 195 + 194
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ProfileAvatarWithCamera(
                    displayName = state.fullName.ifBlank { stringResource(id = R.string.default_profile_name) },
                    avatarUri = state.avatarUri,
                    avatarSize = 92.sdp(),
                    cameraBadgeSize = 25.sdp(),
                    cameraIconSize = 14.sdp(),
                    initialFontSize = 28.ssp(),
                    fontFamily = fontFamily,
                    onPickAvatar = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(26.sdp()))

            // Section Title: "Your Information"
            Text(
                text = stringResource(id = R.string.your_information),
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.ssp(),
                    color = Color.Black
                )
            )

            Spacer(modifier = Modifier.height(14.sdp()))

            Column(verticalArrangement = Arrangement.spacedBy(10.sdp())) {
                EditProfileInputField(
                    value = state.firstName,
                    onValueChange = { onEvent(EditProfileEvent.FirstNameChanged(it)) },
                    placeholder = stringResource(id = R.string.first_name_hint),
                    fontFamily = fontFamily,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                EditProfileInputField(
                    value = state.lastName,
                    onValueChange = { onEvent(EditProfileEvent.LastNameChanged(it)) },
                    placeholder = stringResource(id = R.string.last_name_hint),
                    fontFamily = fontFamily,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                EditProfileInputField(
                    value = state.email,
                    onValueChange = { onEvent(EditProfileEvent.EmailChanged(it)) },
                    placeholder = stringResource(id = R.string.email_address_hint),
                    fontFamily = fontFamily,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )

                // Gender Selector Field matching Figma Group 200
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.sdp())
                            .clip(RoundedCornerShape(12.sdp()))
                            .background(Color.White)
                            .border(
                                width = 1.sdp(),
                                color = Color.Black.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(12.sdp())
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                focusManager.clearFocus()
                                genderMenuExpanded = true
                            }
                            .padding(horizontal = 16.sdp()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.gender.ifBlank { stringResource(id = R.string.gender_hint) },
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.ssp(),
                                color = if (state.gender.isBlank()) {
                                    Color.Black.copy(alpha = 0.30f)
                                } else {
                                    Color.Black
                                }
                            )
                        )
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(20.sdp())
                        )
                    }

                    DropdownMenu(
                        expanded = genderMenuExpanded,
                        onDismissRequest = { genderMenuExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        genderOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        style = TextStyle(
                                            fontFamily = fontFamily,
                                            fontSize = 12.ssp(),
                                            color = Color.Black
                                        )
                                    )
                                },
                                onClick = {
                                    onEvent(EditProfileEvent.GenderSelected(option))
                                    genderMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.sdp()))

            // Primary "Save Changes" Pill Button matching Figma Group 33 (0.4 alpha when disabled)
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onEvent(EditProfileEvent.SaveClicked)
                },
                enabled = state.canSaveChanges,
                shape = RoundedCornerShape(27.sdp()),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthGlowGreen,
                    contentColor = Color.White,
                    disabledContainerColor = AuthGlowGreen.copy(alpha = 0.40f),
                    disabledContentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 2.dp,
                    disabledElevation = 0.dp
                ),
                contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.sdp())
            ) {
                if (state.isSaving) {
                    SegmentedSpinner(
                        color = Color.White,
                        modifier = Modifier.size(18.sdp())
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.save_changes),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.ssp(),
                            color = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.sdp()))
        }
    }
}

@Composable
private fun EditProfileInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fontFamily: FontFamily,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.sdp())
            .clip(RoundedCornerShape(12.sdp()))
            .background(Color.White)
            .border(
                width = 1.sdp(),
                color = if (isFocused) AuthGlowGreen else Color.Black.copy(alpha = 0.20f),
                shape = RoundedCornerShape(12.sdp())
            )
            .padding(horizontal = 16.sdp()),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.ssp(),
                    color = Color.Black.copy(alpha = 0.30f)
                )
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            cursorBrush = SolidColor(AuthGlowGreen),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            textStyle = TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.ssp(),
                color = Color.Black
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EditProfileScreenPreview() {
    AapanGavTheme {
        EditProfileScreen(
            state = EditProfileState(),
            onEvent = {},
            effect = emptyFlow(),
            onNavigateBack = {}
        )
    }
}
