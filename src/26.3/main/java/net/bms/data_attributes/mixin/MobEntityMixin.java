package net.bms.data_attributes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.bms.data_attributes.api.item.ItemHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
abstract class MobEntityMixin {
    @ModifyReturnValue(method = "getApproximateAttributeWith", at = @At("RETURN"))
    private double data_attributes$adjustEquipmentScore(
            double original,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) Holder<Attribute> attribute
    ) {
        ItemHelper helper = (ItemHelper) stack.getItem();
        Number value = null;
        if (attribute.equals(Attributes.ATTACK_DAMAGE)) {
            value = helper.getAttackDamage(stack);
        } else if (attribute.equals(Attributes.ARMOR)) {
            value = helper.getDefense(stack);
        } else if (attribute.equals(Attributes.ARMOR_TOUGHNESS)) {
            value = helper.getToughness(stack);
        }
        return value == null ? original : value.doubleValue();
    }
}
