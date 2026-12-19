package com.hanz.hza.entity

import com.hanz.hza.compat.TaczCompat
import com.hanz.hza.config.HZAModConfig
import com.hanz.hza.network.HzaDialogueNetwork
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.nbt.CompoundTag
import net.minecraft.tags.FluidTags
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.RandomSource
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.SimpleContainer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation
import net.minecraft.world.entity.ai.navigation.PathNavigation
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.monster.Zombie
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.level.Level
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.common.capabilities.Capability
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.util.LazyOptional
import net.minecraftforge.items.IItemHandler
import net.minecraftforge.items.wrapper.InvWrapper
import net.minecraftforge.network.NetworkHooks
import java.util.UUID
import java.util.function.Predicate

class SurvivorEntity(type: EntityType<out PathfinderMob>, level: Level) : PathfinderMob(type, level) {

    private val stash = SimpleContainer(27)
    private var downedTickValue = -1L
    private val stashHandler: IItemHandler = InvWrapper(stash)
    private val itemHandler: LazyOptional<IItemHandler> = LazyOptional.of { stashHandler }
    private var targetLock = 0
    private var guardHomePos: BlockPos? = null

    override fun defineSynchedData() {
        super.defineSynchedData()
        this.entityData.define(SKIN, "")
        this.entityData.define(ROLE, "civilian")
        this.entityData.define(FACTION, "civilian")
        this.entityData.define(GROUP, 0)
        this.entityData.define(DOWNED, false)
        this.entityData.define(RECRUITED, false)
        this.entityData.define(OWNER, "")
        this.entityData.define(LONER, false)
        this.entityData.define(SLEEPING, false)
    }

