package com.example.darger;

import com.example.darger.ability.AbilityType;
import com.example.darger.client.QuestScreen;
import com.example.darger.data.HeroDataManager;
import com.example.darger.data.PlayerHeroData;
import com.example.darger.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class DargerClient implements ClientModInitializer {
    public static KeyBinding SWITCH_KEY;
    public static KeyBinding USE_KEY;
    public static KeyBinding QUEST_KEY;

    @Override
    public void onInitializeClient() {
        SWITCH_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.darger.switch", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, "category.darger"));
        USE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.darger.use", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "category.darger"));
        QUEST_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.darger.quests", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_KP_0, "category.darger"));

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SyncHeroDataPayload.ID, (payload, context) -> {
            var player = context.player();
            context.client().execute(() -> {
                if (player != null) {
                    HeroDataManager.set(player.getUuid(), PlayerHeroData.fromNbt(payload.nbt()));
                }
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            PlayerHeroData data = HeroDataManager.get(client.player.getUuid());

            while (SWITCH_KEY.wasPressed()) {
                if (!data.awakened) continue;
                int next = data.selectedAbilityIndex;
                for (int i = 0; i < AbilityType.values().length; i++) {
                    next = (next % AbilityType.values().length) + 1;
                    AbilityType candidate = AbilityType.byIndex(next);
                    if (!candidate.passive && data.isUnlocked(candidate)) {
                        if (data.wolfForm && candidate != AbilityType.ENHANCED_STRIKE && candidate != AbilityType.BREAKER_STRIKE) continue;
                        ClientPlayNetworking.send(new ModNetworking.SelectAbilityPayload(candidate.index));
                        break;
                    }
                }
            }

            while (USE_KEY.wasPressed()) {
                ClientPlayNetworking.send(new ModNetworking.UseAbilityPayload());
            }

            while (QUEST_KEY.wasPressed()) {
                client.setScreen(new QuestScreen());
            }
        });
    }
}
