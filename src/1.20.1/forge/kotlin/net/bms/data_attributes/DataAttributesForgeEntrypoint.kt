package net.bms.data_attributes

import net.bms.data_attributes.config.Configs
import net.bms.data_attributes.networking.ConfigSyncPayload
import net.bms.data_attributes.platform.PlatformNetworking
import net.bms.data_attributes.platform.ServerRuntime
import net.bms.data_attributes.resource.AttributesReloadListener
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.server.ServerStartingEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.network.NetworkDirection
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor

@Mod(DataAttributes.MOD_ID)
object DataAttributesForgeEntrypoint {
    private val channel = NetworkRegistry.newSimpleChannel(ConfigSyncPayload.ID, { "1" }, { it == "1" }, { it == "1" })

    init {
        channel.messageBuilder(ConfigSyncPayload::class.java, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(ConfigSyncPayload::write)
            .decoder(ConfigSyncPayload::read)
            .consumerMainThread { payload, _ -> DataAttributesClient.receive(payload.packet) }
            .add()
        PlatformNetworking.install(
            { _, payload -> channel.send(PacketDistributor.ALL.noArg(), payload) },
            { player, payload -> channel.send(PacketDistributor.PLAYER.with { player }, payload) }
        )
        MinecraftForge.EVENT_BUS.addListener<AddReloadListenerEvent> { it.addListener(AttributesReloadListener) }
        MinecraftForge.EVENT_BUS.addListener<PlayerEvent.PlayerLoggedInEvent> {
            (it.entity as? ServerPlayer)?.let { player -> DataAttributes.sync(player) }
        }
        MinecraftForge.EVENT_BUS.addListener<ServerStartingEvent> { ServerRuntime.attach(it.server) }
        MinecraftForge.EVENT_BUS.addListener<ServerStoppedEvent> { ServerRuntime.detach(it.server) }
        Configs.init()
    }
}
