package com.example.taigagun;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;

import java.util.List;

public class TaigaGunMod implements ModInitializer {
    public static final String MOD_ID = "taigagun";

    // Chance (percent) that a taiga village house chest contains the blaster
    private static final int CHEST_CHANCE = 35;

    private static final ResourceKey<Item> GUN_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "taiga_blaster"));

    public static final Item GUN = Registry.register(BuiltInRegistries.ITEM, GUN_KEY,
            new TaigaBlasterItem(new Item.Properties()
                    .setId(GUN_KEY)
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.translatable("item.taigagun.taiga_blaster.lore"))))));

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(entries -> entries.accept(GUN));

        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            if (BuiltInLootTables.VILLAGE_TAIGA_HOUSE.equals(key)) {
                table.withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(GUN).setWeight(CHEST_CHANCE))
                        .add(EmptyLootItem.emptyItem().setWeight(100 - CHEST_CHANCE)));
            }
        });
    }
}
