package com.northfield.inkmatrix.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.inkmatrix.domain.ArtworkSpecAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.roundToInt

class ArtworkSpecAnalyzer(
    private val context: Context,
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    suspend fun analyzeUri(uri: Uri): Result<ArtworkSpecAnalysis> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes =
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.readBytes()
                    } ?: error("Unable to read selected image")
                require(bytes.size <= MAX_ARTWORK_BYTES) { "Image exceeds 10 MB limit" }
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    ?: error("Unsupported image format")
                analyzeBitmap(bitmap)
            }
        }

    suspend fun analyzeSampleMockup(): ArtworkSpecAnalysis =
        withContext(Dispatchers.IO) {
            val sampleBitmap = createSyntheticMockupBitmap()
            analyzeBitmap(sampleBitmap)
        }

    suspend fun analyzeBitmap(bitmap: Bitmap): ArtworkSpecAnalysis =
        withContext(Dispatchers.IO) {
            val scaled = scaleForAnalysis(bitmap)
            val liveAttempt = runCatching { queryGeminiFlash(scaled) }.getOrNull()
            liveAttempt ?: analyzeLocally(scaled)
        }

    private suspend fun queryGeminiFlash(bitmap: Bitmap): ArtworkSpecAnalysis? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        val schema =
            Schema.obj(
                properties =
                    mapOf(
                        "colorCount" to Schema.integer("Distinct spot ink or thread colors (1 to 8)"),
                        "recommendedStations" to Schema.array(Schema.string("Pantone style color station label")),
                        "estimatedStitches" to Schema.integer("Estimated embroidery stitch count if digitized"),
                        "printWidthInches" to Schema.double("Recommended print width in inches"),
                        "printHeightInches" to Schema.double("Recommended print height in inches"),
                        "recommendedMeshOrStabilizer" to Schema.string("Recommended screen mesh or cutaway stabilizer"),
                        "placementNotes" to Schema.string("Concise production placement note"),
                        "confidenceLabel" to Schema.string("High, Medium, or Review"),
                    ),
            )
        val config =
            generationConfig {
                temperature = 0.2f
                responseMimeType = "application/json"
                responseSchema = schema
            }
        val model =
            Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = GEMINI_MODEL_NAME,
                generationConfig = config,
            )
        val prompt =
            "You are a senior apparel screen-printing and embroidery production estimator. " +
                "Inspect this garment mockup or DST/PES stitch spec screenshot and estimate spot color " +
                "separations (1-8), stitch count, print dimensions in inches, and screen mesh or stabilizer."
        val response =
            model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
        val rawText = response.text ?: return null
        val parsed = json.decodeFromString<GeminiSpecPayload>(rawText)
        return ArtworkSpecAnalysis(
            colorCount = parsed.colorCount.coerceIn(1, 8),
            recommendedStations = parsed.recommendedStations.take(8).ifEmpty { listOf("PMS Black C") },
            estimatedStitches = parsed.estimatedStitches.coerceIn(1200, 65000),
            printWidthInches = parsed.printWidthInches.coerceIn(2.0, 16.0),
            printHeightInches = parsed.printHeightInches.coerceIn(1.5, 19.0),
            recommendedMeshOrStabilizer = parsed.recommendedMeshOrStabilizer,
            placementNotes = parsed.placementNotes,
            confidenceLabel = parsed.confidenceLabel,
            isOfflineFallback = false,
        )
    }

    internal fun analyzeLocally(bitmap: Bitmap): ArtworkSpecAnalysis {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        val buckets = mutableMapOf<Int, Int>()
        var activePixels = 0
        var edgeTransitions = 0
        var prevLum = -1

        val stepX = (w / 48).coerceAtLeast(1)
        val stepY = (h / 48).coerceAtLeast(1)
        var samples = 0

        for (y in 0 until h step stepY) {
            for (x in 0 until w step stepX) {
                samples++
                val px = bitmap.getPixel(x, y)
                val a = Color.alpha(px)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                val lum = (r * 299 + g * 587 + b * 114) / 1000
                if (prevLum >= 0 && abs(lum - prevLum) > 45) {
                    edgeTransitions++
                }
                prevLum = lum

                val isNearWhiteBg = r > 240 && g > 240 && b > 240
                if (a > 40 && !isNearWhiteBg) {
                    activePixels++
                    val q = ((r / 64) shl 4) or ((g / 64) shl 2) or (b / 64)
                    buckets[q] = (buckets[q] ?: 0) + 1
                }
            }
        }

        val significantClusters =
            buckets.entries
                .sortedByDescending { it.value }
                .filter { it.value >= (activePixels * 0.04).coerceAtLeast(2.0) }
                .take(6)

        val colorCount = significantClusters.size.coerceIn(1, 6)
        val stationNames =
            significantClusters.mapIndexed { idx, entry ->
                val q = entry.key
                val r = ((q shr 4) and 0x3) * 64 + 32
                val g = ((q shr 2) and 0x3) * 64 + 32
                val b = (q and 0x3) * 64 + 32
                "Station ${idx + 1} (${classifySwatchName(r, g, b)})"
            }.ifEmpty { listOf("Station 1 (Plastisol Black)") }

        val fillRatio = (activePixels.toDouble() / samples.coerceAtLeast(1)).coerceIn(0.08, 0.92)
        val complexityFactor = (edgeTransitions.toDouble() / samples.coerceAtLeast(1)).coerceIn(0.05, 0.65)
        val aspect = w.toDouble() / h.toDouble()
        val widthIn = (11.5 * aspect.coerceIn(0.6, 1.35) * 10.0).roundToInt() / 10.0
        val heightIn = ((widthIn / aspect.coerceIn(0.5, 2.0)) * 10.0).roundToInt() / 10.0
        val estimatedStitches =
            ((fillRatio * 14000.0) + (complexityFactor * 9500.0) + (colorCount * 950.0))
                .roundToInt()
                .coerceIn(2400, 38000)

        val meshNote =
            if (colorCount >= 4 || complexityFactor > 0.28) {
                "230T Halftone Mesh / 2.5oz Cutaway Stabilizer"
            } else {
                "156T Spot Mesh (110T Underbase) / 2.0oz Tearaway"
            }

        return ArtworkSpecAnalysis(
            colorCount = colorCount,
            recommendedStations = stationNames,
            estimatedStitches = estimatedStitches,
            printWidthInches = widthIn.coerceIn(3.5, 14.0),
            printHeightInches = heightIn.coerceIn(2.0, 16.0),
            recommendedMeshOrStabilizer = meshNote,
            placementNotes = "Center chest 3.0 in below collar; flash after underbase.",
            confidenceLabel = "Local Preview",
            isOfflineFallback = true,
        )
    }

    private fun classifySwatchName(
        r: Int,
        g: Int,
        b: Int,
    ): String {
        return when {
            r > 180 && g < 110 && b < 110 -> "PMS Crimson"
            b > 160 && r > 90 && g < 110 -> "PMS Violet"
            b > 160 && r < 100 -> "PMS Cobalt"
            g > 150 && r < 110 -> "PMS Emerald"
            r > 180 && g > 150 && b < 100 -> "PMS Gold"
            r < 75 && g < 75 && b < 75 -> "Carbon Black"
            else -> "Spot Tone"
        }
    }

    private fun scaleForAnalysis(bitmap: Bitmap): Bitmap {
        val maxDim = 512
        if (bitmap.width <= maxDim && bitmap.height <= maxDim) return bitmap
        val ratio = maxDim.toDouble() / maxOf(bitmap.width, bitmap.height).toDouble()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun createSyntheticMockupBitmap(): Bitmap {
        val bmp = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888)
        for (y in 0 until 160) {
            for (x in 0 until 160) {
                val color =
                    when {
                        x in 25..135 && y in 25..75 -> Color.rgb(91, 60, 196)
                        x in 35..125 && y in 85..130 -> Color.rgb(242, 84, 91)
                        x in 60..100 && y in 55..105 -> Color.rgb(22, 21, 29)
                        else -> Color.WHITE
                    }
                bmp.setPixel(x, y, color)
            }
        }
        return bmp
    }

    @kotlinx.serialization.Serializable
    private data class GeminiSpecPayload(
        val colorCount: Int = 2,
        val recommendedStations: List<String> = emptyList(),
        val estimatedStitches: Int = 7500,
        val printWidthInches: Double = 11.0,
        val printHeightInches: Double = 12.0,
        val recommendedMeshOrStabilizer: String = "156T Mesh",
        val placementNotes: String = "",
        val confidenceLabel: String = "High",
    )

    companion object {
        const val GEMINI_MODEL_NAME = "gemini-2.5-flash"
        private const val MAX_ARTWORK_BYTES = 10 * 1024 * 1024
    }
}
