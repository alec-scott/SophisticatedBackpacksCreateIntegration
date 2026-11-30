package net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.MountedSubBackpackOpenPayload;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.client.MountedBackpackScreen;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.client.MountedBackpackSettingsScreen;
import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.common.MountedBackpackContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageInventorySlot;
import net.p3pp3rf1y.sophisticatedcore.port.net.ClientPacketDistributor;

public class ModContentClient {
	private ModContentClient() {
	}

	public static void register() {
		onMenuScreenRegister();
		// NeoForge registered these at EventPriority.HIGH: the screen events are registered per screen before it is initialized
		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			ScreenKeyboardEvents.allowKeyPress(screen).register(ModContentClient::allowGuiKeyPress);
			ScreenMouseEvents.allowMouseClick(screen).register(ModContentClient::allowGuiMouseKeyPress);
		});
	}

	private static void onMenuScreenRegister() {
		MenuScreens.register(ModContent.MOUNTED_BACKPACK_CONTAINER_TYPE.get(), MountedBackpackScreen::constructScreen);
		MenuScreens.register(ModContent.MOUNTED_BACKPACK_SETTINGS_CONTAINER_TYPE.get(), MountedBackpackSettingsScreen::constructScreen);
	}

	/** NeoForge ScreenEvent.KeyPressed.Pre: returns false to cancel (consume) the key press. */
	private static boolean allowGuiKeyPress(Screen screen, KeyEvent event) {
		InputConstants.Key key = InputConstants.getKey(event);
		return !(KeybindHandler.BACKPACK_OPEN_KEYBIND.isActiveAndMatches(key) && sendBackpackOpenOrCloseMessage());
	}

	/** NeoForge ScreenEvent.MouseButtonPressed.Pre: returns false to cancel (consume) the click. */
	private static boolean allowGuiMouseKeyPress(Screen screen, MouseButtonEvent event) {
		InputConstants.Key input = InputConstants.Type.MOUSE.getOrCreate(event.button());
		return !(KeybindHandler.BACKPACK_OPEN_KEYBIND.isActiveAndMatches(input) && sendBackpackOpenOrCloseMessage());
	}

	@SuppressWarnings("unused") // unused upstream as well
	private static boolean tryCallSort(Screen gui) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.player.containerMenu instanceof MountedBackpackContainerMenu container && gui instanceof MountedBackpackScreen screen) {
			MouseHandler mh = mc.mouseHandler;
			double mouseX = mh.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
			double mouseY = mh.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
			Slot selectedSlot = screen.getHoveredSlot(mouseX, mouseY);
			if (selectedSlot == null || container.isNotPlayersInventorySlot(selectedSlot.index)) {
				container.sort();
				return true;
			}
		}
		return false;
	}

	private static boolean sendBackpackOpenOrCloseMessage() {
		Screen screen = Minecraft.getInstance().screen;
		if (screen instanceof MountedBackpackScreen mountedBackpackScreen) {
			Slot slot = mountedBackpackScreen.hoveredSlot;

			if (mountedBackpackScreen.getMenu().isFirstLevelStorage() && slot instanceof StorageInventorySlot
					&& slot.getItem().getItem() instanceof BackpackItem && slot.getItem().getCount() == 1) {
				mountedBackpackScreen.getMenu().getContext().getSubBackpackContext(slot.index);
				ClientPacketDistributor.sendToServer(new MountedSubBackpackOpenPayload(slot.index));
				return true;
			}
		}
		return false;
	}
}
