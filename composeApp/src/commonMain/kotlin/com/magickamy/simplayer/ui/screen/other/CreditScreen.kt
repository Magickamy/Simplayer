// Modified from SimpMusic by maxrave-dev; Simplayer changes dated 2026-12-28.
package com.magickamy.simplayer.ui.screen.other

import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.magickamy.simplayer.expect.openUrl
import com.magickamy.simplayer.expect.ui.DesktopMiniPlayerClearance
import com.magickamy.simplayer.expect.ui.VerticalScrollBar
import com.magickamy.simplayer.extension.titleMarquee
import com.magickamy.simplayer.extension.ultraThinBarStyle
import com.magickamy.simplayer.ui.component.RippleIconButton
import com.magickamy.simplayer.ui.icon.ArrowBackIosNew
import com.magickamy.simplayer.ui.icon.SimpIcons
import com.magickamy.simplayer.ui.theme.scaledSp
import com.magickamy.simplayer.ui.theme.typo
import com.magickamy.simplayer.utils.VersionManager
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import simplayer.composeapp.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditScreen(
    paddingValues: PaddingValues,
    navController: NavController,
) {
    val hazeState = rememberHazeState()
    val scrollState = rememberScrollState()
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(top = 64.dp)
                .verticalScroll(scrollState)
                .hazeSource(state = hazeState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        // App icon
        Image(
            painter = painterResource(Res.drawable.app_icon),
            contentDescription = "App Icon",
            modifier =
                Modifier
                    .size(150.dp)
                    .clip(CircleShape),
        )

        Spacer(modifier = Modifier.height(30.dp))

        // App name
        Text(
            text = stringResource(Res.string.app_name),
            style = typo().titleLarge,
            fontSize = scaledSp(22),
        )

        // Version
        Text(
            text = stringResource(Res.string.version_format, VersionManager.getVersionName()),
            style = typo().bodySmall,
            fontSize = scaledSp(13),
        )

        // Simplayer project maintainers
        Text(
            text = "Simplayer contributors",
            style = typo().bodyMedium,
            textDecoration = TextDecoration.Underline,
            modifier =
                Modifier.clickable {
                    openUrl("https://github.com/Magickamy/Simplayer")
                },
        )

        // Required attribution under the SimpMusic license's additional section 7 terms.
        Text(
            text = "Based on SimpMusic by maxrave-dev - https://github.com/maxrave-dev/SimpMusic",
            style = typo().bodySmall,
            textDecoration = TextDecoration.Underline,
            modifier =
                Modifier.clickable {
                    openUrl("https://github.com/maxrave-dev/SimpMusic")
                },
        )

        // GPL-3.0 requires the interactive UI to provide prominent legal notices.
        Text(
            text = "Copyright © Simplayer contributors and the original SimpMusic contributors. " +
                "Licensed under GNU GPL-3.0 with additional terms. " +
                "This software is provided without warranty. You may redistribute it under the license.",
            style = typo().bodySmall,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp),
            textAlign = TextAlign.Start,
        )
        Text(
            text = "View GNU GPL-3.0 and additional terms",
            style = typo().bodySmall,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable {
                openUrl("https://github.com/Magickamy/Simplayer/blob/main/LICENSE")
            },
        )

        Spacer(modifier = Modifier.height(20.dp))

        // App description
        Text(
            text = "Simplayer is an independent open-source music player maintained by the Simplayer contributors. " +
                "It is derived from SimpMusic and is not an official release or endorsed by maxrave-dev.",
            style = typo().bodyMedium,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp),
            textAlign = TextAlign.Start,
        )

        Spacer(modifier = Modifier.height(10.dp))

        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            // Website button
            TextButton(
                onClick = {
                    openUrl("https://github.com/Magickamy/Simplayer")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 25.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            ) {
                Text(text = stringResource(Res.string.website))
            }

            // Developer blog button
            TextButton(
                onClick = {
                    openUrl("https://github.com/Magickamy/Simplayer")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 25.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            ) {
                Column {
                    Text(text = stringResource(Res.string.developer_blog))
                    Text(
                        text = stringResource(Res.string.developer_blog_tagline),
                        style = typo().bodySmall,
                    )
                }
            }

            // GitHub button
            TextButton(
                onClick = {
                    openUrl("https://github.com/Magickamy/Simplayer")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 25.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            ) {
                Text(text = stringResource(Res.string.github))
            }

            // Issue tracker button
            TextButton(
                onClick = {
                    openUrl("https://github.com/Magickamy/Simplayer/issues")
                },
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(horizontal = 25.dp)
                        .defaultMinSize(minHeight = 1.dp, minWidth = 1.dp),
            ) {
                Text(text = stringResource(Res.string.issue_tracker))
            }

            // Buy me a coffee button
        }

        Spacer(modifier = Modifier.height(10.dp))

        // README's "Legal Disclaimer & Terms of Use", bundled as files/legal_disclaimer.md: a copy,
        // so the two are updated together.
        val legalDisclaimer by produceState<String?>(null) {
            value = Res.readBytes("files/legal_disclaimer.md").decodeToString()
        }
        legalDisclaimer?.let {
            Markdown(
                it,
                typography =
                    markdownTypography(
                        h2 = typo().titleMedium,
                        h3 = typo().labelSmall,
                        text = typo().bodyMedium,
                        paragraph = typo().bodyMedium,
                        bullet = typo().bodyMedium,
                        textLink = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline)),
                    ),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 25.dp, vertical = 10.dp),
            )
        }

        // Keep original and third-party rights with their respective holders.
        Text(
            text = "Simplayer is independently maintained. Original copyright and license notices remain with their respective holders.",
            style = typo().bodySmall,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp, vertical = 5.dp),
            textAlign = TextAlign.Start,
        )

        // Bottom spacing
        Spacer(modifier = Modifier.height(200.dp))
    }
    VerticalScrollBar(
        scrollState = scrollState,
        modifier = Modifier.padding(top = paddingValues.calculateTopPadding() + 64.dp, bottom = DesktopMiniPlayerClearance),
    )
    TopAppBar(
        modifier =
            Modifier
                .hazeBlur(HazeInput.Sources(hazeState), ultraThinBarStyle()),
        title = {
            Text(
                text = stringResource(Res.string.app_name),
                style = typo().titleMedium,
                maxLines = 1,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(
                            align = Alignment.CenterVertically,
                        ).titleMarquee(
                            iterations = Int.MAX_VALUE,
                            animationMode = MarqueeAnimationMode.Immediately,
                        ).focusable(),
            )
        },
        navigationIcon = {
            Box(Modifier.padding(horizontal = 5.dp)) {
                RippleIconButton(
                    SimpIcons.ArrowBackIosNew,
                    Modifier
                        .size(32.dp),
                    true,
                    tint = MaterialTheme.colorScheme.onSurface,
                ) {
                    navController.navigateUp()
                }
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                Color.Transparent,
                Color.Unspecified,
                Color.Unspecified,
                Color.Unspecified,
                Color.Unspecified,
            ),
    )
}