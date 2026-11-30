package com.acalc.ui.screens.cnc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

// ─── Thread reference data ────────────────────────────────────────────────────

private data class InchThread(val size: String, val tpi: Int, val drill: String, val dec: Double)
private data class MetricThread(val size: String, val pitch: Double, val drill: Double)

private val UNC = listOf(
    InchThread("#4-40",   40, "#43",   0.0890),
    InchThread("#6-32",   32, "#36",   0.1065),
    InchThread("#8-32",   32, "#29",   0.1360),
    InchThread("#10-24",  24, "#25",   0.1495),
    InchThread("1/4-20",  20, "#7",    0.2010),
    InchThread("5/16-18", 18, "F",     0.2570),
    InchThread("3/8-16",  16, "5/16",  0.3125),
    InchThread("7/16-14", 14, "U",     0.3680),
    InchThread("1/2-13",  13, "27/64", 0.4219),
    InchThread("9/16-12", 12, "31/64", 0.4844),
    InchThread("5/8-11",  11, "17/32", 0.5312),
    InchThread("3/4-10",  10, "21/32", 0.6562),
    InchThread("7/8-9",    9, "49/64", 0.7656),
    InchThread("1\"-8",    8, "7/8",   0.8750),
)

private val UNF = listOf(
    InchThread("#4-48",   48, "#42",   0.0935),
    InchThread("#6-40",   40, "#33",   0.1130),
    InchThread("#8-36",   36, "#29",   0.1360),
    InchThread("#10-32",  32, "#21",   0.1590),
    InchThread("1/4-28",  28, "#3",    0.2130),
    InchThread("5/16-24", 24, "I",     0.2720),
    InchThread("3/8-24",  24, "Q",     0.3320),
    InchThread("7/16-20", 20, "25/64", 0.3906),
    InchThread("1/2-20",  20, "29/64", 0.4531),
    InchThread("9/16-18", 18, "33/64", 0.5156),
    InchThread("5/8-18",  18, "37/64", 0.5781),
    InchThread("3/4-16",  16, "11/16", 0.6875),
    InchThread("7/8-14",  14, "13/16", 0.8125),
    InchThread("1\"-12",  12, "59/64", 0.9219),
)

private val METRIC_COARSE = listOf(
    MetricThread("M2",   0.40,  1.60),
    MetricThread("M2.5", 0.45,  2.05),
    MetricThread("M3",   0.50,  2.50),
    MetricThread("M4",   0.70,  3.30),
    MetricThread("M5",   0.80,  4.20),
    MetricThread("M6",   1.00,  5.00),
    MetricThread("M8",   1.25,  6.80),
    MetricThread("M10",  1.50,  8.50),
    MetricThread("M12",  1.75, 10.20),
    MetricThread("M14",  2.00, 12.00),
    MetricThread("M16",  2.00, 14.00),
    MetricThread("M18",  2.50, 15.50),
    MetricThread("M20",  2.50, 17.50),
    MetricThread("M22",  2.50, 19.50),
    MetricThread("M24",  3.00, 21.00),
    MetricThread("M27",  3.00, 24.00),
    MetricThread("M30",  3.50, 26.50),
    MetricThread("M36",  4.00, 32.00),
    MetricThread("M42",  4.50, 37.50),
    MetricThread("M48",  5.00, 43.00),
)

private fun nearestInchDrill(decimal: Double): String? {
    val all = UNC + UNF
    val best = all.minByOrNull { abs(it.dec - decimal) } ?: return null
    return if (abs(best.dec - decimal) <= 0.002) best.drill else null
}

// ─── Main composable ──────────────────────────────────────────────────────────

/**
 * Sub-tab state, held here rather than inside [ThreadCalculate] and [ThreadChart].
 *
 * The two sub-tabs are separate call sites in a `when (subTab)`, so a child leaving the
 * composition would drop everything it remembered — visiting the chart used to wipe whatever
 * had been typed into Calculate.
 */
private class ThreadState {
    var isExternal    by mutableStateOf(true)
    var threadClass   by mutableStateOf("2")
    var metric        by mutableStateOf(false)
    var major         by mutableStateOf("")
    var tpiOrPitch    by mutableStateOf("")
    var useCustomWire by mutableStateOf(false)
    var customWireStr by mutableStateOf("")
    var chart         by mutableStateOf("UNC")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadCalculator(modifier: Modifier = Modifier) {
    var subTab by remember { mutableStateOf(0) }
    val state = remember { ThreadState() }

    Column(modifier = modifier) {
        PrimaryTabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Calculate") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Chart") })
        }
        when (subTab) {
            0 -> ThreadCalculate(state, modifier = Modifier.fillMaxWidth())
            1 -> ThreadChart(state, modifier = Modifier.fillMaxWidth())
        }
    }
}

