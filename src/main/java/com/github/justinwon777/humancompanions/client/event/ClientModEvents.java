package com.github.justinwon777.humancompanions.client.event;

import com.github.justinwon777.humancompanions.client.CompanionScreen;
import com.github.justinwon777.humancompanions.client.renderer.CompanionRenderer;
import com.github.justinwon777.humancompanions.core.EntityInit;
import com.github.justinwon777.humancompanions.core.MenuInit;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ClientModEvents {
    private ClientModEvents() {
    }

    public static void register(BusGroup modBus) {
        EntityRenderersEvent.RegisterRenderers.BUS.addListener(ClientModEvents::registerRenderers);
        FMLClientSetupEvent.getBus(modBus).addListener(ClientModEvents::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityInit.Knight.get(), CompanionRenderer::new);
        event.registerEntityRenderer(EntityInit.Archer.get(), CompanionRenderer::new);
        event.registerEntityRenderer(EntityInit.Arbalist.get(), CompanionRenderer::new);
        event.registerEntityRenderer(EntityInit.Axeguard.get(), CompanionRenderer::new);
        event.registerEntityRenderer(EntityInit.Spikeman.get(), CompanionRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(MenuInit.COMPANION.get(), CompanionScreen::new));
    }
}
