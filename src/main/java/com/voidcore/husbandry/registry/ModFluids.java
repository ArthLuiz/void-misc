package com.voidcore.husbandry.registry;

import com.voidcore.husbandry.VoidHusbandryMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    public static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, VoidHusbandryMod.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, VoidHusbandryMod.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> PINE_TAR_TYPE = type("pine_tar");
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> PINE_TAR = FLUIDS.register("pine_tar",
            () -> new BaseFlowingFluid.Source(ModFluids.PINE_TAR_PROPERTIES));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_PINE_TAR = FLUIDS.register("flowing_pine_tar",
            () -> new BaseFlowingFluid.Flowing(ModFluids.PINE_TAR_PROPERTIES));
    public static final BaseFlowingFluid.Properties PINE_TAR_PROPERTIES = new BaseFlowingFluid.Properties(PINE_TAR_TYPE, PINE_TAR, FLOWING_PINE_TAR);

    public static final DeferredHolder<FluidType, FluidType> OAK_RESIN_TYPE = type("oak_resin");
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> OAK_RESIN = FLUIDS.register("oak_resin",
            () -> new BaseFlowingFluid.Source(ModFluids.OAK_RESIN_PROPERTIES));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_OAK_RESIN = FLUIDS.register("flowing_oak_resin",
            () -> new BaseFlowingFluid.Flowing(ModFluids.OAK_RESIN_PROPERTIES));
    public static final BaseFlowingFluid.Properties OAK_RESIN_PROPERTIES = new BaseFlowingFluid.Properties(OAK_RESIN_TYPE, OAK_RESIN, FLOWING_OAK_RESIN);

    public static final DeferredHolder<FluidType, FluidType> MAPLE_SYRUP_TYPE = type("maple_syrup");
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> MAPLE_SYRUP = FLUIDS.register("maple_syrup",
            () -> new BaseFlowingFluid.Source(ModFluids.MAPLE_SYRUP_PROPERTIES));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_MAPLE_SYRUP = FLUIDS.register("flowing_maple_syrup",
            () -> new BaseFlowingFluid.Flowing(ModFluids.MAPLE_SYRUP_PROPERTIES));
    public static final BaseFlowingFluid.Properties MAPLE_SYRUP_PROPERTIES = new BaseFlowingFluid.Properties(MAPLE_SYRUP_TYPE, MAPLE_SYRUP, FLOWING_MAPLE_SYRUP);

    public static final DeferredHolder<FluidType, FluidType> SAP_TYPE = type("sap");
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SAP = FLUIDS.register("sap",
            () -> new BaseFlowingFluid.Source(ModFluids.SAP_PROPERTIES));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_SAP = FLUIDS.register("flowing_sap",
            () -> new BaseFlowingFluid.Flowing(ModFluids.SAP_PROPERTIES));
    public static final BaseFlowingFluid.Properties SAP_PROPERTIES = new BaseFlowingFluid.Properties(SAP_TYPE, SAP, FLOWING_SAP);

    public static final DeferredHolder<FluidType, FluidType> MYSTIC_SYRUP_TYPE = type("mystic_syrup");
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> MYSTIC_SYRUP = FLUIDS.register("mystic_syrup",
            () -> new BaseFlowingFluid.Source(ModFluids.MYSTIC_SYRUP_PROPERTIES));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_MYSTIC_SYRUP = FLUIDS.register("flowing_mystic_syrup",
            () -> new BaseFlowingFluid.Flowing(ModFluids.MYSTIC_SYRUP_PROPERTIES));
    public static final BaseFlowingFluid.Properties MYSTIC_SYRUP_PROPERTIES = new BaseFlowingFluid.Properties(MYSTIC_SYRUP_TYPE, MYSTIC_SYRUP, FLOWING_MYSTIC_SYRUP);

    private static DeferredHolder<FluidType, FluidType> type(String name) {
        return TYPES.register(name, id -> new FluidType(FluidType.Properties.create()
                .descriptionId(net.minecraft.Util.makeDescriptionId("fluid", id))));
    }

    private ModFluids() {}
}
