package net.bms.data_attributes.resource

import net.bms.data_attributes.DataAttributes
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.PreparableReloadListener
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

object FabricAttributesReloadListener : IdentifiableResourceReloadListener {
    override fun getFabricId(): Identifier = DataAttributes.id("attribute_config")

    override fun reload(
        state: PreparableReloadListener.SharedState,
        backgroundExecutor: Executor,
        barrier: PreparableReloadListener.PreparationBarrier,
        gameExecutor: Executor
    ): CompletableFuture<Void> = AttributesReloadListener.reload(state, backgroundExecutor, barrier, gameExecutor)
}
