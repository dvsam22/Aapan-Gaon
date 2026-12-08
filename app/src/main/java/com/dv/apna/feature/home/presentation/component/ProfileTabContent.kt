package com.dv.apna.feature.home.presentation.component

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dv.apna.R
import com.dv.apna.core.components.AppAsyncImage
import com.dv.apna.core.datastore.StoredUserProfile
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthLinkGreen
import com.dv.apna.core.theme.AuthOtpFilledBg
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.rateApp
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.shareApp
import com.dv.apna.core.utils.ssp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest

private val ProfileLogoutRed = Color(0xFFFF1414)
private val ProfileArrowMuted = Color.Black.copy(alpha = 0.40f)

private data class ProfileMenuEntry(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val titleRes: Int,
    val onClick: () -> Unit
)

@Composable
fun ProfileTabContent(
    selectedVillage: String?,
    storedProfile: StoredUserProfile,
    onAvatarSelected: (String) -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToChangeVillage: () -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onLogout: () -> Unit,
    isDeletingAccount: Boolean = false,
    onDeleteAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val fontFamily = if (configuration.locales[0].language == "hi") NotoSansHindi else Poppins

    val authUser = remember {
        try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
    }
    val defaultName = stringResource(id = R.string.default_profile_name)
    val displayName = storedProfile.fullName.takeIf { it.isNotBlank() }
        ?: authUser?.displayName?.takeIf { it.isNotBlank() }
        ?: authUser?.email?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: defaultName
    val userEmail = storedProfile.email.takeIf { it.isNotBlank() }
        ?: authUser?.email?.takeIf { it.isNotBlank() }
        ?: selectedVillage?.takeIf { it.isNotBlank() }
        ?: ""
    val avatarUri = storedProfile.avatarUri ?: authUser?.photoUrl?.toString()

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onAvatarSelected(uri.toString())
            Toast.makeText(
                context,
                context.getString(R.string.profile_updated_msg),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirmLogout = {
                showLogoutDialog = false
                try {
                    FirebaseAuth.getInstance().signOut()
                } catch (_: Exception) {
                }
                onLogout()
            }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountConfirmationDialog(
            onDismiss = { showDeleteAccountDialog = false },
            onConfirmDelete = {
                showDeleteAccountDialog = false
                onDeleteAccount()
            }
        )
    }

    val menuItems = remember(
        onNavigateToChangeVillage,
        onNavigateToAboutUs,
        onNavigateToPrivacyPolicy,
        onNavigateToTerms
    ) {
        listOf(
            ProfileMenuEntry(R.drawable.ic_profile_village, R.string.change_village, onNavigateToChangeVillage),
            ProfileMenuEntry(R.drawable.ic_profile_about, R.string.about_us, onNavigateToAboutUs),
            ProfileMenuEntry(R.drawable.ic_profile_privacy, R.string.privacy_policy, onNavigateToPrivacyPolicy),
            ProfileMenuEntry(R.drawable.ic_profile_terms, R.string.terms_and_conditions, onNavigateToTerms),
            ProfileMenuEntry(R.drawable.ic_profile_share, R.string.share_app) { context.shareApp() },
            ProfileMenuEntry(R.drawable.ic_profile_rate, R.string.rate_us) { context.rateApp() }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Image(
            painter = painterResource(id = R.drawable.iv_bottomview),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.sdp()),
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.sdp())
        ) {
            Spacer(modifier = Modifier.height(10.sdp()))

            Text(
                text = stringResource(id = R.string.my_profile),
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.ssp(),
                    color = Color.Black
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.sdp()))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.sdp())
            ) {
                ProfileAvatarWithCamera(
                    displayName = displayName,
                    avatarUri = avatarUri,
                    avatarSize = 72.sdp(),
                    cameraBadgeSize = 25.sdp(),
                    cameraIconSize = 14.sdp(),
                    initialFontSize = 22.ssp(),
                    fontFamily = fontFamily,
                    onPickAvatar = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.ssp(),
                            lineHeight = 16.ssp(),
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            color = Color.Black
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (userEmail.isNotBlank()) {
                        Spacer(modifier = Modifier.height(1.sdp()))
                        Text(
                            text = userEmail,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.ssp(),
                                lineHeight = 13.ssp(),
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                color = Color.Black.copy(alpha = 0.70f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(2.sdp()))

                    Surface(
                        onClick = onNavigateToEditProfile,
                        shape = RoundedCornerShape(6.sdp()),
                        color = AuthGlowGreen
                    ) {
                        Text(
                            text = stringResource(id = R.string.edit_profile),
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.ssp(),
                                color = Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 12.sdp(), vertical = 5.sdp())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.sdp()))

            menuItems.forEach { entry ->
                ProfileMenuRow(
                    iconRes = entry.iconRes,
                    title = stringResource(id = entry.titleRes),
                    fontFamily = fontFamily,
                    isDestructive = false,
                    onClick = entry.onClick
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.sdp()),
                thickness = 1.dp,
                color = Color.Black.copy(alpha = 0.20f)
            )

            ProfileMenuRow(
                iconRes = R.drawable.ic_profile_logout,
                title = stringResource(id = R.string.log_out),
                fontFamily = fontFamily,
                isDestructive = true,
                onClick = { showLogoutDialog = true }
            )

            Spacer(modifier = Modifier.height(110.sdp()))
        }

        // Centered Delete Account action at the bottom above the floating navigation bar
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.sdp())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (!isDeletingAccount) {
                        showDeleteAccountDialog = true
                    }
                }
                .padding(horizontal = 16.sdp(), vertical = 8.sdp()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.sdp())
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = ProfileLogoutRed,
                modifier = Modifier.size(16.sdp())
            )
            Text(
                text = stringResource(id = R.string.delete_account),
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.ssp(),
                    color = ProfileLogoutRed
                )
            )
        }
    }
}

@Composable
fun ProfileAvatarWithCamera(
    displayName: String,
    avatarUri: String?,
    avatarSize: Dp,
    cameraBadgeSize: Dp,
    cameraIconSize: Dp,
    initialFontSize: TextUnit,
    fontFamily: FontFamily,
    onPickAvatar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(avatarSize)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onPickAvatar
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(AuthOtpFilledBg)
                .border(1.dp, AuthGlowGreen.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!avatarUri.isNullOrBlank()) {
                AppAsyncImage(
                    model = avatarUri,
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    loaderSize = 20.sdp(),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = displayName.firstOrNull()?.uppercase() ?: "A",
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = initialFontSize,
                        color = AuthLinkGreen
                    )
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(cameraBadgeSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = stringResource(id = R.string.change_photo),
                    tint = Color.Black,
                    modifier = Modifier.size(cameraIconSize)
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    @DrawableRes iconRes: Int?,
    title: String,
    fontFamily: FontFamily,
    isDestructive: Boolean,
    onClick: () -> Unit,
    iconVector: ImageVector? = null
) {
    val textColor = if (isDestructive) ProfileLogoutRed else Color.Black

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.sdp()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.sdp())
        ) {
            if (iconVector != null) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(18.sdp())
                )
            } else if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(18.sdp())
                )
            }
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.ssp(),
                    color = textColor
                )
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.arrow_circle_right),
            contentDescription = null,
            tint = ProfileArrowMuted,
            modifier = Modifier.size(18.sdp())
        )
    }
}
