package com.voidcore.husbandry.network;

import com.voidcore.husbandry.VoidHusbandryMod;
import com.voidcore.husbandry.client.screen.AnimalStatusScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AnimalStatusPayload(
        int entityId,
        String animalName,
        int affection,
        int mood,
        boolean pettedToday,
        boolean fedToday,
        int cooldownDays,
        long seasonDay
) implements CustomPacketPayload {

    public static final Type<AnimalStatusPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(VoidHusbandryMod.MOD_ID, "animal_status"));

    public static final StreamCodec<ByteBuf, AnimalStatusPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AnimalStatusPayload::entityId,
            ByteBufCodecs.STRING_UTF8, AnimalStatusPayload::animalName,
            ByteBufCodecs.VAR_INT, AnimalStatusPayload::affection,
            ByteBufCodecs.VAR_INT, AnimalStatusPayload::mood,
            ByteBufCodecs.BOOL, AnimalStatusPayload::pettedToday,
            ByteBufCodecs.BOOL, AnimalStatusPayload::fedToday,
            ByteBufCodecs.VAR_INT, AnimalStatusPayload::cooldownDays,
            ByteBufCodecs.VAR_LONG, AnimalStatusPayload::seasonDay,
            AnimalStatusPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(final AnimalStatusPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> Minecraft.getInstance().setScreen(new AnimalStatusScreen(payload)));
    }
}
