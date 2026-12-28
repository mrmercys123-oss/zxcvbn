package com.example.darger.client;

import com.example.darger.ability.AbilityType;
import com.example.darger.data.HeroDataManager;
import com.example.darger.data.PlayerHeroData;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class QuestScreen extends Screen {
    private static final String[] QUESTS = {
            "1. Усиленный удар — Уже открыта после ???",
            "2. Удар ломания — Убить 25 враждебных мобов",
            "3. Телепорт — Пройти 100 блоков в Незере",
            "4. Полет — Прыгнуть с >= 15 блоков и выжить",
            "5. Неуязвимость — Получить 100 урона",
            "6. Серьезный удар — Сломать 200 блоков",
            "7. Пылающий взгляд — Убить 3 мобов в Незере",
            "8. Превращение в волка — Приручить 1 волка",
            "9. Bye Bye — Победить Дракона или Иссушителя",
            "10. ТНТ-хаос — Взорвать 5 TNT"
    };

    public QuestScreen() {
        super(Text.literal("Задания Darger"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFD700);

        PlayerHeroData data = client != null && client.player != null
                ? HeroDataManager.get(client.player.getUuid())
                : new PlayerHeroData();

        AbilityType[] abilities = AbilityType.values();
        int y = 44;
        for (int i = 0; i < QUESTS.length; i++) {
            AbilityType ab = abilities[i];
            boolean done = data.isUnlocked(ab);
            boolean active = data.awakened && !done;
            int color = done ? 0x55FF55 : (active ? 0xFFFF55 : 0x888888);
            String status = done ? "[ВЫПОЛНЕНО]" : (active ? "[В ПРОЦЕССЕ]" : "[ЗАБЛОКИРОВАНО]");
            context.drawTextWithShadow(this.textRenderer, QUESTS[i] + " " + status, 24, y, color);
            y += 16;
        }
        super.render(context, mouseX, mouseY, delta);
    }
}
