package com.example.darger.data;

import com.example.darger.network.ModNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class HeroDataManager {
    private static final Map<UUID, PlayerHeroData> DATA = new ConcurrentHashMap<>();

    public static PlayerHeroData get(UUID uuid) {
        return DATA.computeIfAbsent(uuid, k -> new PlayerHeroData());
    }

    public static void set(UUID uuid, PlayerHeroData data) {
        DATA.put(uuid, data);
    }

    public static void sync(ServerPlayerEntity player) {
        PlayerHeroData d = get(player.getUuid());
        d.evaluateQuests();
        ServerPlayNetworking.send(player, new ModNetworking.SyncHeroDataPayload(d.toNbt()));
    }
}
