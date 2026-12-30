package com.kijlee.chinesecalendar

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kijlee.chinesecalendar.calendar.CalendarDayCell
import com.kijlee.chinesecalendar.calendar.CalendarEvent
import com.kijlee.chinesecalendar.calendar.CalendarEvents
import com.kijlee.chinesecalendar.calendar.CivilDate
import com.kijlee.chinesecalendar.calendar.GanZhi
import com.kijlee.chinesecalendar.calendar.LunarCalendar
import com.kijlee.chinesecalendar.calendar.LunarDate
import com.kijlee.chinesecalendar.calendar.LunarMonthId
import kotlinx.coroutines.launch

private val PageBg = Color(0xFFF3F5F4)
private val CardBg = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1C1C1C)
private val Muted = Color(0xFF8B918E)
private val Green = Color(0xFF2F8F6B)
private val GreenDark = Color(0xFF1F7A58)
private val Mint = Color(0xFFE5F3EC)
private val Weekend = Color(0xFFE25B4C)
private val PillGray = Color(0xFFF0F2F1)
private val Scrim = Color(0x66000000)

@Composable
@Preview
fun App() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            onPrimary = Color.White,
            background = PageBg,
            surface = CardBg,
            onBackground = Ink,
            onSurface = Ink,
        ),
    ) {
        LunarCalendarScreen()
    }
}

@Composable
private fun LunarCalendarScreen() {
    val todaySolar = remember { todayCivilDate() }
    val todayLunar = remember(todaySolar) { LunarCalendar.solarToLunar(todaySolar) }
    val months = remember { LunarCalendar.allMonths() }
    val festivals = remember { CalendarEvents.festivals() }
    val solarTerms = remember { CalendarEvents.solarTerms() }
    val todayIndex = remember(todayLunar, months) {
        months.indexOfMonth(todayLunar.year, todayLunar.month, todayLunar.isLeapMonth)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = todayIndex)
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(CalendarTab.Month) }
    var selected by remember { mutableStateOf<CalendarDayCell?>(null) }
    var pendingJump by remember { mutableStateOf<CivilDate?>(null) }
    var todayToken by remember { mutableStateOf(0) }
    LaunchedEffect(todayIndex) {
        listState.scrollToItem(todayIndex)
    }
    LaunchedEffect(pendingJump, tab) {
        val target = pendingJump ?: return@LaunchedEffect
        if (tab != CalendarTab.Month) return@LaunchedEffect
        val lunar = LunarCalendar.solarToLunar(target)
        val index = months.indexOfMonth(lunar.year, lunar.month, lunar.isLeapMonth)
        listState.scrollToItem(index)
        selected = LunarCalendar.monthCells(months[index]).firstOrNull { it?.solar == target }
        pendingJump = null
    }
    val visibleMonth by remember {
        derivedStateOf {
            months.getOrElse(listState.firstVisibleItemIndex) { months[todayIndex] }
        }
    }

    fun jumpToMonthDate(solar: CivilDate) {
        selected = null
        pendingJump = solar
        tab = CalendarTab.Month
    }

    Box(
        modifier = Modifier
            .background(PageBg)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
            .fillMaxSize(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderBar(
                month = if (tab == CalendarTab.Month) visibleMonth else LunarMonthId(todayLunar.year, todayLunar.month, todayLunar.isLeapMonth),
                onToday = {
                    todayToken += 1
                    selected = null
                    when (tab) {
                        CalendarTab.Month -> scope.launch { listState.animateScrollToItem(todayIndex) }
                        CalendarTab.Year, CalendarTab.Festival, CalendarTab.SolarTerm -> Unit
                    }
                },
            )
            CalendarTabBar(
                selected = tab,
                onSelect = {
                    selected = null
                    tab = it
                },
            )
            when (tab) {
                CalendarTab.Month -> {
                    WeekdayHeader()
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(months, key = { _, month -> "${month.year}-${month.month}-${month.isLeapMonth}" }) { _, month ->
                            MonthCard(
                                month = month,
                                todaySolar = todaySolar,
                                selectedSolar = selected?.solar,
                                onDayClick = { selected = it },
                            )
                        }
                    }
                }
                CalendarTab.Year -> YearOverview(
                    todaySolar = todaySolar,
                    todayLunarYear = todayLunar.year,
                    scrollToTodayToken = todayToken,
                    onMonthClick = { month ->
                        jumpToMonthDate(
                            LunarCalendar.lunarToSolar(
                                LunarDate(month.year, month.month, 1, month.isLeapMonth),
                            ),
                        )
                    },
                )
                CalendarTab.Festival -> EventListView(
                    events = festivals,
                    todaySolar = todaySolar,
                    scrollToTodayToken = todayToken,
                    onEventClick = { event: CalendarEvent -> jumpToMonthDate(event.solar) },
                )
                CalendarTab.SolarTerm -> EventListView(
                    events = solarTerms,
                    todaySolar = todaySolar,
                    scrollToTodayToken = todayToken,
                    onEventClick = { event: CalendarEvent -> jumpToMonthDate(event.solar) },
                )
            }
        }

        val detail = selected
        if (detail != null) {
            DayDetailSheet(
                cell = detail,
                onDismiss = { selected = null },
            )
        }
    }
}

