package net.bms.data_attributes

import net.bms.data_attributes.networking.ConfigSyncPayload
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking

object DataAttributesFabricClientEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.ID) { client, _, buf, _ ->
            val payload = ConfigSyncPayload.read(buf)
            client.execute { DataAttributesClient.receive(payload.packet) }
        }
    }
}
