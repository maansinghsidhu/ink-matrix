package com.northfield.inkmatrix.superpower

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.inkmatrix.MainActivity
import com.northfield.inkmatrix.R

data class QueueWidgetSnapshot(
    val jobTitle: String,
    val totalPieces: Int,
    val processLabel: String,
    val unitPriceFormatted: String,
    val runtimeMinutes: Int,
)

object QueueWidgetStorage {
    private const val PREFS_NAME = "ink_matrix_widget_snapshot"
    private const val KEY_TITLE = "job_title"
    private const val KEY_PIECES = "total_pieces"
    private const val KEY_PROCESS = "process_label"
    private const val KEY_UNIT_PRICE = "unit_price"
    private const val KEY_RUNTIME = "runtime_minutes"

    fun saveSnapshot(
        context: Context,
        snapshot: QueueWidgetSnapshot,
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TITLE, snapshot.jobTitle)
            .putInt(KEY_PIECES, snapshot.totalPieces)
            .putString(KEY_PROCESS, snapshot.processLabel)
            .putString(KEY_UNIT_PRICE, snapshot.unitPriceFormatted)
            .putInt(KEY_RUNTIME, snapshot.runtimeMinutes)
            .apply()
    }

    fun readSnapshot(context: Context): QueueWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return QueueWidgetSnapshot(
            jobTitle = prefs.getString(KEY_TITLE, null) ?: "Fall Merch Drop",
            totalPieces = prefs.getInt(KEY_PIECES, 44),
            processLabel = prefs.getString(KEY_PROCESS, null) ?: "Screen Print",
            unitPriceFormatted = prefs.getString(KEY_UNIT_PRICE, null) ?: "$12.80",
            runtimeMinutes = prefs.getInt(KEY_RUNTIME, 48),
        )
    }

    suspend fun refreshWidgets(context: Context) {
        runCatching {
            val manager = GlanceAppWidgetManager(context)
            val ids = manager.getGlanceIds(InkMatrixQueueWidget::class.java)
            ids.forEach { glanceId ->
                InkMatrixQueueWidget().update(context, glanceId)
            }
        }
    }
}

class InkMatrixQueueWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val snapshot = QueueWidgetStorage.readSnapshot(context)
        provideContent {
            WidgetContent(context = context, snapshot = snapshot)
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        snapshot: QueueWidgetSnapshot,
    ) {
        val bg = ColorProvider(Color(0xFF16151D))
        val accent = ColorProvider(Color(0xFFB8A6FF))
        val coral = ColorProvider(Color(0xFFF2545B))
        val ink = ColorProvider(Color(0xFFF4F2FA))
        val muted = ColorProvider(Color(0xFFC7C1D9))

        Column(
            modifier =
                GlanceModifier
                    .fillMaxSize()
                    .background(bg)
                    .cornerRadius(16.dp)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_title),
                    style =
                        TextStyle(
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = snapshot.processLabel,
                    style =
                        TextStyle(
                            color = coral,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = snapshot.jobTitle,
                style =
                    TextStyle(
                        color = ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            if (snapshot.totalPieces <= 0) {
                Text(
                    text = context.getString(R.string.widget_empty_run),
                    style = TextStyle(color = muted, fontSize = 12.sp),
                )
            } else {
                Text(
                    text =
                        context.getString(
                            R.string.widget_pieces_unit,
                            snapshot.totalPieces,
                            snapshot.unitPriceFormatted,
                        ),
                    style =
                        TextStyle(
                            color = ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = "${snapshot.runtimeMinutes} min · ${context.getString(R.string.widget_tap_open)}",
                    style = TextStyle(color = muted, fontSize = 11.sp),
                )
            }
        }
    }
}

class InkMatrixQueueWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = InkMatrixQueueWidget()
}