private fun List<LunarMonthId>.indexOfMonth(year: Int, month: Int, leap: Boolean): Int =
    indexOfFirst {
        it.year == year && it.month == month && it.isLeapMonth == leap
    }.coerceAtLeast(0)

@Composable
private fun HeaderBar(
    month: LunarMonthId,
    onToday: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = "农历万年历",
            color = Muted,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = month.yearTitle,
                color = Ink,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${month.zodiac}年",
                color = Green,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Mint)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "回到今天",
                color = Green,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Mint)
                    .clickable(onClick = onToday)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun WeekdayHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Mint)
            .padding(vertical = 7.dp),
    ) {
        CivilDate.WEEKDAY_LABELS.forEachIndexed { index, label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = if (index >= 5) Weekend else Green,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun MonthCard(
    month: LunarMonthId,
    todaySolar: CivilDate,
    selectedSolar: CivilDate?,
    onDayClick: (CalendarDayCell) -> Unit,
) {
    val cells = remember(month) { LunarCalendar.monthCells(month) }
    val weeks = remember(cells) { cells.chunked(7) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg)
            .padding(horizontal = 4.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = month.monthName,
                color = Ink,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = LunarCalendar.monthSizeLabel(month),
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(PillGray)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = LunarCalendar.gregorianRangeText(month),
            color = Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(8.dp))
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { cell ->
                    DayCell(
                        cell = cell,
                        todaySolar = todaySolar,
                        selectedSolar = selectedSolar,
                        modifier = Modifier.weight(1f),
                        onClick = onDayClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    cell: CalendarDayCell?,
    todaySolar: CivilDate,
    selectedSolar: CivilDate?,
    modifier: Modifier,
    onClick: (CalendarDayCell) -> Unit,
) {
    if (cell == null) {
        Spacer(modifier = modifier.height(58.dp))
        return
    }

    val highlighted = cell.solar == selectedSolar || (selectedSolar == null && cell.solar == todaySolar)
    val weekend = cell.solar.mondayFirstWeekday() >= 5
    val primary = when {
        highlighted -> Color.White
        weekend -> Weekend
        else -> Ink
    }
    val secondary = when {
        highlighted -> Color.White.copy(alpha = 0.92f)
        weekend -> Weekend.copy(alpha = 0.85f)
        else -> Muted
    }
    val annotationColor = if (highlighted) Color.White else Green

    Column(
        modifier = modifier
            .padding(horizontal = 1.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(if (highlighted) Modifier.background(GreenDark) else Modifier)
            .clickable { onClick(cell) }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = cell.lunar.dayName,
            color = primary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = cell.solarLabel,
            color = secondary,
            fontSize = 11.sp,
        )
        val annotation = cell.annotation
        if (annotation != null) {
            Text(
                text = annotation,
                color = annotationColor,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DayDetailSheet(
    cell: CalendarDayCell,
    onDismiss: () -> Unit,
) {
    val lunar = cell.lunar
    val solar = cell.solar
    val pillars = remember(solar) { GanZhi.pillars(solar) }
    val festival = cell.festival?.let(::festivalDisplayName)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Scrim)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismiss,
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(CardBg)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFD9DDDB)),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "日期详情",
                    color = Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PillGray)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "×", color = Muted, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${lunar.monthName}${lunar.dayName}",
                    color = Ink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (festival != null) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = festival,
                        color = Weekend,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFFF8E6E3))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                } else {
                    val solarTerm = cell.solarTerm
                    if (solarTerm != null) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = solarTerm,
                            color = Green,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Mint)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "公历 ${solar.year}年${solar.month}月${solar.day}日  ·  星期${solar.weekdayLabel()}",
                color = Muted,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PillarCard(label = "干支年", value = pillars.year, modifier = Modifier.weight(1f))
                PillarCard(label = "干支月", value = pillars.month, modifier = Modifier.weight(1f))
                PillarCard(label = "干支日", value = pillars.day, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun PillarCard(
    label: String,
    value: String,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF6F7F6))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(text = label, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            color = GreenDark,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun festivalDisplayName(name: String): String = CalendarEvents.displayName(name)
