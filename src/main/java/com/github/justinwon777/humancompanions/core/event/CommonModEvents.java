package com.github.justinwon777.humancompanions.core.event;

import com.github.justinwon777.humancompanions.core.EntityInit;
import com.github.justinwon777.humancompanions.entity.Arbalist;
import com.github.justinwon777.humancompanions.entity.Archer;
import com.github.justinwon777.humancompanions.entity.Axeguard;
import com.github.justinwon777.humancompanions.entity.Knight;
import com.github.justinwon777.humancompanions.entity.Spikeman;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

public final class CommonModEvents {
    private CommonModEvents() {
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(EntityInit.Knight.get(), Knight.createAttributes().build());
        event.put(EntityInit.Archer.get(), Archer.createAttributes().build());
        event.put(EntityInit.Arbalist.get(), Arbalist.createAttributes().build());
        event.put(EntityInit.Axeguard.get(), Axeguard.createAttributes().build());
        event.put(EntityInit.Spikeman.get(), Spikeman.createAttributes().build());
    }
}
