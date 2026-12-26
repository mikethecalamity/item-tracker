package com.itemtracker.app

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.itemtracker.app.ui.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xhdpi")
class ScreenRender {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val today = LocalDate.now()

    private fun picture(color: Int): String {
        val b = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(-1)
        c.drawRoundRect(90f, 40f, 210f, 270f, 24f, 24f, Paint().apply { this.color = color; isAntiAlias = true })
        val o = ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.PNG, 100, o)
        return requireNotNull(ImageUtil.fromBytes(o.toByteArray()))
    }
    private fun use(days: Long) = UsageEntry(start = today.minusDays(days + 60), end = today.minusDays(60))

    @Before fun data() {
        Store.saveLocal(app, AppData(listOf(
            Item(id = "powder", name = "Protein powder", imageBase64 = picture(0xFF6B4A2F.toInt()), activeStart = today.minusDays(21),
                history = listOf(use(30)), sizeAmount = 7.5, sizeUnit = "lb", amazonUrl = "https://amazon.com/x"),
            Item(id = "paste", name = "Toothpaste", imageBase64 = picture(0xFF3E7CB1.toInt()), quantity = 3, unitsLeft = 2,
                activeStart = today.minusDays(23), history = listOf(use(28))),
            Item(id = "soap", name = "Soap", activeStart = today.minusDays(24), history = listOf(use(60), use(58)), subscription = "1 month",
                lastDelivery = today.minusDays(10), quantity = 1, imageBase64 = picture(0xFFB5651D.toInt()), amazonUrl = "https://amazon.com/x"),
            Item(id = "pods", name = "Coffee pods", history = listOf(use(33))),
            Item(id = "vit", name = "Vitamins", subscription = "2 months"),
            Item(id = "late", name = "Dish soap refill", activeStart = today.minusDays(40), history = listOf(use(28)), subscription = "3 months",
                imageBase64 = picture(0xFF4C9A5B.toInt()), quantity = 2, unitsLeft = 1),
        )))
    }

    private fun show(dark: Boolean = false, font: Float = 1f, content: @Composable (MainViewModel) -> Unit) {
        val vm = MainViewModel(app)
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, font)) {
                ItemTrackerTheme(dark) { Box(Modifier.fillMaxSize()) { content(vm) } }
            }
        }
        rule.waitForIdle()
    }
    private fun save(name: String, dialog: Boolean = false) {
        val view = if (dialog) requireNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window).decorView
        else rule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(Canvas(bitmap)) }
        File("../shots").mkdirs()
        File("../shots/$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun home() { show { HomeScreen(it, {}, {}) }; save("home") }
    @Test fun homeDark() { show(true) { HomeScreen(it, {}, {}) }; save("home-dark") }
    @Test fun homeBig() { show(font = 1.3f) { HomeScreen(it, {}, {}) }; save("home-bigtext") }
    @Test fun item() { show { HistoryScreen(it, "powder") {} }; save("item") }
    @Test fun itemWarn() { show(true) { HistoryScreen(it, "soap") {} }; save("item-warn-dark") }
    @Test fun itemIdle() { show { HistoryScreen(it, "vit") {} }; save("item-idle") }
    @Test fun edit() {
        show { HistoryScreen(it, "powder") {} }
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Edit").performClick()
        repeat(40) { rule.mainClock.advanceTimeByFrame(); org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16)) }
        save("edit", true)
    }
    @Test fun controlPlainDialogWithTextField() {
        rule.setContent {
            androidx.compose.material3.AlertDialog({}, {}, text = { androidx.compose.material3.OutlinedTextField("x", {}) })
        }
        rule.waitForIdle()
    }
    @Test fun delete() {
        show { HistoryScreen(it, "powder") {} }
        rule.onNodeWithContentDescription("Delete item").performClick(); rule.waitForIdle(); save("delete", true)
    }
    @Test fun settings() { show { SettingsScreen(it) {} }; save("settings") }
    @Test fun settingsEnd() {
        show(true) { SettingsScreen(it) {} }
        rule.onNodeWithText("Check for updates").performScrollTo(); rule.waitForIdle(); save("settings-end-dark")
    }
}
