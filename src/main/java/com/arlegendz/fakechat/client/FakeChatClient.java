package com.arlegendz.fakechat.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class FakeChatClient implements ClientModInitializer {

    private static SuggestionProvider<FabricClientCommandSource> names(boolean withPublic) {
        return (ctx, builder) -> {
            List<String> list = new ArrayList<>();
            if (withPublic) list.add("public");
            var handler = MinecraftClient.getInstance().getNetworkHandler();
            if (handler != null) {
                for (PlayerListEntry e : handler.getPlayerList()) {
                    list.add(e.getProfile().name());
                }
            }
            return CommandSource.suggestMatching(list, builder);
        };
    }

    @Override
    public void onInitializeClient() {
        // /fc <as> <public|player> <message>  (always on)
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("fc")
                        .then(ClientCommandManager.argument("as", StringArgumentType.word())
                                .suggests(names(false))
                                .then(ClientCommandManager.argument("to", StringArgumentType.word())
                                        .suggests(names(true))
                                        .then(ClientCommandManager.argument("msg", StringArgumentType.greedyString())
                                                .executes(ctx -> {
                                                    MinecraftClient mc = MinecraftClient.getInstance();
                                                    String as = StringArgumentType.getString(ctx, "as");
                                                    String to = StringArgumentType.getString(ctx, "to");
                                                    String msg = StringArgumentType.getString(ctx, "msg");

                                                    if (to.equalsIgnoreCase("public")) {
                                                        mc.inGameHud.getChatHud().addMessage(
                                                                Text.literal("<" + as + "> " + msg));
                                                    } else {
                                                        String me = mc.getSession().getUsername();
                                                        String target = to.equalsIgnoreCase(me) ? "you" : to;
                                                        mc.inGameHud.getChatHud().addMessage(
                                                                Text.literal(as + " whispers to " + target + ": " + msg)
                                                                        .formatted(Formatting.GRAY, Formatting.ITALIC));
                                                    }
                                                    return 1;
                                                }))))));
    }
}
