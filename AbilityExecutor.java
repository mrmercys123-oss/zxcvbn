package com.example.darger.ability;

import com.example.darger.data.HeroDataManager;
import com.example.darger.data.PlayerHeroData;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AbilityExecutor {
    private static final Map<String, Long> COOLDOWNS = new HashMap<>();

    public static void executeSelected(ServerPlayerEntity player) {
        PlayerHeroData data = HeroDataManager.get(player.getUuid());
        if (!data.awakened) return;

        AbilityType ability = AbilityType.byIndex(data.selectedAbilityIndex);
        if (ability.passive || !data.isUnlocked(ability)) return;
        if (data.wolfForm && ability != AbilityType.ENHANCED_STRIKE && ability != AbilityType.BREAKER_STRIKE) {
            player.sendMessage(Text.literal("§cВ облике волка доступны только №1 и №2."), true);
            return;
        }

        String key = player.getUuid() + ":" + ability.index;
        long now = player.getServerWorld().getTime();
        long readyAt = COOLDOWNS.getOrDefault(key, 0L);
        if (now < readyAt) {
            double left = (readyAt - now) / 20.0;
            player.sendMessage(Text.literal(String.format("§cПерезарядка: %.1fс", left)), true);
            return;
        }
        COOLDOWNS.put(key, now + ability.cooldownSeconds * 20L);

        ServerWorld world = player.getServerWorld();
        switch (ability) {
            case ENHANCED_STRIKE -> {
                LivingEntity target = raycastLiving(player, 5.0);
                if (target != null) {
                    target.damage(world, world.getDamageSources().playerAttack(player), 5.0f);
                }
            }
            case BREAKER_STRIKE -> {
                world.createExplosion(player, player.getX(), player.getY(), player.getZ(), 3.0f, World.ExplosionSourceType.MOB);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(5.0), e -> e != player)) {
                    e.damage(world, world.getDamageSources().playerAttack(player), 10.0f);
                }
            }
            case TELEPORT -> {
                HitResult hit = player.raycast(64.0, 0.0f, false);
                Vec3d pos = hit.getPos();
                player.teleport(world, pos.x, pos.y + 0.2, pos.z, Set.of(), player.getYaw(), player.getPitch(), false);
            }
            case INVINCIBILITY -> data.invincibilityTicks = 200;
            case SERIOUS_STRIKE -> {
                BlockPos center = player.getBlockPos();
                int r = 10;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dy = -3; dy <= 3; dy++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (dx * dx + dz * dz <= r * r) {
                                BlockPos p = center.add(dx, dy, dz);
                                BlockState state = world.getBlockState(p);
                                if (!state.isAir() && state.getHardness(world, p) >= 0) {
                                    world.breakBlock(p, true, player);
                                }
                            }
                        }
                    }
                }
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(center).expand(r), e -> e != player)) {
                    e.damage(world, world.getDamageSources().playerAttack(player), 25.0f);
                }
            }
            case FLAMING_GAZE -> {
                LivingEntity target = raycastLiving(player, 40.0);
                if (target != null) {
                    data.flamingGazeTicks = 200;
                    data.flamingTargetUuid = target.getUuid();
                }
            }
            case WOLF_FORM -> {
                data.wolfForm = !data.wolfForm;
                if (data.wolfForm && data.selectedAbilityIndex != 1 && data.selectedAbilityIndex != 2) {
                    data.selectedAbilityIndex = 1;
                }
                HeroDataManager.sync(player);
                player.sendMessage(Text.literal(data.wolfForm ? "§eОблик волка включён" : "§eОблик волка выключен"), true);
            }
            case BYE_BYE -> {
                player.getServer().getPlayerManager().broadcast(Text.literal("bye bye"), false);
                Entity target = raycastEntity(player, 48.0);
                if (target != null) {
                    target.discard();
                }
            }
            case TNT_CHAOS -> {
                for (int i = 0; i < 5; i++) {
                    double angle = (Math.PI * 2 * i) / 5.0;
                    double dist = 3.0 + world.random.nextDouble() * 7.0;
                    TntEntity tnt = new TntEntity(world, player.getX() + Math.cos(angle) * dist, player.getY() + 1.0, player.getZ() + Math.sin(angle) * dist, player);
                    tnt.setFuse(60);
                    tnt.setVelocity(Math.cos(angle) * 0.4, 0.5, Math.sin(angle) * 0.4);
                    world.spawnEntity(tnt);
                }
            }
            default -> {}
        }
    }

    private static Entity raycastEntity(ServerPlayerEntity player, double distance) {
        Vec3d start = player.getCameraPosVec(1.0f);
        Vec3d end = start.add(player.getRotationVec(1.0f).multiply(distance));
        EntityHitResult hit = ProjectileUtil.raycast(player, start, end, player.getBoundingBox().stretch(end.subtract(start)).expand(1.0), e -> !e.isSpectator() && e.isAlive(), distance * distance);
        return hit != null ? hit.getEntity() : null;
    }

    private static LivingEntity raycastLiving(ServerPlayerEntity player, double distance) {
        Entity e = raycastEntity(player, distance);
        return e instanceof LivingEntity le ? le : null;
    }
}
