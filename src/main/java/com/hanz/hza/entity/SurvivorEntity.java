package com.hanz.hza.entity;

import com.hanz.hza.compat.TaczCompat;
import com.hanz.hza.config.HZAModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.UUID;

public class SurvivorEntity extends PathfinderMob {

    private static final EntityDataAccessor<String> SKIN =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> ROLE =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> FACTION =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> GROUP =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DOWNED =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RECRUITED =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> OWNER =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> LONER =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SLEEPING =
            SynchedEntityData.defineId(SurvivorEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer stash = new SimpleContainer(27);
    private long downedTick = -1L;
    private final IItemHandler stashHandler = new InvWrapper(stash);
    private final LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> stashHandler);
    private int targetLock;
    private BlockPos guardHome;

    public SurvivorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createSurvivorAttributes() {
        return net.minecraft.world.entity.monster.Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SKIN, "");
        this.entityData.define(ROLE, "civilian");
        this.entityData.define(FACTION, "civilian");
        this.entityData.define(GROUP, 0);
        this.entityData.define(DOWNED, false);
        this.entityData.define(RECRUITED, false);
        this.entityData.define(OWNER, "");
        this.entityData.define(LONER, false);
        this.entityData.define(SLEEPING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SurvivorFollowGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true) {
            @Override
            public boolean canUse() {
                return !TaczCompat.isGun(getMainHandItem()) && super.canUse();
            }
        });
        this.goalSelector.addGoal(1, new SurvivorFleeGoal(this));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Zombie.class, 10.0F, 1.25D, 1.45D,
                entity -> !"bandit".equals(getFaction())
                        && !"military".equals(getFaction())
                        && !isRecruited()
                        && !TaczCompat.isGun(getMainHandItem())));
        this.goalSelector.addGoal(2, new SurvivorGunGoal(this));
        this.goalSelector.addGoal(4, new SurvivorRaidGoal(this));
        this.goalSelector.addGoal(4, new SurvivorTreeGoal(this));
        this.goalSelector.addGoal(4, new SurvivorDoorGoal(this));
        this.goalSelector.addGoal(5, new SurvivorCaveGoal(this));
        this.goalSelector.addGoal(6, new SurvivorJoinGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Zombie.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                entity -> "bandit".equals(getFaction()) && !isRecruited()));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, SurvivorEntity.class, 10, true, false,
                entity -> entity instanceof SurvivorEntity other
                        && SurvivorFactions.hostileTo(getFaction(), other.getFaction())));
        this.goalSelector.addGoal(2, new SurvivorBreakGoal(this));
        this.goalSelector.addGoal(3, new SurvivorBarricadeGoal(this));
        this.goalSelector.addGoal(5, new SurvivorInvestigateGoal(this));
        this.goalSelector.addGoal(7, new SurvivorSleepGoal(this));
        this.goalSelector.addGoal(4, new SurvivorHuntGoal(this));
        this.goalSelector.addGoal(6, new SurvivorFishGoal(this));
        this.goalSelector.addGoal(3, new SurvivorGuardGoal(this));
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            ensureInitialized();
            ensureGuardHome();
        }
        super.tick();

        if (this.targetLock > 0) this.targetLock--;

        if (!this.level().isClientSide) enforceGuardLeash();
        
        if (!this.level().isClientSide && this.tickCount % 40 == 0) tryBackupMelee();

        if (isDowned() || isSleeping()) {
            this.walkAnimation.setSpeed(0.0F);
            this.walkAnimation.update(0.0F, 0.4F);
            this.swinging = false;
            this.swingTime = 0;
            this.attackTime = 0;
            this.yBodyRot = this.getYRot();
            this.yBodyRotO = this.getYRot();
            this.yHeadRot = this.getYRot();
            this.yHeadRotO = this.getYRot();
        }

        if (isDowned()) {
            float yawRad = this.getYRot() * ((float) Math.PI / 180.0F);
            double sin = Math.sin(yawRad);
            double cos = Math.cos(yawRad);
            double cx = this.getX() + sin * 0.8D;
            double cz = this.getZ() - cos * 0.8D;
            double hx = Math.abs(sin) * 0.95D + Math.abs(cos) * 0.3D;
            double hz = Math.abs(cos) * 0.95D + Math.abs(sin) * 0.3D;
            this.setBoundingBox(new AABB(cx - hx, this.getY(), cz - hz, cx + hx, this.getY() + 0.5D, cz + hz));
            this.getNavigation().stop();
        }

        if (isSleeping() && !this.level().isClientSide) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        ensureInitialized();
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    private void ensureInitialized() {
        CompoundTag tag = getPersistentData();
        if (tag.getBoolean("hza_init")) return;
        tag.putBoolean("hza_init", true);
        if (getSkin().isEmpty()) pickSkin(this.random);
        SurvivorLoadout.assign(this, this.random);
        setFaction(SurvivorFactions.factionFor(getRole(), this.random, HZAModConfig.survivorBanditChance.get()));
        SurvivorFactions.arm(this, this.random);
        SurvivorLoot.rollStash(this, this.random);
        setLoner(this.random.nextFloat() < HZAModConfig.survivorSoloChance.get());
        if (isGuard()) setLoner(true);
    }

    private void pickSkin(RandomSource random) {
        List<? extends String> skins = HZAModConfig.survivorSkins.get();
        if (skins.isEmpty()) return;
        setSkin(skins.get(random.nextInt(skins.size())));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) return InteractionResult.SUCCESS;

        if (isDowned() && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inv, p) -> new SurvivorInventoryMenu(id, inv, this),
                    Component.literal("Survivor")),
                    buf -> buf.writeVarInt(this.getId()));
            return InteractionResult.CONSUME;
        }

        if (!isDowned()) {
            ItemStack held = player.getItemInHand(hand);
            if (!held.isEmpty()) {
                if (TaczCompat.isAmmo(held)) {
                    stash.addItem(held.copy());
                    setDry(false);
                    if (!player.isCreative()) held.shrink(held.getCount());
                    return InteractionResult.CONSUME;
                }
                if (held.getItem() instanceof SwordItem) {
                    ItemStack old = getItemBySlot(EquipmentSlot.MAINHAND);
                    if (!old.isEmpty()) stash.addItem(old.copy());
                    setItemSlot(EquipmentSlot.MAINHAND, held.copy());
                    setDropChance(EquipmentSlot.MAINHAND, 1.0F);
                    setDry(false);
                    if (!player.isCreative()) held.shrink(held.getCount());
                    return InteractionResult.CONSUME;
                }
                if (held.getItem().isEdible()) {
                    stash.addItem(held.copy());
                    if (!player.isCreative()) held.shrink(held.getCount());
                    return InteractionResult.CONSUME;
                }
            }

            if (HZAModConfig.enableSurvivorRecruitment.get() && !isRecruited()) {
                if ("bandit".equals(getFaction())) {
                    player.displayClientMessage(Component.literal("They eye you hostilely."), false);
                    return InteractionResult.CONSUME;
                }
                if (this.random.nextFloat() < HZAModConfig.survivorRecruitChance.get()) {
                    setRecruited(true);
                    setGuard(false);
                    setOwnerUUID(player.getUUID().toString());
                    setGroupId(0);
                    setTarget(null);
                    player.displayClientMessage(Component.literal("Survivor: Alright, I've got your back."), false);
                } else {
                    player.displayClientMessage(Component.literal("Survivor: No way, I'm not going with you."), false);
                }
                if (held.getItem() instanceof net.minecraft.world.item.DiggerItem
                        || held.getItem() instanceof net.minecraft.world.item.BlockItem) {
                    stash.addItem(held.copy());
                    if (!player.isCreative()) held.shrink(held.getCount());
                    return InteractionResult.CONSUME;
                }
                return InteractionResult.CONSUME;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Override
    protected void dropAllDeathLoot(net.minecraft.world.damagesource.DamageSource source) {
        for (int i = 0; i < stash.getContainerSize(); i++) {
            ItemStack stack = stash.getItem(i);
            if (!stack.isEmpty()) this.spawnAtLocation(stack);
        }
        stash.clearContent();
        super.dropAllDeathLoot(source);
    }

    public void enterDowned() {
        setDowned(true);
        this.setNoAi(true);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setHealth(1.0F);
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
            ItemStack held = getItemBySlot(slot);
            if (!held.isEmpty()) {
                stash.addItem(held.copy());
                setItemSlot(slot, ItemStack.EMPTY);
            }
        }
        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        this.fallDistance = 0.0F;
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.yBodyRotO = this.getYRot();
        this.yHeadRotO = this.getYRot();
    }

    public long getDownedTick() { return downedTick; }
    public void setDownedTick(long tick) { this.downedTick = tick; }
    public SimpleContainer getStash() { return stash; }

    public boolean isDry() {
        return getPersistentData().getBoolean("hza_dry");
    }

    public void setDry(boolean dry) {
        getPersistentData().putBoolean("hza_dry", dry);
    }

    public boolean hasAmmo() {
        for (int i = 0; i < stash.getContainerSize(); i++) {
            if (TaczCompat.isAmmo(stash.getItem(i))) return true;
        }
        return false;
    }

    public void stashOrDrop(ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemStack remainder = stash.addItem(stack.copy());
        if (!remainder.isEmpty()) this.spawnAtLocation(remainder);
    }

    public String getSkin() { return this.entityData.get(SKIN); }
    public void setSkin(String skin) { this.entityData.set(SKIN, skin == null ? "" : skin); }
    public String getRole() { return this.entityData.get(ROLE); }
    public void setRole(String role) { this.entityData.set(ROLE, role == null ? "civilian" : role); }
    public String getFaction() { return this.entityData.get(FACTION); }
    public void setFaction(String faction) { this.entityData.set(FACTION, faction == null ? "civilian" : faction); }
    public int getGroupId() { return this.entityData.get(GROUP); }
    public void setGroupId(int group) { this.entityData.set(GROUP, group); }
    public boolean isDowned() { return this.entityData.get(DOWNED); }
    public void setDowned(boolean downed) { this.entityData.set(DOWNED, downed); }
    public boolean isRecruited() { return this.entityData.get(RECRUITED); }
    public void setRecruited(boolean recruited) { this.entityData.set(RECRUITED, recruited); }
    public String getOwnerUUID() { return this.entityData.get(OWNER); }
    public void setOwnerUUID(String uuid) { this.entityData.set(OWNER, uuid == null ? "" : uuid); }
    public boolean isLoner() { return this.entityData.get(LONER); }
    public void setLoner(boolean loner) { this.entityData.set(LONER, loner); }
    public boolean isSleeping() { return this.entityData.get(SLEEPING); }
    public void setSleeping(boolean sleeping) { this.entityData.set(SLEEPING, sleeping); }

    public boolean isGuard() { return getPersistentData().getBoolean("hza_guard"); }
    public void setGuard(boolean guard) { getPersistentData().putBoolean("hza_guard", guard); }
    public BlockPos getGuardHome() { return guardHome; }

    private void ensureGuardHome() {
        if (isGuard() && !isRecruited() && guardHome == null) {
            guardHome = blockPosition().immutable();
        }
    }

    private void enforceGuardLeash() {
        if (!isGuard() || isRecruited() || guardHome == null) return;
        double r = HZAModConfig.campGuardRadius.get() * 3.0D;
        if (distanceToSqr(Vec3.atCenterOf(guardHome)) > r * r) {
            setTarget(null);
        }
    }
    
    private void tryBackupMelee() {
        if (isDowned()) return;
        if (!TaczCompat.isGun(getMainHandItem()) || hasAmmo()) return;
        for (int i = 0; i < stash.getContainerSize(); i++) {
            ItemStack stack = stash.getItem(i);
            if (stack.getItem() instanceof SwordItem) {
                ItemStack gun = getMainHandItem();
                setItemSlot(EquipmentSlot.MAINHAND, stack.copy());
                stash.setItem(i, ItemStack.EMPTY);
                stashOrDrop(gun);
                setDropChance(EquipmentSlot.MAINHAND, 1.0F);
                return;
            }
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    public Player getOwner() {
        String uuid = getOwnerUUID();
        if (uuid.isEmpty()) return null;
        try {
            return this.level().getPlayerByUUID(UUID.fromString(uuid));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("hza_skin", getSkin());
        tag.putString("hza_role", getRole());
        tag.putString("hza_faction", getFaction());
        tag.putInt("hza_group", getGroupId());
        tag.putBoolean("hza_downed", isDowned());
        tag.putBoolean("hza_recruited", isRecruited());
        tag.putString("hza_owner", getOwnerUUID());
        tag.putLong("hza_downed_tick", downedTick);
        tag.putBoolean("hza_loner", isLoner());
        tag.putBoolean("hza_sleeping", isSleeping());
        if (guardHome != null) {
            tag.putInt("hza_guard_home_x", guardHome.getX());
            tag.putInt("hza_guard_home_y", guardHome.getY());
            tag.putInt("hza_guard_home_z", guardHome.getZ());
        }
        ListTag items = new ListTag();
        for (int i = 0; i < stash.getContainerSize(); i++) {
            ItemStack stack = stash.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag slot = new CompoundTag();
                slot.putByte("Slot", (byte) i);
                stack.save(slot);
                items.add(slot);
            }
        }
        tag.put("hza_stash", items);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSkin(tag.getString("hza_skin"));
        setRole(tag.getString("hza_role"));
        setFaction(tag.getString("hza_faction"));
        setGroupId(tag.getInt("hza_group"));
        setDowned(tag.getBoolean("hza_downed"));
        setRecruited(tag.getBoolean("hza_recruited"));
        setOwnerUUID(tag.getString("hza_owner"));
        setLoner(tag.getBoolean("hza_loner"));
        setSleeping(tag.getBoolean("hza_sleeping"));
        downedTick = tag.getLong("hza_downed_tick");
        if (tag.contains("hza_guard_home_x")) {
            guardHome = new BlockPos(tag.getInt("hza_guard_home_x"), tag.getInt("hza_guard_home_y"), tag.getInt("hza_guard_home_z"));
        } else {
            guardHome = null;
        }
        ListTag items = tag.getList("hza_stash", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag slot = items.getCompound(i);
            int index = slot.getByte("Slot") & 255;
            if (index < stash.getContainerSize()) {
                stash.setItem(index, ItemStack.of(slot));
            }
        }
        if (isDowned()) this.setNoAi(true);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isDowned()) {
            if (!this.level().isClientSide && source.getEntity() instanceof Zombie attacker) {
                getPersistentData().putBoolean("hza_infected", true);
                if (attacker.getTarget() == this) {
                    attacker.setTarget(null);
                }
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return isDowned() || super.isInvulnerableTo(source);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public void setTarget(LivingEntity newTarget) {
        LivingEntity current = getTarget();
        if (current != null && current.isAlive() && newTarget != current
                && this.targetLock > 0 && this.distanceToSqr(current) < 1024.0D) {
            return;
        }
        super.setTarget(newTarget);
        this.targetLock = newTarget == null ? 0 : HZAModConfig.survivorTargetLockTicks.get();
    }

    @Override
    public boolean isPushable() {
        return !isDowned() && super.isPushable();
    }
    
    @Override
    public void aiStep() {
        if (isDowned()) {
            if (!this.level().isClientSide) {
                double dy = this.getDeltaMovement().y - 0.08D;
                AABB probe = new AABB(
                        this.getX() - 0.3D, this.getY(), this.getZ() - 0.3D,
                        this.getX() + 0.3D, this.getY() + 0.5D, this.getZ() + 0.3D).move(0.0D, dy, 0.0D);
                if (!this.level().getBlockCollisions(this, probe).iterator().hasNext()) {
                    this.setDeltaMovement(0.0D, dy, 0.0D);
                    this.setPos(this.getX(), this.getY() + dy, this.getZ());
                    this.setOnGround(false);
                } else {
                    this.setDeltaMovement(Vec3.ZERO);
                    this.setOnGround(true);
                }
            }
            return;
        }
        super.aiStep();
    }
}