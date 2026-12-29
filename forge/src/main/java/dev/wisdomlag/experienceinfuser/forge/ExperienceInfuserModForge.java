package dev.wisdomlag.experienceinfuser.forge;

import dev.architectury.platform.forge.EventBuses;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import dev.wisdomlag.experienceinfuser.ExperienceInfuserMod;
import dev.wisdomlag.experienceinfuser.ExperienceInfuserModClient;

@Mod(ExperienceInfuserMod.ID)
public final class ExperienceInfuserModForge {
    public ExperienceInfuserModForge() {
        // Submit our event bus to let Architectury API register our content on the right time.
        EventBuses.registerModEventBus(ExperienceInfuserMod.ID, FMLJavaModLoadingContext.get().getModEventBus());

        // Run our common setup.
        ExperienceInfuserMod.init();

        // Run client-only setup; the nested lambda keeps client classes off dedicated servers.
        EnvExecutor.runInEnv(Env.CLIENT, () -> ExperienceInfuserModClient::init);
    }
}
