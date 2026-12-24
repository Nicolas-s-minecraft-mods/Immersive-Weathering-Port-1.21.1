package com.ordana.immersive_weathering.integrations;

import net.minecraft.world.level.Level;

public class SereneSeasonsCompat {

    /**
     * Gives the temperature with the change of the season. The temperature does not change at this time.
     */
    public static float getNewTemp(float old, Level level) {
        return old;
    }
}
