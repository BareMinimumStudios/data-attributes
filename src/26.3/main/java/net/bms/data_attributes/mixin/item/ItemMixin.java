package net.bms.data_attributes.mixin.item;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import net.bms.data_attributes.api.item.ItemHelper;

@Mixin(Item.class)
abstract class ItemMixin implements ItemHelper {
    @Override
    public Holder<SoundEvent> getEquipSound(ItemStack itemStack) {
        Equippable equipment = itemStack.get(DataComponents.EQUIPPABLE);
        return equipment == null ? SoundEvents.ARMOR_EQUIP_GENERIC : equipment.equipSound();
    }
}
