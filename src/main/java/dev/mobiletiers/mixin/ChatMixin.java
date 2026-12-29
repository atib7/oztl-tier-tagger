package dev.mobiletiers.mixin;

import dev.mobiletiers.Config;
import dev.mobiletiers.Data;
import dev.mobiletiers.Tags;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatHud.class)
public class ChatMixin {
    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"), argsOnly = true, require = 0)
    private Text mt$tag(Text message) {
        if (!Config.current.chat) return message;
        String plain = message.getString();
        // Already tagged through the display name.
        if (plain.chars().anyMatch(ch -> ch >= 0xE9A0 && ch <= 0xE9AB)) return message;
        String[] words = plain.split("[^A-Za-z0-9_.]+");
        for (int i = 0; i < Math.min(words.length, 6); i++) {
            if (Data.get(words[i]) != null) return Tags.decorate(words[i], message);
        }
        return message;
    }
}
