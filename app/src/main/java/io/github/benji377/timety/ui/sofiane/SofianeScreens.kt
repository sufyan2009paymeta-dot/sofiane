package io.github.benji377.timety.ui.sofiane

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import io.github.benji377.timety.services.FocusTimerManager
import io.github.benji377.timety.services.FocusTimerService
import io.github.benji377.timety.services.TimerPhase
import io.github.benji377.timety.data.model.focus.FocusModeEntity
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.benji377.timety.R
import io.github.benji377.timety.data.model.task.TaskEntity
import io.github.benji377.timety.ui.components.task.rememberTaskCompletionToggle
import io.github.benji377.timety.ui.viewmodel.AppViewModelProvider
import io.github.benji377.timety.ui.viewmodel.FocusViewModel
import io.github.benji377.timety.ui.viewmodel.HabitViewModel
import io.github.benji377.timety.ui.viewmodel.TaskViewModel
import io.github.benji377.timety.ui.viewmodel.activityScopedViewModel
import io.github.benji377.timety.util.habit.HabitStreaks
import io.github.benji377.timety.util.habit.HabitUtils
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// ---- palette taken from the mockups ----
private val Ink = Color(0xFF16213A)
private val Muted = Color(0xFF7B8497)
private val Green = Color(0xFF3F8F6B)
private val GreenBg = Color(0xFFE3F2EA)
private val BlueBg = Color(0xFFE6EEFB)
private val Blue = Color(0xFF5B7FD0)
private val PurpleBg = Color(0xFFEDE8F8)
private val Purple = Color(0xFF8E7CC3)
private val PeachBg = Color(0xFFFDEBE4)
private val Peach = Color(0xFFE8896B)
private val CardWhite = Color.White
private val ScreenTop = Color(0xFFEAF3EF)
private val ScreenBottom = Color(0xFFF7FAFC)

private fun ratio(a: Int, b: Int) = "\u2066$a / $b\u2069"
private fun isAr() = Locale.getDefault().language == "ar"
private fun t(en: String, ar: String) = if (isAr()) ar else en
private val zone: ZoneId get() = ZoneId.systemDefault()
private fun TaskEntity.dueDate(): LocalDate? = dueDay ?: dueAt?.atZone(zone)?.toLocalDate()
private fun TaskEntity.dueTime(): LocalTime? = dueAt?.atZone(zone)?.toLocalTime()
private fun LocalTime.fmt(): String = format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))

@Composable
private fun Screen(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ScreenTop, ScreenBottom, ScreenBottom)))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) { content() }
    }
}

@Composable
private fun Header(title: String, subtitle: String, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f).padding(top = 12.dp)) {
            Text(title, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, fontSize = 15.sp, color = Muted)
        }
        trailing()
    }
}

@Composable
private fun HeaderArt() {
    Box(Modifier.size(width = 170.dp, height = 140.dp)) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color(0xFFFBE7B8), radius = size.minDimension * 0.17f, center = androidx.compose.ui.geometry.Offset(size.width * 0.28f, size.height * 0.28f))
            drawOval(Color(0xFFDDEBD3), topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.12f, size.height * 0.72f), size = androidx.compose.ui.geometry.Size(size.width * 1.0f, size.height * 0.6f))
        }
        Box(Modifier.align(Alignment.BottomEnd)) { Mascot(120.dp) }
    }
}

@Composable
private fun Mascot(size: Dp = 110.dp) {
    Image(painterResource(R.drawable.sofiane_mascot), null, Modifier.size(size))
}

@Composable
private fun DateLine() {
    val d = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
    Text(d, fontSize = 14.sp, color = Muted)
}

@Composable
private fun SoftCard(bg: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val m = modifier
        .clip(RoundedCornerShape(24.dp))
        .background(bg)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(16.dp)
    Box(m) { content() }
}

@Composable
private fun IconBubble(res: Int, bg: Color, tint: Color, size: Dp = 44.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(ImageVector.vectorResource(res), null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun Bar(progress: Float, modifier: Modifier = Modifier, color: Color = Green) {
    Box(modifier.height(6.dp).clip(RoundedCornerShape(50)).background(Color(0xFFE2E8EE))) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp).clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
private fun TopIcons(onStats: () -> Unit, onTasks: () -> Unit, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.End) {
        Text(t("Stats", "إحصاءات"), fontSize = 13.sp, color = Muted, modifier = Modifier.clickable(onClick = onStats).padding(8.dp))
        Text(t("All tasks", "كل المهام"), fontSize = 13.sp, color = Muted, modifier = Modifier.clickable(onClick = onTasks).padding(8.dp))
        Text(t("Settings", "الإعدادات"), fontSize = 13.sp, color = Muted, modifier = Modifier.clickable(onClick = onSettings).padding(8.dp))
    }
}

@Composable
private fun QuoteCard(text: String, bg: Color = GreenBg) {
    SoftCard(bg, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Ink, modifier = Modifier.weight(1f))
            Mascot(80.dp)
        }
    }
}

