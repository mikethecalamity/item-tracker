package com.itemtracker.app

import java.io.File
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatExceptionOfType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

private const val ITEM_ID = "item-1"
private const val ENTRY_ID = "entry-1"
private val ENTRY = UsageEntry(
    id = ENTRY_ID, start = LocalDate.of(2026, 9, 1), end = LocalDate.of(2026, 9, 29), size = 5.0, updatedAt = 100,
)
private val ITEM = Item(
    id = ITEM_ID,
    name = "Coffee pods",
    amazonUrl = "https://a.co/d/abc",
    imageBase64 = "aW1hZ2U=",
    quantity = 2,
    unitsLeft = 3,
    sizeAmount = 7.5,
    sizeUnit = "lb",
    activeSize = 5.0,
    activeStart = LocalDate.of(2026, 10, 1),
    history = listOf(ENTRY),
    subscription = "2 months",
    lastDelivery = LocalDate.of(2026, 9, 28),
    updatedAt = 100,
)

/** Tests for [Store] */
internal class StoreTest {

    @Test
    fun toJsonTestRoundTrip() {
        val data = AppData(listOf(ITEM, Item(id = "item-2", name = "Soap", deleted = true, updatedAt = 5)))

        assertThat(Store.fromJson(Store.toJson(data))).isEqualTo(data)
    }

    @Test
    fun fromJsonTestBlank() {
        assertThat(Store.fromJson("  ")).isEqualTo(AppData())
    }

    @Test
    fun fromJsonTestNotTrackerData() {
        assertThatExceptionOfType(IllegalArgumentException::class.java)
            .isThrownBy { Store.fromJson("""{"items":[{"name":"no id"}]}""") }
            .withMessage("Not Subscription Tracker data")
    }

    @Test
    fun fromJsonTestNotJson() {
        assertThatExceptionOfType(IllegalArgumentException::class.java).isThrownBy { Store.fromJson("hello") }
    }

    @Test
    fun loadLocalTestReadsSavedData(@TempDir directory: File) {
        val data = AppData(listOf(ITEM))
        Store.saveLocal(directory) { data }
        var unreadable = false

        assertThat(Store.loadLocal(directory) { unreadable = true }).isEqualTo(data)

        assertThat(unreadable).isFalse()
        assertThat(directory.list()).containsExactly("data.json")
    }

    @ParameterizedTest
    @ValueSource(strings = ["""{"items":[{"id":"item-1","na""", ""])
    fun loadLocalTestKeepsUnreadableFile(damaged: String, @TempDir directory: File) {
        File(directory, "data.json").writeText(damaged)
        var unreadable = false

        assertThat(Store.loadLocal(directory) { unreadable = true }).isEqualTo(AppData())
        Store.loadLocal(directory)
        Store.saveLocal(directory) { AppData(listOf(ITEM)) }

        assertThat(unreadable).isTrue()
        assertThat(directory.listFiles()!!.filter { file -> file.name.startsWith("unreadable-") })
            .singleElement().returns(damaged, File::readText)
        assertThat(Store.loadLocal(directory).items).containsExactly(ITEM)
    }

    @Test
    fun saveLocalTestSavesAtTheSameTimeKeepTheLatest(@TempDir directory: File) {
        val latest = AtomicInteger()
        val threads = (1..8).map {
            thread {
                repeat(50) {
                    latest.incrementAndGet()
                    Store.saveLocal(directory) { AppData(List(20) { ITEM.copy(quantity = latest.get()) }) }
                }
            }
        }
        threads.forEach(Thread::join)

        assertThat(Store.loadLocal(directory).items).hasSize(20)
            .allSatisfy { item -> assertThat(item.quantity).isEqualTo(400) }
    }

    @Test
    fun mergeTestNewerItemWins() {
        val renamed = ITEM.copy(name = "Pods", updatedAt = 200, history = emptyList())

        val merged = Store.merge(AppData(listOf(ITEM)), AppData(listOf(renamed)))

        assertThat(merged.items).singleElement()
            .returns("Pods", Item::name)
            .returns(listOf(ENTRY), Item::history)
    }

    @Test
    fun mergeTestKeepsItemsFromBothSides() {
        val other = Item(id = "item-2", name = "Soap")

        val merged = Store.merge(AppData(listOf(ITEM)), AppData(listOf(other)))

        assertThat(merged.items.map(Item::id)).containsExactly(ITEM_ID, "item-2")
    }

    @Test
    fun mergeTestNewerEntryAndDeleteWin() {
        val deletedEntry = ENTRY.copy(deleted = true, updatedAt = 300)
        val newEntry = UsageEntry(id = "entry-2", start = LocalDate.of(2026, 8, 1), end = LocalDate.of(2026, 8, 30))

        val merged = Store.merge(
            AppData(listOf(ITEM.copy(history = listOf(ENTRY, newEntry)))),
            AppData(listOf(ITEM.copy(history = listOf(deletedEntry)))),
        )

        assertThat(merged.items).singleElement().returns(listOf(deletedEntry, newEntry), Item::history)
    }

    @Test
    fun mergeTestDeletedItemWins() {
        val deleted = ITEM.copy(deleted = true, updatedAt = 200)

        val merged = Store.merge(AppData(listOf(deleted)), AppData(listOf(ITEM)))

        assertThat(merged.liveItems).isEmpty()
    }
}
