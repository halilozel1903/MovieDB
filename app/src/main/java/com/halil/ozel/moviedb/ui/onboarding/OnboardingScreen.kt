package com.halil.ozel.moviedb.ui.onboarding

import com.halil.ozel.moviedb.R
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.halil.ozel.moviedb.ui.theme.*
import kotlinx.coroutines.launch

// ── Data model ────────────────────────────────────────────────────────────────

private data class OnboardingPage(
    val emoji: String,
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    val accentColor: Color,
    val features: List<Pair<String, Int>>   // emoji → text
)

private val pages = listOf(
    OnboardingPage(
        emoji = "📺",
        title = R.string.onboarding_welcome_title,
        description = R.string.onboarding_welcome_text,
        accentColor = Color(0xFFF5C518),
        features = listOf(
            "🔥" to R.string.onboarding_welcome_1,
            "⭐" to R.string.onboarding_welcome_2,
            "📅" to R.string.onboarding_welcome_3
        )
    ),
    OnboardingPage(
        emoji = "🔍",
        title = R.string.onboarding_search_title,
        description = R.string.onboarding_search_text,
        accentColor = Color(0xFF4FC3F7),
        features = listOf(
            "🎭" to R.string.onboarding_search_1,
            "🎬" to R.string.onboarding_search_2,
            "📺" to R.string.onboarding_search_3
        )
    ),
    OnboardingPage(
        emoji = "❤️",
        title = R.string.onboarding_favorites_title,
        description = R.string.onboarding_favorites_text,
        accentColor = Color(0xFFEF5350),
        features = listOf(
            "🎬" to R.string.onboarding_favorites_1,
            "📺" to R.string.onboarding_favorites_2,
            "💾" to R.string.onboarding_favorites_3
        )
    ),
    OnboardingPage(
        emoji = "🎭",
        title = R.string.onboarding_details_title,
        description = R.string.onboarding_details_text,
        accentColor = Color(0xFF66BB6A),
        features = listOf(
            "▶️" to R.string.onboarding_details_1,
            "🏆" to R.string.onboarding_details_2,
            "📡" to R.string.onboarding_details_3
        )
    )
)

// ── Main composable ───────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val page = pages[currentPage]

    val bgColor by animateColorAsState(
        targetValue = page.accentColor.copy(alpha = 0.08f),
        animationSpec = tween(600),
        label = "bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Soft accent glow at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(bgColor, Color.Transparent)
                    )
                )
        )

        // Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { index ->
            PageContent(page = pages[index])
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val isSelected = index == currentPage
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 28.dp else 8.dp,
                        animationSpec = tween(300),
                        label = "dot_width"
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) page.accentColor else SurfaceVariant,
                        animationSpec = tween(300),
                        label = "dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(RoundedCornerShape(4.dp))
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (currentPage == pages.lastIndex) {
                // Last page → "Get started" button
                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = page.accentColor,
                        contentColor = Background
                    )
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_start) + " 🚀",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onComplete) {
                        Text(
                            text = stringResource(R.string.onboarding_skip),
                            color = OnSurface.copy(alpha = 0.6f),
                            fontSize = 15.sp
                        )
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(currentPage + 1)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = page.accentColor,
                            contentColor = Background
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_next) + " →",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

// ── Single page ───────────────────────────────────────────────────────────────

@Composable
private fun PageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(0.5f))

        // Emoji icon with glow circle
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            page.accentColor.copy(alpha = 0.25f),
                            page.accentColor.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = page.emoji, fontSize = 72.sp)
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Title
        Text(
            text = stringResource(page.title),
            style = MaterialTheme.typography.displaySmall,
            color = OnBackground,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            lineHeight = 38.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Description
        Text(
            text = stringResource(page.description),
            style = MaterialTheme.typography.bodyLarge,
            color = OnSurface,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Feature bullets
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            page.features.forEach { (emoji, text) ->
                FeatureRow(emoji = emoji, text = stringResource(text), accentColor = page.accentColor)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun FeatureRow(emoji: String, text: String, accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.07f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = OnBackground,
            fontWeight = FontWeight.Medium
        )
    }
}
