package io.github.benji377.timety.ui.sofiane

import androidx.compose.ui.res.vectorResource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import io.github.benji377.timety.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PrayerBg = Color(0xFFE6EEFB)
private val PrayerAccent = Color(0xFF5B7FD0)
private val PomoBg = Color(0xFFFDEBE4)
private val PomoAccent = Color(0xFFE8896B)
private val Ink = Color(0xFF16213A)

private fun prayerLabel(key: String, arabic: Boolean): String = if (arabic) {
    when (key) {
        "fajr" -> "الفجر"; "dhuhr" -> "الظهر"; "asr" -> "العصر"; "maghrib" -> "المغرب"; else -> "العشاء"
    }
} else {
    when (key) {
        "fajr" -> "Fajr"; "dhuhr" -> "Dhuhr"; "asr" -> "Asr"; "maghrib" -> "Maghrib"; else -> "Isha"
    }
}

/** Next-prayer countdown card (offline calculation, Casablanca by default). */
@Composable
fun PrayerCard(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalDateTime.now(); delay(1000) }
    }
    val arabic = Locale.getDefault().language == "ar"
    val (prayer, target) = remember(now.withNano(0).withSecond(0)) { PrayerTimes.next(now) }
    val left = Duration.between(now, target).coerceAtLeast(Duration.ZERO)
    val countdown = run { val t = left.seconds; "%02d:%02d:%02d".format(t / 3600, (t % 3600) / 60, t % 60) }
    androidx.compose.foundation.layout.Box(modifier = modifier.background(PrayerBg, RoundedCornerShape(24.dp))) {
    androidx.compose.material3.Icon(
        androidx.compose.ui.graphics.vector.ImageVector.vectorResource(io.github.benji377.timety.R.drawable.ic_sf_mosque), null,
        tint = PrayerAccent.copy(alpha = 0.22f),
        modifier = Modifier.align(Alignment.BottomEnd).size(84.dp).padding(end = 6.dp, bottom = 4.dp)
    )
    Column(modifier = Modifier.padding(16.dp)) {
        Text(if (arabic) "الصلاة القادمة" else "Next Prayer", fontSize = 13.sp, color = Ink.copy(alpha = 0.6f))
        Text(prayerLabel(prayer.nameKey, arabic), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(countdown, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = PrayerAccent)
        Text(prayer.time.format(DateTimeFormatter.ofPattern("h:mm a")), fontSize = 13.sp, color = Ink.copy(alpha = 0.6f))
    }
    }
}

/** Pomodoro tile: opens the Focus tab. */
@Composable
fun PomodoroCard(onStart: () -> Unit, modifier: Modifier = Modifier) {
    val arabic = Locale.getDefault().language == "ar"
    Column(
        modifier = modifier
            .background(PomoBg, RoundedCornerShape(24.dp))
            .clickable(onClick = onStart)
            .padding(16.dp)
    ) {
        Text("Pomodoro", fontSize = 13.sp, color = Ink.copy(alpha = 0.6f))
        Text("25:00", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(4.dp))
        Text(
            if (arabic) "ابدأ ▶" else "Start ▶",
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
            modifier = Modifier
                .background(PomoAccent, RoundedCornerShape(50))
                .padding(horizontal = 18.dp, vertical = 8.dp)
        )
    }
}

/** Two-column row: prayer card and Pomodoro tile, under the mascot, as on the mockup's Today screen. */
@Composable
fun TodayCardsRow(onStartFocus: () -> Unit, modifier: Modifier = Modifier) {
    val arabic = Locale.getDefault().language == "ar"
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (arabic) "خطوات صغيرة. تقدّم كبير." else "Small steps. Big progress.",
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink.copy(alpha = 0.7f)
                )
            }
            Image(
                painter = painterResource(R.drawable.sofiane_mascot),
                contentDescription = null,
                modifier = Modifier.height(110.dp).width(110.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            PrayerCard(Modifier.weight(1f))
            PomodoroCard(onStartFocus, Modifier.weight(1f))
        }
    }
}
