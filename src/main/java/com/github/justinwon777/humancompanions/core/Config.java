package com.github.justinwon777.humancompanions.core;

import com.github.justinwon777.humancompanions.HumanCompanions;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = HumanCompanions.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue AVERAGE_HOUSE_SEPARATION_VALUE = BUILDER
            .comment("Average chunk separation between companion houses. Worldgen uses the structure set JSON; this value is kept for the config screen.")
            .defineInRange("averageHouseSeparation", 20, 11, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.BooleanValue FRIENDLY_FIRE_COMPANIONS_VALUE = BUILDER
            .comment("Toggles friendly fire between companions")
            .define("friendlyFireCompanions", false);

    private static final ForgeConfigSpec.BooleanValue FRIENDLY_FIRE_PLAYER_VALUE = BUILDER
            .comment("Toggles friendly fire between player and companion")
            .define("friendlyFirePlayer", true);

    private static final ForgeConfigSpec.BooleanValue FALL_DAMAGE_VALUE = BUILDER
            .comment("Toggles fall damage for companions")
            .define("fallDamage", true);

    private static final ForgeConfigSpec.BooleanValue SPAWN_ARMOR_VALUE = BUILDER
            .comment("Toggles whether companions spawn with armor")
            .define("spawnArmor", true);

    private static final ForgeConfigSpec.BooleanValue SPAWN_WEAPON_VALUE = BUILDER
            .comment("Toggles whether companions spawn with a weapon")
            .define("spawnWeapon", true);

    private static final ForgeConfigSpec.IntValue BASE_HEALTH_VALUE = BUILDER
            .comment("Sets the base health of each companion. Companions spawn with up to +-4 from the base health")
            .defineInRange("baseHealth", 20, 5, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.BooleanValue LOW_HEALTH_FOOD_VALUE = BUILDER
            .comment("Toggles whether companions ask for food if their health goes below half.")
            .define("lowHealthFood", true);

    private static final ForgeConfigSpec.BooleanValue CREEPER_WARNING_VALUE = BUILDER
            .comment("Toggles whether companions alert you if a creeper is nearby.")
            .define("creeperWarning", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int averageHouseSeparation = 20;
    public static boolean friendlyFireCompanions = false;
    public static boolean friendlyFirePlayer = true;
    public static boolean fallDamage = true;
    public static boolean spawnArmor = true;
    public static boolean spawnWeapon = true;
    public static int baseHealth = 20;
    public static boolean lowHealthFood = true;
    public static boolean creeperWarning = true;

    private Config() {
    }

    @SubscribeEvent
    static void onLoad(ModConfigEvent event) {
        averageHouseSeparation = AVERAGE_HOUSE_SEPARATION_VALUE.get();
        friendlyFireCompanions = FRIENDLY_FIRE_COMPANIONS_VALUE.get();
        friendlyFirePlayer = FRIENDLY_FIRE_PLAYER_VALUE.get();
        fallDamage = FALL_DAMAGE_VALUE.get();
        spawnArmor = SPAWN_ARMOR_VALUE.get();
        spawnWeapon = SPAWN_WEAPON_VALUE.get();
        baseHealth = BASE_HEALTH_VALUE.get();
        lowHealthFood = LOW_HEALTH_FOOD_VALUE.get();
        creeperWarning = CREEPER_WARNING_VALUE.get();
    }
}
