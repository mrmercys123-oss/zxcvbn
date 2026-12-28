package com.example.darger.ability;

public enum AbilityType {
    ENHANCED_STRIKE(1, "Усиленный удар", 2, false),
    BREAKER_STRIKE(2, "Удар ломания", 5, false),
    TELEPORT(3, "Телепорт", 2, false),
    FLIGHT(4, "Полет", 0, true),
    INVINCIBILITY(5, "Неуязвимость", 30, false),
    SERIOUS_STRIKE(6, "Серьезный удар", 10, false),
    FLAMING_GAZE(7, "Пылающий взгляд", 15, false),
    WOLF_FORM(8, "Превращение в волка", 3, false),
    BYE_BYE(9, "Bye Bye", 300, false),
    TNT_CHAOS(10, "ТНТ-хаос", 12, false);

    public final int index;
    public final String title;
    public final int cooldownSeconds;
    public final boolean passive;

    AbilityType(int index, String title, int cooldownSeconds, boolean passive) {
        this.index = index;
        this.title = title;
        this.cooldownSeconds = cooldownSeconds;
        this.passive = passive;
    }

    public static AbilityType byIndex(int index) {
        for (AbilityType type : values()) {
            if (type.index == index) return type;
        }
        return ENHANCED_STRIKE;
    }
}
