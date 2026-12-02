package net.bms.data_attributes.api.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;


/**
 * Helper class that exposes {@link Item#BASE_ATTACK_DAMAGE_ID} and {@link Item#BASE_ATTACK_SPEED_ID}.
 *
 * @author CleverNucleus
 *
 */
public final class ItemFields extends Item {
	private ItemFields() { super(new Item.Properties()); }

	public static Identifier attackDamageModifierID() { return BASE_ATTACK_DAMAGE_ID; }

	public static Identifier attackSpeedModifierID() { return BASE_ATTACK_SPEED_ID; }
}
