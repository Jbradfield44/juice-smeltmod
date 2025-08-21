package net.smelt.miron;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public class SmeltMod implements ModInitializer {
	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(SmeltAllCommand.register());
			dispatcher.register(SmeltHandCommand.register());
			dispatcher.register(CommandManager.literal("smelt")
					.requires(source -> source.hasPermissionLevel(2))
					.executes(context -> SmeltAllCommand.run(context.getSource())));
		});
	}
}
