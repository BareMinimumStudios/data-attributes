package net.bms.data_attributes.config.functions

import net.minecraft.resources.Identifier

/** Legacy API container retained for source compatibility. */
data class AttributeFunctionConfig(
    val data: MutableMap<Identifier, MutableMap<Identifier, AttributeFunction>> = mutableMapOf()
)
