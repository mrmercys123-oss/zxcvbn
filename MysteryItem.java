package com.example.darger.item;

import com.example.darger.data.HeroDataManager;
import com.example.darger.data.PlayerHeroData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class MysteryItem extends Item {
    public MysteryItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            PlayerHeroData data = HeroDataManager.get(serverPlayer.getUuid());
            if (!data.awakened) {
                data.awaken();
                stack.decrement(1);
                HeroDataManager.sync(serverPlayer);
                serverPlayer.sendMessage(Text.literal("§6Вы пробудили силу Darger! Открыто: §eУсиленный удар"), true);
                return ActionResult.CONSUME;
            }
            serverPlayer.sendMessage(Text.literal("§cСила Darger уже активирована."), true);
        }
        return ActionResult.SUCCESS;
    }
}
