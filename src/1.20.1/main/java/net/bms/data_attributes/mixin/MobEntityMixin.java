package net.bms.data_attributes.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.bms.data_attributes.api.item.ItemHelper;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
abstract class MobEntityMixin {
    @ModifyExpressionValue(method = "canReplaceCurrentItem", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/SwordItem;getDamage()F", ordinal = 0),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/SwordItem;getDamage()F", ordinal = 2),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DiggerItem;getAttackDamage()F", ordinal = 0),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DiggerItem;getAttackDamage()F", ordinal = 2)
    })
    private float data_attributes$incomingAttackDamage(float original, @Local(argsOnly = true, ordinal = 0) ItemStack stack) {
        Number value = ((ItemHelper) stack.getItem()).getAttackDamage(stack);
        return value == null ? original : value.floatValue();
    }

    @ModifyExpressionValue(method = "canReplaceCurrentItem", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/SwordItem;getDamage()F", ordinal = 1),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/SwordItem;getDamage()F", ordinal = 3),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DiggerItem;getAttackDamage()F", ordinal = 1),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DiggerItem;getAttackDamage()F", ordinal = 3)
    })
    private float data_attributes$equippedAttackDamage(float original, @Local(argsOnly = true, ordinal = 1) ItemStack stack) {
        Number value = ((ItemHelper) stack.getItem()).getAttackDamage(stack);
        return value == null ? original : value.floatValue();
    }

    @ModifyExpressionValue(method = "canReplaceCurrentItem", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getDefense()I", ordinal = 0),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getDefense()I", ordinal = 2)
    })
    private int data_attributes$incomingDefense(int original, @Local(argsOnly = true, ordinal = 0) ItemStack stack) {
        Number value = ((ItemHelper) stack.getItem()).getDefense(stack);
        return value == null ? original : value.intValue();
    }

    @ModifyExpressionValue(method = "canReplaceCurrentItem", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getDefense()I", ordinal = 1),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getDefense()I", ordinal = 3)
    })
    private int data_attributes$equippedDefense(int original, @Local(argsOnly = true, ordinal = 1) ItemStack stack) {
        Number value = ((ItemHelper) stack.getItem()).getDefense(stack);
        return value == null ? original : value.intValue();
    }

    @ModifyExpressionValue(method = "canReplaceCurrentItem", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getToughness()F", ordinal = 0),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getToughness()F", ordinal = 2)
    })
    private float data_attributes$incomingToughness(float original, @Local(argsOnly = true, ordinal = 0) ItemStack stack) {
        Number value = ((ItemHelper) stack.getItem()).getToughness(stack);
        return value == null ? original : value.floatValue();
    }

    @ModifyExpressionValue(method = "canReplaceCurrentItem", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getToughness()F", ordinal = 1),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorItem;getToughness()F", ordinal = 3)
    })
    private float data_attributes$equippedToughness(float original, @Local(argsOnly = true, ordinal = 1) ItemStack stack) {
        Number value = ((ItemHelper) stack.getItem()).getToughness(stack);
        return value == null ? original : value.floatValue();
    }
}
