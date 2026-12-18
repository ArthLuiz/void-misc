package com.voidcore.husbandry;

import com.voidcore.husbandry.config.ModConfig;
import com.voidcore.husbandry.husbandry.AnimalEventHandler;
import com.voidcore.husbandry.network.AnimalStatusPayload;
import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.registry.ModFluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(VoidHusbandryMod.MOD_ID)
public class VoidHusbandryMod {
    public static final String MOD_ID = "voidhusbandry";

    public VoidHusbandryMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(Type.COMMON, ModConfig.SPEC, "voidhusbandry-common.toml");

        ModRegistries.BLOCKS.register(modEventBus);
        ModRegistries.ITEMS.register(modEventBus);
        ModRegistries.CREATIVE_TABS.register(modEventBus);
        ModRegistries.BLOCK_ENTITIES.register(modEventBus);
        ModFluids.TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        modEventBus.addListener(com.voidcore.husbandry.block.entity.AutoTapperBlockEntity::registerCapabilities);

        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.register(AnimalEventHandler.class);
        NeoForge.EVENT_BUS.addListener(com.voidcore.husbandry.mayo.MayonnaiseQualityHandler::onHarvest);
    }

    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                AnimalStatusPayload.TYPE,
                AnimalStatusPayload.STREAM_CODEC,
                AnimalStatusPayload::handleClient
        );
    }
}