// =====================================================================================
// TODAY
// =====================================================================================
@Composable
fun SofianeToday(
    onTask: (String?) -> Unit,
    onFocus: () -> Unit,
    onStats: () -> Unit,
    onTasks: () -> Unit,
    onSettings: () -> Unit,
    taskVm: TaskViewModel = viewModel(factory = AppViewModelProvider.Factory),
    habitVm: HabitViewModel = viewModel(factory = AppViewModelProvider.Factory),
    focusVm: FocusViewModel = activityScopedViewModel(),
) {
    val tasks by taskVm.allTasks.collectAsState()
    val habits by habitVm.habitsWithCompletions.collectAsState()
    val toggle = rememberTaskCompletionToggle(taskVm, focusVm)
    val today = LocalDate.now()
    val nowTime = LocalTime.now()

    val list = remember(tasks, today) {
        tasks.map { it.task }
            .filter { tk ->
                val d = tk.dueDate()
                d == today || (!tk.isCompleted && d != null && d < today)
            }
            .sortedWith(compareBy<TaskEntity>({ it.isCompleted }, { it.dueTime() ?: LocalTime.MAX }))
    }
    val done = list.count { it.isCompleted }
    val next = list.firstOrNull { !it.isCompleted }

    Screen {
        TopIcons(onStats, onTasks, onSettings)
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(top = 8.dp)) {
                DateLine()
                Text(t("Today", "اليوم"), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(t("Small steps. Big progress.", "خطوات صغيرة. تقدّم كبير."), fontSize = 15.sp, color = Muted)
            }
            HeaderArt()
        }
        Spacer(Modifier.height(8.dp))

        // Next up
        SoftCard(GreenBg, Modifier.padding(horizontal = 16.dp).fillMaxWidth(), onClick = { onTask(next?.id) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(R.drawable.ic_sf_tick, Green, Color.White, 56.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(t("NEXT UP", "التالي"), fontSize = 12.sp, color = Green, fontWeight = FontWeight.SemiBold)
                    Text(next?.title ?: t("All done for today", "أنجزت كل شيء اليوم"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    next?.dueTime()?.let { Text(it.fmt(), fontSize = 13.sp, color = Muted) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))

        // Today's tasks
        Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(t("Today's Tasks", "مهام اليوم"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Text(ratio(done, list.size), fontSize = 14.sp, color = Muted)
            Spacer(Modifier.width(10.dp))
            Bar(if (list.isEmpty()) 0f else done.toFloat() / list.size, Modifier.width(90.dp))
        }
        Spacer(Modifier.height(10.dp))
        SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column {
                if (list.isEmpty()) Text(t("Nothing due today.", "لا مهام مستحقة اليوم."), color = Muted)
                list.take(6).forEachIndexed { i, tk ->
                    if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEEF1F5)))
                    val overdue = !tk.isCompleted && ((tk.dueDate() ?: today) < today || (tk.dueTime()?.isBefore(nowTime) == true))
                    Row(Modifier.fillMaxWidth().clickable { onTask(tk.id) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(30.dp).clip(CircleShape)
                                .background(if (tk.isCompleted) Green else Color.White)
                                .clickable { toggle(tk) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (tk.isCompleted) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = Color.White, modifier = Modifier.size(16.dp))
                            else Box(Modifier.size(30.dp).clip(CircleShape).background(Color.White).padding(2.dp).clip(CircleShape).background(Color(0xFFDDE3EA)).padding(2.dp).clip(CircleShape).background(Color.White))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tk.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink, maxLines = 1)
                            Text(tk.dueTime()?.fmt() ?: t("All day", "طوال اليوم"), fontSize = 13.sp, color = Muted)
                        }
                        val (label, chipBg, chipFg) = when {
                            tk.isCompleted -> Triple(t("Done", "تم"), GreenBg, Green)
                            overdue -> Triple(t("Overdue", "متأخر"), PeachBg, Peach)
                            else -> Triple(t("Upcoming", "قادم"), Color(0xFFEFF2F7), Muted)
                        }
                        Text(label, fontSize = 12.sp, color = chipFg, modifier = Modifier.clip(RoundedCornerShape(50)).background(chipBg).padding(horizontal = 12.dp, vertical = 5.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Streak + prayer
        val dates = remember(habits) { habits.map { h -> h.habit to h.completions.map { it.completionDate.atZone(zone).toLocalDate() } } }
        val streak = remember(dates, today) { dates.maxOfOrNull { (h, c) -> HabitStreaks.streaks(h, c, today).first } ?: 0 }
        val anyDays = remember(dates) { dates.flatMap { it.second }.toSet() }
        Row(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(PurpleBg, Modifier.weight(1f)) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(R.drawable.ic_sf_flame, Color(0xFFD9D0F0), Purple, 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(t("Habit Streak", "سلسلة العادات"), fontSize = 12.sp, color = Muted)
                            Text(t("$streak days", "$streak يوم"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    WeekDots(anyDays, today)
                }
            }
            PrayerCard(Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        PrayerChecks()
        Spacer(Modifier.height(12.dp))
        AzkarCard()
        Spacer(Modifier.height(12.dp))
        PomodoroCard(onFocus, Modifier.padding(horizontal = 16.dp).fillMaxWidth())
    }
}

private val AZKAR = listOf(
    Triple("أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "Verily, in the remembrance of Allah do hearts find rest.", "الرعد ١٣:٢٨"),
    Triple("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ سُبْحَانَ اللَّهِ الْعَظِيمِ", "Glory and praise be to Allah, glory be to Allah the Almighty.", "x٣٣"),
    Triple("أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "I seek Allah's forgiveness and turn to Him in repentance.", "x١٠٠"),
    Triple("لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "There is no power and no strength except with Allah.", "x١٠"),
    Triple("حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ", "Allah is enough for me. There is no god but Him. In Him I trust.", "التوبة ٩:١٢٩ x٧"),
)

@Composable
private fun AzkarCard() {
    var i by remember { mutableStateOf(0) }
    val z = AZKAR[i]
    SoftCard(Color(0xFFEFE9FA), Modifier.padding(horizontal = 16.dp).fillMaxWidth(), onClick = { i = (i + 1) % AZKAR.size }) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(R.drawable.ic_sf_book, Color(0xFFD9CCF3), Color(0xFF6B4FB0), 36.dp)
                Spacer(Modifier.width(10.dp))
                Text(t("Azkar", "الأذكار"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                Text("${i + 1}/${AZKAR.size}", fontSize = 12.sp, color = Muted)
            }
            Spacer(Modifier.height(10.dp))
            Text(z.first, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink, lineHeight = 36.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            if (!isAr()) Text(z.second, fontSize = 13.sp, color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Text(z.third + "  ·  " + t("tap for next", "اضغط للتالي"), fontSize = 12.sp, color = Color(0xFF6B4FB0), modifier = Modifier.fillMaxWidth().padding(top = 4.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun PrayerChecks() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sofiane_prayers", android.content.Context.MODE_PRIVATE) }
    val today = LocalDate.now()
    val times = remember(today) { PrayerTimes.sixTimes(today) }
    val checks = remember { mutableStateOf(times.filter { prefs.getBoolean("$today:${it.nameKey}", false) }.map { it.nameKey }.toSet()) }
    SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            times.forEach { p ->
                val on = p.nameKey in checks.value
                val canCheck = p.nameKey != "sunrise"
                Column(
                    Modifier.weight(1f).let { m -> if (canCheck) m.clickable {
                        val n = !on
                        prefs.edit().putBoolean("$today:${p.nameKey}", n).apply()
                        checks.value = if (n) checks.value + p.nameKey else checks.value - p.nameKey
                    } else m },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(prayerName(p.nameKey), fontSize = 12.sp, color = Muted, maxLines = 1)
                    Text(p.time.fmt().replace(" AM", "").replace(" PM", ""), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.size(24.dp).clip(CircleShape).background(if (on) Blue else if (canCheck) Color(0xFFEFF2F7) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) { if (on) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                }
            }
        }
    }
}

@Composable
private fun WeekDots(days: Set<LocalDate>, today: LocalDate) {
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 0..6) {
            val d = monday.plusDays(i.toLong())
            val on = d in days
            Box(
                Modifier.size(19.dp).clip(CircleShape).background(if (on) Purple else Color(0xFFF7F4FC)),
                contentAlignment = Alignment.Center
            ) { if (on) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = Color.White, modifier = Modifier.size(11.dp)) }
        }
    }
}

// =====================================================================================
// CALENDAR (day / week timeline with prayers)
// =====================================================================================
private data class Ev(val time: LocalTime?, val title: String, val sub: String, val kind: Int, val done: Boolean, val id: String?)

@Composable
fun SofianeCalendar(
    onTask: (String?) -> Unit,
    onMonth: () -> Unit,
    taskVm: TaskViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val tasks by taskVm.allTasks.collectAsState()
    var selected by remember { mutableStateOf(LocalDate.now()) }
    var mode by remember { mutableStateOf(0) }
    val today = LocalDate.now()

    fun eventsOn(date: LocalDate): List<Ev> {
        val out = mutableListOf<Ev>()
        PrayerTimes.forDate(date).forEach { p ->
            val end = p.time.plusMinutes(20)
            out += Ev(p.time, prayerName(p.nameKey), "${p.time.fmt()} – ${end.fmt()}", 1, date < today || (date == today && p.time.isBefore(LocalTime.now())), null)
        }
        tasks.map { it.task }.filter { it.dueDate() == date }.forEach { tk ->
            val tm = tk.dueTime()
            out += Ev(tm, tk.title, tm?.let { "${it.fmt()} – ${it.plusMinutes(30).fmt()}" } ?: t("All day", "طوال اليوم"), 0, tk.isCompleted, tk.id)
        }
        return out.sortedBy { it.time ?: LocalTime.MIN }
    }

    Screen {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(top = 20.dp)) {
                DateLine()
                Text(t("Calendar", "التقويم"), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(t("Plan today. A better you tomorrow.", "خطّط اليوم. وكن أفضل غدًا."), fontSize = 15.sp, color = Muted)
            }
            HeaderArt()
        }
        Spacer(Modifier.height(8.dp))

        // Day / Week / Month
        Row(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFFE9EEF3)).padding(4.dp)
        ) {
            listOf(t("Day", "يوم"), t("Week", "أسبوع"), t("Month", "شهر")).forEachIndexed { i, label ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(50))
                        .background(if (mode == i) Color(0xFFCFE8DB) else Color.Transparent)
                        .clickable { if (i == 2) onMonth() else mode = i }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) { Text(label, fontSize = 15.sp, fontWeight = if (mode == i) FontWeight.Bold else FontWeight.Normal, color = if (mode == i) Green else Muted) }
            }
        }
        Spacer(Modifier.height(12.dp))

        // week strip (Sunday first, as in the mockup)
        val weekStart = selected.minusDays((selected.dayOfWeek.value % 7).toLong())
        Row(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0..6) {
                val d = weekStart.plusDays(i.toLong())
                val sel = d == selected
                Column(Modifier.clickable { selected = d }.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()), fontSize = 12.sp, color = if (sel) Green else Muted)
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.size(40.dp).clip(CircleShape).background(if (sel) Green else Color.Transparent), contentAlignment = Alignment.Center) {
                        Text("${d.dayOfMonth}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = if (sel) Color.White else Ink)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        val days = if (mode == 1) (0..6).map { weekStart.plusDays(it.toLong()) } else listOf(selected)
        SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                days.forEach { date ->
                    if (mode == 1) Text(date.format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.getDefault())), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Green)
                    eventsOn(date).forEach { ev ->
                        val (bg, accent) = if (ev.kind == 1) BlueBg to Blue else GreenBg to Green
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(ev.time?.fmt() ?: "", fontSize = 11.sp, color = Muted, modifier = Modifier.width(58.dp))
                            Row(
                                Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(bg)
                                    .let { m -> if (ev.id != null) m.clickable { onTask(ev.id) } else m }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconBubble(if (ev.kind == 1) R.drawable.ic_sf_mosque else R.drawable.ic_sf_tick, accent, Color.White, 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(ev.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink, maxLines = 1)
                                    Text(ev.sub, fontSize = 12.sp, color = Muted)
                                }
                                if (ev.done) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        // density + quote
        val counts = remember(tasks) {
            tasks.mapNotNull { it.task.completedAt?.atZone(zone)?.toLocalDate() }.groupingBy { it }.eachCount()
        }
        Row(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(CardWhite, Modifier.weight(1f)) {
                Column {
                    Text(t("Task Density", "كثافة المهام"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(8.dp))
                    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
                    for (r in 0..6) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(vertical = 1.5.dp)) {
                            for (c in 9 downTo 0) {
                                val d = monday.minusWeeks(c.toLong()).plusDays(r.toLong())
                                val n = counts[d] ?: 0
                                val a = when { n == 0 -> 0.12f; n == 1 -> 0.4f; n == 2 -> 0.65f; else -> 0.95f }
                                Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(Green.copy(alpha = a)))
                            }
                        }
                    }
                }
            }
            SoftCard(GreenBg, Modifier.weight(1f)) {
                Column {
                    Text(t("Consistent days build a brighter you.", "الأيام المنتظمة تصنع نسخة أفضل منك."), fontSize = 13.sp, color = Ink)
                    Mascot(70.dp)
                }
            }
        }
    }
}

private fun prayerName(key: String): String = if (isAr()) {
    when (key) { "fajr" -> "الفجر"; "sunrise" -> "الشروق"; "dhuhr" -> "الظهر"; "asr" -> "العصر"; "maghrib" -> "المغرب"; else -> "العشاء" }
} else {
    when (key) { "fajr" -> "Fajr"; "sunrise" -> "Sunrise"; "dhuhr" -> "Dhuhr"; "asr" -> "Asr"; "maghrib" -> "Maghrib"; else -> "Isha" }
}

private fun habitIcon(name: String): Int {
    val n = name.lowercase()
    return when {
        listOf("read", "book", "quran", "قرآن", "قراءة", "اقرأ").any { n.contains(it) } -> R.drawable.ic_sf_book
        listOf("water", "drink", "ماء", "شرب").any { n.contains(it) } -> R.drawable.ic_sf_drop
        listOf("workout", "exercise", "gym", "run", "رياضة", "تمرين").any { n.contains(it) } -> R.drawable.ic_sf_dumbbell
        listOf("pray", "salah", "صلاة", "صلا").any { n.contains(it) } -> R.drawable.ic_sf_mosque
        listOf("sleep", "bed", "نوم").any { n.contains(it) } -> R.drawable.ic_sf_moon
        else -> R.drawable.ic_sf_leaf
    }
}

// =====================================================================================
// HABITS
// =====================================================================================
@Composable
fun SofianeHabits(
    onHabit: (String?) -> Unit,
    habitVm: HabitViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val habits by habitVm.habitsWithCompletions.collectAsState()
    val today = LocalDate.now()
    val due = remember(habits, today) { habits.filter { HabitUtils.isHabitDueToday(it, today) } }
    val doneCount = due.count { HabitUtils.countOn(it, today) >= it.habit.timesPerDay }
    val dates = remember(habits) { habits.map { h -> h.habit to h.completions.map { it.completionDate.atZone(zone).toLocalDate() } } }
    val cur = remember(dates, today) { dates.maxOfOrNull { (h, c) -> HabitStreaks.streaks(h, c, today).first } ?: 0 }
    val best = remember(dates, today) { dates.maxOfOrNull { (h, c) -> HabitStreaks.streaks(h, c, today).second } ?: 0 }
    val anyDays = remember(dates) { dates.flatMap { it.second }.toSet() }
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val weekDays = (0..6).count { monday.plusDays(it.toLong()) in anyDays }

    Screen {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(top = 20.dp)) {
                DateLine()
                Text(t("Habits", "العادات"), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(t("Better habits. A brighter you.", "عادات أفضل. نسخة أفضل منك."), fontSize = 15.sp, color = Muted)
            }
            HeaderArt()
        }
        Spacer(Modifier.height(8.dp))
        SoftCard(GreenBg, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(R.drawable.ic_sf_flame, Color(0xFFD9D0F0), Purple, 52.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(t("Habit Streak", "سلسلة العادات"), fontSize = 13.sp, color = Muted)
                    Text(t("$cur days", "$cur يوم"), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text(t("Keep it going!", "استمر!"), fontSize = 12.sp, color = Muted)
                }
                WeekDots(anyDays, today)
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(t("Today's Habits", "عادات اليوم"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Text(ratio(doneCount, due.size), fontSize = 14.sp, color = Muted)
            Spacer(Modifier.width(10.dp))
            Bar(if (due.isEmpty()) 0f else doneCount.toFloat() / due.size, Modifier.width(90.dp))
            Spacer(Modifier.width(10.dp))
            Text("+", fontSize = 24.sp, color = Green, modifier = Modifier.clickable { onHabit(null) }.padding(horizontal = 6.dp))
        }
        Spacer(Modifier.height(10.dp))
        SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column {
                if (due.isEmpty()) Text(t("No habits due today.", "لا عادات اليوم."), color = Muted)
                due.forEachIndexed { i, h ->
                    if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFEEF1F5)))
                    val count = HabitUtils.countOn(h, today)
                    val target = h.habit.timesPerDay.coerceAtLeast(1)
                    val frac = (count.toFloat() / target).coerceIn(0f, 1f)
                    val col = Color(h.habit.colorValue)
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f).clickable { onHabit(h.habit.id) }, verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(habitIcon(h.habit.name), col.copy(alpha = 0.18f), col, 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(h.habit.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink, maxLines = 1)
                                Text(ratio(count, target), fontSize = 13.sp, color = Muted)
                            }
                        }
                        Box(Modifier.size(44.dp).clip(CircleShape).clickable { habitVm.toggleCompletionToday(h.habit.id) }, contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(progress = { frac }, modifier = Modifier.size(40.dp), color = Green, trackColor = Color(0xFFE2E8EE), strokeWidth = 4.dp)
                            if (frac >= 1f) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = Green, modifier = Modifier.size(20.dp))
                            else Text("${(frac * 100).toInt()}%", fontSize = 10.sp, color = Muted)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(BlueBg, Modifier.weight(1f)) {
                Column {
                    Text(t("This Week", "هذا الأسبوع"), fontSize = 12.sp, color = Muted)
                    Text(t("$weekDays / 7 days", "$weekDays / 7 أيام"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(t("You're building momentum!", "تبني زخمًا!"), fontSize = 12.sp, color = Muted)
                }
            }
            SoftCard(PurpleBg, Modifier.weight(1f)) {
                Column {
                    Text(t("Longest Streak", "أطول سلسلة"), fontSize = 12.sp, color = Muted)
                    Text(t("$best days", "$best يوم"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text(t("Your best yet!", "أفضل رقم لك!"), fontSize = 12.sp, color = Muted)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        QuoteCard(t("A little progress every day counts. You're doing great!", "أي تقدّم صغير كل يوم يُحسب. أنت تبلي بلاءً حسنًا!"), PeachBg)
    }
}

// =====================================================================================
// FOCUS
// =====================================================================================
@Composable
fun SofianeFocus(
    onStartSession: () -> Unit,
    focusVm: FocusViewModel = activityScopedViewModel(),
) {
    val sessions by focusVm.allSessions.collectAsState()
    val today = LocalDate.now()
    val todaySessions = remember(sessions, today) { sessions.count { it.startTime.atZone(zone).toLocalDate() == today } }
    val mins = remember(sessions, today) { focusVm.getMinutesFocusedOnDay(today) }

    val ctx = LocalContext.current
    val ts by FocusTimerManager.timerState.collectAsState()
    val active = ts.phase != TimerPhase.IDLE && !ts.isStopwatch
    val modes by focusVm.allModesWithPhases.collectAsState()
    fun send(action: String) {
        val intent = Intent(ctx, FocusTimerService::class.java).apply { this.action = action }
        if (action == FocusTimerService.ACTION_START) ContextCompat.startForegroundService(ctx, intent) else ctx.startService(intent)
    }
    fun startPomodoro() {
        val m = modes.firstOrNull { it.mode.id == FocusModeEntity.SYSTEM_POMODORO_ID } ?: return
        if (focusVm.startSession(m.mode, m.phases, 25, 3600)) send(FocusTimerService.ACTION_START)
    }
    var swRunning by remember { mutableStateOf(false) }
    var swMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(swRunning) {
        var last = System.currentTimeMillis()
        while (swRunning) {
            delay(30)
            val n = System.currentTimeMillis()
            swMs += n - last
            last = n
        }
    }
    var noisePlaying by remember { mutableStateOf(false) }
    var vol by remember { mutableStateOf(0.55f) }
    var soundIdx by remember { mutableStateOf(1) }
    val sounds = listOf(
        Triple(R.raw.sf_forest, "Forest", "الغابة"),
        Triple(R.raw.sf_ocean, "Ocean", "المحيط"),
        Triple(R.raw.sf_rain, "Rain", "المطر"),
        Triple(R.raw.sf_cafe, "Cafe", "المقهى"),
    )
    val player = remember { arrayOfNulls<android.media.MediaPlayer>(1) }
    DisposableEffect(soundIdx) {
        val mp = android.media.MediaPlayer.create(ctx, sounds[soundIdx].first)
        mp?.isLooping = true
        player[0] = mp
        onDispose { mp?.release(); player[0] = null }
    }
    LaunchedEffect(noisePlaying, soundIdx) {
        val mp = player[0]
        if (noisePlaying) mp?.start() else if (mp?.isPlaying == true) mp.pause()
    }
    LaunchedEffect(vol, soundIdx) { player[0]?.setVolume(vol, vol) }

    Screen {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f).padding(top = 20.dp)) {
                DateLine()
                Text(t("Focus", "التركيز"), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(t("A calmer mind. A brighter you.", "عقل أهدأ. نسخة أفضل منك."), fontSize = 15.sp, color = Muted)
            }
            HeaderArt()
        }
        Spacer(Modifier.height(8.dp))

        SoftCard(PeachBg, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(R.drawable.ic_sf_timer, Peach, Color.White, 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(if (active && ts.isRestPhase) t("Break", "استراحة") else "Pomodoro", fontSize = 16.sp, color = Muted)
                }
                Spacer(Modifier.height(8.dp))
                val secs = if (active) ts.secondsRemaining else 25 * 60
                Text("%02d:%02d".format(secs / 60, secs % 60), fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(if (active) t("Stay with it", "استمر") else t("Focus time", "وقت التركيز"), fontSize = 14.sp, color = Muted)
                Spacer(Modifier.height(14.dp))
                if (!active) {
                    Text(
                        t("▶  Start Focus", "▶  ابدأ التركيز"), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Peach).clickable { startPomodoro() }.padding(vertical = 14.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val running = ts.phase == TimerPhase.RUNNING
                        val main = when (ts.phase) {
                            TimerPhase.RUNNING -> t("Pause", "إيقاف مؤقت")
                            TimerPhase.AWAITING_CONTINUE -> t("Continue", "متابعة")
                            else -> t("Resume", "استئناف")
                        }
                        Text(main, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.weight(1.4f).clip(RoundedCornerShape(50)).background(Peach).clickable {
                                send(when (ts.phase) { TimerPhase.RUNNING -> FocusTimerService.ACTION_PAUSE; TimerPhase.AWAITING_CONTINUE -> FocusTimerService.ACTION_CONTINUE; else -> FocusTimerService.ACTION_START })
                            }.padding(vertical = 12.dp))
                        Text(t("Restart", "إعادة"), fontSize = 15.sp, color = Peach, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.White).clickable { send(FocusTimerService.ACTION_DISCARD); startPomodoro() }.padding(vertical = 12.dp))
                        Text(t("Stop", "إنهاء"), fontSize = 15.sp, color = Muted, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.White).clickable { send(FocusTimerService.ACTION_STOP) }.padding(vertical = 12.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(PurpleBg, Modifier.weight(1f)) {
                Column {
                    Text(t("Stopwatch", "ساعة إيقاف"), fontSize = 14.sp, color = Muted)
                    Spacer(Modifier.height(6.dp))
                    val totalCs = swMs / 10
                    val txt = "%02d:%02d.%02d".format(totalCs / 6000, (totalCs / 100) % 60, totalCs % 100)
                    Text(txt, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (swRunning) t("Pause", "إيقاف") else t("Start", "ابدأ"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Purple,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFDCD3F2)).clickable { swRunning = !swRunning }.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        if (!swRunning && swMs > 0) Text(
                            t("Reset", "تصفير"), fontSize = 14.sp, color = Muted,
                            modifier = Modifier.clickable { swMs = 0 }.padding(8.dp)
                        )
                    }
                }
            }
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFDDE8FA), Color(0xFF7D9FDE)))).padding(16.dp)
            ) {
                Column {
                    Text(t("White Noise", "ضوضاء بيضاء"), fontSize = 14.sp, color = Ink)
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t(sounds[soundIdx].second, sounds[soundIdx].third), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White,
                            modifier = Modifier.weight(1f).clickable { noisePlaying = noisePlaying; soundIdx = (soundIdx + 1) % sounds.size })
                        Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.8f)).clickable { noisePlaying = !noisePlaying }, contentAlignment = Alignment.Center) {
                            Text(if (noisePlaying) "II" else "▶", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Blue)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    var barW by remember { mutableStateOf(1) }
                    Box(Modifier.fillMaxWidth().height(22.dp)
                        .onSizeChanged { barW = it.width.coerceAtLeast(1) }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(onDragStart = { o -> vol = (o.x / barW).coerceIn(0f, 1f) }) { c, _ -> vol = (c.position.x / barW).coerceIn(0f, 1f) }
                        }.pointerInput(Unit) { detectTapGestures { o -> vol = (o.x / barW).coerceIn(0f, 1f) } },
                        contentAlignment = Alignment.CenterStart) {
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.4f))) {
                        Box(Modifier.fillMaxWidth(vol).height(6.dp).clip(RoundedCornerShape(50)).background(Color.White))
                    }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(t("Today's Focus", "تركيز اليوم"), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                    Text(t("${ratio(todaySessions, 4)} sessions", "${ratio(todaySessions, 4)} جلسات"), fontSize = 13.sp, color = Muted)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..4) {
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(if (i <= todaySessions) Green else Color(0xFFF0F3F7)),
                            contentAlignment = Alignment.Center
                        ) { if (i <= todaySessions) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        Spacer(Modifier.width(8.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Column(Modifier.clip(RoundedCornerShape(14.dp)).background(GreenBg).padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Text("${mins / 60}h ${mins % 60}m", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(t("Focus time today", "وقت التركيز اليوم"), fontSize = 11.sp, color = Muted)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        QuoteCard(t("Distraction fades. Progress stays.", "يتلاشى التشتت. ويبقى التقدّم."))
    }
}

// =====================================================================================
// TASKS (smart folders + lists)
// =====================================================================================
private fun priorityColor(p: io.github.benji377.timety.data.model.task.Priority): Color = when (p) {
    io.github.benji377.timety.data.model.task.Priority.VERY_HIGH -> Color(0xFFE5645A)
    io.github.benji377.timety.data.model.task.Priority.HIGH -> Peach
    io.github.benji377.timety.data.model.task.Priority.MEDIUM -> Color(0xFFE8C25B)
    io.github.benji377.timety.data.model.task.Priority.LOW -> Color(0xFFB7C0D0)
}

@Composable
fun SofianeTasks(
    onTask: (String) -> Unit,
    taskVm: TaskViewModel = viewModel(factory = AppViewModelProvider.Factory),
    tagVm: io.github.benji377.timety.ui.viewmodel.TagViewModel = viewModel(factory = AppViewModelProvider.Factory),
    focusVm: FocusViewModel = activityScopedViewModel(),
) {
    val tasksRaw by taskVm.allTasks.collectAsState()
    val tasks = remember(tasksRaw) { tasksRaw.map { it.task } }
    val tags by tagVm.allTags.collectAsState()
    val taskTags by tagVm.taskTags.collectAsState()
    val toggle = rememberTaskCompletionToggle(taskVm, focusVm)
    val today = LocalDate.now()
    // folder ids: "today", "week", "high", "all", "done", or "tag:<id>"
    var folder by remember { mutableStateOf("all") }
    var input by remember { mutableStateOf("") }

    val folders = listOf(
        "today" to t("Today", "اليوم"), "week" to t("Next 7 days", "٧ أيام"), "high" to t("High priority", "أولوية عالية"),
        "all" to t("All", "الكل"), "done" to t("Completed", "المنجزة"),
    )
    val list = remember(tasks, folder, taskTags, today) {
        val base = when {
            folder == "done" -> tasks.filter { it.isCompleted }
            folder == "today" -> tasks.filter { !it.isCompleted && (it.dueDate()?.let { d -> d <= today } == true) }
            folder == "week" -> tasks.filter { !it.isCompleted && (it.dueDate()?.let { d -> d <= today.plusDays(7) } == true) }
            folder == "high" -> tasks.filter { !it.isCompleted && it.priority.value >= 2 }
            folder.startsWith("tag:") -> tasks.filter { tk -> !tk.isCompleted && taskTags[tk.id].orEmpty().any { "tag:" + it.id == folder } }
            else -> tasks.filter { !it.isCompleted }
        }
        base.sortedWith(compareBy<TaskEntity>({ it.isCompleted }, { -it.priority.value }, { it.dueDate() ?: LocalDate.MAX }))
    }

    fun submit() {
        var s = input.trim()
        if (s.isEmpty()) return
        var day: LocalDate? = null
        var pr = io.github.benji377.timety.data.model.task.Priority.MEDIUM
        val low = s.lowercase()
        if (listOf("tomorrow", "غدا", "غدًا", "بكرة", "غدآ").any { low.contains(it) }) { day = today.plusDays(1) }
        else if (listOf("today", "اليوم", "lyoum").any { low.contains(it) }) { day = today }
        if (s.contains("!!!") || low.contains("urgent") || s.contains("عاجل")) pr = io.github.benji377.timety.data.model.task.Priority.VERY_HIGH
        else if (s.contains("!!") || low.contains("high") || s.contains("مهم")) pr = io.github.benji377.timety.data.model.task.Priority.HIGH
        val chosen = tags.filter { s.contains("#" + it.name, ignoreCase = true) }
        chosen.forEach { s = s.replace("#" + it.name, "", ignoreCase = true) }
        val cleaned = s.replace("!!!", "").replace("!!", "").replace(Regex("\\s+"), " ").trim().ifEmpty { input.trim() }
        taskVm.addTask(
            TaskEntity(id = java.util.UUID.randomUUID().toString(), title = cleaned, dueDay = day ?: if (folder == "today") today else null, priority = pr, createdAt = java.time.Instant.now()),
            emptyList(), chosen.map { it.id }.toSet()
        )
        input = ""
    }

    Screen {
        Header(t("Tasks", "المهام"), t("Everything in one calm place.", "كل شيء في مكان هادئ."))
        Spacer(Modifier.height(10.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            folders.forEach { (id, label) -> FolderChip(label, folder == id, Green) { folder = id } }
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.forEach { tg -> FolderChip("# " + tg.name, folder == "tag:" + tg.id, Color(0xFF6B4FB0)) { folder = "tag:" + tg.id } }
            }
        }
        Spacer(Modifier.height(12.dp))
        SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            androidx.compose.material3.OutlinedTextField(
                value = input, onValueChange = { input = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(t("Add task... try \"call mom tomorrow !!\"", "أضف مهمة... مثال: «اتصل بأمي غدا !!»"), fontSize = 14.sp) },
                trailingIcon = { Text("+", fontSize = 28.sp, color = Green, modifier = Modifier.clickable { submit() }.padding(horizontal = 14.dp)) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { submit() }),
                shape = RoundedCornerShape(16.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        SoftCard(CardWhite, Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Column {
                if (list.isEmpty()) Text(t("Nothing here. Nice and clear.", "لا شيء هنا. كل شيء واضح."), color = Muted, modifier = Modifier.padding(8.dp))
                list.forEachIndexed { idx, tk ->
                    if (idx > 0) Spacer(Modifier.height(1.dp).fillMaxWidth().background(Color(0xFFEFF2F7)))
                    Row(Modifier.fillMaxWidth().clickable { onTask(tk.id) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(24.dp).clip(CircleShape).border(2.dp, priorityColor(tk.priority), CircleShape)
                                .background(if (tk.isCompleted) priorityColor(tk.priority) else Color.Transparent).clickable { toggle(tk) },
                            contentAlignment = Alignment.Center
                        ) { if (tk.isCompleted) Icon(ImageVector.vectorResource(R.drawable.ic_sf_tick), null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(tk.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Ink, maxLines = 2)
                            val d = tk.dueDate()
                            val sub = listOfNotNull(
                                d?.let { if (it == today) t("Today", "اليوم") else if (it == today.plusDays(1)) t("Tomorrow", "غدا") else it.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())) },
                                tk.dueTime()?.fmt(),
                            ) + taskTags[tk.id].orEmpty().map { "#" + it.name }
                            if (sub.isNotEmpty()) Text(sub.joinToString("  "), fontSize = 12.sp, color = if (d != null && d < today && !tk.isCompleted) Peach else Muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Text(
        label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else Ink, maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(if (selected) accent else Color.White).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 9.dp)
    )
}
