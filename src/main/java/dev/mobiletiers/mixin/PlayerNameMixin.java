package dev.mobiletiers.mixin;

import dev.mobiletiers.Config;
import dev.mobiletiers.Tags;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerNameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void mt$tag(CallbackInfoReturnable<Text> cir) {
        // Render thread only, so the built-in server never sees the tag.
        if (!Config.current.nameTags || !MinecraftClient.getInstance().isOnThread()) return;
        String name = ((PlayerEntity) (Object) this).getName().getString();
        cir.setReturnValue(Tags.decorate(name, cir.getReturnValue()));
    }
}
