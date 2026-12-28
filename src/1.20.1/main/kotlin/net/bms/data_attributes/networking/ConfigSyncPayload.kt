package net.bms.data_attributes.networking

import net.bms.data_attributes.DataAttributes
import net.bms.data_attributes.config.impl.AttributeConfigManager
import net.bms.data_attributes.serde.DataAttributesSerialization
import net.minecraft.network.FriendlyByteBuf
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

data class ConfigSyncPayload(val packet: AttributeConfigManager.Packet) {
    fun write(buf: FriendlyByteBuf) {
        val bytes = DataAttributesSerialization.JSON.encodeToString(packet).encodeToByteArray()
        require(bytes.size <= MAX_JSON)
        val compressed = ByteArrayOutputStream()
        GZIPOutputStream(compressed).use { it.write(bytes) }
        require(compressed.size() <= MAX_WIRE)
        buf.writeByteArray(compressed.toByteArray())
    }

    companion object {
        val ID = DataAttributes.id("config_sync")
        private const val MAX_JSON = 8 * 1024 * 1024
        private const val MAX_WIRE = 1_000_000

        fun read(buf: FriendlyByteBuf): ConfigSyncPayload {
            val bytes = GZIPInputStream(buf.readByteArray(MAX_WIRE).inputStream()).use {
                it.readNBytes(MAX_JSON + 1)
            }
            require(bytes.size <= MAX_JSON)
            return ConfigSyncPayload(DataAttributesSerialization.JSON.decodeFromString(bytes.decodeToString()))
        }
    }
}
