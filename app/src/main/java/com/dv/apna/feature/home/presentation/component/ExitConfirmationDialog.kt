package com.dv.apna.feature.home.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dv.apna.R
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp

private val BrandGreen = Color(0xFF38C792)
private val LightGreenBg = Color(0xFFEFFAF6)
private val TextDark = Color(0xFF1E232C)
private val TextMuted = Color(0xFF8391A1)
private val DestructiveRed = Color(0xFFFF1414)

@Composable
fun ExitConfirmationDialog(
    onDismiss: () -> Unit,
    onExit: () -> Unit,
    onFeedback: () -> Unit
) {
    AppThemedConfirmationDialog(
        title = stringResource(id = R.string.exit_dialog_title),
        subtitle = stringResource(id = R.string.exit_dialog_subtitle),
        primaryButtonText = stringResource(id = R.string.exit_dialog_feedback_btn),
        secondaryButtonText = stringResource(id = R.string.exit_dialog_exit_btn),
        secondaryAccentColor = BrandGreen,
        onDismiss = onDismiss,
        onPrimaryClick = onFeedback,
        onSecondaryClick = onExit
    ) {
        Text(
            text = "👋",
            fontSize = 28.ssp()
        )
    }
}

@Composable
fun LogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    AppThemedConfirmationDialog(
        title = stringResource(id = R.string.logout_confirm_title),
        subtitle = stringResource(id = R.string.logout_confirm_message),
        primaryButtonText = stringResource(id = R.string.cancel),
        secondaryButtonText = stringResource(id = R.string.log_out),
        secondaryAccentColor = DestructiveRed,
        onDismiss = onDismiss,
        onPrimaryClick = onDismiss,
        onSecondaryClick = onConfirmLogout
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_profile_logout),
            contentDescription = null,
            modifier = Modifier.size(26.sdp())
        )
    }
}

@Composable
fun DeletePostConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AppThemedConfirmationDialog(
        title = stringResource(id = R.string.delete_post_confirm_title),
        subtitle = stringResource(id = R.string.delete_post_confirm_message),
        primaryButtonText = stringResource(id = R.string.cancel),
        secondaryButtonText = stringResource(id = R.string.delete_post),
        secondaryAccentColor = DestructiveRed,
        onDismiss = onDismiss,
        onPrimaryClick = onDismiss,
        onSecondaryClick = onConfirmDelete
    ) {
        Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            tint = DestructiveRed,
            modifier = Modifier.size(28.sdp())
        )
    }
}

@Composable
fun DeleteAccountConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AppThemedConfirmationDialog(
        title = stringResource(id = R.string.delete_account_confirm_title),
        subtitle = stringResource(id = R.string.delete_account_confirm_message),
        primaryButtonText = stringResource(id = R.string.cancel),
        secondaryButtonText = stringResource(id = R.string.delete_account),
        secondaryAccentColor = DestructiveRed,
        onDismiss = onDismiss,
        onPrimaryClick = onDismiss,
        onSecondaryClick = onConfirmDelete
    ) {
        Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            tint = DestructiveRed,
            modifier = Modifier.size(28.sdp())
        )
    }
}

@Composable
fun ReportSubmittedSuccessDialog(
    onDone: () -> Unit
) {
    AppThemedConfirmationDialog(
        title = stringResource(id = R.string.report_success_title),
        subtitle = stringResource(id = R.string.report_success_message),
        primaryButtonText = stringResource(id = R.string.done_btn),
        secondaryButtonText = null,
        secondaryAccentColor = BrandGreen,
        onDismiss = onDone,
        onPrimaryClick = onDone,
        onSecondaryClick = {}
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = BrandGreen,
            modifier = Modifier.size(30.sdp())
        )
    }
}

@Composable
private fun AppThemedConfirmationDialog(
    title: String,
    subtitle: String,
    primaryButtonText: String,
    secondaryButtonText: String?,
    secondaryAccentColor: Color,
    onDismiss: () -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    badgeContent: @Composable BoxScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.sdp()),
            contentAlignment = Alignment.Center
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
                        Box(
                            modifier = Modifier
                                .size(56.sdp())
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center,
                            content = badgeContent
                        )

                        Spacer(modifier = Modifier.height(14.sdp()))

                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.ssp()
                            ),
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.sdp()))

                        Text(
                            text = com.dv.apna.core.theme.bilingualText(subtitle),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.ssp(),
                                color = TextMuted
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.sdp()))

                        Button(
                            onClick = onPrimaryClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.sdp()),
                            shape = RoundedCornerShape(27.sdp()),
                            contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.sdp()),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                        ) {
                            Text(
                                text = primaryButtonText,
                                color = Color.White,
                                fontSize = 13.ssp(),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (!secondaryButtonText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.sdp()))

                            OutlinedButton(
                                onClick = onSecondaryClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.sdp()),
                                shape = RoundedCornerShape(27.sdp()),
                                contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.sdp()),
                                border = BorderStroke(1.sdp(), secondaryAccentColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = secondaryAccentColor)
                            ) {
                                Text(
                                    text = secondaryButtonText,
                                    color = secondaryAccentColor,
                                    fontSize = 13.ssp(),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
