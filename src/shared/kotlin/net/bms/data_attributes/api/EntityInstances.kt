package net.bms.data_attributes.api

import net.bms.data_attributes.DataAttributes.Companion.id
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.monster.Monster

object EntityInstances {
    /** The entity instance for [LivingEntity]. */
    @JvmField
    val LIVING = id("living_entity")

    /** The entity instance for [Mob]. */
    @JvmField
    val MOB = id("mob_entity")

    /** The entity instance for [PathfinderMob]. */
    @JvmField
    val PATHFINDER = id("path_aware_entity")

    /** The entity instance for [Monster]. */
    @JvmField
    val HOSTILE = id("hostile_entity")

    /** The entity instance for [AgeableMob]. */
    @JvmField
    val PASSIVE = id("passive_entity")

    /** The entity instance for [Animal]. */
    @JvmField
    val ANIMAL = id("animal_entity")
}