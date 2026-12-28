package dev.wisdomlag.forge;

import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import dev.wisdomlag.ExperienceInfuserMod;

@Mod(ExperienceInfuserMod.ID)
public final class ExperienceInfuserModForge {
    public ExperienceInfuserModForge() {
        // Submit our event bus to let Architectury API register our content on the right time.
        EventBuses.registerModEventBus(ExperienceInfuserMod.ID, FMLJavaModLoadingContext.get().getModEventBus());

        // Run our common setup.
        ExperienceInfuserMod.init();
    }
}
