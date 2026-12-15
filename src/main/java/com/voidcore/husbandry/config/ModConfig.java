package com.voidcore.husbandry.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ModConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue ANIMAL_PRODUCE_COOLDOWN_DAYS;

    static {
        BUILDER.push("animals");
        ANIMAL_PRODUCE_COOLDOWN_DAYS = BUILDER
                .comment("Dias sazonais (Serene Seasons) padrao de cooldown de producao dos animais")
                .defineInRange("animalProduceCooldownDays", 1, 0, 365);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private ModConfig() {}
}
