package net.bms.data_attributes.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import me.fzzyhmstrs.fzzy_config.networking.NetworkEventsClient;
import net.bms.data_attributes.DataAttributes;
import net.bms.data_attributes.DataAttributesClient;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class FzzyEditClientMixin {
    @Unique private int data_attributes$seenRevision = -1;

    @Inject(method = "tick", at = @At("TAIL"))
    private void data_attributes$checkEdit(CallbackInfo ci) throws IOException {
        var game = (Minecraft) (Object) this;
        if (game.player == null || game.getConnection() == null) return;

        var manager = DataAttributesClient.MANAGER;
        if (manager.getUpdateFlag() != data_attributes$seenRevision) {
            data_attributes$seenRevision = manager.getUpdateFlag();
            var cow = new ResourceLocation("minecraft", "cow");
            var health = new ResourceLocation("minecraft", "generic.max_health");
            var values = manager.getEntityTypes().get(cow);
            var entry = values == null ? null : values.getData().get(health);
            DataAttributes.LOGGER.info("Fixture cow health={}, datapack cow={}",
                entry == null ? "unset" : entry.getValue(),
                manager.getDatapackDefaults().getEntityTypes().containsKey(cow));
        }

        Path trigger = game.gameDirectory.toPath().resolve("fzzy-edit.toml");
        if (!Files.isRegularFile(trigger)) return;
        String update = Files.readString(trigger);
        Files.delete(trigger);
        NetworkEventsClient.INSTANCE.updateServer(
            Map.of("data_attributes.config", update), List.of("Local test fixture edit"), 4
        );
    }
}
