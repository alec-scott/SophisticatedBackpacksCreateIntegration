package net.p3pp3rf1y.sophisticatedbackpackscreateintegration;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init.ModCompat;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init.ModContent;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Common entrypoint (the NeoForge Mod constructor and FMLCommonSetupEvent). */
public class SophisticatedBackpacksCreateIntegration implements ModInitializer {
	public static final String MOD_ID = "sophisticatedbackpackscreateintegration";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
	private static String networkProtocolVersion;

	@Override
	public void onInitialize() {
		networkProtocolVersion = FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow().getMetadata().getVersion().getFriendlyString();
		ModContent.register();
		ModCompat.register();
		// initializes the compats registered above (Core and Backpacks initialized theirs earlier); their setup runs once all mods are initialized
		CompatRegistry.initCompats();
	}

	public static Identifier getIdentifier(String regName) {
		return Identifier.parse(getRegistryName(regName));
	}

	public static String getRegistryName(String regName) {
		return MOD_ID + ":" + regName;
	}

	public static String getNetworkProtocolVersion() {
		return networkProtocolVersion;
	}
}
