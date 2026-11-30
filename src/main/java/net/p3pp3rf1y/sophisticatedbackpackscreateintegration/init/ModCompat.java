package net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init;

import net.p3pp3rf1y.sophisticatedbackpackscreateintegration.compat.trashslot.TrashSlotCompat;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatInfo;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatModIds;
import net.p3pp3rf1y.sophisticatedcore.compat.CompatRegistry;

public class ModCompat {
	private ModCompat() {
	}

	public static void register() {
		// Inventory Tweaks Refoxed (NeoForge only, IMC based) has no Fabric 26.1.2 counterpart, see PORTING-26.1.md
		CompatRegistry.registerCompat(new CompatInfo(CompatModIds.TRASH_SLOT), () -> TrashSlotCompat::new);
	}
}
