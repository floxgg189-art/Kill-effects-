package de.zr1everse.effect;

import de.zr1everse.ZR1everseConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class EffectManager {
    private static final long HIT_WINDOW_MS = 5000L;
    private static final Map<Integer, Long> RECENT_HITS = new ConcurrentHashMap<>();
    private static final List<ActiveEffect> ACTIVE = new ArrayList<>();
    private static long tick;

    private EffectManager() {}

    public static void onAttack(Entity target) {
        RECENT_HITS.put(target.getId(), System.currentTimeMillis());
    }

    public static boolean recentlyHit(Entity entity) {
        Long time = RECENT_HITS.get(entity.getId());
        return time != null && System.currentTimeMillis() - time <= HIT_WINDOW_MS;
    }

    public static void onPlayerStatus(Entity entity, byte status) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }

        boolean mine = recentlyHit(player);
        if (ZR1everseConfig.INSTANCE.onlyMyKills && !mine) {
            return;
        }

        Vec3d pos = player.getPos();

        if (status == 3) {
            ACTIVE.add(new ActiveEffect(EffectType.KILL, pos, player.getName().getString(), System.currentTimeMillis()));
            if (mine && ZR1everseConfig.INSTANCE.killSound) {
                playSound(client, pos);
            }
        } else if (status == 35) {
            ACTIVE.add(new ActiveEffect(EffectType.MAZE, pos, player.getName().getString(), System.currentTimeMillis()));
        }
    }

    public static void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            return;
        }

        tick++;
        cleanupHits();
        cleanupEffects();

        for (ActiveEffect effect : ACTIVE) {
            long age = System.currentTimeMillis() - effect.startMs;
            if (age > effect.durationMs()) {
                continue;
            }

            double progress = age / (double) effect.durationMs();
            Vec3d base = effect.pos;

            if (effect.type == EffectType.KILL) {
                spawnKill(world, base, progress);
            } else {
                spawnMaze(world, base, progress);
            }
        }
    }

    private static void cleanupHits() {
        long now = System.currentTimeMillis();
        RECENT_HITS.entrySet().removeIf(entry -> now - entry.getValue() > HIT_WINDOW_MS);
    }

    private static void cleanupEffects() {
        long now = System.currentTimeMillis();
        ACTIVE.removeIf(effect -> now - effect.startMs > effect.durationMs() + 200L);
    }

    private static void playSound(MinecraftClient client, Vec3d pos) {
        if (client.world == null || client.player == null) {
            return;
        }
        client.world.playSound(
                client.player,
                BlockPos.ofFloored(pos),
                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                client.player.getSoundCategory(),
                ZR1everseConfig.INSTANCE.soundVolume,
                1.0f
        );
    }

    private static void spawnKill(ClientWorld world, Vec3d pos, double progress) {
        int count = 10 + (int) (progress * 24.0);
        double radius = 0.2 + progress * 2.8;
        double height = progress * 1.8;

        for (int i = 0; i < count; i++) {
            double angle = (tick * 0.35 + i * (Math.PI * 2.0 / count));
            double x = pos.x + Math.cos(angle) * radius;
            double y = pos.y + 0.25 + height + (i % 3) * 0.1;
            double z = pos.z + Math.sin(angle) * radius;

            world.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.035 + progress * 0.03, 0.0);
            world.addParticle(ParticleTypes.SMOKE, x, y + 0.1, z, 0.0, 0.02, 0.0);
            if (i % 4 == 0) {
                world.addParticle(ParticleTypes.PORTAL, x, y + 0.3, z, 0.0, 0.01, 0.0);
            }
        }

        if (progress < 0.12) {
            for (int i = 0; i < 4; i++) {
                world.addParticle(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 1.0, pos.z, 0.0, 0.0, 0.0);
            }
        }
    }

    private static void spawnMaze(ClientWorld world, Vec3d pos, double progress) {
        double baseRadius = 0.8 + progress * 5.0;
        double height = 0.2 + progress * 2.4;

        for (int layer = 0; layer < 5; layer++) {
            double y = pos.y + 0.3 + layer * 0.4 + height * 0.2;
            for (int step = 0; step < 16; step++) {
                double angle = (step / 16.0) * Math.PI * 2.0 + progress * 3.2 + layer * 0.4;
                double x = pos.x + Math.cos(angle) * (baseRadius + layer * 0.35);
                double z = pos.z + Math.sin(angle) * (baseRadius + layer * 0.35);

                world.addParticle(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 0.0, 0.01 + layer * 0.005, 0.0);
                if (step % 2 == 0) {
                    world.addParticle(ParticleTypes.END_ROD, x, y + 0.1, z, 0.0, 0.015, 0.0);
                }
            }
        }

        double box = 1.8 + progress * 4.0;
        for (int i = 0; i < 12; i++) {
            double angle = i * (Math.PI / 6.0) + progress * 4.0;
            double x = pos.x + Math.cos(angle) * box;
            double z = pos.z + Math.sin(angle) * box;
            world.addParticle(ParticleTypes.HAPPY_VILLAGER, x, pos.y + 0.15, z, 0.0, 0.02, 0.0);
        }
    }

    private record ActiveEffect(EffectType type, Vec3d pos, String name, long startMs) {
        long durationMs() {
            return type == EffectType.KILL ? 2200L : 2600L;
        }
    }
}