// ─── Calculate sub-tab ────────────────────────────────────────────────────────

@Composable
private fun ThreadCalculate(state: ThreadState, modifier: Modifier = Modifier) {
    val isExternal    = state.isExternal
    val threadClass   = state.threadClass
    val metric        = state.metric
    val major         = state.major
    val tpiOrPitch    = state.tpiOrPitch
    val useCustomWire = state.useCustomWire
    val customWireStr = state.customWireStr

    val d         = major.toDoubleOrNull()
    val tpiPitch  = tpiOrPitch.toDoubleOrNull()
    val unit      = if (metric) "mm" else "in"

    data class Results(
        val tapDrill: Double?,
        val tapDrillLabel: String?,
        val maxPD: Double,
        val minPD: Double,
        val minorDia: Double,
        val wireDia: Double,
        val mow: Double,
        val classLabel: String
    )

    val results: Results? = if (d != null && tpiPitch != null && tpiPitch > 0.0) {
        if (!metric) {
            val tpi   = tpiPitch
            val pitch = 1.0 / tpi
            val basicPD  = d - 0.6495 / tpi
            val minorDia = d - 1.2990 / tpi
            val le       = minOf(d, 9.0 * pitch)

            // ANSI B1.1 base tolerance (class 2A formula)
            val td2A = 0.0015 * d.pow(1.0 / 3.0) +
                       0.0015 * sqrt(le) +
                       0.015  * pitch.pow(2.0 / 3.0)

            val (maxPD, minPD, classLabel) = if (isExternal) {
                when (threadClass) {
                    "3" -> Triple(basicPD, basicPD - 0.75 * td2A, "3A")
                    "2" -> {
                        val es = 0.3 * td2A
                        Triple(basicPD - es, basicPD - es - td2A, "2A")
                    }
                    else -> {
                        val es = 0.3 * td2A
                        Triple(basicPD - es, basicPD - es - 1.5 * td2A, "1A")
                    }
                }
            } else {
                when (threadClass) {
                    "3" -> Triple(basicPD + 0.975 * td2A, basicPD, "3B")
                    "2" -> Triple(basicPD + 1.3 * td2A,  basicPD, "2B")
                    else -> Triple(basicPD + 1.95 * td2A, basicPD, "1B")
                }
            }

            val bestWire = 0.57735 / tpi
            val wireDia  = if (useCustomWire) customWireStr.toDoubleOrNull() ?: bestWire else bestWire
            val mow      = basicPD + 3.0 * wireDia - 0.866 * pitch

            val tapDrill: Double?
            val tapDrillLabel: String?
            if (!isExternal) {
                val td = d - 0.9743 / tpi
                val drillName = nearestInchDrill(td)
                tapDrill = td
                tapDrillLabel = if (drillName != null) "%.4f ($drillName)".format(td) else "%.4f".format(td)
            } else {
                tapDrill = null
                tapDrillLabel = null
            }

            Results(tapDrill, tapDrillLabel, maxPD, minPD, minorDia, wireDia, mow, classLabel)
        } else {
            val pitch    = tpiPitch
            val basicPD  = d - 0.6495 * pitch
            val minorDia = d - 1.2990 * pitch

            // ISO 965-1 formulae (mm). The standard tabulates rounded values per diameter
            // range, so these can differ from the printed tables by a few microns.
            val td2 = 0.090 * pitch.pow(0.4) * d.pow(0.1)          // grade 6, external
            val (maxPD, minPD, classLabel) = if (isExternal) {
                val es = (15.0 + 11.0 * pitch) / 1000.0            // g allowance
                Triple(basicPD - es, basicPD - es - td2, "6g")
            } else {
                Triple(basicPD + 1.32 * td2, basicPD, "6H")
            }

            val bestWire = 0.57735 * pitch
            val wireDia  = if (useCustomWire) customWireStr.toDoubleOrNull() ?: bestWire else bestWire
            val mow      = basicPD + 3.0 * wireDia - 0.866 * pitch

            val tapDrill: Double?
            val tapDrillLabel: String?
            if (!isExternal) {
                val td2 = d - pitch
                tapDrill = td2
                tapDrillLabel = "%.3f mm".format(td2)
            } else {
                tapDrill = null
                tapDrillLabel = null
            }

            Results(tapDrill, tapDrillLabel, maxPD, minPD, minorDia, wireDia, mow, classLabel)
        }
    } else null

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // External / Internal
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = isExternal,
                onClick = { state.isExternal = true; state.threadClass = "2" },
                label = { Text("External") }
            )
            FilterChip(
                selected = !isExternal,
                onClick = { state.isExternal = false; state.threadClass = "2" },
                label = { Text("Internal") }
            )
        }

        // Thread class (only for inch — metric uses fixed 6g/6H)
        if (!metric) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val classes = if (isExternal) listOf("1" to "1A", "2" to "2A", "3" to "3A")
                              else            listOf("1" to "1B", "2" to "2B", "3" to "3B")
                classes.forEach { (key, label) ->
                    FilterChip(
                        selected = threadClass == key,
                        onClick  = { state.threadClass = key },
                        label    = { Text(label) }
                    )
                }
            }
        }

        // Inch / Metric
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !metric,
                onClick  = { state.metric = false; state.major = ""; state.tpiOrPitch = "" },
                label    = { Text("Inch (TPI)") }
            )
            FilterChip(
                selected = metric,
                onClick  = { state.metric = true; state.major = ""; state.tpiOrPitch = "" },
                label    = { Text("Metric (pitch)") }
            )
        }

        OutlinedTextField(
            value = major,
            onValueChange = { state.major = it },
            label = { Text("Major Diameter ($unit)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tpiOrPitch,
            onValueChange = { state.tpiOrPitch = it },
            label = { Text(if (metric) "Pitch (mm)" else "TPI (threads per inch)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        // Wire diameter toggle
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !useCustomWire,
                onClick  = { state.useCustomWire = false },
                label    = { Text("Best Wire") }
            )
            FilterChip(
                selected = useCustomWire,
                onClick  = { state.useCustomWire = true },
                label    = { Text("Custom Wire") }
            )
        }
        if (useCustomWire) {
            OutlinedTextField(
                value = customWireStr,
                onValueChange = { state.customWireStr = it },
                label = { Text("Wire Diameter ($unit)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (results != null) {
            HorizontalDivider()

            // Class label
            Text(
                "Class ${results.classLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Tap drill (internal only)
            if (results.tapDrillLabel != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text("Tap Drill", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(results.tapDrillLabel, style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ThreadResultTile("Max PD ($unit)", "%.4f".format(results.maxPD), Modifier.weight(1f))
                ThreadResultTile("Min PD ($unit)", "%.4f".format(results.minPD), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ThreadResultTile("Minor Dia ($unit)", "%.4f".format(results.minorDia), Modifier.weight(1f))
                ThreadResultTile("Wire Ø ($unit)", "%.4f".format(results.wireDia), Modifier.weight(1f))
            }
            ThreadResultTile(
                "Meas. Over Wires ($unit)",
                "%.4f".format(results.mow),
                Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ThreadResultTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─── Chart sub-tab ────────────────────────────────────────────────────────────

@Composable
private fun ThreadChart(state: ThreadState, modifier: Modifier = Modifier) {
    val chart = state.chart

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = chart == "UNC",    onClick = { state.chart = "UNC" },    label = { Text("UNC") })
            FilterChip(selected = chart == "UNF",    onClick = { state.chart = "UNF" },    label = { Text("UNF") })
            FilterChip(selected = chart == "Metric", onClick = { state.chart = "Metric" }, label = { Text("Metric") })
        }

        HorizontalDivider()

        if (chart == "UNC" || chart == "UNF") {
            val data = if (chart == "UNC") UNC else UNF
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Size",      style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f))
                Text("TPI",       style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Tap Drill", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Dec. (in)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            HorizontalDivider()
            data.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(row.size,               style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1.5f))
                    Text("${row.tpi}",           style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(row.drill,              style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text("%.4f".format(row.dec), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Size",           style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Pitch (mm)",     style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Tap Drill (mm)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            HorizontalDivider()
            METRIC_COARSE.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(row.size,                 style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text("%.2f".format(row.pitch), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text("%.2f".format(row.drill), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
            }
        }
    }
}
