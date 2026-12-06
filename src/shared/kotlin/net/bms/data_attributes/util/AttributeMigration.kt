package net.bms.data_attributes.util

internal object AttributeMigration {
    /** Attribute evaluation and callbacks can populate the previous map during migration. */
    @JvmStatic
    fun <T> snapshot(previous: Map<*, T>): List<T> = ArrayList(previous.values)
}
