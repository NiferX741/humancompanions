package com.github.justinwon777.humancompanions.client;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.github.justinwon777.humancompanions.HumanCompanions;
import com.github.justinwon777.humancompanions.container.CompanionContainer;
import com.github.justinwon777.humancompanions.core.PacketHandler;
import com.github.justinwon777.humancompanions.entity.AbstractHumanCompanionEntity;
import com.github.justinwon777.humancompanions.entity.Arbalist;
import com.github.justinwon777.humancompanions.entity.Archer;
import com.github.justinwon777.humancompanions.networking.CompanionActionPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.network.PacketDistributor;

public class CompanionScreen extends AbstractContainerScreen<CompanionContainer> {
    private static final Identifier BACKGROUND = HumanCompanions.id("textures/inventory.png");
    private static final Identifier ALERT_BUTTON = HumanCompanions.id("textures/alertbutton.png");
    private static final Identifier HUNTING_BUTTON = HumanCompanions.id("textures/huntingbutton.png");
    private static final Identifier PATROL_BUTTON = HumanCompanions.id("textures/patrolbutton.png");
    private static final Identifier CLEAR_BUTTON = HumanCompanions.id("textures/clearbutton.png");
    private static final Identifier STATIONERY_BUTTON = HumanCompanions.id("textures/stationerybutton.png");
    private static final Identifier RELEASE_BUTTON = HumanCompanions.id("textures/releasebutton.png");
    private static final int LABEL_COLOR = 0xFF404040;
    private static final int SIDEBAR_X = 178;
    private static final int SIDEBAR_TEXT_WIDTH = 40;

    private final AbstractHumanCompanionEntity companion;
    private final int containerRows;
    private final DecimalFormat healthFormat = new DecimalFormat("#.#");
    private CompanionButton alertButton;
    private CompanionButton huntingButton;
    private CompanionButton patrolButton;
    private CompanionButton clearButton;
    private CompanionButton stationeryButton;
    private CompanionButton releaseButton;

