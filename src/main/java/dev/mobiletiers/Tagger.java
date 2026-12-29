package dev.mobiletiers;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.mobiletiers.screen.ConfigScreen;
import dev.mobiletiers.screen.ProfileScreen;
import dev.mobiletiers.screen.TopScreen;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

public class Tagger implements ClientModInitializer {
    private static Supplier<Screen> pending;
    private int ticks;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (--ticks <= 0) {
                ticks = 20 * 60 * 5;
                Data.refresh();
            }
            // Opened one tick late, so closing the chat does not close the new screen.
            if (pending != null) {
                client.setScreen(pending.get());
                pending = null;
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(literal("mt")
                    .executes(ctx -> { pending = () -> new ConfigScreen(null); return 1; })
                    .then(literal("top").executes(ctx -> { pending = () -> new TopScreen(null); return 1; })));
            dispatcher.register(literal("mtier").then(argument("name", StringArgumentType.greedyString())
                    .suggests((ctx, builder) -> CommandSource.suggestMatching(Data.names(), builder))
                    .executes(ctx -> {
                        Data.Player p = Data.get(StringArgumentType.getString(ctx, "name"));
                        if (p == null) ctx.getSource().sendError(Text.literal("That player has no tier yet."));
                        else pending = () -> new ProfileScreen(null, p);
                        return 1;
                    })));
        });
    }
}
