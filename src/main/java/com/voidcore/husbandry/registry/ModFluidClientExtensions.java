package com.voidcore.husbandry.registry;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = "voidhusbandry", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModFluidClientExtensions {
    private static final ResourceLocation STILL_TEXTURE = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation FLOWING_TEXTURE = ResourceLocation.withDefaultNamespace("block/water_flow");

    @SubscribeEvent
    public static void register(RegisterClientExtensionsEvent event) {
        register(event, ModFluids.PINE_TAR_TYPE.get(), 0xFF9B5A21);
        register(event, ModFluids.OAK_RESIN_TYPE.get(), 0xFFD39A36);
        register(event, ModFluids.MAPLE_SYRUP_TYPE.get(), 0xFFB94F18);
        register(event, ModFluids.SAP_TYPE.get(), 0xFF8DBD52);
        register(event, ModFluids.MYSTIC_SYRUP_TYPE.get(), 0xFF8050B2);
    }

    private static void register(RegisterClientExtensionsEvent event, net.neoforged.neoforge.fluids.FluidType type, int color) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEXTURE;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEXTURE;
            }

            @Override
            public int getTintColor() {
                return color;
            }
        }, type);
    }

    private ModFluidClientExtensions() {}
}
