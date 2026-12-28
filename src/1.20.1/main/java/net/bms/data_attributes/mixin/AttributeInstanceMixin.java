package net.bms.data_attributes.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Collection;
import java.util.UUID;
import net.bms.data_attributes.api.attribute.IAttributeInstance;
import net.bms.data_attributes.api.attribute.StackingBehavior;
import net.bms.data_attributes.api.attribute.StackingFormula;
import net.bms.data_attributes.api.event.AttributeModifiedEvents;
import net.bms.data_attributes.api.util.VoidConsumer;
import net.bms.data_attributes.mutable.MutableAttribute;
import net.bms.data_attributes.mutable.MutableAttributeInstance;
import net.bms.data_attributes.mutable.MutableAttributeMap;
import net.bms.data_attributes.mutable.MutableAttributeModifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AttributeInstance.class)
abstract class AttributeInstanceMixin implements MutableAttributeInstance, IAttributeInstance {
    @Shadow public abstract Attribute getAttribute();
    @Shadow public abstract double getBaseValue();
    @Shadow public abstract void setBaseValue(double value);
    @Shadow public abstract AttributeModifier getModifier(UUID id);
    @Shadow protected abstract void setDirty();
    @Shadow private Collection<AttributeModifier> getModifiersOrEmpty(AttributeModifier.Operation op) {
        throw new AssertionError();
    }

    @Unique private AttributeMap data_attributes$map;
    @Unique private boolean data_attributes$owned = true;
    @Unique private static final String OWNED_KEY = "data_attributes:supplier_owned";

    @Override public void data_attributes$setContainerCallback(AttributeMap map) { data_attributes$map = map; }
    @Override public void data_attributes$refresh() { setDirty(); }
    @Override public boolean data_attributes$isSupplierOwnedBase() { return data_attributes$owned; }
    @Override public void data_attributes$setSupplierOwnedBase(boolean value) { data_attributes$owned = value; }
    @Override public ResourceLocation data_attributes$get_id() { return BuiltInRegistries.ATTRIBUTE.getKey(getAttribute()); }

    @Unique
    private double data_attributes$baseline() {
        return ((MutableAttributeMap) data_attributes$map).data_attributes$getSupplierBaseValue(getAttribute());
    }

    @Override
    public void data_attributes$applySupplierBase(double value) {
        setBaseValue(value);
        data_attributes$owned = true;
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void data_attributes$save(CallbackInfoReturnable<CompoundTag> cir) {
        if (data_attributes$map != null) cir.getReturnValue().putBoolean(OWNED_KEY, data_attributes$owned);
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void data_attributes$load(CompoundTag tag, CallbackInfo ci) {
        if (data_attributes$map == null) return;
        // Untagged saves may contain deliberate player or mod edits.
        data_attributes$owned = tag.getBoolean(OWNED_KEY);
        if (data_attributes$owned) {
            double base = data_attributes$baseline();
            if (!Double.isNaN(base)) data_attributes$applySupplierBase(base);
        }
    }

    @Inject(method = "calculateValue", at = @At("HEAD"), cancellable = true)
    private void data_attributes$calculate(CallbackInfoReturnable<Double> cir) {
        MutableAttribute type = (MutableAttribute) getAttribute();
        var formula = type.data_attributes$formula();
        if (formula == StackingFormula.Flat && type.data_attributes$parentsMutable().isEmpty()) return;

        double base = getBaseValue();
        double positive = base > 0 ? formula.stack(0, base) : 0;
        double negative = base < 0 ? formula.stack(0, base) : 0;
        double high = Math.max(0, base);
        double low = Math.max(0, -base);
        for (var mod : getModifiersOrEmpty(AttributeModifier.Operation.ADDITION)) {
            double value = mod.getAmount();
            if (value > 0) {
                positive = formula.stack(positive, value);
                high = formula.max(high, value);
            } else {
                negative = formula.stack(negative, value);
                low = formula.max(low, value);
            }
        }
        double scale = 1;
        if (data_attributes$map != null) {
            for (var entry : type.data_attributes$parentsMutable().entrySet()) {
                var function = entry.getValue();
                if (!function.getEnabled()) continue;
                var parent = data_attributes$map.getInstance((Attribute) entry.getKey());
                if (parent == null) continue;
                double value = parent.getValue() * function.getValue();
                if (function.getBehavior() == StackingBehavior.Multiply) scale *= 1 + value;
                else if (value > 0) positive = formula.stack(positive, value);
                else negative = formula.stack(negative, value);
            }
        }
        double sum = type.data_attributes$sum(positive, high, negative, low, (AttributeInstance) (Object) this);
        double result = sum;
        for (var mod : getModifiersOrEmpty(AttributeModifier.Operation.MULTIPLY_BASE)) result += sum * mod.getAmount();
        for (var mod : getModifiersOrEmpty(AttributeModifier.Operation.MULTIPLY_TOTAL)) result *= 1 + mod.getAmount();
        cir.setReturnValue(getAttribute().sanitizeValue(result * scale));
    }

    @WrapMethod(method = "setBaseValue")
    private void data_attributes$base(double value, Operation<Void> original) {
        if (data_attributes$map != null) data_attributes$owned = Double.compare(value, data_attributes$baseline()) == 0;
        if (Double.compare(value, getBaseValue()) == 0) original.call(value);
        else data_attributes$change(() -> original.call(value), null, false);
    }

    @WrapMethod(method = "addModifier")
    private void data_attributes$add(AttributeModifier modifier, Operation<Void> original) {
        data_attributes$change(() -> original.call(modifier), modifier, true);
    }

    @WrapMethod(method = "removeModifier(Lnet/minecraft/world/entity/ai/attributes/AttributeModifier;)V")
    private void data_attributes$remove(AttributeModifier modifier, Operation<Void> original) {
        var current = getModifier(modifier.getId());
        if (current == null) original.call(modifier);
        else data_attributes$change(() -> original.call(current), current, false);
    }

    @Override
    public void data_attributes$updateModifier(UUID id, double value) {
        var mod = getModifier(id);
        if (mod != null) data_attributes$change(() -> {
            ((MutableAttributeModifier) mod).data_attributes$updateValue(value);
            setDirty();
        }, mod, false);
    }

    @Unique
    private void data_attributes$change(VoidConsumer change, AttributeModifier mod, boolean added) {
        data_attributes$actionModifier(change, (AttributeInstance) (Object) this, mod, added);
    }

    @Override
    public void data_attributes$actionModifier(VoidConsumer change, AttributeInstance instance, AttributeModifier mod, boolean added) {
        if (data_attributes$map == null) {
            change.accept();
            return;
        }
        var children = ((MutableAttribute) getAttribute()).data_attributes$childrenMutable().keySet();
        for (var key : children) {
            var child = data_attributes$map.getInstance((Attribute) key);
            if (child != null) child.getValue();
        }
        double before = instance.getValue();
        change.accept();
        var owner = ((MutableAttributeMap) data_attributes$map).data_attributes$getLivingEntity();
        AttributeModifiedEvents.MODIFIED.invoker().onModified(getAttribute(), owner, mod, before, added);
        for (var key : children) {
            var child = data_attributes$map.getInstance((Attribute) key);
            if (child instanceof MutableAttributeInstance state) {
                state.data_attributes$actionModifier(state::data_attributes$refresh, child, mod, added);
            }
        }
    }
}
