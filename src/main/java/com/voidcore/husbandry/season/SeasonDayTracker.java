package com.voidcore.husbandry.season;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.SeasonHelper;

public final class SeasonDayTracker {

    private SeasonDayTracker() {}

    public static long getCurrentSeasonDay(ServerLevel level) {
        if (ModList.get().isLoaded("sereneseasons")) {
            return SereneBridge.getSeasonDay(level);
        }
        return level.getDayTime() / 24000L;
    }

    private static final class SereneBridge {
        private static long getSeasonDay(ServerLevel level) {
            ISeasonState state = SeasonHelper.getSeasonState((Level) level);
            if (state == null) {
                return level.getDayTime() / 24000L;
            }
            int cycleTicks = state.getSeasonCycleTicks();
            int cycleDuration = Math.max(1, state.getCycleDuration());
            int dayDuration = Math.max(1, state.getDayDuration());
            long completedCycles = cycleTicks / cycleDuration;
            int dayInCycle = (cycleTicks % cycleDuration) / dayDuration;
            long daysPerCycle = cycleDuration / dayDuration;
            return (completedCycles * daysPerCycle) + dayInCycle;
        }
    }
}
