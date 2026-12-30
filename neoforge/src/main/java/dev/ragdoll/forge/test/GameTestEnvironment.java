package dev.ragdoll.forge.test;

import dev.ragdoll.forge.RagdollForge;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

/** Keep undead fixtures out of sunlight. GameTestServer builds its own flat world in 1.21.1. */
@EventBusSubscriber(modid = RagdollForge.MOD_ID)
public final class GameTestEnvironment {
    private GameTestEnvironment() {}

    @SubscribeEvent
    public static void start(ServerStartingEvent event) {
        if (!(event.getServer() instanceof GameTestServer server)) return;
        var level = server.overworld();
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        level.setDayTime(18000);
    }
}
