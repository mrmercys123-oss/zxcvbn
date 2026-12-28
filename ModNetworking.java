package com.example.darger.network;

import com.example.darger.DargerMod;
import com.example.darger.ability.AbilityExecutor;
import com.example.darger.ability.AbilityType;
import com.example.darger.data.HeroDataManager;
import com.example.darger.data.PlayerHeroData;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModNetworking {
    public record UseAbilityPayload() implements CustomPayload {
        public static final Id<UseAbilityPayload> ID = new Id<>(Identifier.of(DargerMod.MOD_ID, "use_ability"));
        public static final PacketCodec<PacketByteBuf, UseAbilityPayload> CODEC = PacketCodec.unit(new UseAbilityPayload());
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record SelectAbilityPayload(int index) implements CustomPayload {
        public static final Id<SelectAbilityPayload> ID = new Id<>(Identifier.of(DargerMod.MOD_ID, "select_ability"));
        public static final PacketCodec<PacketByteBuf, SelectAbilityPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.VAR_INT, SelectAbilityPayload::index, SelectAbilityPayload::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record SyncHeroDataPayload(NbtCompound nbt) implements CustomPayload {
        public static final Id<SyncHeroDataPayload> ID = new Id<>(Identifier.of(DargerMod.MOD_ID, "sync_hero_data"));
        public static final PacketCodec<PacketByteBuf, SyncHeroDataPayload> CODEC =
                PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, SyncHeroDataPayload::nbt, SyncHeroDataPayload::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerServer() {
        PayloadTypeRegistry.playC2S().register(UseAbilityPayload.ID, UseAbilityPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectAbilityPayload.ID, SelectAbilityPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncHeroDataPayload.ID, SyncHeroDataPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SelectAbilityPayload.ID, (payload, context) -> {
            var player = context.player();
            context.server().execute(() -> {
                PlayerHeroData data = HeroDataManager.get(player.getUuid());
                if (!data.awakened) return;
                AbilityType chosen = AbilityType.byIndex(payload.index());
                if (!data.isUnlocked(chosen) || chosen.passive) return;
                if (data.wolfForm && chosen != AbilityType.ENHANCED_STRIKE && chosen != AbilityType.BREAKER_STRIKE) {
                    player.sendMessage(Text.literal("§cВ облике волка доступны только №1 и №2."), true);
                    return;
                }
                data.selectedAbilityIndex = chosen.index;
                HeroDataManager.sync(player);
                player.sendMessage(Text.literal("§bВыбрано: §f" + chosen.title), true);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(UseAbilityPayload.ID, (payload, context) -> {
            var player = context.player();
            context.server().execute(() -> AbilityExecutor.executeSelected(player));
        });
    }
}
