package net.bms.data_attributes.mixin;

import java.util.Map;
import net.bms.data_attributes.mutable.MutableAttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(AttributeSupplier.class)
abstract class AttributeSupplierMixin implements MutableAttributeSupplier {
    @Shadow @Final private Map<Attribute, AttributeInstance> instances;

    @Override
    public void data_attributes$copy(AttributeSupplier.Builder builder) {
        instances.forEach((type, instance) -> builder.add(type, instance.getBaseValue()));
    }
}
