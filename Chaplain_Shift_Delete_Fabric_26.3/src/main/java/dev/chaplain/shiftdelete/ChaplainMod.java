package dev.chaplain.shiftdelete;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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

    public static final Item APOSTLE_BLADE = register("apostle_blade", ChaplainAbilityItem.Ability.APOSTLE_STRIKE);
    public static final Item HOLY_SEAL = register("holy_seal", ChaplainAbilityItem.Ability.HOLY_JUDGMENT);
    public static final Item BLACK_SERMON = register("black_sermon", ChaplainAbilityItem.Ability.BLACK_SERMON);

    private static Item register(String name, ChaplainAbilityItem.Ability ability) {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        return Registry.register(BuiltInRegistries.ITEM, key,
                new ChaplainAbilityItem(new Item.Properties().setId(key).stacksTo(1).rarity(Rarity.EPIC), ability));
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(ChaplainShiftDeletePayload.TYPE, ChaplainShiftDeletePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ChaplainShiftDeletePayload.TYPE, (payload, context) ->
                context.server().execute(() -> ChaplainShiftDelete.execute(context.player())));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(APOSTLE_BLADE);
            entries.accept(HOLY_SEAL);
            entries.accept(BLACK_SERMON);
        });
    }
}
