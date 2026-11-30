# Sophisticated Backpacks Create Integration: Fabric 26.1.2 port

Unofficial port of Sophisticated Backpacks Create Integration (P3pp3rF1y) to Fabric on Minecraft 26.1.2, running on Create
Fly (the Fabric port of Create, package `com.zurrtum.create`). It starts from upstream's NeoForge `26.1` branch (mod version
0.1.9, commit `7e683e6`) and lives on branch `26.1-fabric`.

Sophisticated Core, Sophisticated Backpacks and Sophisticated Backpacks Create Integration are All Rights Reserved.
The author gave permission for this port to be published on GitHub for a private modpack launcher only. Do not
publish it anywhere else (no Modrinth or CurseForge) and do not share it beyond that.

Port order: Sophisticated Core (`Documents/git/SophisticatedCore`), Sophisticated Backpacks
(`Documents/git/SophisticatedBackpacks`), then this mod. Both are taken from maven local
(`./gradlew publishToMavenLocal` in their repos). The NeoForge-shaped layer `net.p3pp3rf1y.sophisticatedcore.port`
(transfer, capabilities, net, registry, menu, ...) comes from Core, see its `PORTING-26.1.md`; this mod uses it and has no
layer of its own.

## Build

- Loom 1.17.20 (non-remapping), Gradle 9.5.1, Java 25, Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2.
- Config library Forge Config API Port 26.1.5 (same as Core and Backpacks; this mod has no config of its own).
- Dependencies: `net.p3pp3rf1y:sophisticatedcore:1.5.44+mc26.1.2-fabric.1` and
  `net.p3pp3rf1y:sophisticatedbackpacks:3.26.23+mc26.1.2-fabric.1` from maven local, Create Fly as
  `implementation files(create_fly_jar)` (`../Create-Fly/build/libs/create-fly-26.1.2-6.0.9-4.jar`).
- Compile only: JEI 29.47.0.109 (fabric jar), REI 26.1.819 (+ api, default plugin, Architectury, basic-math).
- Version: `<upstream>+mc26.1.2-fabric.<port build>` (`upstream_version`, `port_build` in `gradle.properties`).
- While Backpacks is not in maven local the build still configures (a warning is logged, nothing from Backpacks is on the
  classpath). `-Psb_jar=<path>` puts a locally built Backpacks jar on the classpath instead, which is how the port was
  compile-checked before Backpacks was published.
- Upstream NeoForge extras (CurseForge/Modrinth publish tasks, Spotless, OpenRewrite, changelog scripts, GitHub Packages) were
  dropped with the NeoForge build.
- `./gradlew runServer` boots a dev server (`run/server`, `eula=true`).

## NeoForge to Fabric

