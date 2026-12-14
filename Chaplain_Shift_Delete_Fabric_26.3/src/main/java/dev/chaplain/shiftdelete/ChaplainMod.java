package dev.chaplain.shiftdelete;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public final class ChaplainMod implements ModInitializer {
    public static final String MOD_ID = "chaplain_shift_delete";
    public static final Item CHAPLAIN_RELIC = registerItem("chaplain_relic",
            new ChaplainRelic(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM,
                            Identifier.fromNamespaceAndPath(MOD_ID, "chaplain_relic")))
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)));

    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,
                ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name)), item);
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(entries -> entries.accept(CHAPLAIN_RELIC));
    }
}
