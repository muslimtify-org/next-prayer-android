package org.muslimtify.nextprayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.muslimtify.libmuslim.prayertimes.CalculationMethod
import org.muslimtify.libmuslim.prayertimes.Prayer
import org.muslimtify.libmuslim.prayertimes.PrayerTimes
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { NextPrayerApp() }
    }
}

/** A city and its IANA zone. The zone, not the phone's, decides the times. */
data class City(val name: String, val latitude: Double, val longitude: Double, val zone: ZoneId)

val cities = listOf(
    City("Jakarta", -6.2088, 106.8456, ZoneId.of("Asia/Jakarta")),
    City("Kuala Lumpur", 3.1390, 101.6869, ZoneId.of("Asia/Kuala_Lumpur")),
    City("Makkah", 21.4225, 39.8262, ZoneId.of("Asia/Riyadh")),
    City("Dubai", 25.2048, 55.2708, ZoneId.of("Asia/Dubai")),
    City("Karachi", 24.8607, 67.0011, ZoneId.of("Asia/Karachi")),
)

/** One civil day of prayer times for [city], [days] after the city's today. */
fun dayOf(city: City, method: CalculationMethod, now: Instant, days: Long = 0): PrayerTimes =
    PrayerTimes.calculate(
        date = now.atZone(city.zone).toLocalDate().plusDays(days),
        latitude = city.latitude,
        longitude = city.longitude,
        zone = city.zone,
        parameters = method.parameters,
    )

/** The next prayer and when it starts, rolling over to tomorrow's Fajr after Isha. */
fun nextPrayer(city: City, method: CalculationMethod, now: Instant): Pair<Prayer, ZonedDateTime> {
    val today = dayOf(city, method, now)
    today.next(now)?.let { return it to today[it] }
    return Prayer.FAJR to dayOf(city, method, now, days = 1).fajr
}

val hhmm: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun countdown(d: Duration): String =
    "%02d:%02d:%02d".format(d.toHours(), d.toMinutesPart(), d.toSecondsPart())

fun label(p: Prayer): String = p.name.lowercase().replaceFirstChar { it.uppercase() }

@Composable
fun NextPrayerApp(clock: () -> Instant = Instant::now) {
    val colors = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFFE3C16F),
            primaryContainer = Color(0xFF4A3B0C),
            onPrimaryContainer = Color(0xFFF6E3B0),
            secondaryContainer = Color(0xFF3D3520),
            onSecondaryContainer = Color(0xFFF6E3B0),
            background = Color(0xFF17130B),
            surface = Color(0xFF17130B),
            onSurface = Color(0xFFECE1CF),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF9B7D1E),
            primaryContainer = Color(0xFFF6E3B0),
            onPrimaryContainer = Color(0xFF2E2300),
            secondaryContainer = Color(0xFFEFE2C4),
            onSecondaryContainer = Color(0xFF2E2300),
            background = Color(0xFFFFF8EF),
            surface = Color(0xFFFFF8EF),
            onSurface = Color(0xFF1F1B13),
        )
    }
    MaterialTheme(colorScheme = colors) { HomeScreen(clock) }
}

@Composable
fun HomeScreen(clock: () -> Instant) {
    var city by remember { mutableStateOf(cities.first()) }
    var method by remember { mutableStateOf(CalculationMethod.KEMENAG) }
    var now by remember { mutableStateOf(clock()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            now = clock()
        }
    }

    val today = dayOf(city, method, now)
    val (next, at) = nextPrayer(city, method, now)

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Picker("City", city.name, cities, { it.name }) { city = it }
            Picker("Method", method.displayName, CalculationMethod.entries, { it.displayName }) {
                method = it
            }

            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Next prayer", style = MaterialTheme.typography.labelLarge)
                    Text(
                        label(next),
                        Modifier.testTag("next-name"),
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Text(
                        countdown(Duration.between(now, at.toInstant())),
                        Modifier.testTag("countdown"),
                        style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("at ${at.format(hhmm)}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Column {
                for (prayer in Prayer.entries) {
                    val isNext = prayer == next && at.toLocalDate() == today.date
                    ListItem(
                        headlineContent = { Text(label(prayer)) },
                        trailingContent = {
                            Text(today[prayer].format(hhmm), style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"))
                        },
                        colors = if (isNext) {
                            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        } else {
                            ListItemDefaults.colors()
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Picker(label: String, selected: String, options: List<T>, name: (T) -> String, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (option in options) {
                DropdownMenuItem(text = { Text(name(option)) }, onClick = {
                    onPick(option)
                    open = false
                })
            }
        }
    }
}
