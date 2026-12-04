package com.dv.apna.feature.posts.presentation.screen

import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dv.apna.R
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthLinkGreen
import com.dv.apna.core.theme.AuthOtpFilledBg
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.home.presentation.component.ReportSubmittedSuccessDialog
import com.dv.apna.feature.posts.domain.model.PostModel
import com.dv.apna.feature.posts.presentation.effect.PostsEffect
import com.dv.apna.feature.posts.presentation.event.PostsEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

private const val MAX_REPORT_DETAILS = 300

@Composable
fun ReportPostScreen(
    post: PostModel?,
    onEvent: (PostsEvent) -> Unit,
    effect: Flow<PostsEffect>,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val fontFamily = if (configuration.locales[0].language == "hi") NotoSansHindi else Poppins

    val reasons = listOf(
        stringResource(id = R.string.report_reason_spam),
        stringResource(id = R.string.report_reason_abusive),
        stringResource(id = R.string.report_reason_false_info),
        stringResource(id = R.string.report_reason_harassment),
        stringResource(id = R.string.report_reason_other)
    )

    var selectedReason by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val canSubmit = selectedReason.isNotBlank()

    if (showSuccessDialog) {
        ReportSubmittedSuccessDialog(
            onDone = {
                showSuccessDialog = false
                onNavigateBack()
            }
        )
    }

    LaunchedEffect(Unit) {
        effect.collectLatest { postEffect ->
            when (postEffect) {
                is PostsEffect.ShowMessage -> {
                    val msg = if (postEffect.arg != null) {
                        context.getString(postEffect.messageRes, postEffect.arg)
                    } else {
                        context.getString(postEffect.messageRes)
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }

                PostsEffect.ReportSubmitted -> showSuccessDialog = true
                PostsEffect.PostPublished,
                is PostsEffect.SharePost -> Unit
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
                .padding(horizontal = 16.sdp())
        ) {
            Spacer(modifier = Modifier.height(10.sdp()))

            // Top Header: Mint pill back button + Centered "Report Post"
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
                    text = stringResource(id = R.string.report_post),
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

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
            Spacer(modifier = Modifier.height(18.sdp()))

            if (post != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.sdp()),
                    color = AuthOtpFilledBg,
                    border = BorderStroke(1.dp, AuthGlowGreen.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(12.sdp())) {
                        Text(
                            text = post.authorName,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.ssp(),
                                color = AuthLinkGreen
                            )
                        )
                        if (post.content.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.sdp()))
                            Text(
                                text = post.content,
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.ssp(),
                                    lineHeight = 16.ssp(),
                                    color = Color.Black.copy(alpha = 0.75f)
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.sdp()))
            }

            Text(
                text = stringResource(id = R.string.report_reason_heading),
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.ssp(),
                    color = Color.Black
                )
            )

            Spacer(modifier = Modifier.height(12.sdp()))

            Column(verticalArrangement = Arrangement.spacedBy(10.sdp())) {
                reasons.forEach { reason ->
                    val isSelected = selectedReason == reason
                    ReportReasonOptionCard(
                        label = reason,
                        selected = isSelected,
                        fontFamily = fontFamily,
                        onClick = { selectedReason = reason }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.sdp()))

            // Optional Additional Details Input
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.sdp()),
                color = Color.White,
                border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.20f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.sdp())
                        .padding(14.sdp()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (details.isEmpty()) {
                            Text(
                                text = stringResource(id = R.string.report_details_hint),
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 12.ssp(),
                                    color = Color.Black.copy(alpha = 0.35f)
                                )
                            )
                        }
                        BasicTextField(
                            value = details,
                            onValueChange = { details = it.take(MAX_REPORT_DETAILS) },
                            textStyle = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = 12.ssp(),
                                lineHeight = 18.ssp(),
                                color = Color.Black
                            ),
                            cursorBrush = SolidColor(AuthGlowGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.sdp())
                        )
                    }

                    Text(
                        text = "${details.length}/$MAX_REPORT_DETAILS",
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = 10.ssp(),
                            color = Color.Black.copy(alpha = 0.50f)
                        ),
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.sdp()))
            }

            // Fixed bottom Submit Report button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.sdp(), bottom = 16.sdp())
            ) {
                val buttonShape = RoundedCornerShape(27.sdp())
                Button(
                    onClick = {
                        onEvent(PostsEvent.SubmitReport(reason = selectedReason, details = details))
                    },
                    enabled = canSubmit,
                    shape = buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuthGlowGreen,
                        contentColor = Color.White,
                        disabledContainerColor = AuthGlowGreen.copy(alpha = 0.40f),
                        disabledContentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = if (canSubmit) 6.dp else 0.dp,
                        pressedElevation = 2.dp,
                        disabledElevation = 0.dp
                    ),
                    contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.sdp())
                        .then(
                            if (canSubmit) {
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
                    Text(
                        text = stringResource(id = R.string.submit_report),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.ssp(),
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportReasonOptionCard(
    label: String,
    selected: Boolean,
    fontFamily: FontFamily,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.sdp()),
        color = if (selected) AuthOtpFilledBg else Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AuthGlowGreen else Color.Black.copy(alpha = 0.16f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.sdp(), vertical = 12.sdp()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    fontSize = 12.ssp(),
                    color = Color.Black
                ),
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .size(20.sdp())
                    .clip(CircleShape)
                    .background(if (selected) AuthGlowGreen else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (selected) AuthGlowGreen else Color.Black.copy(alpha = 0.25f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.sdp())
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ReportPostScreenPreview() {
    AapanGavTheme {
        ReportPostScreen(
            post = PostModel(
                id = "1",
                authorName = "Ramesh Verma",
                timeAgo = "1hr ago",
                content = "Sample village update post for report preview."
            ),
            onEvent = {},
            effect = emptyFlow(),
            onNavigateBack = {}
        )
    }
}
