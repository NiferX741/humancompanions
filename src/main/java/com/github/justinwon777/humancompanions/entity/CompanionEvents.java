package com.github.justinwon777.humancompanions.entity;

import com.github.justinwon777.humancompanions.core.Config;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

public final class CompanionEvents {
    private CompanionEvents() {
    }

    public static void register() {
        LivingDeathEvent.BUS.addListener(CompanionEvents::giveExperience);
        LivingAttackEvent.BUS.addListener(CompanionEvents::friendlyFire);
    }

    public static void giveExperience(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof AbstractHumanCompanionEntity companion)) {
            return;
        }
        if (event.getEntity() instanceof LivingEntity living && living.level() instanceof ServerLevel level) {
            companion.giveExperiencePoints(living.getExperienceReward(level, companion));
        }
    }

    public static boolean friendlyFire(LivingAttackEvent event) {
        if (!(event.getSource().getEntity() instanceof AbstractHumanCompanionEntity companion) || !companion.isTame()) {
            return false;
        }
        if (!Config.friendlyFirePlayer && event.getEntity() instanceof Player player && companion.getOwner() == player) {
            return true;
        }
        if (!Config.friendlyFireCompanions && event.getEntity() instanceof TamableAnimal other && other.isTame()) {
            LivingEntity owner = other.getOwner();
            LivingEntity companionOwner = companion.getOwner();
            if (owner != null && owner == companionOwner) {
                return true;
            }
        }
        return false;
    }
}
