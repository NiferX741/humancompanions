package com.github.justinwon777.humancompanions.entity;

import com.github.justinwon777.humancompanions.core.Config;
import com.github.justinwon777.humancompanions.core.TagsInit;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;

public class Spikeman extends AbstractHumanCompanionEntity {
    public Spikeman(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
    }

    public boolean isSpear(ItemStack stack) {
        return stack.is(TagsInit.Items.SPEARS) || stack.is(ItemTags.SPEARS);
    }

    public void checkSpear() {
        ItemStack hand = this.getItemBySlot(EquipmentSlot.MAINHAND);
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!this.isSpear(stack)) {
                continue;
            }
            if (hand.isEmpty() || (this.isSpear(hand) && this.getTotalAttackDamage(stack) > this.getTotalAttackDamage(hand))) {
                this.setItemSlot(EquipmentSlot.MAINHAND, stack);
                hand = stack;
            }
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.checkSpear();
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide()) {
            this.checkSpear();
        }
        super.tick();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData spawnData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        if (Config.spawnWeapon) {
            ItemStack spear = this.getSpawnSpear();
            if (!spear.isEmpty()) {
                this.inventory.setItem(4, spear);
                this.checkSpear();
            }
        }
        return data;
    }

    public ItemStack getSpawnSpear() {
        float roll = this.random.nextFloat();
        if (roll < 0.45F) {
            return Items.WOODEN_SPEAR.getDefaultInstance();
        }
        if (roll < 0.80F) {
            return Items.STONE_SPEAR.getDefaultInstance();
        }
        return roll < 0.95F ? Items.COPPER_SPEAR.getDefaultInstance() : Items.IRON_SPEAR.getDefaultInstance();
    }
}
