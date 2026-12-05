package com.github.justinwon777.humancompanions.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.github.justinwon777.humancompanions.core.Config;
import com.github.justinwon777.humancompanions.entity.ai.AvoidCreeperGoal;
import com.github.justinwon777.humancompanions.entity.ai.CustomFollowOwnerGoal;
import com.github.justinwon777.humancompanions.entity.ai.CustomHurtByTargetGoal;
import com.github.justinwon777.humancompanions.entity.ai.CustomOwnerHurtByTargetGoal;
import com.github.justinwon777.humancompanions.entity.ai.CustomOwnerHurtTargetGoal;
import com.github.justinwon777.humancompanions.entity.ai.CustomWaterAvoidingRandomStrollGoal;
import com.github.justinwon777.humancompanions.entity.ai.EatGoal;
import com.github.justinwon777.humancompanions.entity.ai.LowHealthGoal;
import com.github.justinwon777.humancompanions.entity.ai.MoveBackToGuardGoal;
import com.github.justinwon777.humancompanions.entity.ai.MoveBackToPatrolGoal;
import com.github.justinwon777.humancompanions.entity.ai.PatrolGoal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class AbstractHumanCompanionEntity extends TamableAnimal {
    private static final Identifier BASE_HEALTH_ID = Identifier.fromNamespaceAndPath("humancompanions", "base_health");
    private static final Identifier LEVEL_HEALTH_ID = Identifier.fromNamespaceAndPath("humancompanions", "level_health");
    private static final Codec<SavedSlot> SAVED_SLOT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("Slot").forGetter(SavedSlot::slot),
            ItemStack.CODEC.fieldOf("Item").forGetter(SavedSlot::stack)
    ).apply(instance, SavedSlot::new));

    private static final EntityDataAccessor<Integer> DATA_TYPE_ID = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SEX = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BASE_HEALTH = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EXP_LVL = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> EXP_PROGRESS = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> EATING = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ALERT = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HUNTING = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PATROLLING = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FOLLOWING = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GUARDING = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STATIONERY = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> PATROL_POS = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Integer> PATROL_RADIUS = SynchedEntityData.defineId(AbstractHumanCompanionEntity.class, EntityDataSerializers.INT);

    public final SimpleContainer inventory = new SimpleContainer(27);
    public final List<Goal> alertMobGoals = new ArrayList<>();
    public final List<Goal> huntMobGoals = new ArrayList<>();
    public PatrolGoal patrolGoal;
    public MoveBackToPatrolGoal moveBackGoal;
    public int experienceLevel;
    public int totalExperience;
    public float experienceProgress;

    private int lastLevelUpTime;
    private final Map<String, Integer> foodRequirements = new HashMap<>();
    private String food1 = "";
    private String food2 = "";

    public AbstractHumanCompanionEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setTame(false, false);
        if (this.getNavigation() instanceof GroundPathNavigation navigation) {
            navigation.setCanOpenDoors(true);
        }
        this.getNavigation().setCanFloat(true);
        this.buildTargetGoals();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void buildTargetGoals() {
        for (Class<?> type : CompanionData.alertMobs) {
            this.alertMobGoals.add(new NearestAttackableTargetGoal(this, type, false));
        }
        for (Class<?> type : CompanionData.huntMobs) {
            this.huntMobGoals.add(new NearestAttackableTargetGoal(this, type, false));
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new EatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new AvoidCreeperGoal<>(this, Creeper.class, 10.0F, 1.5D, 1.5D));
        this.goalSelector.addGoal(3, new MoveBackToGuardGoal(this));
        this.goalSelector.addGoal(3, new CustomFollowOwnerGoal(this, 1.3D, 8.0F, 2.5F));
        this.goalSelector.addGoal(5, new CustomWaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(8, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(9, new LowHealthGoal(this));
        this.targetSelector.addGoal(1, new CustomOwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new CustomOwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new CustomHurtByTargetGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createAnimalAttributes()
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TYPE_ID, 1);
        builder.define(EATING, false);
        builder.define(ALERT, false);
        builder.define(HUNTING, false);
        builder.define(PATROLLING, false);
        builder.define(FOLLOWING, false);
        builder.define(GUARDING, false);
        builder.define(STATIONERY, false);
        builder.define(PATROL_POS, Optional.empty());
        builder.define(PATROL_RADIUS, 10);
        builder.define(SEX, 0);
        builder.define(BASE_HEALTH, 20);
        builder.define(EXP_LVL, 0);
        builder.define(EXP_PROGRESS, 0.0F);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData spawnData) {
        int baseHealth = Config.baseHealth + CompanionData.getHealthModifier();
        this.modifyMaxHealth(BASE_HEALTH_ID, baseHealth - 20, true);
        this.setHealth(this.getMaxHealth());
        this.setBaseHealth(baseHealth);
        this.setBaby(false);
        this.setPersistenceRequired();
        this.setSex(this.random.nextInt(2));
        this.setCompanionSkin(this.random.nextInt(CompanionData.skins[this.getSex()].length));
        this.setCustomName(Component.literal(CompanionData.getRandomName(this.getSex())));
        this.setPatrolPos(this.blockPosition());
        this.setPatrolling(true);
        this.setPatrolRadius(15);
        this.installPatrolGoals(15);
        this.setFoodRequirements();
        if (Config.spawnArmor) {
            EquipmentSlot[] armor = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
            for (int i = 0; i < armor.length; i++) {
                ItemStack stack = CompanionData.getSpawnArmor(armor[i]);
                if (!stack.isEmpty()) {
                    this.inventory.setItem(i, stack);
                }
            }
            this.checkArmor();
        }
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        List<SavedSlot> slots = new ArrayList<>();
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty()) {
                slots.add(new SavedSlot(i, stack));
            }
        }
        output.store("Inventory", SAVED_SLOT_CODEC.listOf(), slots);
        output.putInt("skin", this.getCompanionSkin());
        output.putBoolean("Eating", this.isEating());
        output.putBoolean("Alert", this.isAlert());
        output.putBoolean("Hunting", this.isHunting());
        output.putBoolean("Patrolling", this.isPatrolling());
        output.putBoolean("Following", this.isFollowing());
        output.putBoolean("Guarding", this.isGuarding());
        output.putBoolean("Stationery", this.isStationery());
        output.putInt("radius", this.getPatrolRadius());
        output.putInt("sex", this.getSex());
        output.putInt("baseHealth", this.getBaseHealth());
        output.putFloat("XpP", this.experienceProgress);
        output.putInt("XpLevel", this.experienceLevel);
        output.putInt("XpTotal", this.totalExperience);
        output.putString("food1", this.food1);
        output.putString("food2", this.food2);
        output.putInt("food1_amt", this.foodRequirements.getOrDefault(this.food1, 0));
        output.putInt("food2_amt", this.foodRequirements.getOrDefault(this.food2, 0));
        BlockPos patrolPos = this.getPatrolPos();
        output.putBoolean("HasPatrol", patrolPos != null);
        if (patrolPos != null) {
            output.putInt("PatrolX", patrolPos.getX());
            output.putInt("PatrolY", patrolPos.getY());
            output.putInt("PatrolZ", patrolPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setCompanionSkin(input.getIntOr("skin", 1));
        this.setEating(input.getBooleanOr("Eating", false));
        this.setAlert(input.getBooleanOr("Alert", false));
        this.setHunting(input.getBooleanOr("Hunting", false));
        this.setPatrolling(input.getBooleanOr("Patrolling", false));
        this.setFollowing(input.getBooleanOr("Following", false));
        this.setGuarding(input.getBooleanOr("Guarding", false));
        this.setStationery(input.getBooleanOr("Stationery", false));
        this.setPatrolRadius(input.getIntOr("radius", 10));
        this.setSex(input.getIntOr("sex", 0));
        this.experienceProgress = input.getFloatOr("XpP", 0.0F);
        this.experienceLevel = input.getIntOr("XpLevel", 0);
        this.syncExperience();
        this.totalExperience = input.getIntOr("XpTotal", 0);
        this.food1 = input.getStringOr("food1", "");
        this.food2 = input.getStringOr("food2", "");
        this.foodRequirements.clear();
        this.foodRequirements.put(this.food1, input.getIntOr("food1_amt", 0));
        this.foodRequirements.put(this.food2, input.getIntOr("food2_amt", 0));
        int savedHealth = input.getIntOr("baseHealth", 0);
        this.setBaseHealth(savedHealth == 0 ? Config.baseHealth : savedHealth);
        if (this.isAlert()) {
            this.addAlertGoals();
        }
        if (this.isHunting()) {
            this.addHuntingGoals();
        }
        this.inventory.clearContent();
        input.read("Inventory", SAVED_SLOT_CODEC.listOf()).ifPresent(slots -> {
            for (SavedSlot slot : slots) {
                if (slot.slot >= 0 && slot.slot < this.inventory.getContainerSize()) {
                    this.inventory.setItem(slot.slot, slot.stack);
                }
            }
        });
        if (input.getBooleanOr("HasPatrol", false)) {
            this.setPatrolPos(new BlockPos(
                    input.getIntOr("PatrolX", this.getBlockX()),
                    input.getIntOr("PatrolY", this.getBlockY()),
                    input.getIntOr("PatrolZ", this.getBlockZ())
            ));
        }
        if (input.getInt("radius").isPresent()) {
            this.installPatrolGoals(this.getPatrolRadius());
        }
        this.clearEquipment();
        this.checkArmor();
        if ((this.food1.isEmpty() || this.food2.isEmpty()) && !this.isTame()) {
            this.setFoodRequirements();
        }
    }

    protected void installPatrolGoals(int radius) {
        this.patrolGoal = new PatrolGoal(this, 60, radius);
        this.moveBackGoal = new MoveBackToPatrolGoal(this, radius);
        this.goalSelector.addGoal(3, this.moveBackGoal);
        this.goalSelector.addGoal(3, this.patrolGoal);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canMate(net.minecraft.world.entity.animal.Animal other) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceSquared) {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isTame()) {
            this.tryAcceptFood(player, stack);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (!this.isAlliedTo(player)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            boolean sit = !this.isOrderedToSit();
            this.setOrderedToSit(sit);
            this.say(player, Component.literal(sit ? "I'll stand here." : "I'll move around."));
        } else if (player instanceof ServerPlayer serverPlayer) {
            this.openGui(serverPlayer);
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    private void tryAcceptFood(Player player, ItemStack stack) {
        if (!stack.has(DataComponents.FOOD)) {
            this.say(player, CompanionData.notTamed[this.random.nextInt(CompanionData.notTamed.length)]);
            player.sendSystemMessage(this.wantedFood());
            return;
        }
        String foodId = itemId(stack);
        if (!this.foodRequirements.containsKey(foodId)) {
            this.say(player, CompanionData.WRONG_FOOD[this.random.nextInt(CompanionData.WRONG_FOOD.length)]);
            return;
        }
        int remaining = this.foodRequirements.getOrDefault(foodId, 0);
        if (remaining <= 0) {
            this.say(player, CompanionData.ENOUGH_FOOD[this.random.nextInt(CompanionData.ENOUGH_FOOD.length)]);
            return;
        }
        stack.shrink(1);
        this.foodRequirements.put(foodId, remaining - 1);
        if (this.foodRequirements.getOrDefault(this.food1, 0) <= 0 && this.foodRequirements.getOrDefault(this.food2, 0) <= 0) {
            this.tame(player);
            this.setPersistenceRequired();
            this.say(player, Component.literal("Thanks!"));
            player.sendSystemMessage(Component.literal("Companion added"));
            this.setPatrolPos(null);
            this.setPatrolling(false);
            this.setFollowing(true);
            this.setPatrolRadius(4);
            if (this.patrolGoal != null) {
                this.patrolGoal.radius = 4;
            }
            if (this.moveBackGoal != null) {
                this.moveBackGoal.radius = 4;
            }
            return;
        }
        if (this.foodRequirements.getOrDefault(foodId, 0) == 0) {
            this.say(player, CompanionData.ENOUGH_FOOD[this.random.nextInt(CompanionData.ENOUGH_FOOD.length)]);
        } else {
            this.say(player, CompanionData.tameFail[this.random.nextInt(CompanionData.tameFail.length)]);
        }
    }

    public void openGui(ServerPlayer player) {
        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return AbstractHumanCompanionEntity.this.getName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory, Player openingPlayer) {
                return new com.github.justinwon777.humancompanions.container.CompanionContainer(containerId, inventory, AbstractHumanCompanionEntity.this);
            }
        }, buffer -> buffer.writeVarInt(this.getId()));
    }

    public void checkArmor() {
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack equipped = this.getItemBySlot(slot);
            for (int i = 0; i < this.inventory.getContainerSize(); i++) {
                ItemStack candidate = this.inventory.getItem(i);
                if (armorSlot(candidate) != slot) {
                    continue;
                }
                if (equipped.isEmpty() || isBetterArmor(candidate, equipped)) {
                    this.setItemSlot(slot, candidate);
                    equipped = candidate;
                }
            }
        }
    }

    protected void clearEquipment() {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR || slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) {
                this.setItemSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() == this.getOwner() && !Config.friendlyFirePlayer) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FALL) && !Config.fallDamage) {
            return false;
        }
        this.hurtArmor(source, amount);
        return super.hurtServer(level, source, amount);
    }

    public void hurtArmor(DamageSource source, float amount) {
        if (amount <= 0.0F) {
            return;
        }
        amount /= 4.0F;
        if (amount < 1.0F) {
            amount = 1.0F;
        }
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            ItemStack stack = this.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (source.is(DamageTypeTags.IS_FIRE) && !stack.canBeHurtBy(source)) {
                continue;
            }
            stack.hurtAndBreak((int) amount, this, slot);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel server) {
            this.dropCompanionInventory(server);
            this.clearEquipment();
        }
        super.die(source);
    }

    private void dropCompanionInventory(ServerLevel level) {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty() && !hasVanishing(stack)) {
                this.spawnAtLocation(level, stack.copy());
            }
            this.inventory.setItem(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        ItemStack weapon = this.getMainHandItem();
        boolean hit = super.doHurtTarget(level, target);
        if (!weapon.isEmpty() && target instanceof LivingEntity) {
            weapon.hurtAndBreak(1, this, EquipmentSlot.MAINHAND);
            if (this.getMainHandItem().isEmpty() && this.getOwner() instanceof Player owner) {
                this.say(owner, Component.literal("My weapon broke!"));
            }
        }
        return hit;
    }

    public ItemStack checkFood() {
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            FoodProperties food = stack.get(DataComponents.FOOD);
            if (food != null && food.nutrition() + this.getHealth() <= this.getMaxHealth()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public void clearTarget() {
        this.setTarget(null);
    }

    public void giveExperiencePoints(int points) {
        this.experienceProgress += (float) points / (float) this.getXpNeededForNextLevel();
        this.totalExperience = Mth.clamp(this.totalExperience + points, 0, Integer.MAX_VALUE);
        while (this.experienceProgress < 0.0F) {
            float leftover = this.experienceProgress * this.getXpNeededForNextLevel();
            this.giveExperienceLevels(-1);
            this.experienceProgress = this.experienceLevel > 0 ? 1.0F + leftover / this.getXpNeededForNextLevel() : 0.0F;
        }
        while (this.experienceProgress >= 1.0F) {
            this.experienceProgress = (this.experienceProgress - 1.0F) * this.getXpNeededForNextLevel();
            this.giveExperienceLevels(1);
            this.experienceProgress /= this.getXpNeededForNextLevel();
        }
        this.syncExperience();
    }

    public void giveExperienceLevels(int levels) {
        this.experienceLevel += levels;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0F;
            this.totalExperience = 0;
        }
        this.syncExperience();
        if (levels > 0 && this.experienceLevel % 5 == 0 && this.lastLevelUpTime < this.tickCount - 100) {
            this.lastLevelUpTime = this.tickCount;
        }
    }

    public int getXpNeededForNextLevel() {
        int level = this.getExpLvl();
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }
        return level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
    }

    public void modifyMaxHealth(Identifier id, int change, boolean permanent) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) {
            return;
        }
        health.removeModifier(id);
        if (change == 0) {
            return;
        }
        AttributeModifier modifier = new AttributeModifier(id, change, AttributeModifier.Operation.ADD_VALUE);
        if (permanent) {
            health.addPermanentModifier(modifier);
        } else {
            health.addTransientModifier(modifier);
        }
    }

    public void checkStats() {
        int bonus = this.getExpLvl() / 3;
        int expected = this.getBaseHealth() + bonus;
        if ((int) this.getMaxHealth() != expected) {
            this.modifyMaxHealth(LEVEL_HEALTH_ID, bonus, false);
        }
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide()) {
            this.checkArmor();
            if (this.tickCount % 10 == 0) {
                this.checkStats();
                LivingEntity target = this.getTarget();
                if (target != null && !target.isAlive()) {
                    this.clearTarget();
                }
            }
        }
        super.tick();
    }

    public void setFoodRequirements() {
        this.foodRequirements.clear();
        Item[] foods = CompanionData.ALL_FOODS;
        this.food1 = itemId(foods[this.random.nextInt(foods.length)].getDefaultInstance());
        this.food2 = itemId(foods[this.random.nextInt(foods.length)].getDefaultInstance());
        while (this.food1.equals(this.food2)) {
            this.food2 = itemId(foods[this.random.nextInt(foods.length)].getDefaultInstance());
        }
        this.foodRequirements.put(this.food1, this.random.nextInt(5) + 1);
        this.foodRequirements.put(this.food2, this.random.nextInt(5) + 1);
    }

    public void release() {
        this.setTame(false, false);
        this.setOwner(null);
        this.setFollowing(false);
        this.setAlert(false);
        this.removeAlertGoals();
        this.setHunting(false);
        this.removeHuntingGoals();
        this.setPatrolPos(this.blockPosition());
        this.setPatrolling(true);
        this.setStationery(false);
        this.setPatrolRadius(15);
        this.setFoodRequirements();
        this.setOrderedToSit(false);
    }

    public void toggleAlert() {
        this.setAlert(!this.isAlert());
        if (this.isAlert()) {
            this.addAlertGoals();
        } else {
            this.removeAlertGoals();
        }
    }

    public void toggleHunting() {
        this.setHunting(!this.isHunting());
        if (this.isHunting()) {
            this.addHuntingGoals();
        } else {
            this.removeHuntingGoals();
        }
    }

    public void cycleOrders() {
        if (this.isFollowing()) {
            this.setFollowing(false);
            this.setPatrolling(true);
            this.setGuarding(false);
            this.setPatrolPos(this.blockPosition());
            this.setPatrolRadius(4);
            if (this.patrolGoal != null) {
                this.patrolGoal.radius = 4;
            }
            if (this.moveBackGoal != null) {
                this.moveBackGoal.radius = 4;
            }
        } else if (this.isPatrolling()) {
            this.setFollowing(false);
            this.setPatrolling(false);
            this.setGuarding(true);
            this.setPatrolPos(this.blockPosition());
        } else {
            this.setFollowing(true);
            this.setPatrolling(false);
            this.setGuarding(false);
            this.setPatrolPos(null);
        }
    }

    public void toggleStationery() {
        this.setStationery(!this.isStationery());
    }

    public double getTotalAttackDamage(ItemStack stack) {
        double base = 0.0;
        double multipliedBase = 0.0;
        double multipliedTotal = 1.0;
        ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (!entry.attribute().equals(Attributes.ATTACK_DAMAGE) || !entry.slot().test(EquipmentSlot.MAINHAND)) {
                continue;
            }
            switch (entry.modifier().operation()) {
                case ADD_VALUE -> base += entry.modifier().amount();
                case ADD_MULTIPLIED_BASE -> multipliedBase += entry.modifier().amount();
                case ADD_MULTIPLIED_TOTAL -> multipliedTotal *= 1.0 + entry.modifier().amount();
            }
        }
        return (base * (1.0 + multipliedBase)) * multipliedTotal;
    }

    public Identifier getSkinTexture() {
        Identifier[] options = CompanionData.skins[Mth.clamp(this.getSex(), 0, CompanionData.skins.length - 1)];
        return options[Mth.clamp(this.getCompanionSkin(), 0, options.length - 1)];
    }

    public void setExpLvl(int level) { this.entityData.set(EXP_LVL, level); }
    public int getExpLvl() { return this.entityData.get(EXP_LVL); }
    public float getExperienceProgress() { return this.entityData.get(EXP_PROGRESS); }

    private void syncExperience() {
        this.entityData.set(EXP_LVL, this.experienceLevel);
        this.entityData.set(EXP_PROGRESS, this.experienceProgress);
    }
    public void setPatrolPos(BlockPos position) { this.entityData.set(PATROL_POS, Optional.ofNullable(position)); }
    public BlockPos getPatrolPos() { return this.entityData.get(PATROL_POS).orElse(null); }
    public void setPatrolRadius(int radius) { this.entityData.set(PATROL_RADIUS, radius); }
    public int getPatrolRadius() { return this.entityData.get(PATROL_RADIUS); }
    public int getCompanionSkin() { return this.entityData.get(DATA_TYPE_ID); }
    public void setCompanionSkin(int skinIndex) { this.entityData.set(DATA_TYPE_ID, skinIndex); }
    public void setSex(int sex) { this.entityData.set(SEX, sex); }
    public int getSex() { return this.entityData.get(SEX); }
    public void setBaseHealth(int health) { this.entityData.set(BASE_HEALTH, health); }
    public int getBaseHealth() { return this.entityData.get(BASE_HEALTH); }
    public boolean isEating() { return this.entityData.get(EATING); }
    public boolean isAlert() { return this.entityData.get(ALERT); }
    public boolean isHunting() { return this.entityData.get(HUNTING); }
    public boolean isPatrolling() { return this.entityData.get(PATROLLING); }
    public boolean isGuarding() { return this.entityData.get(GUARDING); }
    public boolean isStationery() { return this.entityData.get(STATIONERY); }
    public boolean isFollowing() { return this.entityData.get(FOLLOWING); }
    public void setEating(boolean eating) { this.entityData.set(EATING, eating); }
    public void setAlert(boolean alert) { this.entityData.set(ALERT, alert); }
    public void setHunting(boolean hunting) { this.entityData.set(HUNTING, hunting); }
    public void setPatrolling(boolean patrolling) { this.entityData.set(PATROLLING, patrolling); }
    public void setGuarding(boolean guarding) { this.entityData.set(GUARDING, guarding); }
    public void setStationery(boolean stationery) { this.entityData.set(STATIONERY, stationery); }
    public void setFollowing(boolean following) { this.entityData.set(FOLLOWING, following); }

    public void addAlertGoals() { this.alertMobGoals.forEach(goal -> this.targetSelector.addGoal(4, goal)); }
    public void removeAlertGoals() { this.alertMobGoals.forEach(this.targetSelector::removeGoal); }
    public void addHuntingGoals() { this.huntMobGoals.forEach(goal -> this.targetSelector.addGoal(4, goal)); }
    public void removeHuntingGoals() { this.huntMobGoals.forEach(this.targetSelector::removeGoal); }

    protected void say(Player player, Component message) {
        player.sendSystemMessage(Component.literal("<").append(this.getDisplayName()).append("> ").append(message));
    }

    private Component wantedFood() {
        String firstName = this.getDisplayName().getString().split(" ")[0];
        return Component.literal(firstName + " wants: " + this.foodRequirements.getOrDefault(this.food1, 0) + " ")
                .append(foodName(this.food1))
                .append(Component.literal(", " + this.foodRequirements.getOrDefault(this.food2, 0) + " "))
                .append(foodName(this.food2));
    }

    private static Component foodName(String id) {
        Identifier parsed = Identifier.tryParse(id);
        Item item = parsed == null ? null : BuiltInRegistries.ITEM.getValue(parsed);
        return item == null ? Component.literal(id) : Component.translatable(item.getDescriptionId());
    }

    protected static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static EquipmentSlot armorSlot(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return null;
        }
        EquipmentSlot slot = equippable.slot();
        if (slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET) {
            return slot;
        }
        return null;
    }

    private static boolean isBetterArmor(ItemStack candidate, ItemStack equipped) {
        double candidateArmor = attributeAmount(candidate, Attributes.ARMOR);
        double equippedArmor = attributeAmount(equipped, Attributes.ARMOR);
        if (candidateArmor != equippedArmor) {
            return candidateArmor > equippedArmor;
        }
        double candidateToughness = attributeAmount(candidate, Attributes.ARMOR_TOUGHNESS);
        double equippedToughness = attributeAmount(equipped, Attributes.ARMOR_TOUGHNESS);
        if (candidateToughness != equippedToughness) {
            return candidateToughness > equippedToughness;
        }
        return isNetherite(candidate) && !isNetherite(equipped);
    }

    private static double attributeAmount(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        double amount = 0.0;
        ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.attribute().equals(attribute) && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) {
                amount += entry.modifier().amount();
            }
        }
        return amount;
    }

    private static boolean isNetherite(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("netherite");
    }

    private static boolean hasVanishing(ItemStack stack) {
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (enchantment.is(Enchantments.VANISHING_CURSE)) {
                return true;
            }
        }
        return false;
    }

    private record SavedSlot(int slot, ItemStack stack) {
    }
}
