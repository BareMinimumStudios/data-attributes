package net.bms.data_attributes.mixin;

import net.bms.data_attributes.mutable.MutableAttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AttributeModifier.class)
abstract class AttributeModifierMixin implements MutableAttributeModifier {
    @Shadow @Final @Mutable private double amount;

    @Override
    public void data_attributes$updateValue(double value) {
        amount = value;
    }
}