| NeoForge | Fabric port |
|---|---|
| `@Mod` constructor (`IEventBus`, `Dist`, `ModContainer`) | `SophisticatedBackpacksCreateIntegration` (`ModInitializer`) and `SophisticatedBackpacksCreateIntegrationClient` (`ClientModInitializer`); network protocol version from the Fabric mod metadata |
| `FMLCommonSetupEvent` (mounted storage type / movement behaviour / safe NBT writer registration for every `BackpackBlock`) | done at the end of `onInitialize` (`ModContent.register()`); Backpacks is a dependency so all its blocks are registered by then |
| `DeferredRegister` of menu types and `MountedItemStorageType` (namespace `sophisticatedbackpacks`, id `sophisticated_backpack`, as upstream) | `port.registry.DeferredRegister` (eager) on `CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE` |
| `IMenuTypeExtension.create`, `player.openMenu(provider, buf -> ...)` | `PortMenus.create` / `PortMenus.openMenu` |
| `RegisterPayloadHandlersEvent` / `PayloadRegistrar` (3 payloads, same ids) | `port.net.PayloadRegistrar.playToServer/playToClient`; `IPayloadContext`, `PacketDistributor`, `ClientPacketDistributor` from the port layer |
| `PacketDistributor.sendToPlayersTrackingEntity` | `PlayerLookup.tracking(entity)` + `PacketDistributor.sendToPlayer` |
| `RegisterMenuScreensEvent` | `MenuScreens.register` from `onInitializeClient` |
| `ScreenEvent.KeyPressed.Pre` / `MouseButtonPressed.Pre` at `EventPriority.HIGH` | `ScreenKeyboardEvents.allowKeyPress` / `ScreenMouseEvents.allowMouseClick`, registered per screen from `ScreenEvents.BEFORE_INIT` (same approach as Backpacks' `KeybindHandler`); returning false cancels |
| `AbstractContainerScreen#getSlotUnderMouse` | `hoveredSlot`, widened through `sophisticatedbackpackscreateintegration.accesswidener` (no access transformer upstream, this is the only entry) |
| `com.simibubi.create.*` | `com.zurrtum.create.*` (Create Fly); `MovementBehaviour` is an abstract class there (`extends`, not `implements`); `MountedItemStorageType`, `SafeNbtWriterRegistry`, `MovementBehaviour.REGISTRY` and `MountedItemStorageType.REGISTRY` have the same shape. `CreateBuiltInRegistries.MOUNTED_ITEM_STORAGE_TYPE` is `CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE` |
| `contraption.getBlockEntityClientSide(pos)`, `contraption.invalidateClientContraptionStructure()` | `AllClientHandle.INSTANCE.getBlockEntityClientSide(contraption, pos)` and `ClientContraptionHelper` (wraps the client class `ClientContraption`, so the server never loads it) |
| `net.neoforged.neoforge.transfer.*` | `port.transfer.*` |
| Mounted storage (`MountedStorageBase`) | built on Core's Container based `MountedStorageBase` (Create Fly mounted storages are `ItemInventory` / `Container`), nothing to change here |
| `neoforge.mods.toml` | `fabric.mod.json`: depends `sophisticatedcore`, `sophisticatedbackpacks`, `create`; suggests `jei`, `roughlyenoughitems`, `trashslot`; license All Rights Reserved |

Ids kept as upstream: menu types `sophisticatedbackpackscreateintegration:mounted_backpack` and `:mounted_backpack_settings`,
mounted storage type `sophisticatedbackpacks:sophisticated_backpack`, payload ids `sophisticatedbackpackscreateintegration:mounted_backpack_client_info`,
`sophisticatedcore:open_mounted_backpack_inventory`, `sophisticatedbackpacks:mounted_subbackpack_open`. Mounted storage
NBT (`ItemStack.OPTIONAL_CODEC` under `value`) and the schematic NBT (`BackpackBlockEntity.BACKPACK_DATA`) are unchanged.

## Compat

| Upstream compat | Fabric 26.1.2 |
|---|---|
| JEI | `jei_mod_plugin` entrypoint `BackpackCreatePlugin` (annotation removed); exclusion areas and ghost ingredient handlers on the mounted screens, crafting transfer handler. Compiles, not run in game |
| REI | `rei_client` entrypoint `BackpackCreateReiClientPlugin` (exclusion zones; the other two hooks were empty upstream). Compiles, not run in game |
| Trash Slot | ported (`TrashSlotCompat` registers the mounted menu type with Core's compat), against the Trash Slot Fabric build Core uses |
| Inventory Tweaks Refoxed | No Fabric 26.1.2 build (Modrinth stops at 1.21.3); its IMC only blacklisted the mounted backpack menu from sorting. The pack uses Inventory Profiles Next instead: `@IPNIgnore` (runtime annotation, compile only `inventory-profiles-next:fabric-26.1-2.3.8`, harmless without IPN) on `MountedBackpackContainerMenu` and `MountedBackpackScreen` does the same. The upstream package stays excluded (`disabledCompats`), source kept |
| EMI | upstream disabled it (`src/disabledcompats`), untouched |

## Log

- 2026-11-30: branch created, Gradle build replaced with Loom, sources ported (Create Fly API, port layer, Fabric events).
  Compiles against the Backpacks jar built in the Backpacks repo (`-Psb_jar`), `./gradlew build` succeeds.
- 2026-11-30: dev server boots (`Done`) with Core, Backpacks (local jar), Create Fly and this mod, no errors.
- Not done in the original port pass: no client was started.
- 2026-11-30: contraption checked on the dedicated test server (Create Fly, creative motor, shaft, mechanical bearing, linear chassis
  with a placed iron backpack beside it holding a magnet and an auto smelting upgrade, 4 iron ore, 4 coal, 3 diamonds). A backpack
  next to a plain block is not part of a bearing contraption (needs glue or a chassis, as in Create). With the chassis it assembled:
  the contraption entity lists the backpack as mounted storage of type `sophisticatedbackpacks:sophisticated_backpack` with its
  uuid and upgrades, the upgrades kept ticking while it turned (smelting `burning`, the magnet took 7 cobblestone and 5 gravel from
  items floating next to it), and after disassembly (motor removed) the backpack was back as a block (rotated 90 degrees) with the
  same uuid, 4 iron ingots, 3 diamonds, the gravel and cobblestone, nothing duplicated or lost. Not tested: opening the mounted screen,
  piston or train contraptions, repeated reassembly, schematics, multiplayer.

## TODO

- [ ] Publish/consume Backpacks from maven local and rebuild without `-Psb_jar`.
- [ ] Test in game with Create Fly: mount a backpack on a contraption, open it (storage and settings screens, sub backpack
  tab, back tab), upgrades running on the contraption (magnet/pickup, tickable upgrades, client particles), linked storage,
  render data and tank/battery block states, schematic with a backpack, disassembly.
- [ ] Test the open key (`BACKPACK_OPEN_KEYBIND`) inside the mounted screen on Fabric (per screen events).
- [ ] JEI / REI exclusion zones in game.
- `Contraption#getBlockEntityClientSide` / `invalidateClientContraptionStructure` map to Create Fly's client handle, check
  the rendered backpack block entity refresh after a stack change.