    override fun registerGoals() {
        this.goalSelector.addGoal(0, FloatGoal(this))
        this.goalSelector.addGoal(5, SurvivorFollowGoal(this))
        this.goalSelector.addGoal(2, object : MeleeAttackGoal(this, 1.15, true) {
            override fun canUse(): Boolean {
                return !TaczCompat.isGun(this@SurvivorEntity.getMainHandItem()) && super.canUse()
            }
        })
        this.goalSelector.addGoal(1, SurvivorFleeGoal(this))
        this.goalSelector.addGoal(3, AvoidEntityGoal(this, Zombie::class.java, 10.0f, 1.25, 1.45,
            Predicate<LivingEntity> { _ ->
                "bandit" != getFaction()
                        && "military" != getFaction()
                        && !isRecruited()
                        && !TaczCompat.isGun(getMainHandItem())
            }))
        this.goalSelector.addGoal(2, SurvivorGunGoal(this))
        this.goalSelector.addGoal(4, SurvivorRaidGoal(this))
        this.goalSelector.addGoal(4, SurvivorTreeGoal(this))
        this.goalSelector.addGoal(4, SurvivorDoorGoal(this))
        this.goalSelector.addGoal(5, SurvivorCaveGoal(this))
        this.goalSelector.addGoal(6, SurvivorJoinGoal(this))
        this.goalSelector.addGoal(5, WaterAvoidingRandomStrollGoal(this, 1.0))
        this.goalSelector.addGoal(6, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        this.goalSelector.addGoal(7, RandomLookAroundGoal(this))
        this.targetSelector.addGoal(1, HurtByTargetGoal(this))
        this.targetSelector.addGoal(2, NearestAttackableTargetGoal(this, Zombie::class.java, true))
        this.targetSelector.addGoal(3, NearestAttackableTargetGoal(this, Player::class.java, 10, true, false,
            Predicate<LivingEntity> { _ -> "bandit" == getFaction() && !isRecruited() }))
        this.targetSelector.addGoal(4, NearestAttackableTargetGoal(this, SurvivorEntity::class.java, 10, true, false,
            Predicate<LivingEntity> { entity ->
                entity is SurvivorEntity
                        && SurvivorFactions.hostileTo(getFaction(), entity.getFaction())
            }))
        this.goalSelector.addGoal(2, SurvivorBreakGoal(this))
        this.goalSelector.addGoal(3, SurvivorBarricadeGoal(this))
        this.goalSelector.addGoal(5, SurvivorInvestigateGoal(this))
        this.goalSelector.addGoal(7, SurvivorSleepGoal(this))
        this.goalSelector.addGoal(4, SurvivorHuntGoal(this))
        this.goalSelector.addGoal(6, SurvivorFishGoal(this))
        this.goalSelector.addGoal(3, SurvivorGuardGoal(this))
    }

    override fun tick() {
        if (!this.level().isClientSide) {
            ensureInitialized()
            ensureGuardHome()
        }
        super.tick()

        if (!this.level().isClientSide) floatInWater()

        if (this.targetLock > 0) this.targetLock--

        if (!this.level().isClientSide) enforceGuardLeash()

        if (!this.level().isClientSide && this.tickCount % 40 == 0) tryBackupMelee()

        if (isDowned() || isSleeping()) {
            this.walkAnimation.setSpeed(0.0f)
            this.walkAnimation.update(0.0f, 0.4f)
            this.swinging = false
            this.swingTime = 0
            this.yBodyRot = this.getYRot()
            this.yBodyRotO = this.getYRot()
            this.yHeadRot = this.getYRot()
            this.yHeadRotO = this.getYRot()
        }

        if (isDowned()) {
            this.downedBox = true
            this.setBoundingBox(this.makeBoundingBox())
            this.getNavigation().stop()
            if (!this.level().isClientSide) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.08, 0.0))
                this.move(MoverType.SELF, this.getDeltaMovement())
                if (this.onGround()) {
                    this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0)
                } else {
                    this.setDeltaMovement(this.getDeltaMovement().multiply(0.98, 0.98, 0.98))
                }
            }
        }

        if (isSleeping() && !this.level().isClientSide) {
            this.getNavigation().stop()
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0)
        }
    }

    /** In deep water we never jump (that caused bouncing); we hover with the head just above the surface instead. */
    private fun inDeepWater(): Boolean {
        return this.isInWater && !this.horizontalCollision && this.getFluidHeight(FluidTags.WATER) > 0.5
    }

    override fun setJumping(jumping: Boolean) {
        super.setJumping(jumping && !inDeepWater())
    }

    private fun floatInWater() {
        if (isDowned() || !inDeepWater()) return
        val depth = this.getFluidHeight(FluidTags.WATER)
        // Target: water level around the chest so the head stays above the surface.
        val desired = ((depth - 1.35) * 0.2).coerceIn(-0.04, 0.08)
        val v = this.deltaMovement
        this.setDeltaMovement(v.x, desired, v.z)
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor, difficulty: DifficultyInstance,
        reason: MobSpawnType, data: SpawnGroupData?, tag: CompoundTag?
    ): SpawnGroupData? {
        ensureInitialized()
        return super.finalizeSpawn(level, difficulty, reason, data, tag)
    }

    private fun ensureInitialized() {
        val tag = getPersistentData()
        if (tag.getBoolean("hza_init")) return
        tag.putBoolean("hza_init", true)
        if (getSkin().isEmpty()) pickSkin(this.random)
        SurvivorLoadout.assign(this, this.random)
        setFaction(SurvivorFactions.factionFor(getRole(), this.random, HZAModConfig.survivorBanditChance.get()))
        SurvivorFactions.arm(this, this.random)
        SurvivorLoot.rollStash(this, this.random)
        setLoner(this.random.nextFloat() < HZAModConfig.survivorSoloChance.get())
        if (isGuard()) setLoner(true)
    }

    private fun pickSkin(random: RandomSource) {
        val skins: List<String> = HZAModConfig.survivorSkins.get()
        if (skins.isEmpty()) return
        setSkin(skins[random.nextInt(skins.size)])
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (this.level().isClientSide) return InteractionResult.SUCCESS

        if (isDowned() && player is ServerPlayer) {
            NetworkHooks.openScreen(player, SimpleMenuProvider(
                { id, inv, _ -> SurvivorInventoryMenu(id, inv, this) },
                Component.literal("Survivor")),
                { buf -> buf.writeVarInt(this.getId()) })
            return InteractionResult.CONSUME
        }

        if (!isDowned()) {
            val held = player.getItemInHand(hand)
            if (!held.isEmpty) {
                if (TaczCompat.isAmmo(held)) {
                    stash.addItem(held.copy())
                    setDry(false)
                    if (!player.isCreative) held.shrink(held.count)
                    return InteractionResult.CONSUME
                }
                if (held.item is SwordItem) {
                    val old = getItemBySlot(EquipmentSlot.MAINHAND)
                    if (!old.isEmpty) stash.addItem(old.copy())
                    setItemSlot(EquipmentSlot.MAINHAND, held.copy())
                    setDropChance(EquipmentSlot.MAINHAND, 1.0f)
                    setDry(false)
                    if (!player.isCreative) held.shrink(held.count)
                    return InteractionResult.CONSUME
                }
                if (held.item.isEdible()) {
                    stash.addItem(held.copy())
                    if (!player.isCreative) held.shrink(held.count)
                    return InteractionResult.CONSUME
                }
            }

            if (held.isEmpty && player is ServerPlayer) {
                HzaDialogueNetwork.openDialogue(player, this)
                return InteractionResult.CONSUME
            }
        }

        return super.mobInteract(player, hand)
    }

    override fun dropAllDeathLoot(source: DamageSource) {
        for (i in 0 until stash.containerSize) {
            val stack = stash.getItem(i)
            if (!stack.isEmpty) this.spawnAtLocation(stack)
        }
        stash.clearContent()
        super.dropAllDeathLoot(source)
    }

    fun enterDowned() {
        setDowned(true)
        this.setNoAi(true)
        this.getNavigation().stop()
        this.setTarget(null)
        this.setHealth(1.0f)
        for (slot in arrayOf(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND)) {
            val held = getItemBySlot(slot)
            if (!held.isEmpty) {
                stash.addItem(held.copy())
                setItemSlot(slot, ItemStack.EMPTY)
            }
        }
        this.setDeltaMovement(0.0, 0.0, 0.0)
        this.fallDistance = 0.0f
        this.yBodyRot = this.getYRot()
        this.yHeadRot = this.getYRot()
        this.yBodyRotO = this.getYRot()
        this.yHeadRotO = this.getYRot()
    }

    fun getDownedTick(): Long { return downedTickValue }
    fun setDownedTick(tick: Long) { this.downedTickValue = tick }
    fun getStash(): SimpleContainer { return stash }

    fun isDry(): Boolean {
        return getPersistentData().getBoolean("hza_dry")
    }

    fun setDry(dry: Boolean) {
        getPersistentData().putBoolean("hza_dry", dry)
    }

    fun hasAmmo(): Boolean {
        for (i in 0 until stash.containerSize) {
            if (TaczCompat.isAmmo(stash.getItem(i))) return true
        }
        return false
    }

    fun stashOrDrop(stack: ItemStack) {
        if (stack.isEmpty) return
        val remainder = stash.addItem(stack.copy())
        if (!remainder.isEmpty) this.spawnAtLocation(remainder)
    }

    fun getSkin(): String { return this.entityData.get(SKIN) }
    fun setSkin(skin: String?) { this.entityData.set(SKIN, skin ?: "") }
    fun getRole(): String { return this.entityData.get(ROLE) }
    fun setRole(role: String?) { this.entityData.set(ROLE, role ?: "civilian") }
    fun getFaction(): String { return this.entityData.get(FACTION) }
    fun setFaction(faction: String?) { this.entityData.set(FACTION, faction ?: "civilian") }
    fun getGroupId(): Int { return this.entityData.get(GROUP) }
    fun setGroupId(group: Int) { this.entityData.set(GROUP, group) }
    /** Plain field (not entity data) because makeBoundingBox() can run during the super constructor. */
    private var downedBox = false

    /**
     * A downed survivor lies flat, centered on its position (see SurvivorRenderer). The hitbox is the tightest
     * axis-aligned box around that lying body for the current facing, so tapping anywhere on the body targets it.
     */
    override fun makeBoundingBox(): AABB {
        if (!this.downedBox) return super.makeBoundingBox()
        val yaw = Math.toRadians(this.getYRot().toDouble())
        val s = Math.abs(Math.sin(yaw))
        val c = Math.abs(Math.cos(yaw))
        val halfLength = 1.05  // lying body is ~2.0 long
        val halfWidth = 0.55   // ~1.0 wide including arms
        val hx = halfLength * s + halfWidth * c
        val hz = halfLength * c + halfWidth * s
        val x = this.getX()
        val y = this.getY()
        val z = this.getZ()
        return AABB(x - hx, y, z - hz, x + hx, y + 0.7, z + hz)
    }

    override fun onSyncedDataUpdated(key: EntityDataAccessor<*>) {
        super.onSyncedDataUpdated(key)
        if (key == DOWNED) {
            this.downedBox = this.entityData.get(DOWNED)
            this.setBoundingBox(this.makeBoundingBox())
        }
    }

    fun isDowned(): Boolean { return this.entityData.get(DOWNED) }
    fun setDowned(downed: Boolean) { this.entityData.set(DOWNED, downed) }
    fun isRecruited(): Boolean { return this.entityData.get(RECRUITED) }
    fun setRecruited(recruited: Boolean) { this.entityData.set(RECRUITED, recruited) }
    fun getOwnerUUID(): String { return this.entityData.get(OWNER) }
    fun setOwnerUUID(uuid: String?) { this.entityData.set(OWNER, uuid ?: "") }
    fun isLoner(): Boolean { return this.entityData.get(LONER) }
    fun setLoner(loner: Boolean) { this.entityData.set(LONER, loner) }
    override fun isSleeping(): Boolean { return this.entityData.get(SLEEPING) }
    fun setSleeping(sleeping: Boolean) { this.entityData.set(SLEEPING, sleeping) }

    fun isGuard(): Boolean { return getPersistentData().getBoolean("hza_guard") }
    fun setGuard(guard: Boolean) { getPersistentData().putBoolean("hza_guard", guard) }
    fun getGuardHome(): BlockPos? { return guardHomePos }
    fun isStaying(): Boolean { return getPersistentData().getBoolean("hza_staying") }
    fun setStaying(staying: Boolean) { getPersistentData().putBoolean("hza_staying", staying) }
    fun setGuardHome(pos: BlockPos?) { this.guardHomePos = pos }

    fun isBusyFighting(): Boolean {
        val t = getTarget()
        return t != null && t.isAlive && distanceToSqr(t) < 256.0
    }

    private fun ensureGuardHome() {
        if (isGuard() && !isRecruited() && guardHomePos == null) {
            guardHomePos = blockPosition().immutable()
        }
    }

    private fun enforceGuardLeash() {
        if (!isGuard() || isRecruited()) return
        val home = guardHomePos ?: return
        val r = HZAModConfig.campGuardRadius.get() * 3.0
        if (distanceToSqr(Vec3.atCenterOf(home)) > r * r) {
            setTarget(null)
        }
    }

    private fun tryBackupMelee() {
        if (isDowned()) return
        if (!TaczCompat.isGun(getMainHandItem()) || hasAmmo()) return
        for (i in 0 until stash.containerSize) {
            val stack = stash.getItem(i)
            if (stack.item is SwordItem) {
                val gun = getMainHandItem()
                setItemSlot(EquipmentSlot.MAINHAND, stack.copy())
                stash.setItem(i, ItemStack.EMPTY)
                stashOrDrop(gun)
                setDropChance(EquipmentSlot.MAINHAND, 1.0f)
                return
            }
        }
    }

    override fun <T> getCapability(cap: Capability<T>, side: Direction?): LazyOptional<T> {
        if (cap === ForgeCapabilities.ITEM_HANDLER) {
            return itemHandler.cast<T>()
        }
        return super.getCapability(cap, side)
    }

    override fun invalidateCaps() {
        super.invalidateCaps()
        itemHandler.invalidate()
    }

    fun getOwner(): Player? {
        val uuid = getOwnerUUID()
        if (uuid.isEmpty()) return null
        return try {
            this.level().getPlayerByUUID(UUID.fromString(uuid))
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        super.addAdditionalSaveData(tag)
        tag.putString("hza_skin", getSkin())
        tag.putString("hza_role", getRole())
        tag.putString("hza_faction", getFaction())
        tag.putInt("hza_group", getGroupId())
        tag.putBoolean("hza_downed", isDowned())
        tag.putBoolean("hza_recruited", isRecruited())
        tag.putString("hza_owner", getOwnerUUID())
        tag.putLong("hza_downed_tick", downedTickValue)
        tag.putBoolean("hza_loner", isLoner())
        tag.putBoolean("hza_sleeping", isSleeping())
        val home = guardHomePos
        if (home != null) {
            tag.putInt("hza_guard_home_x", home.x)
            tag.putInt("hza_guard_home_y", home.y)
            tag.putInt("hza_guard_home_z", home.z)
        }
        val items = ListTag()
        for (i in 0 until stash.containerSize) {
            val stack = stash.getItem(i)
            if (!stack.isEmpty) {
                val slot = CompoundTag()
                slot.putByte("Slot", i.toByte())
                stack.save(slot)
                items.add(slot)
            }
        }
        tag.put("hza_stash", items)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        super.readAdditionalSaveData(tag)
        setSkin(tag.getString("hza_skin"))
        setRole(tag.getString("hza_role"))
        setFaction(tag.getString("hza_faction"))
        setGroupId(tag.getInt("hza_group"))
        setDowned(tag.getBoolean("hza_downed"))
        setRecruited(tag.getBoolean("hza_recruited"))
        setOwnerUUID(tag.getString("hza_owner"))
        setLoner(tag.getBoolean("hza_loner"))
        setSleeping(tag.getBoolean("hza_sleeping"))
        downedTickValue = tag.getLong("hza_downed_tick")
        if (tag.contains("hza_guard_home_x")) {
            guardHomePos = BlockPos(tag.getInt("hza_guard_home_x"), tag.getInt("hza_guard_home_y"), tag.getInt("hza_guard_home_z"))
        } else {
            guardHomePos = null
        }
        val items = tag.getList("hza_stash", Tag.TAG_COMPOUND.toInt())
        for (i in 0 until items.size) {
            val slot = items.getCompound(i)
            val index = slot.getByte("Slot").toInt() and 255
            if (index < stash.containerSize) {
                stash.setItem(index, ItemStack.of(slot))
            }
        }
        if (isDowned()) this.setNoAi(true)
    }

    override fun removeWhenFarAway(distance: Double): Boolean {
        return false
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (isDowned()) {
            val attacker = source.entity
            if (!this.level().isClientSide && attacker is Zombie) {
                getPersistentData().putBoolean("hza_infected", true)
                if (attacker.getTarget() === this) {
                    attacker.setTarget(null)
                }
            }
            return false
        }
        return super.hurt(source, amount)
    }

    override fun isInvulnerableTo(source: DamageSource): Boolean {
        return isDowned() || super.isInvulnerableTo(source)
    }

    override fun createNavigation(level: Level): PathNavigation {
        return AmphibiousPathNavigation(this, level)
    }

    override fun setTarget(newTarget: LivingEntity?) {
        val current = getTarget()
        if (current != null && current.isAlive && newTarget !== current
            && this.targetLock > 0 && this.distanceToSqr(current) < 1024.0) {
            return
        }
        super.setTarget(newTarget)
        this.targetLock = if (newTarget == null) 0 else HZAModConfig.survivorTargetLockTicks.get()
    }

    override fun isPushable(): Boolean {
        return !isDowned() && super.isPushable()
    }

    override fun push(entity: Entity) {
        if (isDowned()) return
        super.push(entity)
    }

    override fun aiStep() {
        if (isDowned() && !this.level().isClientSide) return
        super.aiStep()
    }

    companion object {
        private val SKIN: EntityDataAccessor<String> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.STRING)
        private val ROLE: EntityDataAccessor<String> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.STRING)
        private val FACTION: EntityDataAccessor<String> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.STRING)
        private val GROUP: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.INT)
        private val DOWNED: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.BOOLEAN)
        private val RECRUITED: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.BOOLEAN)
        private val OWNER: EntityDataAccessor<String> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.STRING)
        private val LONER: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.BOOLEAN)
        private val SLEEPING: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(SurvivorEntity::class.java, EntityDataSerializers.BOOLEAN)

        @JvmStatic
        fun createSurvivorAttributes(): AttributeSupplier.Builder {
            return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
        }
    }
}
