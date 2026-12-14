
package com.arnav.standby

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Black = Color(0xFF000000)
private val SurfaceDark = Color(0xFF111117)
private val Muted = Color(0xFF858592)
private val Purple = Color(0xFFC7A7FF)
private val White = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {

    @Suppress("DEPRECATION")
    private fun immersive() {
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Black,
                    surface = SurfaceDark,
                    primary = Purple
                )
            ) {
                StandByApp()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersive()
    }
}

@Composable
private fun StandByApp() {

    var page by remember { mutableStateOf("HOME") }
    var scene by remember { mutableIntStateOf(0) }
    var clockStyle by remember { mutableIntStateOf(0) }
    var colorIndex by remember { mutableIntStateOf(0) }
    var twentyFourHour by remember { mutableStateOf(true) }
    var showSeconds by remember { mutableStateOf(true) }
    var showDate by remember { mutableStateOf(true) }

    var now by remember { mutableStateOf(LocalDateTime.now()) }

    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    var laps by remember { mutableStateOf(listOf<Long>()) }

    val colors = listOf(
        Purple,
        Color(0xFF8ED6FF),
        Color(0xFFFFC58A),
        Color(0xFF9BE7BD),
        White
    )

    val accent = colors[colorIndex]

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(500)
        }
    }

    LaunchedEffect(running) {
        while (running) {
            delay(10)
            elapsed += 10L
        }
    }

    BackHandler(page != "HOME") {
        page = "HOME"
    }

    val timePattern = when {
        twentyFourHour && showSeconds -> "HH:mm:ss"
        twentyFourHour -> "HH:mm"
        showSeconds -> "hh:mm:ss a"
        else -> "hh:mm a"
    }

    val time = now.format(DateTimeFormatter.ofPattern(timePattern))

    Box(
        Modifier
            .fillMaxSize()
            .background(Black)
    ) {

        when (page) {

            "HOME" -> {

                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {

                    Header(accent) {
                        page = "SETTINGS"
                    }

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // MUSIC AREA
                        Column(
                            Modifier.weight(1.1f)
                        ) {

                            SectionLabel("NOW PLAYING")

                            Spacer(Modifier.height(14.dp))

                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.15f)
                                    .background(
                                        androidx.compose.ui.graphics.Brush.linearGradient(
                                            listOf(
                                                Color(0xFF382B50),
                                                Color(0xFF171722),
                                                Color(0xFF182535)
                                            )
                                        ),
                                        RoundedCornerShape(26.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "♫",
                                    fontSize = 76.sp,
                                    color = White
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            Text(
                                "Your music",
                                color = White,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Connect your music service",
                                color = Muted,
                                fontSize = 12.sp
                            )

                            Spacer(Modifier.height(15.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Ⅱ", color = White, fontSize = 24.sp)
                                Text("▶", color = accent, fontSize = 27.sp)
                                Text("≫", color = White, fontSize = 24.sp)
                            }

                            Spacer(Modifier.height(12.dp))

                            ActionButton("MUSIC") {
                                page = "MUSIC"
                            }
                        }

                        // CLOCK AREA
                        Column(
                            Modifier.weight(0.9f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {

                            SectionLabel("YOUR TIME")

                            Spacer(Modifier.height(15.dp))

                            ClockDisplay(
                                time = time,
                                style = clockStyle,
                                accent = accent
                            )

                            if (showDate) {
                                Spacer(Modifier.height(10.dp))

                                Text(
                                    now.format(
                                        DateTimeFormatter.ofPattern(
                                            "EEEE, d MMMM",
                                            Locale.getDefault()
                                        )
                                    ),
                                    color = Muted,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(Modifier.height(26.dp))

                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        SurfaceDark,
                                        RoundedCornerShape(22.dp)
                                    )
                                    .padding(17.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                SectionLabel("STOPWATCH")

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    formatElapsed(elapsed),
                                    color = White,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Light
                                )

                                Spacer(Modifier.height(12.dp))

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(7.dp)
                                ) {
                                    ActionButton(
                                        if (running) "PAUSE" else "START"
                                    ) {
                                        running = !running
                                    }

                                    ActionButton("RESET") {
                                        running = false
                                        elapsed = 0L
                                        laps = emptyList()
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            ActionButton("CLOCK STYLES") {
                                page = "CLOCK"
                            }
                        }
                    }

                    NavigationBar(
                        page = page,
                        accent = accent,
                        onSelect = { page = it }
                    )
                }
            }

            "MUSIC" -> {
                MusicPage(accent) {
                    page = "HOME"
                }
            }

            "CLOCK" -> {
                ClockPage(
                    time = time,
                    style = clockStyle,
                    accent = accent,
                    onStyle = { clockStyle = it },
                    onBack = { page = "HOME" }
                )
            }

            "STOPWATCH" -> {
                StopwatchPage(
                    elapsed = elapsed,
                    running = running,
                    laps = laps,
                    accent = accent,
                    onStart = { running = !running },
                    onReset = {
                        running = false
                        elapsed = 0L
                        laps = emptyList()
                    },
                    onLap = {
                        if (running) laps = listOf(elapsed) + laps
                    },
                    onBack = { page = "HOME" }
                )
            }

            "SCENES" -> {
                ScenesPage(
                    scene = scene,
                    accent = accent,
                    onSelect = { scene = it },
                    onBack = { page = "HOME" }
                )
            }

            "SETTINGS" -> {
                SettingsPage(
                    accent = accent,
                    colorIndex = colorIndex,
                    twentyFourHour = twentyFourHour,
                    showSeconds = showSeconds,
                    showDate = showDate,
                    onColor = { colorIndex = it },
                    onTimeFormat = { twentyFourHour = it },
                    onSeconds = { showSeconds = it },
                    onDate = { showDate = it },
                    onBack = { page = "HOME" }
                )
            }
        }
    }
}

@Composable
private fun Header(
    accent: Color,
    onSettings: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "STANDBY",
                color = Muted,
                fontSize = 11.sp,
                letterSpacing = 4.sp
            )

            Text(
                "Your space. Your time.",
                color = White.copy(alpha = 0.75f),
                fontSize = 13.sp
            )
        }

        Text(
            "●",
            color = accent,
            fontSize = 15.sp,
            modifier = Modifier.clickable { onSettings() }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = Muted,
        fontSize = 10.sp,
        letterSpacing = 2.sp
    )
}

@Composable
private fun ClockDisplay(
    time: String,
    style: Int,
    accent: Color
) {
    when (style) {
        0 -> Text(
            time,
            color = White,
            fontSize = 49.sp,
            fontWeight = FontWeight.ExtraLight,
            letterSpacing = (-2).sp,
            textAlign = TextAlign.Center
        )

        1 -> Text(
            time,
            color = accent,
            fontSize = 39.sp,
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center
        )

        2 -> Box(
            Modifier
                .size(155.dp)
                .background(SurfaceDark, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                time,
                color = White,
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )
        }

        else -> Text(
            time,
            color = accent,
            fontSize = 43.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NavigationBar(
    page: String,
    accent: Color,
    onSelect: (String) -> Unit
) {
    val items = listOf(
        "MUSIC",
        "CLOCK",
        "STOPWATCH",
        "SCENES",
        "SETTINGS"
    )

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        items.forEach { item ->
            Text(
                item,
                color = if (page == item) accent else Muted,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .clickable { onSelect(item) }
                    .padding(vertical = 10.dp, horizontal = 3.dp)
            )
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    onClick: () -> Unit
) {
    Text(
        label,
        color = White,
        fontSize = 10.sp,
        letterSpacing = 0.5.sp,
        modifier = Modifier
            .background(
                Color(0xFF292633),
                RoundedCornerShape(30.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 9.dp)
    )
}

private fun formatElapsed(value: Long): String {
    val minutes = value / 60000
    val seconds = (value / 1000) % 60
    val tenths = (value / 100) % 10

    return String.format(
        Locale.US,
        "%02d:%02d.%d",
        minutes,
        seconds,
        tenths
    )
}

@Composable
private fun PageLayout(
    title: String,
    accent: Color,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Black)
            .padding(26.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                color = accent,
                fontSize = 14.sp,
                letterSpacing = 3.sp
            )

            Text(
                "CLOSE  ×",
                color = Muted,
                modifier = Modifier.clickable { onBack() }
            )
        }

        Spacer(Modifier.height(30.dp))

        content()
    }
}

@Composable
private fun MusicPage(
    accent: Color,
    onBack: () -> Unit
) {
    PageLayout("MUSIC STUDIO", accent, onBack) {

        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    SurfaceDark,
                    RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("♫", fontSize = 90.sp, color = accent)
                Text(
                    "Your music space",
                    color = White,
                    fontSize = 25.sp
                )
                Text(
                    "Spotify integration is not connected yet.",
                    color = Muted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    "PLAYBACK CONTROLS",
                    color = accent,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    "Spotify playback will require account authorization.",
                    color = Muted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ClockPage(
    time: String,
    style: Int,
    accent: Color,
    onStyle: (Int) -> Unit,
    onBack: () -> Unit
) {
    PageLayout("CLOCK STYLES", accent, onBack) {

        Text(
            "Choose your clock design",
            color = White,
            fontSize = 24.sp
        )

        Spacer(Modifier.height(20.dp))

        repeat(4) { index ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(
                        if (style == index)
                            Color(0xFF292633)
                        else SurfaceDark,
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onStyle(index) }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        listOf(
                            "Minimal",
                            "Accent",
                            "Circular",
                            "Bold"
                        )[index],
                        color = White,
                        fontSize = 16.sp
                    )
                    Text(
                        "Clock layout ${index + 1}",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }

                ClockDisplay(
                    time = time.take(5),
                    style = index,
                    accent = accent
                )
            }
        }
    }
}

@Composable
private fun StopwatchPage(
    elapsed: Long,
    running: Boolean,
    laps: List<Long>,
    accent: Color,
    onStart: () -> Unit,
    onReset: () -> Unit,
    onLap: () -> Unit,
    onBack: () -> Unit
) {
    PageLayout("STOPWATCH", accent, onBack) {

        Spacer(Modifier.height(30.dp))

        Text(
            formatElapsed(elapsed),
            color = White,
            fontSize = 64.sp,
            fontWeight = FontWeight.ExtraLight
        )

        Spacer(Modifier.height(25.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton(if (running) "PAUSE" else "START", onStart)
            ActionButton("LAP", onLap)
            ActionButton("RESET", onReset)
        }

        Spacer(Modifier.height(30.dp))

        SectionLabel("LAP HISTORY")

        Spacer(Modifier.height(12.dp))

        laps.forEachIndexed { index, lap ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("LAP ${laps.size - index}", color = Muted)
                Text(formatElapsed(lap), color = White)
            }
        }

        if (laps.isEmpty()) {
            Text(
                "Your lap times will appear here.",
                color = Muted
            )
        }
    }
}

@Composable
private fun ScenesPage(
    scene: Int,
    accent: Color,
    onSelect: (Int) -> Unit,
    onBack: () -> Unit
) {
    val names = listOf(
        "Minimal Night",
        "Music Lounge",
        "Focus Mode"
    )

    PageLayout("AMBIENT SCENES", accent, onBack) {

        Text(
            "Choose your atmosphere",
            color = White,
            fontSize = 24.sp
        )

        Spacer(Modifier.height(20.dp))

        names.forEachIndexed { index, name ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(
                        if (scene == index)
                            Color(0xFF292633)
                        else SurfaceDark,
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(index) }
                    .padding(22.dp)
            ) {
                Text(
                    name,
                    color = White,
                    fontSize = 20.sp
                )
                Text(
                    listOf(
                        "A clean clock-focused display",
                        "An immersive music-inspired display",
                        "A distraction-free workspace"
                    )[index],
                    color = Muted,
                    fontSize = 12.sp
                )
                if (scene == index) {
                    Text(
                        "SELECTED",
                        color = accent,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    accent: Color,
    colorIndex: Int,
    twentyFourHour: Boolean,
    showSeconds: Boolean,
    showDate: Boolean,
    onColor: (Int) -> Unit,
    onTimeFormat: (Boolean) -> Unit,
    onSeconds: (Boolean) -> Unit,
    onDate: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = listOf(
        Purple,
        Color(0xFF8ED6FF),
        Color(0xFFFFC58A),
        Color(0xFF9BE7BD),
        White
    )

    PageLayout("SETTINGS", accent, onBack) {

        Text(
            "Appearance",
            color = White,
            fontSize = 23.sp
        )

        Spacer(Modifier.height(18.dp))

        Text("Accent colour", color = Muted)

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            colors.forEachIndexed { index, color ->
                Box(
                    Modifier
                        .size(34.dp)
                        .background(color, CircleShape)
                        .clickable { onColor(index) }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (colorIndex == index) {
                        Text("✓", color = Black)
                    }
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "Clock preferences",
            color = White,
            fontSize = 23.sp
        )

        SettingToggle("24-hour clock", twentyFourHour, onTimeFormat)
        SettingToggle("Show seconds", showSeconds, onSeconds)
        SettingToggle("Show date", showDate, onDate)

        Spacer(Modifier.height(25.dp))

        Text(
            "STANDBY  •  VERSION 1.0",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun SettingToggle(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = White, fontSize = 15.sp)

        Switch(
            checked = checked,
            onCheckedChange = onChange
        )
    }
}
