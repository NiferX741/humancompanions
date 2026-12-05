package com.github.justinwon777.humancompanions.entity;

import com.github.justinwon777.humancompanions.core.Config;
import com.github.justinwon777.humancompanions.core.TagsInit;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;

public class Axeguard extends AbstractHumanCompanionEntity {
    public Axeguard(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
    }

    public boolean isAxe(ItemStack stack) {
        return stack.is(TagsInit.Items.AXES) || stack.is(ItemTags.AXES);
    }

    public void checkAxe() {
        ItemStack hand = this.getItemBySlot(EquipmentSlot.MAINHAND);
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!this.isAxe(stack)) {
                continue;
            }
            if (hand.isEmpty() || (this.isAxe(hand) && this.getTotalAttackDamage(stack) > this.getTotalAttackDamage(hand))) {
                this.setItemSlot(EquipmentSlot.MAINHAND, stack);
                hand = stack;
            }
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.checkAxe();
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide()) {
            this.checkAxe();
        }
        super.tick();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        if (Config.spawnWeapon) {
            ItemStack axe = this.getSpawnAxe();
            if (!axe.isEmpty()) {
                this.inventory.setItem(4, axe);
                this.checkAxe();
            }
        }
        return data;
    }

    public ItemStack getSpawnAxe() {
        float roll = this.random.nextFloat();
        if (roll < 0.5F) {
            return Items.WOODEN_AXE.getDefaultInstance();
        }
        return roll < 0.90F ? Items.STONE_AXE.getDefaultInstance() : Items.IRON_AXE.getDefaultInstance();
    }
}
