package com.northfield.softmix.widget

import android.content.Context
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
import com.northfield.softmix.MainActivity
import com.northfield.softmix.R
import com.northfield.softmix.data.preferences.SettingsDataStore
import com.northfield.softmix.data.preferences.SoftMixPreferences

class SoftMixRigWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = SettingsDataStore(context).getSnapshot()
        val appTitle = context.getString(R.string.app_name)
        val tapHint = context.getString(R.string.widget_tap_to_dial)
        provideContent {
            RigWidgetContent(
                appTitle = appTitle,
                tapHint = tapHint,
                prefs = prefs,
            )
        }
    }

    @androidx.compose.runtime.Composable
    private fun RigWidgetContent(
        appTitle: String,
        tapHint: String,
        prefs: SoftMixPreferences,
    ) {
        val bgColor = ColorProvider(Color(0xFF0B151E))
        val surfaceColor = ColorProvider(Color(0xFF132636))
        val limeColor = ColorProvider(Color(0xFF84CC16))
        val cyanColor = ColorProvider(Color(0xFF38BDF8))
        val textPrimary = ColorProvider(Color(0xFFF0F6FA))
        val textMuted = ColorProvider(Color(0xFFB8CEDE))

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .cornerRadius(16.dp)
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.Vertical.Top,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = appTitle.uppercase(),
                    style = TextStyle(
                        color = cyanColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = prefs.widgetMixRatio,
                    style = TextStyle(
                        color = limeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = prefs.widgetTargetSh,
                style = TextStyle(
                    color = textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )

            Text(
                text = prefs.widgetRigTitle,
                style = TextStyle(
                    color = textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )

            Spacer(modifier = GlanceModifier.height(6.dp))

            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(surfaceColor)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = prefs.widgetDialSummary,
                    style = TextStyle(
                        color = textMuted,
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = GlanceModifier.defaultWeight())

            Text(
                text = tapHint,
                style = TextStyle(
                    color = cyanColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(SoftMixRigWidget::class.java)
                val widget = SoftMixRigWidget()
                ids.forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

class SoftMixRigWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SoftMixRigWidget()
}
