package com.arcadia.aiscompose.View

import android.content.Context
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.arcadia.aiscompose.Model.ElectricityView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.*
import com.github.mikephil.charting.utils.MPPointF
import androidx.compose.foundation.isSystemInDarkTheme
import com.arcadia.aiscompose.Model.DailyReport
import androidx.compose.foundation.layout.safeDrawingPadding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import android.app.DatePickerDialog
import androidx.compose.material3.*

@Composable
fun DailyExpenseChartView(
    data: List<DailyReport>,
    onFilterDate: (String, String) -> Unit
) {
    val context = LocalContext.current
    val isDarkTheme = isSystemInDarkTheme()
//    val entries = data
//        .sortedBy { it.gl_date }
//        .mapIndexed { index, item -> Entry(index.toFloat(), item.total.toFloat()) }
//
//    val labels = data
//        .sortedBy { it.gl_date }
//        .map { it.gl_date.substring(5) } // Show only MM-DD

    val dateFormat = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    val displayFormat = remember {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    }

    // Default From Date = Tanggal 1 bulan berjalan
    val calendar = Calendar.getInstance()

    val defaultFromDate = remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        dateFormat.format(cal.time)
    }

    // Default To Date = Hari ini
    val defaultToDate = remember {
        dateFormat.format(calendar.time)
    }

    var fromDate by remember {
        mutableStateOf(defaultFromDate)
    }

    var toDate by remember {
        mutableStateOf(defaultToDate)
    }

    // DatePicker
    fun showDatePicker(
        initialDate: String,
        onDateSelected: (String) -> Unit
    ) {
        val cal = Calendar.getInstance()

        runCatching {
            cal.time = dateFormat.parse(initialDate)!!
        }

        DatePickerDialog(
            context,
            { _, year, month, day ->
                val selected = Calendar.getInstance()
                selected.set(year, month, day)

                onDateSelected(dateFormat.format(selected.time))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }


    // Filter berdasarkan tanggal
    val filteredData = remember(data, fromDate, toDate) {
        data.filter { item ->
            val date = item.gl_date.take(10)
            date >= fromDate && date <= toDate
        }.sortedBy { it.gl_date }
    }

//    val filteredData = remember(data) {
//        data.sortedBy { it.gl_date }
//    }

    val entries = filteredData.mapIndexed { index, item ->
        Entry(index.toFloat(), item.total.toFloat())
    }

    val labels = filteredData.map {
        it.gl_date.take(10).substring(5)
    }

    val legendColor =
        if (isDarkTheme) Color.WHITE else Color.BLACK



    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // DATE FILTER
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "From Date",
                    style = MaterialTheme.typography.labelMedium
                )

                OutlinedButton(
                    onClick = {
                        showDatePicker(fromDate) { selected ->
                            if (selected <= toDate) {
                                fromDate = selected
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = 4.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = displayFormat.format(
                            dateFormat.parse(fromDate)!!
                        ),
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "To Date",
                    style = MaterialTheme.typography.labelMedium
                )

                OutlinedButton(
                    onClick = {
                        showDatePicker(toDate) { selected ->
                            if (selected >= fromDate) {
                                toDate = selected
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = 4.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = displayFormat.format(
                            dateFormat.parse(toDate)!!
                        ),
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Button(
            onClick = {
                onFilterDate(fromDate, toDate)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = fromDate <= toDate
        ) {
            Text("Tampilkan Laporan")
        }

        Text(
            text = "Total Data: ${filteredData.size} hari",
            style = MaterialTheme.typography.bodySmall
        )

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp), // ✅ Ubah ukuran sesuai kebutuhan
//                .padding(top = 64.dp)
//                .safeDrawingPadding(),
//            .padding(top = 64.dp), // ✅ geser turun 16dp dari atas

            //            .padding(8.dp),
//            factory = { context: Context ->
//                LineChart(context).apply {
//                    val numberFormatter =
//                        object : com.github.mikephil.charting.formatter.ValueFormatter() {
//                            override fun getFormattedValue(value: Float): String {
//                                return String.format("%,.2f", value) // Format: 1,234.56
//                            }
//                        }
//                    val dataSet = LineDataSet(entries, "Electricity Usage")
//                    dataSet.color = Color.BLUE
//                    val legendColor = if (isDarkTheme) Color.WHITE else Color.BLACK
//
//                    axisLeft.textColor = legendColor
//                    axisLeft.setDrawGridLines(true) // Opsional
//
//                    val textSize = 12f // ← Adjust this as needed (in sp)
//
//                    dataSet.valueTextSize = textSize
//                    //axisLeft.textSize = textSize
//                    xAxis.textSize = textSize
//
//                    dataSet.valueTextColor = legendColor
//                    dataSet.setCircleColor(Color.BLUE)
//                    dataSet.setDrawValues(true)
//                    dataSet.valueFormatter = numberFormatter
//
//                    this.data = LineData(dataSet)
//
//                    val marker = MarkerView(context, labels)
//                    marker.chartView = this
//                    marker.offset = MPPointF(-50f, -50f)
//                    this.marker = marker
//
//                    xAxis.valueFormatter = IndexAxisValueFormatter(labels)
//                    xAxis.position = XAxis.XAxisPosition.BOTTOM
//                    xAxis.granularity = 1f
//                    xAxis.textColor = legendColor
//                    xAxis.setDrawGridLines(false)
//
//                    axisRight.isEnabled = false
//                    description.isEnabled = false
//                    legend.isEnabled = false
//                    legend.textColor = legendColor
//                    invalidate()
//                }
//            }

            factory = { context ->
                LineChart(context)
            },

            update = { chart ->

                val sortedData = data.sortedBy { it.gl_date }

                val labels = sortedData.map {
                    it.gl_date.take(10).substring(5)
                }

                val entries = sortedData.mapIndexed { index, item ->
                    Entry(index.toFloat(), item.total.toFloat())
                }

                val numberFormatter =
                    object : com.github.mikephil.charting.formatter.ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return String.format("%,.2f", value)
                        }
                    }

                val dataSet = LineDataSet(
                    entries,
                    "Daily Expense"
                ).apply {
                    color = Color.BLUE
                    setCircleColor(Color.BLUE)
                    valueTextSize = 12f
                    valueTextColor = legendColor
                    setDrawValues(true)
                    valueFormatter = numberFormatter
                }

                chart.data = LineData(dataSet)

                chart.xAxis.apply {
                    textSize = 12f
                    textColor = legendColor
                    valueFormatter = IndexAxisValueFormatter(labels)
                    position = XAxis.XAxisPosition.BOTTOM
                    granularity = 1f
                    setDrawGridLines(false)
                }

                chart.axisLeft.textColor = legendColor
                chart.axisRight.isEnabled = false
                chart.description.isEnabled = false
                chart.legend.isEnabled = false

                chart.marker = MarkerView(context, labels).apply {
                    chartView = chart
                    offset = MPPointF(-50f, -50f)
                }

                chart.notifyDataSetChanged()
                chart.invalidate()
            }

        )
    }
}
