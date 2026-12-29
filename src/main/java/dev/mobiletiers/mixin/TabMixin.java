package dev.mobiletiers.mixin;

import dev.mobiletiers.Config;
import dev.mobiletiers.Tags;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class TabMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void mt$tag(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (!Config.current.tab) return;
        Object profile = entry.getProfile();
        // authlib renamed getName() to name() in newer versions.
        for (String method : new String[] {"name", "getName"}) {
            try {
                String name = (String) profile.getClass().getMethod(method).invoke(profile);
                cir.setReturnValue(Tags.decorate(name, cir.getReturnValue()));
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
    }
}
