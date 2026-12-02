package net.bms.data_attributes.mixin;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerMixin {
	@Shadow
	@Final
	private Abilities abilities;

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void data_attributes$readCustomDataFromNbt(ValueInput compound, CallbackInfo ci) {
		this.abilities.setWalkingSpeed((float) ((Player) (Object) this).getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
	}
}
