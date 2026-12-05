package com.github.justinwon777.humancompanions.container;

import com.github.justinwon777.humancompanions.core.MenuInit;
import com.github.justinwon777.humancompanions.entity.AbstractHumanCompanionEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CompanionContainer extends AbstractContainerMenu {
    private static final int ROWS = 3;
    private final AbstractHumanCompanionEntity companion;
    private final net.minecraft.world.Container container;

    public CompanionContainer(int containerId, Inventory playerInventory, AbstractHumanCompanionEntity companion) {
        super(MenuInit.COMPANION.get(), containerId);
        this.companion = companion;
        this.container = companion == null ? new SimpleContainer(ROWS * 9) : companion.inventory;
        this.container.startOpen(playerInventory.player);
        layout(playerInventory);
    }

    public static CompanionContainer fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf data) {
        int entityId = data.readVarInt();
        Entity entity = playerInventory.player.level().getEntity(entityId);
        AbstractHumanCompanionEntity companion = entity instanceof AbstractHumanCompanionEntity found ? found : null;
        return new CompanionContainer(containerId, playerInventory, companion);
    }

    private void layout(Inventory playerInventory) {
        int yOffset = (ROWS - 4) * 18;
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(this.container, column + row * 9, 8 + column * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 103 + row * 18 + yOffset));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 161 + yOffset));
        }
    }

    public AbstractHumanCompanionEntity getCompanion() {
        return this.companion;
    }

    public int getRowCount() {
        return ROWS;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.companion != null
                && this.companion.isAlive()
                && this.companion.isOwnedBy(player)
                && this.companion.distanceToSqr(player) < 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return result;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();
        int companionSlots = ROWS * 9;
        if (index < companionSlots) {
            if (!this.moveItemStackTo(stack, companionSlots, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, companionSlots, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
