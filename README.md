# Thermal

[English](README.md) \| [Українська](README.uk.md)

A Vanilla+ mod for Minecraft 1.20.1 (Fabric) that adds an environmental
temperature system, player body temperature, thermal clothing in four
dedicated inventory slots, a water thermos, and a thirst bar.

The server is the single source of truth for temperature data. The
client only displays synchronized values in a compact HUD.

## Download

-   CurseForge:
    [Thermal](https://www.curseforge.com/minecraft/mc-mods/thermal)

## Features

-   **Dynamic environmental temperature** (`EnvironmentHandler`),
    calculated without a hardcoded biome-temperature table, based on:
    -   biome temperature (`Biome.getTemperature()`);
    -   altitude;
    -   time of day (in dimensions with a day/night cycle);
    -   rain and snow when exposed to the sky;
    -   being in water, full submersion, powder snow (which accelerates
        freezing), lava, fire, and `ultrawarm` dimensions;
    -   proximity to heat sources: lava, lit campfires and soul
        campfires, fire, lit furnaces/blast furnaces/smokers, magma
        blocks, torches, and lanterns.
-   **Body temperature and heat exchange** (`PlayerTemperatureData`,
    `TemperatureManager`):
    -   starts at `36.6 °C` and is stored individually for each player
        in NBT (`thermal` → `body_temperature`);
    -   gradual heat exchange toward a comfort range, with a rate limit
        and extensible modifiers (`HeatExchangeModifier`).
-   **Temperature states and effects** (`TemperatureState`,
    `TemperatureEffects`):
    -   `< 34 °C` --- critical hypothermia (Slowness II and periodic
        cold damage; at the coldest thermometer level, vanilla-style
        freezing overlays gradually appear around the screen edges,
        while hearts remain blue);
    -   `34–35.5 °C` --- cold (Slowness I; hearts turn blue at the two
        coldest thermometer levels, as with vanilla freezing);
    -   `35.5–36 °C` --- cool;
    -   `36–37.5 °C` --- comfortable;
    -   `37.5–39 °C` --- hot (increased hunger depletion);
    -   `> 39 °C` --- overheating (increased hunger depletion and
        periodic damage).
-   **Materials and thermal clothing** (`ClothingItem`,
    `ClothingSlotType`, `ClothingRegistry`, `ClothingHandler`,
    `ModItems`):
    -   quilted lining (`thermal:quilted_lining`) --- a versatile
        material made from wool and string;
    -   goat hide (`thermal:goat_hide`) --- dropped by goats with a base
        chance of `25%` (configurable in `TemperatureConfig` and
        affected by Looting);
    -   12 thermal clothing items: 4 categories (head, body, legs, feet)
        × 3 tiers (leather, reinforced leather, and goat-hide
        insulated); total insulation is `0.40 / 0.60 / 0.80`, plus a
        full-set bonus for wearing one tier (`+0.02 / +0.04 / +0.06`,
        for totals of `0.42 / 0.64 / 0.86`);
    -   clothing shifts the lower boundary of the comfortable
        temperature range (helping prevent freezing in taigas and snowy
        biomes) and slows both heat loss and heat gain, but does not
        provide complete immunity to extreme cold or heat;
    -   crafted on a regular crafting table; item names and tooltips are
        localized and show category, tier, and insulation.
-   **Four thermal clothing inventory slots** (`ClothingInventory`,
    `ClothingSlot`, `ClothingScreenHandler`):
    -   displayed in a separate column to the left of the vanilla armor
        slots in the standard inventory screen, similar to
        accessory-slot mods such as Curios; one slot per category (head,
        body, legs, feet); works alongside armor;
    -   accepts only the matching `ClothingItem` category
        (`maxCount = 1`), supports Shift-click, stores items in player
        NBT (including migration from the old format), and respects
        `keepInventory` on death.
-   **Thermos** (`ThermosItem`, `ThermosHeatingRecipe`,
    `ThermosCoolingRecipe`):
    -   `thermal:thermos` holds three sips of water, with water
        temperature stored in NBT as `normal / hot / cold`; fill it from
        a water source with right-click and drink one sip per use;
    -   hot water warms the player, while cold water cools them
        (`thermosHotDrinkBonus` / `thermosColdDrinkBonus`); heat it in a
        furnace or cool it by crafting with a snowball, preserving the
        remaining number of sips;
    -   thermos recipe: iron plates on both sides, with an iron ingot,
        glass block, and quilted lining in the center.
-   **Thirst** (`PlayerTemperatureData`, `TemperatureManager`,
    `ThirstHelper`):
    -   a `0–20` thirst value (10 droplets), stored in NBT and
        synchronized alongside temperature;
    -   depletion increases gradually over time, faster while walking,
        sprinting, or in hot states (`HOT` / `OVERHEAT`); rates are
        configurable in `TemperatureConfig`;
    -   restored by a thermos sip (`+7`) or a vanilla water bottle
        (`+5`, via a mixin in `PotionItem`); neither restores hunger.
-   **Optional AppleSkin compatibility** (the mod works without
    AppleSkin):
    -   when AppleSkin is installed, the thermos's thirst-restoration
        value appears in its tooltip and held-item overlay; the hunger
        drumsticks are replaced with the same thirst droplets
        (`thirst.png`), and the projected restoration flickers on the
        thirst row;
    -   vanilla water bottles are not displayed by AppleSkin as food, so
        their tooltip uses a custom component (`ThirstTooltipData`) to
        render the same droplets.
-   **Dedicated Thermal creative tab** (`ModItems`, `FabricItemGroup`)
    containing all mod items (materials, clothing, and thermos), with
    the mod logo as its icon; items are no longer duplicated in vanilla
    creative tabs.
-   **Networking and HUD** (`TemperatureNetworking`,
    `TemperatureClient`, `TemperatureHUD`):
    -   periodic synchronization, with additional updates when values
        change significantly (avoids sending packets every tick);
    -   a compact thermometer sprite with 12 states, from severe cold to
        overheating, centered between the health and hunger bars; the
        thirst bar appears above the hunger bar and depletes from left
        to right like hunger. It can be disabled with
        `TemperatureConfig.enableHud` and is hidden in
        Creative/Spectator, when pressing `F1`, or when status bars are
        hidden.
-   **Localization:** English (`en_us`), Russian (`ru_ru`), and
    Ukrainian (`uk_ua`).

## Requirements

-   Minecraft: `1.20.1`
-   Fabric Loader: `>= 0.15.0`
-   Fabric API for `1.20.1` (developed with `0.92.13+1.20.1`)
-   Java: `17`
-   Optional: AppleSkin `2.5.2+mc1.20.1` --- adds thirst-restoration
    display integration; the mod works fully without it.

## Installation

1.  Install Fabric Loader for Minecraft 1.20.1.
2.  Put Fabric API and `thermal-0.1.1.jar` into the `mods` folder (on
    the client and, for multiplayer, on the server).
3.  Launch the game using the Fabric 1.20.1 profile.

## Source Code Structure

``` text
src/main/java/com/thermal/
├── ThermalMod.java            # Mod entry point and TemperatureConfig instance
├── temperature/               # Environment calculation, player data, heat exchange, states, effects, config
├── clothing/                  # Slot categories (ClothingSlotType), clothing items, registry, insulation handler
├── item/                      # ThermosItem: sips, water temperature, thirst restoration
├── recipe/                    # Thermos heating in a furnace and cooling with a snowball in crafting
├── inventory/                 # 4 clothing slots, 4-slot storage, NBT, and Shift-click
├── network/                   # Server-to-client synchronization packets
├── mixin/                     # Server/common mixins (PlayerEntity, PlayerScreenHandler, PotionItem, AbstractFurnaceBlockEntity)
├── client/                    # Client entry point and HUD (temperature + thirst)
│   ├── integration/            # Optional AppleSkin integration (AppleSkinApi entrypoint)
│   ├── tooltip/                # Thirst droplets in vanilla water bottle tooltips
│   └── mixin/                  # Client mixins: inventory slots and tooltips
└── registry/                   # Item registration (ModItems), recipes (ModRecipes), and goat-hide drops (ModLootTables)
```

## Building from Source

Make sure Java 17 is installed and `JAVA_HOME` points to JDK 17.

**Windows (PowerShell):**

``` powershell
.\gradlew.bat build
```

**Linux / macOS:**

``` bash
./gradlew build
```

The built mod will be located at `build/libs/thermal-0.1.1.jar`. The
`*-sources.jar` file is not required for installing the mod.
