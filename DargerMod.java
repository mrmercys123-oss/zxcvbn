package com.example.darger;

import com.example.darger.ability.AbilityType;
import com.example.darger.data.HeroDataManager;
import com.example.darger.data.PlayerHeroData;
import com.example.darger.item.MysteryItem;
import com.example.darger.network.ModNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class DargerMod implements ModInitializer {
    public static final String MOD_ID = "darger";

    public static final Item MYSTERY_ITEM = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "mystery"),
            new MysteryItem(new Item.Settings()
                    .registryKey(RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, "mystery")))
                    .maxCount(16))
    );

    @Override
    public void onInitialize() {
        ModNetworking.registerServer();

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayerEntity sp) {
                PlayerHeroData d = HeroDataManager.get(sp.getUuid());
                if (d.awakened) {
                    d.blocksBroken++;
                    HeroDataManager.sync(sp);
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            Entity attacker = damageSource.getAttacker();
            if (attacker instanceof ServerPlayerEntity sp) {
                PlayerHeroData d = HeroDataManager.get(sp.getUuid());
                if (!d.awakened) return;

                if (entity instanceof Monster) d.hostileKills++;
                if (sp.getWorld().getRegistryKey() == World.NETHER && entity instanceof LivingEntity) d.netherMobKills++;
                if (entity instanceof EnderDragonEntity || entity instanceof WitherEntity) d.bossDefeated = true;
                HeroDataManager.sync(sp);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                PlayerHeroData d = HeroDataManager.get(player.getUuid());
                if (!d.awakened) continue;

                if (player.getWorld().getRegistryKey() == World.NETHER) {
                    double speed = player.getPos().subtract(player.prevX, player.prevY, player.prevZ).horizontalLength();
                    if (speed > 0.01) d.netherBlocksWalked += speed;
                }

                if (d.isUnlocked(AbilityType.FLIGHT)) {
                    player.getAbilities().allowFlying = true;
                    player.sendAbilitiesUpdate();
                }

                if (!player.isOnGround() && player.getVelocity().y < 0 && Double.isNaN(d.lastFallStartY)) {
                    d.lastFallStartY = player.getY();
                    d.fallTracking = true;
                }
                if (player.isOnGround() && d.fallTracking) {
                    double height = d.lastFallStartY - player.getY();
                    if (height >= 15.0 && player.isAlive()) d.fallSurvived = true;
                    d.lastFallStartY = Double.NaN;
                    d.fallTracking = false;
                }

                if (d.invincibilityTicks > 0) d.invincibilityTicks--;

                if (d.flamingGazeTicks > 0) {
                    d.flamingGazeTicks--;
                    if (d.flamingGazeTicks % 20 == 0 && d.flamingTargetUuid != null && player.getWorld() instanceof ServerWorld sw) {
                        Entity target = sw.getEntity(d.flamingTargetUuid);
                        if (target instanceof LivingEntity le && le.isAlive()) {
                            le.damage(sw, sw.getDamageSources().magic(), 10.0f);
                        }
                    }
                }

                if (!d.wolfTamed) {
                    for (WolfEntity wolf : player.getWorld().getEntitiesByClass(WolfEntity.class, player.getBoundingBox().expand(8.0), w -> w.isOwner(player))) {
                        d.wolfTamed = true;
                        break;
                    }
                }

                for (TntEntity tnt : player.getWorld().getEntitiesByClass(TntEntity.class, player.getBoundingBox().expand(12.0), t -> t.getOwner() == player)) {
                    if (tnt.age == 1) d.tntIgnited++;
                }

                if (server.getTicks() % 40 == 0) {
                    HeroDataManager.sync(player);
                }
            }
        });
    }
}
