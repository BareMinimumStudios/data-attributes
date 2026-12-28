package net.bms.data_attributes.mixin;

import java.util.HashMap;
import java.util.Map;
import net.bms.data_attributes.api.event.AttributeModifiedEvents;
import net.bms.data_attributes.mutable.MutableAttribute;
import net.bms.data_attributes.mutable.MutableAttributeInstance;
import net.bms.data_attributes.mutable.MutableAttributeMap;
import net.bms.data_attributes.util.AttributeMigration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AttributeMap.class)
abstract class AttributeMapMixin implements MutableAttributeMap {
    @Shadow @Final private AttributeSupplier supplier;
    @Shadow @Final private Map<Attribute, AttributeInstance> attributes;
    @Shadow public abstract AttributeInstance getInstance(Attribute type);
    @Unique private LivingEntity data_attributes$owner;

    @Inject(method = "getInstance(Lnet/minecraft/world/entity/ai/attributes/Attribute;)Lnet/minecraft/world/entity/ai/attributes/AttributeInstance;", at = @At("RETURN"))
    private void data_attributes$attach(Attribute type, CallbackInfoReturnable<AttributeInstance> cir) {
        if (cir.getReturnValue() instanceof MutableAttributeInstance instance) {
            instance.data_attributes$setContainerCallback((AttributeMap) (Object) this);
        }
    }

    @Inject(method = "getValue", at = @At("HEAD"))
    private void data_attributes$ensureDerived(Attribute type, CallbackInfoReturnable<Double> cir) {
        if (!attributes.containsKey(type) && !((MutableAttribute) type).data_attributes$parentsMutable().isEmpty()) {
            getInstance(type);
        }
    }

    @Override
    public Map<ResourceLocation, AttributeInstance> data_attributes$custom() {
        Map<ResourceLocation, AttributeInstance> snapshot = new HashMap<>();
        attributes.forEach((type, instance) -> snapshot.put(BuiltInRegistries.ATTRIBUTE.getKey(type), instance));
        return snapshot;
    }

    @Override public LivingEntity data_attributes$getLivingEntity() { return data_attributes$owner; }
    @Override public void data_attributes$setLivingEntity(LivingEntity entity) { data_attributes$owner = entity; }

    @Override
    public double data_attributes$getSupplierBaseValue(Attribute type) {
        return supplier.hasAttribute(type) ? supplier.getBaseValue(type) : Double.NaN;
    }

    @Override
    public void data_attributes$refresh() {
        for (AttributeInstance instance : AttributeMigration.snapshot(attributes)) {
            ((MutableAttributeInstance) instance).data_attributes$refresh();
        }
    }

    @Inject(method = "assignValues", at = @At("HEAD"), cancellable = true)
    private void data_attributes$assign(AttributeMap previous, CallbackInfo ci) {
        data_attributes$copyFrom(previous, false);
        ci.cancel();
    }

    @Override
    public void data_attributes$migrateLiveState(AttributeMap previous) {
        data_attributes$copyFrom(previous, true);
    }

    @Unique
    private void data_attributes$copyFrom(AttributeMap previous, boolean reload) {
        // custom() returns a detached snapshot of the 1.20.1 vanilla map.
        for (AttributeInstance old : ((MutableAttributeMap) previous).data_attributes$custom().values()) {
            Attribute type = old.getAttribute();
            AttributeInstance target = getInstance(type);
            if (target == null) continue;
            boolean owned = ((MutableAttributeInstance) old).data_attributes$isSupplierOwnedBase();
            double before = reload ? old.getValue() : target.getValue();
            target.replaceFrom(old);
            MutableAttributeInstance state = (MutableAttributeInstance) target;
            state.data_attributes$setSupplierOwnedBase(owned);
            double base = data_attributes$getSupplierBaseValue(type);
            if (reload && owned && !Double.isNaN(base) && Double.compare(base, target.getBaseValue()) != 0) {
                state.data_attributes$applySupplierBase(base);
            } else {
                AttributeModifiedEvents.MODIFIED.invoker().onModified(type, data_attributes$owner, null, before, false);
            }
        }
    }
}
