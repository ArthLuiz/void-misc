package com.voidcore.husbandry.husbandry;

import com.voidcore.husbandry.network.AnimalStatusPayload;
import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.season.SeasonDayTracker;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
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

        if (held.is(ModRegistries.ANIMAL_FEED.get()) || held.is(ModRegistries.CANDIED_ANIMAL_FEED.get()) || held.is(ModRegistries.MANA_FEED.get())) {
            if (!data.fedToday) {
                data.fedToday = true;
                int bonus = held.is(ModRegistries.MANA_FEED.get()) ? 35 : (held.is(ModRegistries.CANDIED_ANIMAL_FEED.get()) ? 25 : 15);
                data.affection = Math.min(1000, data.affection + bonus);
                data.mood = Math.min(255, data.mood + bonus);
                if (!player.getAbilities().instabuild) held.shrink(1);
                serverLevel.sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + 1.0, animal.getZ(), 5, 0.3, 0.3, 0.3, 0.02);
                serverLevel.playSound(null, animal.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.0F);
            }
        } else if (held.isEmpty() && !data.pettedToday) {
            data.pettedToday = true;
            data.affection = Math.min(1000, data.affection + 15);
            data.mood = Math.min(255, data.mood + 15);
            serverLevel.sendParticles(ParticleTypes.HEART, animal.getX(), animal.getY() + 1.0, animal.getZ(), 4, 0.3, 0.3, 0.3, 0.02);
        }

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
    }
}