    public CompanionScreen(CompanionContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 226, 114 + menu.getRowCount() * 18);
        this.companion = menu.getCompanion();
        this.containerRows = menu.getRowCount();
        this.inventoryLabelY = this.imageHeight - 94;
        this.healthFormat.setRoundingMode(RoundingMode.CEILING);
    }

    @Override
    protected void init() {
        super.init();
        if (this.companion == null) {
            return;
        }
        int rowHeight = 15;
        int columnWidth = 19;
        int row1 = this.topPos + 66;
        int row2 = row1 + rowHeight;
        int row3 = row2 + rowHeight;
        int column1 = this.leftPos + 177;
        int column2 = column1 + columnWidth;
        this.alertButton = this.addRenderableWidget(new CompanionButton(column1, row1, 16, 12, ALERT_BUTTON, () -> this.send(CompanionActionPacket.Action.ALERT)));
        this.huntingButton = this.addRenderableWidget(new CompanionButton(column2, row1, 16, 12, HUNTING_BUTTON, () -> this.send(CompanionActionPacket.Action.HUNTING)));
        this.patrolButton = this.addRenderableWidget(new CompanionButton(column1, row2, 16, 12, PATROL_BUTTON, () -> this.send(CompanionActionPacket.Action.PATROL)));
        if (this.companion instanceof Archer || this.companion instanceof Arbalist) {
            this.stationeryButton = this.addRenderableWidget(new CompanionButton(column2, row2, 16, 12, STATIONERY_BUTTON, () -> this.send(CompanionActionPacket.Action.STATIONERY)));
        }
        this.clearButton = this.addRenderableWidget(new CompanionButton(this.leftPos + 179, row3, 31, 12, CLEAR_BUTTON, () -> this.send(CompanionActionPacket.Action.CLEAR)));
        this.releaseButton = this.addRenderableWidget(new CompanionButton(this.leftPos + 177, this.topPos + 148, 34, 12, RELEASE_BUTTON, () -> {
            this.send(CompanionActionPacket.Action.RELEASE);
            this.onClose();
        }));
    }

    private void send(CompanionActionPacket.Action action) {
        PacketHandler.CHANNEL.send(new CompanionActionPacket(this.companion.getId(), action), PacketDistributor.SERVER.noArg());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, this.imageWidth, this.containerRows * 18 + 17, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y + this.containerRows * 18 + 17, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        if (this.companion == null) {
            return;
        }
        int y = this.titleLabelY;
        graphics.text(this.font, Component.literal("Class").withStyle(ChatFormatting.UNDERLINE), SIDEBAR_X, y, LABEL_COLOR, false);
        String role = this.companion instanceof Arbalist ? "Arbalist"
                : this.companion instanceof Archer ? "Archer"
                : this.companion instanceof com.github.justinwon777.humancompanions.entity.Knight ? "Knight"
                : this.companion instanceof com.github.justinwon777.humancompanions.entity.Spikeman ? "Spikeman"
                : "Axe";
        this.drawFittingText(graphics, role, SIDEBAR_X, y + 11);
        graphics.text(this.font, Component.literal("Health").withStyle(ChatFormatting.UNDERLINE), SIDEBAR_X, y + 20, LABEL_COLOR, false);
        this.drawFittingText(graphics, this.healthFormat.format(this.companion.getHealth()) + "/" + (int) this.companion.getMaxHealth(), SIDEBAR_X, y + 31);
        int level = this.companion.getExpLvl();
        int needed = Math.max(1, this.companion.getXpNeededForNextLevel());
        int earned = Math.min(needed, Math.round(this.companion.getExperienceProgress() * needed));
        this.drawFittingText(graphics, "Level " + level, SIDEBAR_X, y + 40);
        this.drawFittingText(graphics, earned + "/" + needed, SIDEBAR_X, y + 49);
    }

    private void drawFittingText(GuiGraphicsExtractor graphics, String text, int x, int y) {
        int width = this.font.width(text);
        if (width <= SIDEBAR_TEXT_WIDTH) {
            graphics.text(this.font, text, x, y, LABEL_COLOR, false);
            return;
        }
        float scale = SIDEBAR_TEXT_WIDTH / (float) width;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(this.font, text, 0, 0, LABEL_COLOR, false);
        graphics.pose().popMatrix();
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        this.renderModeTooltips(graphics, mouseX, mouseY);
    }

    private void renderModeTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (this.companion == null) {
            return;
        }
        if (this.alertButton != null && this.alertButton.isHovered()) {
            this.showTip(graphics, mouseX, mouseY, this.companion.isAlert() ? "Alert mode: On" : "Alert mode: Off", "Attacks nearby hostile mobs");
        }
        if (this.huntingButton != null && this.huntingButton.isHovered()) {
            this.showTip(graphics, mouseX, mouseY, this.companion.isHunting() ? "Hunting mode: On" : "Hunting mode: Off", "Attacks nearby mobs for food");
        }
        if (this.patrolButton != null && this.patrolButton.isHovered()) {
            if (this.companion.isFollowing()) {
                this.showTip(graphics, mouseX, mouseY, "Follow", "Follows you");
            } else if (this.companion.isPatrolling()) {
                this.showTip(graphics, mouseX, mouseY, "Patrol", "Patrols a 4 block radius");
            } else {
                this.showTip(graphics, mouseX, mouseY, "Guard", "Stands at its position ready for action");
            }
        }
        if (this.clearButton != null && this.clearButton.isHovered()) {
            this.showTip(graphics, mouseX, mouseY, "Clear target", "Useful if it gets stuck attacking");
        }
        if (this.releaseButton != null && this.releaseButton.isHovered()) {
            this.showTip(graphics, mouseX, mouseY, "Release Companion", "Releases companion from your command. It can be tamed again.");
        }
        if (this.stationeryButton != null && this.stationeryButton.isHovered()) {
            this.showTip(graphics, mouseX, mouseY, this.companion.isStationery() ? "Stationery: On" : "Stationery: Off", "Companion will not move while attacking in guard mode");
        }
    }

    private void showTip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, String title, String detail) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(title));
        lines.add(Component.literal(detail).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        graphics.setTooltipForNextFrame(this.font, lines, Optional.empty(), mouseX, mouseY);
    }

    private final class CompanionButton extends AbstractWidget {
        private final Identifier texture;
        private final Runnable action;

        private CompanionButton(int x, int y, int width, int height, Identifier texture, Runnable action) {
            super(x, y, width, height, Component.empty());
            this.texture = texture;
            this.action = action;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int u = this.textureU();
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.getX(), this.getY(), u, this.isHovered() ? 13.0F : 0.0F, this.width, this.height, 256, 256);
        }

        private int textureU() {
            AbstractHumanCompanionEntity companion = CompanionScreen.this.companion;
            if (this.texture.equals(ALERT_BUTTON)) {
                return companion.isAlert() ? 0 : 17;
            }
            if (this.texture.equals(HUNTING_BUTTON)) {
                return companion.isHunting() ? 0 : 17;
            }
            if (this.texture.equals(PATROL_BUTTON)) {
                if (companion.isFollowing()) {
                    return 0;
                }
                return companion.isPatrolling() ? 17 : 34;
            }
            if (this.texture.equals(STATIONERY_BUTTON)) {
                return companion.isStationery() ? 0 : 17;
            }
            return 0;
        }

        @Override
        public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
            this.action.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            this.defaultButtonNarrationText(output);
        }
    }
}
