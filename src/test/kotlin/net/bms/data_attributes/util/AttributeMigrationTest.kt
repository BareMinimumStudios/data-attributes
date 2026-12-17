package net.bms.data_attributes.util

import kotlin.test.Test
import kotlin.test.assertEquals

class AttributeMigrationTest {
    @Test
    fun callbacksCanReplaceOrRemovePendingAttributes() {
        val source = linkedMapOf("health" to 20, "armor" to 5, "speed" to 1)
        val visited = mutableListOf<Int>()

        AttributeMigration.snapshot(source).forEach { value ->
            source["armor"] = 10
            source.remove("speed")
            visited.add(value)
        }

        assertEquals(listOf(20, 5, 1), visited)
    }

    @Test
    fun sourceMapCanGrowWhileMigratingExistingInstances() {
        val previous = hashMapOf("health" to 20, "armor" to 5)
        val migrated = mutableListOf<Int>()

        for (value in AttributeMigration.snapshot(previous)) {
            // Evaluating an old attribute can lazily add one of its dependencies.
            previous.putIfAbsent("toughness", 2)
            migrated.add(value)
        }

        assertEquals(listOf(5, 20), migrated.sorted())
        assertEquals(2, previous["toughness"])
    }
}
