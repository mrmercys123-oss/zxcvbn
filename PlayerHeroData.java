package com.example.darger.data;

import com.example.darger.ability.AbilityType;
import net.minecraft.nbt.NbtCompound;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class PlayerHeroData {
    public boolean awakened = false;
    public int selectedAbilityIndex = 1;
    public boolean wolfForm = false;

    public Set<AbilityType> unlocked = EnumSet.noneOf(AbilityType.class);

    public int hostileKills = 0;
    public double netherBlocksWalked = 0;
    public boolean fallSurvived = false;
    public float damageTakenTotal = 0f;
    public int blocksBroken = 0;
    public int netherMobKills = 0;
    public boolean wolfTamed = false;
    public boolean bossDefeated = false;
    public int tntIgnited = 0;

    public int invincibilityTicks = 0;
    public int flamingGazeTicks = 0;
    public UUID flamingTargetUuid = null;
    public double lastFallStartY = Double.NaN;
    public boolean fallTracking = false;

    public void awaken() {
        this.awakened = true;
        this.unlocked.add(AbilityType.ENHANCED_STRIKE);
        this.selectedAbilityIndex = AbilityType.ENHANCED_STRIKE.index;
    }

    public boolean isUnlocked(AbilityType type) {
        return awakened && unlocked.contains(type);
    }

    public void evaluateQuests() {
        if (!awakened) return;
        if (hostileKills >= 25) unlocked.add(AbilityType.BREAKER_STRIKE);
        if (netherBlocksWalked >= 100.0) unlocked.add(AbilityType.TELEPORT);
        if (fallSurvived) unlocked.add(AbilityType.FLIGHT);
        if (damageTakenTotal >= 100.0f) unlocked.add(AbilityType.INVINCIBILITY);
        if (blocksBroken >= 200) unlocked.add(AbilityType.SERIOUS_STRIKE);
        if (netherMobKills >= 3) unlocked.add(AbilityType.FLAMING_GAZE);
        if (wolfTamed) unlocked.add(AbilityType.WOLF_FORM);
        if (bossDefeated) unlocked.add(AbilityType.BYE_BYE);
        if (tntIgnited >= 5) unlocked.add(AbilityType.TNT_CHAOS);
    }

    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putBoolean("awakened", awakened);
        nbt.putInt("selected", selectedAbilityIndex);
        nbt.putBoolean("wolfForm", wolfForm);
        nbt.putInt("hostileKills", hostileKills);
        nbt.putDouble("netherBlocks", netherBlocksWalked);
        nbt.putBoolean("fallSurvived", fallSurvived);
        nbt.putFloat("damageTaken", damageTakenTotal);
        nbt.putInt("blocksBroken", blocksBroken);
        nbt.putInt("netherKills", netherMobKills);
        nbt.putBoolean("wolfTamed", wolfTamed);
        nbt.putBoolean("bossDefeated", bossDefeated);
        nbt.putInt("tntIgnited", tntIgnited);

        int mask = 0;
        for (AbilityType type : unlocked) {
            mask |= (1 << type.index);
        }
        nbt.putInt("unlockedMask", mask);
        return nbt;
    }

    public static PlayerHeroData fromNbt(NbtCompound nbt) {
        PlayerHeroData d = new PlayerHeroData();
        d.awakened = nbt.getBoolean("awakened");
        d.selectedAbilityIndex = nbt.getInt("selected");
        d.wolfForm = nbt.getBoolean("wolfForm");
        d.hostileKills = nbt.getInt("hostileKills");
        d.netherBlocksWalked = nbt.getDouble("netherBlocks");
        d.fallSurvived = nbt.getBoolean("fallSurvived");
        d.damageTakenTotal = nbt.getFloat("damageTaken");
        d.blocksBroken = nbt.getInt("blocksBroken");
        d.netherMobKills = nbt.getInt("netherKills");
        d.wolfTamed = nbt.getBoolean("wolfTamed");
        d.bossDefeated = nbt.getBoolean("bossDefeated");
        d.tntIgnited = nbt.getInt("tntIgnited");

        int mask = nbt.getInt("unlockedMask");
        for (AbilityType type : AbilityType.values()) {
            if ((mask & (1 << type.index)) != 0) {
                d.unlocked.add(type);
            }
        }
        if (d.awakened) d.unlocked.add(AbilityType.ENHANCED_STRIKE);
        return d;
    }
}
