package com.example.csc490seniorproject.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.csc490seniorproject.R
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow

data class ArrowSpec(
    val xFraction: Float,
    val yFraction: Float,
    val rotationDegrees: Float = 180f
)

data class TutorialStep(
    val title: String,
    val description: String,
    val imageRes: Int,
    val arrow: ArrowSpec? = null
)

val tutorialSteps = listOf(
    TutorialStep(
        title = "Home Screen",
        description = "This is your Home screen — you'll find today's top songs, friends' recent activity, and quick buttons to make or find new songs.",
        imageRes = R.drawable.tutorial_home
    ),
    TutorialStep(
        title = "Search",
        description = "Search for songs or users here, use Filter to narrow your results, then tap More details on any song.",
        imageRes = R.drawable.tutorial_search,
        arrow = ArrowSpec(xFraction = 0.87f, yFraction = 0.06f)
    ),
    TutorialStep(
        title = "Song Details",
        description = "Play or Rate the song, check Comments and the Leaderboard, or tap Visit Profile to see the creator.",
        imageRes = R.drawable.tutorial_song_details
    ),
    TutorialStep(
        title = "Song Visibility",
        description = "Mark songs Public, Friends Only, or Private to control who can see them.",
        imageRes = R.drawable.tutorial_my_songs,
        arrow = ArrowSpec(xFraction = 0.8f, yFraction = 0.23f)
    ),
    TutorialStep(
        title = "Collaborate",
        description = "Start or join a collaboration session to make a song with a friend.",
        imageRes = R.drawable.tutorial_my_songs,
        arrow = ArrowSpec(xFraction = 0.49f, yFraction = 0.82f, rotationDegrees = 90f)
    ),
    TutorialStep(
        title = "Instruments & Tempo",
        description = "Add instruments, mute or solo them, and set the tempo and note snapping.",
        imageRes = R.drawable.tutorial_song_editor
    ),
    TutorialStep(
        title = "Placing Notes",
        description = "Tap the grid to place notes for each instrument's melody.",
        imageRes = R.drawable.tutorial_song_editor,
        arrow = ArrowSpec(xFraction = 0.5f, yFraction = 0.55f)
    ),
    TutorialStep(
        title = "Lanes & Note Types",
        description = "Choose 4 or 6 lanes, then pick Tap or Hold for the kind of note you're placing.",
        imageRes = R.drawable.tutorial_beatmap_editor,
        arrow = ArrowSpec(xFraction = 0.25f, yFraction = 0.29f)
    ),
    TutorialStep(
        title = "Place Notes & Test Play",
        description = "Tap the grid to place your notes, then use Test Play to try it out before saving.",
        imageRes = R.drawable.tutorial_beatmap_editor,
        arrow = ArrowSpec(xFraction = 0.81f, yFraction = 0.20f, rotationDegrees = 0f)
    ),
    TutorialStep(
        title = "Messages",
        description = "This is your Messages inbox — chat with friends, and you'll see invites for Duels and Collab sessions show up right here in the conversation.",
        imageRes = R.drawable.tutorial_messages
    ),
    TutorialStep(
        title = "Duels & Collabs",
        description = "Accept a Collab invite to build a song together, or accept a Duel to play the same song map as a friend and see who gets the better score.",
        imageRes = R.drawable.tutorial_duel_collab,
        arrow = ArrowSpec(xFraction = 0.90f, yFraction = 0.20f, rotationDegrees = 0f)
    ),
    TutorialStep(
        title = "Profile",
        description = "This is your Profile — view your About Me, browse your Songs, and check your Friends.",
        imageRes = R.drawable.tutorial_profile
    )
)

@Composable
private fun ScreenshotWithArrow(
    imageRes: Int,
    arrow: ArrowSpec?,
    modifier: Modifier = Modifier
) {
    val painter = painterResource(id = imageRes)
    val intrinsicSize = painter.intrinsicSize
    val imageAspectRatio = if (intrinsicSize.width > 0f && intrinsicSize.height > 0f) {
        intrinsicSize.width / intrinsicSize.height
    } else {
        9f / 19.5f
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val boxAspectRatio = maxWidth / maxHeight

        val (displayWidth, displayHeight) = if (imageAspectRatio > boxAspectRatio) {
            maxWidth to maxWidth / imageAspectRatio
        } else {
            maxHeight * imageAspectRatio to maxHeight
        }

        Box(
            modifier = Modifier
                .size(displayWidth, displayHeight)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            if (arrow != null) {
                val arrowIconSize = 35.dp
                val infiniteTransition = rememberInfiniteTransition(label = "arrowPulse")
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.2f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 600),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "arrowPulseScale"
                )

                Icon(
                    imageVector = Icons.Filled.ArrowUpward,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier
                        .size(arrowIconSize)
                        .offset(
                            x = displayWidth * arrow.xFraction - arrowIconSize / 2,
                            y = displayHeight * arrow.yFraction - arrowIconSize / 2
                        )
                        .scale(pulseScale)
                        .rotate(arrow.rotationDegrees)
                )
            }
        }
    }
}

@Composable
fun TutorialScreen(
    modifier: Modifier = Modifier,
    onFinish: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { tutorialSteps.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(
            onClick = onFinish,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Skip")
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            val step = tutorialSteps[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                ScreenshotWithArrow(
                    imageRes = step.imageRes,
                    arrow = step.arrow,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            repeat(tutorialSteps.size) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (selected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
                },
                enabled = pagerState.currentPage > 0
            ) {
                Text("Back")
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < tutorialSteps.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onFinish()
                    }
                }
            ) {
                Text(if (pagerState.currentPage == tutorialSteps.size - 1) "Get Started" else "Next")
            }
        }
    }
}