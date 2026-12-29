package com.thermal.registry;

import com.thermal.ThermalMod;
import com.thermal.temperature.TemperatureConfig;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceWithLootingLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

/**
 * Adds goat hide drop to the vanilla goat loot table without altering existing drops.
 */
public final class ModLootTables {
    private ModLootTables() {
    }

    public static void register() {
        Identifier goatLootTableId = EntityType.GOAT.getLootTableId();
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            if (!goatLootTableId.equals(id)) {
                return;
            }

            TemperatureConfig config = ThermalMod.getConfig();
            LootPool.Builder pool = LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1.0f))
                    .conditionally(RandomChanceWithLootingLootCondition.builder(
                            config.goatHideDropChance,
                            config.goatHideLootingBonus
                    ))
                    .with(ItemEntry.builder(ModItems.GOAT_HIDE));
            tableBuilder.pool(pool);
        });
    }
}
