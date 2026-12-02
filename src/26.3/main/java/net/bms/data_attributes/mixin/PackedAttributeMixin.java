package net.bms.data_attributes.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.bms.data_attributes.mutable.PackedAttributeOwnership;
import net.minecraft.world.entity.ai.attributes.AttributeInstance.Packed;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(Packed.class)
abstract class PackedAttributeMixin implements PackedAttributeOwnership {
    @Shadow @Final @Mutable public static Codec<Packed> CODEC;
    @Shadow @Final @Mutable public static Codec<List<Packed>> LIST_CODEC;

    @Unique private Boolean data_attributes$ownership;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void data_attributes$extendCodec(CallbackInfo ci) {
        Codec<Packed> vanilla = CODEC;
        CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MapCodec.assumeMapUnsafe(vanilla).forGetter(packed -> packed),
            Codec.BOOL.optionalFieldOf("data_attributes:supplier_owned")
                .forGetter(packed -> Optional.ofNullable(((PackedAttributeOwnership) (Object) packed).data_attributes$getOwnership())),
            Codec.DOUBLE.optionalFieldOf("data_attributes:supplier_base")
                .forGetter(packed -> Optional.empty())
        ).apply(instance, (packed, owned, baseline) -> {
            Boolean provenance = owned.orElseGet(() -> baseline
                .map(value -> Double.compare(value, packed.baseValue()) == 0).orElse(null));
            ((PackedAttributeOwnership) (Object) packed).data_attributes$setOwnership(provenance);
            return packed;
        }));
        LIST_CODEC = CODEC.listOf();
    }

    @Override
    public Boolean data_attributes$getOwnership() { return this.data_attributes$ownership; }

    @Override
    public void data_attributes$setOwnership(Boolean owned) { this.data_attributes$ownership = owned; }
}
