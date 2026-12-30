package com.kijlee.chinesecalendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kijlee.chinesecalendar.calendar.CalendarEvent
import com.kijlee.chinesecalendar.calendar.CalendarEvents
import com.kijlee.chinesecalendar.calendar.CivilDate
import com.kijlee.chinesecalendar.calendar.LunarCalendar
import com.kijlee.chinesecalendar.calendar.LunarMonthId
import com.kijlee.chinesecalendar.calendar.ganZhiOfYear
import com.kijlee.chinesecalendar.calendar.zodiacOfYear

internal enum class CalendarTab(val label: String) {
    Year("年"),
    Month("月"),
    Festival("节日"),
    SolarTerm("节气"),
}

private val Ink = Color(0xFF1C1C1C)
private val Muted = Color(0xFF8B918E)
private val Green = Color(0xFF2F8F6B)
private val GreenDark = Color(0xFF1F7A58)
private val Mint = Color(0xFFE5F3EC)
private val CardBg = Color(0xFFFFFFFF)
private val PillGray = Color(0xFFF0F2F1)
private val PageBg = Color(0xFFF3F5F4)

private sealed class EventListEntry {
    data class Divider(val text: String, val year: Int) : EventListEntry()
    data class Event(val value: CalendarEvent) : EventListEntry()
}

@Composable
internal fun CalendarTabBar(
    selected: CalendarTab,
    onSelect: (CalendarTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(PillGray)
            .padding(3.dp),
    ) {
        CalendarTab.entries.forEach { tab ->
            val active = tab == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) CardBg else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    color = if (active) Ink else Muted,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
internal fun YearOverview(
    todaySolar: CivilDate,
    todayLunarYear: Int,
    scrollToTodayToken: Int,
    onMonthClick: (LunarMonthId) -> Unit,
) {
    val years = remember { (1900..2100).toList() }
    val todayIndex = remember(todayLunarYear) { years.indexOf(todayLunarYear).coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = todayIndex)
    LaunchedEffect(scrollToTodayToken) {
        listState.animateScrollToItem(todayIndex)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(years, key = { it }) { year ->
            YearSectionCard(
                year = year,
                todaySolar = todaySolar,
                onMonthClick = onMonthClick,
            )
        }
    }
}

@Composable
private fun YearSectionCard(
    year: Int,
    todaySolar: CivilDate,
    onMonthClick: (LunarMonthId) -> Unit,
) {
    val months = remember(year) { LunarCalendar.monthsOfYear(year) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardBg)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${ganZhiOfYear(year)}年",
                color = Ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${zodiacOfYear(year)}年",
                color = Green,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Mint)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${year}年",
                color = Muted,
                fontSize = 13.sp,
            )
        }
        Spacer(Modifier.height(10.dp))
        months.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { month ->
                    YearMonthTile(
                        month = month,
                        todaySolar = todaySolar,
                        modifier = Modifier.weight(1f),
                        onClick = { onMonthClick(month) },
                    )
                }
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun YearMonthTile(
    month: LunarMonthId,
    todaySolar: CivilDate,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val start = remember(month) {
        LunarCalendar.lunarToSolar(
            com.kijlee.chinesecalendar.calendar.LunarDate(month.year, month.month, 1, month.isLeapMonth),
        )
    }
    val isCurrent = remember(month, todaySolar) {
        val todayLunar = LunarCalendar.solarToLunar(todaySolar)
        todayLunar.year == month.year &&
            todayLunar.month == month.month &&
            todayLunar.isLeapMonth == month.isLeapMonth
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isCurrent) Mint else PageBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = month.monthName,
            color = if (isCurrent) GreenDark else Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = LunarCalendar.monthSizeLabel(month),
            color = Muted,
            fontSize = 11.sp,
        )
        Text(
            text = "${start.month}/${start.day}",
            color = Muted,
            fontSize = 11.sp,
        )
    }
}

@Composable
internal fun EventListView(
    events: List<CalendarEvent>,
    todaySolar: CivilDate,
    scrollToTodayToken: Int,
    onEventClick: (CalendarEvent) -> Unit,
) {
    val upcoming = remember(events, todaySolar) {
        events.firstOrNull { it.solar >= todaySolar } ?: events.lastOrNull()
    }
    val entries = remember(events) { buildEventEntries(events) }
    val upcomingIndex = remember(entries, upcoming) {
        entries.indexOfFirst { it is EventListEntry.Event && it.value == upcoming }.coerceAtLeast(0)
    }
    val scrollIndex = remember(entries, upcomingIndex) {
        val previous = entries.getOrNull(upcomingIndex - 1)
        if (previous is EventListEntry.Divider) upcomingIndex - 1 else upcomingIndex
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = scrollIndex)
    LaunchedEffect(scrollToTodayToken, scrollIndex) {
        listState.animateScrollToItem(scrollIndex)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(entries, key = { entry ->
            when (entry) {
                is EventListEntry.Divider -> "year-${entry.year}"
                is EventListEntry.Event -> "${entry.value.solar}-${entry.value.name}"
            }
        }) { entry ->
            when (entry) {
                is EventListEntry.Divider -> YearDivider(entry.text)
                is EventListEntry.Event -> EventCard(
                    event = entry.value,
                    highlighted = entry.value == upcoming,
                    onClick = { onEventClick(entry.value) },
                )
            }
        }
    }
}

@Composable
private fun YearDivider(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color(0xFFD9DDDB)),
        )
        Text(
            text = text,
            color = Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color(0xFFD9DDDB)),
        )
    }
}

@Composable
private fun EventCard(
    event: CalendarEvent,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (highlighted) Mint else CardBg)
            .then(if (highlighted) Modifier.border(1.5.dp, Green, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = event.displayName,
            color = if (highlighted) GreenDark else Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = event.lunarLabel,
                color = Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = event.solarLabel,
                color = Muted,
                fontSize = 12.sp,
            )
        }
    }
}

private fun buildEventEntries(events: List<CalendarEvent>): List<EventListEntry> {
    val entries = mutableListOf<EventListEntry>()
    var lastYear: Int? = null
    for (event in events) {
        if (event.gregorianYear != lastYear) {
            val section = CalendarEvents.yearSection(event.gregorianYear)
            entries += EventListEntry.Divider(section.dividerText, event.gregorianYear)
            lastYear = event.gregorianYear
        }
        entries += EventListEntry.Event(event)
    }
    return entries
}
