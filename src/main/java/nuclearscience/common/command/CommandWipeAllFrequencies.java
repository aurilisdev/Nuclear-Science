package nuclearscience.common.command;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import nuclearscience.NuclearScience;
import nuclearscience.api.quantumtunnel.TunnelFrequencyManager;

public class CommandWipeAllFrequencies {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {

	dispatcher.register(Commands.literal(NuclearScience.ID)
		.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_OWNERS))
		.then(Commands.literal("wipeallfrequencies").executes(source -> {

		    TunnelFrequencyManager.wipeAllFrequencies();
		    source.getSource().sendSuccess(() -> Component.literal("wiped"), true);
		    return 1;
		})));

    }

}
