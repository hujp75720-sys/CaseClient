package pl.caseclient.util;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.Set;
import java.util.TreeSet;

public final class Friends {
    public static final Set<String> NAMES = new TreeSet<>();

    private Friends() {}

    public static boolean isFriend(PlayerEntity p) {
        return NAMES.contains(p.getName().getString().toLowerCase());
    }

    public static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("friend")
                        .then(ClientCommandManager.literal("add")
                                .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                        .executes(c -> {
                                            String n = StringArgumentType.getString(c, "name");
                                            NAMES.add(n.toLowerCase());
                                            ConfigManager.save();
                                            c.getSource().sendFeedback(Text.literal("[CaseClient] Added friend: " + n));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("remove")
                                .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                        .executes(c -> {
                                            String n = StringArgumentType.getString(c, "name");
                                            NAMES.remove(n.toLowerCase());
                                            ConfigManager.save();
                                            c.getSource().sendFeedback(Text.literal("[CaseClient] Removed friend: " + n));
                                            return 1;
                                        })))
                        .then(ClientCommandManager.literal("list")
                                .executes(c -> {
                                    c.getSource().sendFeedback(Text.literal("[CaseClient] Friends: " + (NAMES.isEmpty() ? "(none)" : String.join(", ", NAMES))));
                                    return 1;
                                }))));
    }
}
