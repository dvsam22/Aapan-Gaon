package com.dv.apna.feature.auth.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.dv.apna.R
import com.dv.apna.core.theme.AuthBackground
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthGoogleBlue
import com.dv.apna.core.theme.AuthGoogleBorder
import com.dv.apna.core.theme.AuthGoogleGreen
import com.dv.apna.core.theme.AuthGoogleRed
import com.dv.apna.core.theme.AuthGoogleText
import com.dv.apna.core.theme.AuthGoogleYellow
import com.dv.apna.core.theme.AuthLinkGreen
import com.dv.apna.core.theme.AuthOtpFilledBg
import com.dv.apna.core.theme.ErrorRed
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp

@Composable
internal fun rememberAuthFontFamily(): FontFamily {
    val configuration = LocalConfiguration.current
    val isHindi = configuration.locales[0].language == "hi"
    return if (isHindi) NotoSansHindi else Poppins
}

/**
 * Full-screen auth backdrop matching Figma CSS (#EDF1F3 base + top blurred #38C792 glow).
 */
@Composable
fun AuthScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AuthBackground)
            .drawBehind {
                val glowRadius = size.width * 0.95f
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to AuthGlowGreen.copy(alpha = 0.48f),
                            0.42f to AuthGlowGreen.copy(alpha = 0.20f),
                            0.75f to AuthGlowGreen.copy(alpha = 0.05f),
                            1.0f to Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, -size.height * 0.03f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(size.width * 0.5f, -size.height * 0.03f)
                )
            },
        content = content
    )
}

/**
 * Centered square white badge containing the Apna Gaon leaf emblem.
 */
@Composable
fun AuthLogoBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .size(54.sdp())
            .clip(RoundedCornerShape(12.sdp())),
        shape = RoundedCornerShape(12.sdp()),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.trasparent_logo),
                contentDescription = stringResource(id = R.string.app_name),
                modifier = Modifier.requiredSize(66.sdp())
            )
        }
    }
}

/**
 * Compact white pill-cornered auth input field matching Figma CSS (radius 12, rgba(0,0,0,0.3) hint).
 */
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    errorMessage: String? = null,
    defaultBorderColor: Color? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val authFont = rememberAuthFontFamily()
    var isFocused by remember { mutableStateOf(false) }
    val hasError = !errorMessage.isNullOrBlank()
    val outlineColor = when {
        hasError -> ErrorRed.copy(alpha = 0.8f)
        isFocused || value.isNotEmpty() -> AuthGlowGreen
        else -> defaultBorderColor
    }
    val outlineWidth = 1.sdp()
    val visualTransformation = if (isPassword && !passwordVisible) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.sdp())
                .clip(RoundedCornerShape(12.sdp()))
                .background(Color.White)
                .then(
                    if (outlineColor != null) {
                        Modifier.border(
                            width = outlineWidth,
                            color = outlineColor,
                            shape = RoundedCornerShape(12.sdp())
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(start = 14.sdp(), end = if (isPassword) 4.sdp() else 14.sdp()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = authFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.ssp(),
                            letterSpacing = (-0.01).em,
                            color = Color.Black.copy(alpha = 0.30f)
                        ),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = authFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.ssp(),
                        letterSpacing = (-0.01).em,
                        color = Color.Black
                    ),
                    cursorBrush = SolidColor(AuthGlowGreen),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                )
            }

            if (isPassword && onTogglePasswordVisibility != null) {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    modifier = Modifier.size(34.sdp())
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Outlined.Visibility
                        } else {
                            Icons.Outlined.VisibilityOff
                        },
                        contentDescription = stringResource(id = R.string.toggle_password_visibility),
                        tint = Color.Black.copy(alpha = 0.30f),
                        modifier = Modifier.size(16.sdp())
                    )
                }
            }
        }

        if (hasError) {
            Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = authFont,
                    fontSize = 10.ssp(),
                    color = ErrorRed
                ),
                modifier = Modifier.padding(start = 6.sdp(), top = 4.sdp())
            )
        }
    }
}

/**
 * Compact square checkbox + label matching Figma Rectangle 22 (1.5px border, 3px radius).
 */
@Composable
fun AuthRememberMeCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val authFont = rememberAuthFontFamily()
    Row(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { onCheckedChange(!checked) }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(15.sdp())
                .clip(RoundedCornerShape(3.sdp()))
                .background(if (checked) AuthGlowGreen else Color.Transparent)
                .border(
                    width = 1.4.dp,
                    color = if (checked) AuthGlowGreen else Color.Black.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(3.sdp())
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.sdp())
                )
            }
        }
        Spacer(modifier = Modifier.width(7.sdp()))
        Text(
            text = label,
            style = TextStyle(
                fontFamily = authFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.ssp(),
                letterSpacing = (-0.01).em,
                color = Color.Black.copy(alpha = 0.50f)
            )
        )
    }
}

