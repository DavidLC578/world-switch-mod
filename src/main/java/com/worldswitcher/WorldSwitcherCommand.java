package com.worldswitcher;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import static net.minecraft.server.command.CommandManager.*;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.util.Identifier;

public class WorldSwitcherCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("worldswitch")
			.then(argument("gamemode", StringArgumentType.word())
				.executes(ctx -> {
					String gamemode = StringArgumentType.getString(ctx, "gamemode");
                        WorldSwitcherManager.switchWorld(
                            ctx.getSource().getPlayer(), 
							Identifier.of("worldswitcher", gamemode)
                        );
                        return 1;
                    })
            ));
			dispatcher.register(literal("worldswitchback")
                    .executes(ctx -> {
                        WorldSwitcherManager.switchBack(
                            ctx.getSource().getPlayer() 
                        );
                        return 1;
                    })
            );
        });
    }
}

