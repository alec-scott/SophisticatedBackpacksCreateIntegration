package net.p3pp3rf1y.sophisticatedbackpackscreateintegration;

import net.fabricmc.api.ClientModInitializer;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init.ModContentClient;

/** Client entrypoint (the client part of the NeoForge Mod constructor). */
public class SophisticatedBackpacksCreateIntegrationClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModContentClient.register();
	}
}