/**
 * Primary green pill CTA with layered soft shadow matching Figma Group 33 / Rectangle 13.
 */
@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    containerAlpha: Float = 1f
) {
    val authFont = rememberAuthFontFamily()
    val buttonShape = RoundedCornerShape(27.sdp())
    val hasShadow = containerAlpha >= 0.99f && enabled

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthGlowGreen.copy(alpha = containerAlpha),
            contentColor = Color.White,
            disabledContainerColor = AuthGlowGreen.copy(alpha = 0.40f),
            disabledContentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (hasShadow) 8.dp else 0.dp,
            pressedElevation = if (hasShadow) 3.dp else 0.dp,
            disabledElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(40.sdp())
            .then(
                if (hasShadow) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = buttonShape,
                        ambientColor = Color.Black.copy(alpha = 0.14f),
                        spotColor = Color.Black.copy(alpha = 0.16f)
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.sdp())
            )
        } else {
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = authFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.ssp(),
                    color = Color.White
                )
            )
        }
    }
}

/**
 * Horizontal rule divider with centered "Or" text matching Figma Group 137.
 */
@Composable
fun AuthOrDivider(
    text: String,
    modifier: Modifier = Modifier
) {
    val authFont = rememberAuthFontFamily()
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = Color.Black.copy(alpha = 0.20f)
        )
        Text(
            text = text,
            style = TextStyle(
                fontFamily = authFont,
                fontWeight = FontWeight.Normal,
                fontSize = 11.ssp(),
                letterSpacing = (-0.01).em,
                color = Color.Black
            ),
            modifier = Modifier.padding(horizontal = 12.sdp())
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = Color.Black.copy(alpha = 0.20f)
        )
    }
}

/**
 * Secondary Google Sign-In button matching Figma "Another Step login" (#FFFFFF, #EFF0F6 border, #1A1C1E text).
 */
@Composable
fun AuthGoogleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    shape: RoundedCornerShape = RoundedCornerShape(12.sdp()),
    heightDp: Int = 40
) {
    val configuration = LocalConfiguration.current
    val isHindi = configuration.locales[0].language == "hi"
    val buttonFont = if (isHindi) NotoSansHindi else FontFamily.SansSerif

    OutlinedButton(
        onClick = onClick,
        enabled = !isLoading,
        shape = shape,
        border = BorderStroke(1.dp, AuthGoogleBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = AuthGoogleText
        ),
        contentPadding = PaddingValues(horizontal = 16.sdp()),
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.sdp())
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = Color(0xFF102A1E).copy(alpha = 0.10f),
                spotColor = Color(0xFF102A1E).copy(alpha = 0.12f)
            )
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = AuthGlowGreen,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.sdp())
                )
            } else {
                GoogleGVectorIcon(modifier = Modifier.size(17.sdp()))
                Spacer(modifier = Modifier.width(9.sdp()))
                Text(
                    text = text,
                    style = TextStyle(
                        fontFamily = buttonFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.ssp(),
                        letterSpacing = (-0.01).em,
                        color = AuthGoogleText
                    )
                )
            }
        }
    }
}

/**
 * Centered bold heading matching Figma Poppins SemiBold #000000 auth headers.
 */
@Composable
fun AuthScreenTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    val authFont = rememberAuthFontFamily()
    Text(
        text = text,
        style = TextStyle(
            fontFamily = authFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.ssp(),
            lineHeight = 32.ssp(),
            color = Color.Black
        ),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

/**
 * Two-tone footer prompt ("prefix" in rgba(0,0,0,0.5) + clickable "actionText" in #2CA074).
 */
@Composable
fun AuthFooterLink(
    prefixText: String,
    actionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val authFont = rememberAuthFontFamily()
    val annotated = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = Color.Black.copy(alpha = 0.50f),
                fontWeight = FontWeight.Normal
            )
        ) {
            append(prefixText)
        }
        withStyle(
            SpanStyle(
                color = AuthLinkGreen,
                fontWeight = FontWeight.Medium
            )
        ) {
            append(actionText)
        }
    }

    Text(
        text = annotated,
        style = TextStyle(
            fontFamily = authFont,
            fontSize = 11.ssp(),
            letterSpacing = (-0.01).em
        ),
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.sdp())
    )
}

/**
 * 6-box OTP entry matching Figma Group 203 (#EFFAF6 + #38C792 border when active/filled, #FFFFFF + "-" when empty).
 */
