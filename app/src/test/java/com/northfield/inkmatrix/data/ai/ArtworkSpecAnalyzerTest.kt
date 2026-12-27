package com.northfield.inkmatrix.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArtworkSpecAnalyzerTest {
    @Test
    fun sampleMockupProducesStructuredOfflineFallbackWhenFirebaseAbsent() =
        runTest {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val analyzer = ArtworkSpecAnalyzer(context)

            val analysis = analyzer.analyzeSampleMockup()

            assertThat(analysis.isOfflineFallback).isTrue()
            assertThat(analysis.colorCount).isAtLeast(1)
            assertThat(analysis.estimatedStitches).isAtLeast(2400)
            assertThat(analysis.recommendedStations).isNotEmpty()
            assertThat(analysis.recommendedMeshOrStabilizer).isNotEmpty()
        }

    @Test
    fun analyzeLocallyDetectsMultipleDistinctColors() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val analyzer = ArtworkSpecAnalyzer(context)
        val bmp = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        for (y in 0 until 100) {
            for (x in 0 until 100) {
                val c =
                    when {
                        x < 40 && y < 40 -> Color.rgb(210, 40, 40)
                        x >= 50 && y < 40 -> Color.rgb(40, 60, 210)
                        x < 40 && y >= 50 -> Color.rgb(30, 170, 70)
                        else -> Color.WHITE
                    }
                bmp.setPixel(x, y, c)
            }
        }

        val result = analyzer.analyzeLocally(bmp)
        assertThat(result.colorCount).isAtLeast(3)
    }
}
