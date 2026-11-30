package net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init;

import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.api.contraption.storage.item.MountedItemStorageType;
import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.api.schematic.nbt.SafeNbtWriterRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.SophisticatedBackpacksCreateIntegration;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.MountedBackpackClientInfoPayload;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.MountedSophisticatedBackpackType;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.MountedSubBackpackOpenPayload;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.OpenMountedBackpackInventoryPayload;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.SophisticatedBackpackMovementBehaviour;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.common.MountedBackpackContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.common.MountedBackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.schematic.SophisticatedBackpackSafeNbtWriter;
import net.p3pp3rf1y.sophisticatedcore.port.menu.PortMenus;
import net.p3pp3rf1y.sophisticatedcore.port.net.PayloadRegistrar;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredHolder;
import net.p3pp3rf1y.sophisticatedcore.port.registry.DeferredRegister;

import java.util.function.Supplier;

public class ModContent {
	private ModContent() {
	}

	private static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU,
			SophisticatedBackpacksCreateIntegration.MOD_ID);

	public static final DeferredRegister<MountedItemStorageType<?>> ITEM_STORAGE_TYPES = DeferredRegister
			.create(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, SophisticatedBackpacks.MOD_ID);

	public static final DeferredHolder<MountedItemStorageType<?>, MountedSophisticatedBackpackType> SOPHISTICATED_MOUNTED_BACKPACK_TYPE = ITEM_STORAGE_TYPES
			.register("sophisticated_backpack", MountedSophisticatedBackpackType::new);

	public static final Supplier<MenuType<MountedBackpackContainerMenu>> MOUNTED_BACKPACK_CONTAINER_TYPE = MENU_TYPES.register("mounted_backpack",
			() -> PortMenus.create(MountedBackpackContainerMenu::fromBuffer));

	public static final Supplier<MenuType<MountedBackpackSettingsContainerMenu>> MOUNTED_BACKPACK_SETTINGS_CONTAINER_TYPE = MENU_TYPES
			.register("mounted_backpack_settings", () -> PortMenus.create(MountedBackpackSettingsContainerMenu::fromBuffer));

	/** Loading this class registers the menu and storage types (eager registration); the rest is FMLCommonSetupEvent and RegisterPayloadHandlersEvent. */
	public static void register() {
		onModSetup();
		registerPayloads();
	}

	private static void onModSetup() {
		BuiltInRegistries.BLOCK.stream().filter(BackpackBlock.class::isInstance).forEach(block -> {
			MountedItemStorageType.REGISTRY.register(block, SOPHISTICATED_MOUNTED_BACKPACK_TYPE.get());
			MovementBehaviour.REGISTRY.register(block, SophisticatedBackpackMovementBehaviour.INSTANCE);
		});
		SafeNbtWriterRegistry.REGISTRY.register(ModBlocks.BACKPACK_TILE_TYPE.get(), SophisticatedBackpackSafeNbtWriter.INSTANCE);
	}

	private static void registerPayloads() {
		PayloadRegistrar.playToServer(OpenMountedBackpackInventoryPayload.TYPE, OpenMountedBackpackInventoryPayload.STREAM_CODEC,
				OpenMountedBackpackInventoryPayload::handlePayload);
		PayloadRegistrar.playToServer(MountedSubBackpackOpenPayload.TYPE, MountedSubBackpackOpenPayload.STREAM_CODEC, MountedSubBackpackOpenPayload::handlePayload);
		PayloadRegistrar.playToClient(MountedBackpackClientInfoPayload.TYPE, MountedBackpackClientInfoPayload.STREAM_CODEC,
				MountedBackpackClientInfoPayload::handlePayload);
	}
}
