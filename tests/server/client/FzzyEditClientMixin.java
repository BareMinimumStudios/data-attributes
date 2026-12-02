package net.bms.data_attributes.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import me.fzzyhmstrs.fzzy_config.networking.ConfigUpdateC2SCustomPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class FzzyEditClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void data_attributes$submitFixtureEdit(CallbackInfo callback) throws IOException {
        var minecraft = (Minecraft) (Object) this;
        var connection = minecraft.getConnection();
        if (connection == null || minecraft.player == null) return;

        Path trigger = minecraft.gameDirectory.toPath().resolve("fzzy-edit.toml");
        if (!Files.isRegularFile(trigger)) return;
        String update = Files.readString(trigger);
        Files.delete(trigger);
        var payload = new ConfigUpdateC2SCustomPayload(
            Map.of("data_attributes.config", update), List.of("Local test fixture edit"), 4
        );
        connection.send(new ServerboundCustomPayloadPacket(payload));
    }
}
