package net.bms.data_attributes

import net.bms.data_attributes.config.Configs
import net.bms.data_attributes.networking.ConfigSyncPayload
import net.bms.data_attributes.platform.PlatformNetworking
import net.bms.data_attributes.platform.ServerRuntime
import net.bms.data_attributes.resource.FabricAttributesReloadListener
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.PackType

object DataAttributesFabricEntrypoint : ModInitializer {
    private fun send(player: ServerPlayer, payload: ConfigSyncPayload) {
        if (ServerPlayNetworking.canSend(player, ConfigSyncPayload.ID)) {
            ServerPlayNetworking.send(player, ConfigSyncPayload.ID, PacketByteBufs.create().also(payload::write))
        }
    }

    override fun onInitialize() {
        PlatformNetworking.install({ server, payload -> server.playerList.players.forEach { send(it, payload) } }, ::send)
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(FabricAttributesReloadListener)
        ServerLifecycleEvents.SERVER_STARTING.register(ServerRuntime::attach)
        ServerLifecycleEvents.SERVER_STOPPED.register { server ->
            ServerRuntime.detach(server)
            if (server.isDedicatedServer) FzzyWorkerCompat.onServerStopped()
        }
        ServerPlayConnectionEvents.JOIN.register { handler, _, _ -> DataAttributes.sync(handler.player) }
        Configs.init()
    }
}
