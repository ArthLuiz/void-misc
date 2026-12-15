package com.voidcore.husbandry.husbandry;

import com.voidcore.husbandry.config.ModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.Animal;

public class AnimalHusbandryData {
    private static final String KEY = "VoidHusbandryData";

    public int affection = 0;
    public int mood = 150;
    public boolean pettedToday = false;
    public boolean fedToday = false;
    public boolean hasCracker = false;
    public boolean readyLargeEgg = false;
    public boolean readyTruffle = false;
    public int cooldownDays = 0;
    public long lastSeasonDay = -1L;

    public static AnimalHusbandryData load(Animal animal) {
        CompoundTag persistent = animal.getPersistentData();
        AnimalHusbandryData data = new AnimalHusbandryData();
        if (persistent.contains(KEY, CompoundTag.TAG_COMPOUND)) {
            CompoundTag t = persistent.getCompound(KEY);
            data.affection = t.getInt("Affection");
            data.mood = t.contains("Mood") ? t.getInt("Mood") : 150;
            data.pettedToday = t.getBoolean("PettedToday");
            data.fedToday = t.getBoolean("FedToday");
            data.hasCracker = t.getBoolean("HasCracker");
            data.readyLargeEgg = t.getBoolean("ReadyLargeEgg");
            data.readyTruffle = t.getBoolean("ReadyTruffle");
            data.cooldownDays = t.getInt("CooldownDays");
            data.lastSeasonDay = t.getLong("LastSeasonDay");
        }
        return data;
    }

    public void save(Animal animal) {
        CompoundTag t = new CompoundTag();
        t.putInt("Affection", affection);
        t.putInt("Mood", mood);
        t.putBoolean("PettedToday", pettedToday);
        t.putBoolean("FedToday", fedToday);
        t.putBoolean("HasCracker", hasCracker);
        t.putBoolean("ReadyLargeEgg", readyLargeEgg);
        t.putBoolean("ReadyTruffle", readyTruffle);
        t.putInt("CooldownDays", cooldownDays);
        t.putLong("LastSeasonDay", lastSeasonDay);
        animal.getPersistentData().put(KEY, t);
    }

    public void triggerProduceCooldown() {
        this.cooldownDays = Math.max(0, ModConfig.ANIMAL_PRODUCE_COOLDOWN_DAYS.get());
    }

    public int getMultiplier() {
        return hasCracker ? 2 : 1;
    }

    public void syncWithSeasonDay(long currentSeasonDay) {
        if (lastSeasonDay < 0) {
            lastSeasonDay = currentSeasonDay;
            return;
        }
        long elapsed = currentSeasonDay - lastSeasonDay;
        if (elapsed <= 0) return;

        for (long i = 0; i < elapsed; i++) {
            if (cooldownDays > 0) {
                cooldownDays = Math.max(0, cooldownDays - 1);
            }
            if (fedToday) {
                mood = Math.min(255, mood + 18);
                affection = Math.min(1000, affection + 12);
                if (affection >= 500 && mood >= 120) {
                    readyLargeEgg = true;
                    readyTruffle = true;
                }
            } else {
                mood = Math.max(0, mood - 25);
                affection = Math.max(0, affection - 10);
            }
            pettedToday = false;
            fedToday = false;
        }
        lastSeasonDay = currentSeasonDay;
    }
}
