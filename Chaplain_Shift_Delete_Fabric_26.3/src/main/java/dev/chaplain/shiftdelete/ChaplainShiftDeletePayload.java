package dev.chaplain.shiftdelete;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

/** Client request for the server-authoritative Shift+Delete beam. */
public record ChaplainShiftDeletePayload() implements CustomPacketPayload {
    public static final Type<ChaplainShiftDeletePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ChaplainMod.MOD_ID, "shift_delete"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChaplainShiftDeletePayload> CODEC =
            StreamCodec.unit(new ChaplainShiftDeletePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
