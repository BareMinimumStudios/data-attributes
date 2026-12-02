package net.bms.data_attributes.config

import net.bms.data_attributes.DataAttributes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import java.util.concurrent.ConcurrentHashMap

internal object LegacyAttributeIds {
    private val logged = ConcurrentHashMap.newKeySet<Identifier>()
    private val prefixes = listOf("generic.", "player.", "zombie.")

    fun resolve(id: Identifier): Identifier {
        if (id.namespace != "minecraft" || BuiltInRegistries.ATTRIBUTE.containsKey(id)) return id
        val prefix = prefixes.firstOrNull(id.path::startsWith) ?: return id
        val replacement = Identifier.withDefaultNamespace(id.path.removePrefix(prefix))
        if (!BuiltInRegistries.ATTRIBUTE.containsKey(replacement)) return id
        if (logged.add(id)) {
            DataAttributes.LOGGER.info("Using attribute [{}] for legacy ID [{}].", replacement, id)
        }
        return replacement
    }

    fun <T> normalize(entries: Map<Identifier, T>): LinkedHashMap<Identifier, T> {
        val result = LinkedHashMap<Identifier, T>()
        for ((id, value) in entries) {
            val key = resolve(id)
            if (key == id || key !in entries) result[key] = value
        }
        return result
    }

    fun <T> functions(entries: Map<Identifier, Map<Identifier, T>>): LinkedHashMap<Identifier, LinkedHashMap<Identifier, T>> {
        val result = LinkedHashMap<Identifier, LinkedHashMap<Identifier, T>>()
        for ((id, children) in entries) {
            if (resolve(id) != id) result.getOrPut(resolve(id), ::LinkedHashMap).putAll(normalize(children))
        }
        for ((id, children) in entries) {
            if (resolve(id) == id) result.getOrPut(id, ::LinkedHashMap).putAll(normalize(children))
        }
        return result
    }
}
