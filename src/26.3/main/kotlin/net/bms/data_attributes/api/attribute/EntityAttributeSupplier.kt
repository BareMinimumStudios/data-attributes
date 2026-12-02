package net.bms.data_attributes.api.attribute

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.ai.attributes.Attribute
import java.util.*
import java.util.function.Supplier
import kotlin.jvm.optionals.getOrNull

/**
 * Supplier classes to provide dynamic attribute references.
 */
class AttributeSupplier(val id: Identifier) : Supplier<Optional<Attribute>> {
    override fun get() = BuiltInRegistries.ATTRIBUTE.get(this.id).map { it.value() }

    fun getOrNull() = BuiltInRegistries.ATTRIBUTE.get(this.id).map { it.value() }.getOrNull()
}