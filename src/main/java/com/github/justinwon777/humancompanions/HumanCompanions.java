package com.github.justinwon777.humancompanions;

import com.github.justinwon777.humancompanions.client.event.ClientModEvents;
import com.github.justinwon777.humancompanions.core.Config;
import com.github.justinwon777.humancompanions.core.EntityInit;
import com.github.justinwon777.humancompanions.core.ItemInit;
import com.github.justinwon777.humancompanions.core.MenuInit;
import com.github.justinwon777.humancompanions.core.PacketHandler;
import com.github.justinwon777.humancompanions.core.event.CommonModEvents;
import com.github.justinwon777.humancompanions.entity.CompanionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(HumanCompanions.MOD_ID)
public final class HumanCompanions {
    public static final String MOD_ID = "humancompanions";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public HumanCompanions(FMLJavaModLoadingContext context) {
        var modBus = context.getModBusGroup();
        EntityInit.ENTITIES.register(modBus);
        ItemInit.ITEMS.register(modBus);
        MenuInit.MENUS.register(modBus);
        BuildCreativeModeTabContentsEvent.BUS.addListener(HumanCompanions::addCreative);
        EntityAttributeCreationEvent.BUS.addListener(CommonModEvents::registerAttributes);
        CompanionEvents.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientModEvents.register(modBus);
        }
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        PacketHandler.init();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ItemInit.ARBALIST_SPAWN_EGG);
            event.accept(ItemInit.ARCHER_SPAWN_EGG);
            event.accept(ItemInit.AXEGUARD_SPAWN_EGG);
            event.accept(ItemInit.KNIGHT_SPAWN_EGG);
            event.accept(ItemInit.SPIKEMAN_SPAWN_EGG);
        }
    }
}