@Composable
fun AuthOtpInput(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    errorMessage: String? = null,
    onDone: () -> Unit = {}
) {
    val authFont = rememberAuthFontFamily()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember { mutableStateOf(false) }
    val hasError = !errorMessage.isNullOrBlank()

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                },
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = code,
                onValueChange = { raw ->
                    val filtered = raw.filter(Char::isDigit).take(length)
                    onCodeChange(filtered)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                textStyle = TextStyle(color = Color.Transparent),
                cursorBrush = SolidColor(Color.Transparent),
                modifier = Modifier
                    .size(1.dp)
                    .alpha(0f)
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.sdp())
            ) {
                for (index in 0 until length) {
                    val digit = code.getOrNull(index)
                    val isCurrentSlot = isFocused && index == code.length.coerceAtMost(length - 1)
                    val isHighlighted = digit != null || isCurrentSlot

                    val boxBackground = if (isHighlighted && !hasError) {
                        AuthOtpFilledBg
                    } else {
                        Color.White
                    }
                    val borderColor = when {
                        hasError -> ErrorRed.copy(alpha = 0.85f)
                        isHighlighted -> AuthGlowGreen
                        else -> null
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.sdp())
                            .clip(RoundedCornerShape(10.sdp()))
                            .background(boxBackground)
                            .then(
                                if (borderColor != null) {
                                    Modifier.border(
                                        width = 1.sdp(),
                                        color = borderColor,
                                        shape = RoundedCornerShape(10.sdp())
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = digit?.toString() ?: "-",
                            style = TextStyle(
                                fontFamily = authFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.ssp(),
                                letterSpacing = (-0.01).em,
                                color = Color.Black
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (hasError) {
            Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = authFont,
                    fontSize = 10.ssp(),
                    color = ErrorRed
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.sdp())
            )
        }
    }
}

/**
 * Crisp 4-color Google "G" vector drawn on a 24x24 viewport matching Figma Google CSS colors.
 */
@Composable
private fun GoogleGVectorIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val scaleFactor = size.minDimension / 24f
        scale(scaleFactor, scaleFactor, pivot = Offset.Zero) {
            // Blue (#4285F4) - right bar & lower-right arc
            val bluePath = Path().apply {
                moveTo(23.745f, 12.27f)
                cubicTo(23.745f, 11.48f, 23.675f, 10.73f, 23.555f, 10f)
                lineTo(12.255f, 10f)
                lineTo(12.255f, 14.51f)
                lineTo(18.725f, 14.51f)
                cubicTo(18.435f, 15.99f, 17.585f, 17.24f, 16.325f, 18.09f)
                lineTo(16.325f, 21.09f)
                lineTo(20.185f, 21.09f)
                cubicTo(22.445f, 19f, 23.745f, 15.92f, 23.745f, 12.27f)
                close()
            }
            drawPath(bluePath, color = AuthGoogleBlue)

            // Green (#34A853) - bottom arc
            val greenPath = Path().apply {
                moveTo(12.255f, 24f)
                cubicTo(15.495f, 24f, 18.205f, 22.92f, 20.185f, 21.09f)
                lineTo(16.325f, 18.09f)
                cubicTo(15.245f, 18.81f, 13.875f, 19.25f, 12.255f, 19.25f)
                cubicTo(9.125f, 19.25f, 6.475f, 17.14f, 5.525f, 14.29f)
                lineTo(1.545f, 14.29f)
                lineTo(1.545f, 17.38f)
                cubicTo(3.515f, 21.3f, 7.565f, 24f, 12.255f, 24f)
                close()
            }
            drawPath(greenPath, color = AuthGoogleGreen)

            // Yellow (#FBBC05) - left arc
            val yellowPath = Path().apply {
                moveTo(5.525f, 14.29f)
                cubicTo(5.275f, 13.57f, 5.145f, 12.8f, 5.145f, 12f)
                cubicTo(5.145f, 11.2f, 5.285f, 10.43f, 5.525f, 9.71f)
                lineTo(5.525f, 6.62f)
                lineTo(1.545f, 6.62f)
                cubicTo(0.725f, 8.24f, 0.255f, 10.06f, 0.255f, 12f)
                cubicTo(0.255f, 13.94f, 0.725f, 15.76f, 1.545f, 17.38f)
                lineTo(5.525f, 14.29f)
                close()
            }
            drawPath(yellowPath, color = AuthGoogleYellow)

            // Red (#EB4335) - top arc
            val redPath = Path().apply {
                moveTo(12.255f, 4.75f)
                cubicTo(14.025f, 4.75f, 15.605f, 5.36f, 16.855f, 6.55f)
                lineTo(20.275f, 3.13f)
                cubicTo(18.195f, 1.19f, 15.495f, 0f, 12.255f, 0f)
                cubicTo(7.565f, 0f, 3.515f, 2.7f, 1.545f, 6.62f)
                lineTo(5.525f, 9.71f)
                cubicTo(6.475f, 6.86f, 9.125f, 4.75f, 12.255f, 4.75f)
                close()
            }
            drawPath(redPath, color = AuthGoogleRed)
        }
    }
}
