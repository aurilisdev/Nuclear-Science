package nuclearscience.common.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import nuclearscience.NuclearScience;
import nuclearscience.common.command.CommandWipeAllFrequencies;
import nuclearscience.common.command.CommandWipePublicFrequencies;
import nuclearscience.common.reloadlistener.AtomicAssemblerBlacklistRegister;
import nuclearscience.common.reloadlistener.AtomicAssemblerWhitelistRegister;

@EventBusSubscriber(modid = NuclearScience.ID)
public class ServerEventHandler {

    @SubscribeEvent
    public static void addReloadListeners(AddServerReloadListenersEvent event) {
	event.addListener(NuclearScience.rl("atomic_assembler_blacklist_register"),
		AtomicAssemblerBlacklistRegister.INSTANCE);
	event.addListener(NuclearScience.rl("atomic_assembler_whitelist_register"),
		AtomicAssemblerWhitelistRegister.INSTANCE);
    }

    @SubscribeEvent
    public static void serverStartedHandler(ServerStartedEvent event) {
	AtomicAssemblerBlacklistRegister.INSTANCE.generateTagValues();
	AtomicAssemblerWhitelistRegister.INSTANCE.generateTagValues();
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
	CommandWipeAllFrequencies.register(event.getDispatcher());
	CommandWipePublicFrequencies.register(event.getDispatcher());
    }

}
