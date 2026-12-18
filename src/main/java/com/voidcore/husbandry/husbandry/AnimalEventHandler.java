package com.voidcore.husbandry.husbandry;

import com.voidcore.husbandry.mayo.QualityFoodHelper;
import com.voidcore.husbandry.network.AnimalStatusPayload;
import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.season.SeasonDayTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class AnimalEventHandler {

    private AnimalEventHandler() {}

    @SubscribeEvent
    public static void onAnimalTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Animal animal)) return;
        if (!(animal.level() instanceof ServerLevel serverLevel)) return;
        if (animal.tickCount % 40 != 0) return;

        long currentDay = SeasonDayTracker.getCurrentSeasonDay(serverLevel);
        AnimalHusbandryData data = AnimalHusbandryData.load(animal);
        if (data.lastSeasonDay != currentDay) {
            data.syncWithSeasonDay(currentDay);

            String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).toString().toLowerCase();
            int mult = data.getMultiplier();

            if (data.readyLargeEgg && (animal instanceof Chicken || entityId.equals("naturalist:duck") || entityId.equals("naturalist:ostrich") || entityId.contains("duck") || entityId.contains("ostrich") || entityId.contains("goose") || entityId.contains("chicken") || entityId.contains("bird"))) {
                ItemStack eggOut;
                if (entityId.equals("naturalist:ostrich") || entityId.contains("ostrich")) {
                    eggOut = ModRegistries.OSTRICH_EGG.get().getDefaultInstance();
                } else if (entityId.equals("naturalist:duck") || entityId.contains("duck")) {
                    eggOut = ModRegistries.LARGE_DUCK_EGG.get().getDefaultInstance();
                } else {
                    eggOut = Items.EGG.getDefaultInstance();
                }
                eggOut.setCount(mult);
                QualityFoodHelper.applyQualityFromHearts(eggOut, data.affection / 100);
                animal.spawnAtLocation(eggOut);
                data.readyLargeEgg = false;
            }

            if (data.readyTruffle && (animal instanceof Pig || entityId.contains("pig") || entityId.contains("boar") || entityId.contains("hog"))) {
                ItemStack truffleOut = ModRegistries.TRUFFLE.get().getDefaultInstance();
                truffleOut.setCount(mult);
                QualityFoodHelper.applyQualityFromHearts(truffleOut, data.affection / 100);
                animal.spawnAtLocation(truffleOut);
                data.readyTruffle = false;
            }

            data.save(animal);
        }
    }

    @SubscribeEvent
    public static void onAnimalInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getTarget() instanceof Animal animal)) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        long currentDay = SeasonDayTracker.getCurrentSeasonDay(serverLevel);
        AnimalHusbandryData data = AnimalHusbandryData.load(animal);
        data.syncWithSeasonDay(currentDay);

        ItemStack held = player.getMainHandItem();
        String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(animal.getType()).toString().toLowerCase();
        boolean handledAction = false;

        if (held.is(ModRegistries.ANIMAL_FEED.get()) || held.is(ModRegistries.CANDIED_ANIMAL_FEED.get()) || held.is(ModRegistries.MANA_FEED.get())) {
            if (!data.fedToday) {
                data.fedToday = true;
                int bonus = held.is(ModRegistries.MANA_FEED.get()) ? 35 : (held.is(ModRegistries.CANDIED_ANIMAL_FEED.get()) ? 25 : 15);
                data.affection = Math.min(1000, data.affection + bonus);
                data.mood = Math.min(255, data.mood + bonus);
                if (!player.getAbilities().instabuild) held.shrink(1);
                serverLevel.sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + 1.0, animal.getZ(), 5, 0.3, 0.3, 0.3, 0.02);
                serverLevel.playSound(null, animal.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.0F);
                handledAction = true;
            }
        } else if (held.is(ModRegistries.ANIMAL_CRACKER.get())) {
            if (!data.hasCracker) {
                data.hasCracker = true;
                if (!player.getAbilities().instabuild) held.shrink(1);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, animal.getX(), animal.getY() + 1.0, animal.getZ(), 8, 0.35, 0.35, 0.35, 0.02);
                handledAction = true;
            }
        } else if (held.is(ModRegistries.FRIENDSHIP_NECKLACE.get())) {
            data.affection = Math.min(1000, data.affection + 50);
            data.mood = Math.min(255, data.mood + 20);
            if (!player.getAbilities().instabuild) held.shrink(1);
            serverLevel.sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + 1.0, animal.getZ(), 8, 0.35, 0.35, 0.35, 0.02);
            handledAction = true;
        } else if (held.is(ModRegistries.MILK_PAIL.get())) {
            if (data.cooldownDays <= 0) {
                boolean highTier = data.affection >= 500 && data.mood >= 120;
                ItemStack milkStack = ItemStack.EMPTY;
                if (entityId.contains("goat")) {
                    milkStack = (highTier ? ModRegistries.LARGE_GOAT_MILK.get() : ModRegistries.GOAT_MILK.get()).getDefaultInstance();
                } else if (animal instanceof Sheep || entityId.contains("sheep") || entityId.contains("ram")) {
                    milkStack = (highTier ? ModRegistries.LARGE_SHEEP_MILK.get() : ModRegistries.SHEEP_MILK.get()).getDefaultInstance();
                } else if (animal instanceof Cow || entityId.contains("cow") || entityId.contains("bull") || entityId.contains("buffalo") || entityId.contains("yak")) {
                    milkStack = (highTier ? ModRegistries.LARGE_MILK.get() : ModRegistries.MILK.get()).getDefaultInstance();
                }
                if (!milkStack.isEmpty()) {
                    milkStack.setCount(data.getMultiplier());
                    QualityFoodHelper.applyQualityFromHearts(milkStack, data.affection / 100);
                    if (!player.addItem(milkStack)) {
                        animal.spawnAtLocation(milkStack);
                    }
                    data.triggerProduceCooldown();
                    serverLevel.playSound(null, animal.blockPosition(), SoundEvents.COW_MILK, SoundSource.NEUTRAL, 1.0F, 1.0F);
                    handledAction = true;
                }
            }
        } else if (held.is(ModRegistries.MAGIC_SHEARS.get())) {
            if (data.cooldownDays <= 0 && (animal instanceof Sheep || entityId.contains("sheep") || entityId.contains("llama") || entityId.contains("alpaca"))) {
                ItemStack woolStack = ModRegistries.FINE_WOOL.get().getDefaultInstance();
                woolStack.setCount(data.getMultiplier());
                QualityFoodHelper.applyQualityFromHearts(woolStack, data.affection / 100);
                if (!player.addItem(woolStack)) {
                    animal.spawnAtLocation(woolStack);
                }
                data.triggerProduceCooldown();
                serverLevel.playSound(null, animal.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
                handledAction = true;
            }
        } else if (held.is(ModRegistries.MOOD_SCANNER.get())) {
            data.save(animal);
            PacketDistributor.sendToPlayer(player, new AnimalStatusPayload(
                    animal.getId(),
                    animal.getDisplayName().getString(),
                    data.affection,
                    data.mood,
                    data.pettedToday,
                    data.fedToday,
                    data.cooldownDays,
                    currentDay
            ));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        } else if (held.isEmpty()) {
            if (!data.pettedToday) {
                data.pettedToday = true;
                data.affection = Math.min(1000, data.affection + 15);
                data.mood = Math.min(255, data.mood + 15);
                serverLevel.sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + 1.0, animal.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
            }
            data.save(animal);

            String animalName = animal.getDisplayName().getString();
            Component moodLine;
            if (data.mood >= 150) {
                moodLine = Component.literal("☺ ").withStyle(ChatFormatting.GREEN)
                        .append(Component.translatable("message.voidhusbandry.animal_mood.very_happy", animal.getDisplayName())
                                .withStyle(ChatFormatting.WHITE));
            } else if (data.mood >= 90) {
                moodLine = Component.literal("☺ ").withStyle(ChatFormatting.YELLOW)
                        .append(Component.translatable("message.voidhusbandry.animal_mood.calm", animal.getDisplayName())
                                .withStyle(ChatFormatting.WHITE));
            } else if (data.fedToday) {
                moodLine = Component.literal("☺ ").withStyle(ChatFormatting.YELLOW)
                        .append(Component.translatable("message.voidhusbandry.animal_mood.fed_but_low", animal.getDisplayName())
                                .withStyle(ChatFormatting.GRAY));
            } else {
                moodLine = Component.literal("☹ ").withStyle(ChatFormatting.RED)
                        .append(Component.translatable("message.voidhusbandry.animal_mood.hungry", animal.getDisplayName())
                                .withStyle(ChatFormatting.GRAY));
            }
            player.displayClientMessage(moodLine, true);

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        data.save(animal);

        if (handledAction) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
