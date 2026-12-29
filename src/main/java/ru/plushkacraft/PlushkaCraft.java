package ru.plushkacraft;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

public class PlushkaCraft implements ModInitializer {
    public static final String MOD_ID = "plushkacraft";
    public static final Item[] PLUSHKAS = new Item[16];

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        for (DyeColor color : DyeColor.values()) {
            String name = color.getId() + "_plushka";
            Item item = Registry.register(Registries.ITEM, id(name),
                    new PlushkaItem(color, new Item.Settings().maxCount(1)
                            .registryKey(RegistryKey.of(RegistryKeys.ITEM, id(name)))));
            PLUSHKAS[color.getIndex()] = item;
        }

        PlushkaEntity.register();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            for (Item item : PLUSHKAS) {
                if (item != null) entries.add(item);
            }
        });
    }
}
