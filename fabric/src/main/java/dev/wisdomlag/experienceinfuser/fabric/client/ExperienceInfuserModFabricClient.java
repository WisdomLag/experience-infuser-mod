package dev.wisdomlag.experienceinfuser.fabric.client;

import net.fabricmc.api.ClientModInitializer;

import dev.wisdomlag.experienceinfuser.ExperienceInfuserModClient;

public final class ExperienceInfuserModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExperienceInfuserModClient.init();
    }
}
