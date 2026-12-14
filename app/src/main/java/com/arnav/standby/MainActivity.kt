
package com.arnav.standby

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val Black = Color(0xFF000000)
private val SurfaceDark = Color(0xFF111117)
private val Muted = Color(0xFF9292A1)
private val Accent = Color(0xFFC7A7FF)

class MainActivity : ComponentActivity() {

    @Suppress("DEPRECATION")
    private fun enableImmersiveMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableImmersiveMode()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Black,
                    surface = SurfaceDark,
                    primary = Accent
                )
            ) {
                StandByApp()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StandByApp() {

    var panel by remember { mutableStateOf("") }
    var showOverview by remember { mutableStateOf(false) }

    var now by remember {
        mutableStateOf(LocalDateTime.now())
    }

    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }

    // Live clock
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(500)
        }
    }

    // Stopwatch
    LaunchedEffect(running) {
        while (running) {
            delay(100)
            elapsed += 100
        }
    }

    BackHandler(panel.isNotEmpty() || showOverview) {
        if (showOverview) {
            showOverview = false
        } else {
            panel = ""
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (showOverview) 0.96f else 1f,
        label = "overviewScale"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Black)
            .scale(scale)
            .pointerInput(Unit) {
                var total = 0f

                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount ->
                        total += amount
                    },
                    onDragEnd = {
                        if (total > 100) panel = "MUSIC"
                        if (total < -100) panel = "CLOCK"
                        total = 0f
                    }
                )
            }
    ) {

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // HEADER
            Row(
                Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            showOverview = true
                        }
                    ),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "STANDBY",
                        color = Muted,
                        fontSize = 11.sp,
                        letterSpacing = 3.sp
                    )

                    Text(
                        "Your space. Your time.",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    )
                }

                Text(
                    "●",
                    color = Accent,
                    fontSize = 13.sp
                )
            }

            // MAIN CONTENT
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // MUSIC PLAYER
                Column(
                    Modifier.weight(1.15f)
                ) {

                    Text(
                        "NOW PLAYING",
                        color = Muted,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.15f)
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        Color(0xFF32264D),
                                        Color(0xFF111117),
                                        Color(0xFF171D2D)
                                    )
                                ),
                                RoundedCornerShape(26.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "♪",
                            color = Color.White,
                            fontSize = 76.sp
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Connect Spotify",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        "Your music will appear here",
                        color = Muted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ⅱ", color = Color.White, fontSize = 24.sp)
                        Text("▶", color = Accent, fontSize = 28.sp)
                        Text("≫", color = Color.White, fontSize = 24.sp)
                    }
                }

                // CLOCK AND STOPWATCH
                Column(
                    Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        now.format(
                            DateTimeFormatter.ofPattern("HH:mm")
                        ),
                        color = Color.White,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2).sp
                    )

                    Text(
                        now.format(
                            DateTimeFormatter.ofPattern("EEEE, d MMMM")
                        ),
                        color = Muted,
                        fontSize = 14.sp
                    )

                    Spacer(Modifier.height(34.dp))

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                SurfaceDark,
                                RoundedCornerShape(22.dp)
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                "STOPWATCH",
                                color = Muted,
                                fontSize = 10.sp,
                                letterSpacing = 2.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "%02d:%02d.%d".format(
                                    elapsed / 60000,
                                    (elapsed / 1000) % 60,
                                    (elapsed / 100) % 10
                                ),
                                color = Color.White,
                                fontSize = 28.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                SmallAction(
                                    if (running) "Pause" else "Start"
                                ) {
                                    running = !running
                                }

                                SmallAction("Reset") {
                                    running = false
                                    elapsed = 0L
                                }
                            }
                        }
                    }
                }
            }

            // BOTTOM NAVIGATION
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                listOf(
                    "MUSIC",
                    "CLOCK",
                    "STOPWATCH",
                    "SCENES",
                    "SETTINGS"
                ).forEach { item ->

                    Text(
                        item,
                        color = if (panel == item) Accent else Muted,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .clickable { panel = item }
                            .padding(8.dp)
                    )
                }
            }
        }

        // CORNER NAVIGATION
        Box(
            Modifier
                .align(Alignment.TopStart)
                .size(42.dp)
                .clickable { panel = "MUSIC" }
        )

        Box(
            Modifier
                .align(Alignment.BottomStart)
                .size(42.dp)
                .clickable { panel = "BROWSE" }
        )

        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(42.dp)
                .clickable { panel = "CLOCK" }
        )

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(42.dp)
                .clickable { panel = "STOPWATCH" }
        )

        // SIDE PANEL
        AnimatedVisibility(
            visible = panel.isNotEmpty()
        ) {

            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable { panel = "" }
            ) {

                Column(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .fillMaxWidth(0.82f)
                        .background(
                            SurfaceDark,
                            RoundedCornerShape(
                                topStart = 28.dp,
                                bottomStart = 28.dp
                            )
                        )
                        .clickable(enabled = false) {}
                        .padding(28.dp),
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        panel,
                        color = Accent,
                        fontSize = 12.sp,
                        letterSpacing = 3.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        when (panel) {
                            "MUSIC", "BROWSE" ->
                                "Your music experience starts here."

                            "CLOCK" ->
                                now.format(
                                    DateTimeFormatter.ofPattern("HH:mm:ss")
                                )

                            "STOPWATCH" ->
                                "Stopwatch and lap history"

                            "SCENES" ->
                                "Choose your StandBy scene."

                            "SETTINGS" ->
                                "StandBy settings and controls."

                            else ->
                                "StandBy"
                        },
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light
                    )

                    Spacer(Modifier.height(24.dp))

                    Text(
                        "Close panel  ×",
                        color = Muted,
                        modifier = Modifier.clickable {
                            panel = ""
                        }
                    )
                }
            }
        }

        // OVERVIEW MENU
        if (showOverview) {

            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.TopCenter
            ) {

                Row(
                    Modifier
                        .padding(top = 24.dp)
                        .background(
                            SurfaceDark,
                            RoundedCornerShape(30.dp)
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    listOf(
                        "Settings",
                        "Scenes",
                        "Display",
                        "Music",
                        "Close"
                    ).forEach { item ->

                        Text(
                            item,
                            color = Color.White,
                            modifier = Modifier
                                .clickable {

                                    if (item == "Close") {
                                        showOverview = false
                                    } else {
                                        panel = item.uppercase()
                                        showOverview = false
                                    }
                                }
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallAction(
    label: String,
    onClick: () -> Unit
) {
    Text(
        label,
        color = Color.White,
        fontSize = 12.sp,
        modifier = Modifier
            .background(
                Color(0xFF292633),
                CircleShape
            )
            .clickable { onClick() }
            .padding(
                horizontal = 14.dp,
                vertical = 8.dp
            )
    )
}
