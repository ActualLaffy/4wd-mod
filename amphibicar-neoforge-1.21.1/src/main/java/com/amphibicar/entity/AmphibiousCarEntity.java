package com.amphibicar.entity;

import com.amphibicar.registry.ModEntities;
import com.amphibicar.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AmphibiousCarEntity extends VehicleEntity {

    private static final EntityDataAccessor<Boolean> DATA_WATER_MODE =
            SynchedEntityData.defineId(AmphibiousCarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_FORWARD_SPEED =
            SynchedEntityData.defineId(AmphibiousCarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_STEER =
            SynchedEntityData.defineId(AmphibiousCarEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_BOOSTING =
            SynchedEntityData.defineId(AmphibiousCarEntity.class, EntityDataSerializers.BOOLEAN);

    // Tuning constants: 4WD Land Mode
    private static final float LAND_MAX_SPEED = 0.62F;
    private static final float LAND_BOOST_SPEED = 0.86F;
    private static final float LAND_MAX_REVERSE = -0.30F;
    private static final float LAND_ACCEL = 0.055F;
    private static final float LAND_BOOST_ACCEL = 0.090F;
    private static final float LAND_TURN_RATE = 4.2F;

    // Tuning constants: Fast Paddle-Boat Water Mode
    private static final float WATER_MAX_SPEED = 0.98F;
    private static final float WATER_BOOST_SPEED = 1.32F;
    private static final float WATER_MAX_REVERSE = -0.44F;
    private static final float WATER_ACCEL = 0.078F;
    private static final float WATER_BOOST_ACCEL = 0.125F;
    private static final float WATER_TURN_RATE = 4.8F;

    // Driver inputs
    private boolean inputForward;
    private boolean inputBackward;
    private boolean inputLeft;
    private boolean inputRight;
    private boolean inputBoost;

    // Internal physics state
    private float currentForwardSpeed;
    private float deltaRotation;

    // Client interpolation (for remote viewers)
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYRot;
    private double lerpXRot;

    // Client animation state (interpolated with partialTick)
    private float transformProgress;
    private float prevTransformProgress;
    private float wheelSpinAngle;
    private float prevWheelSpinAngle;
    private float visualSteer;
    private float prevVisualSteer;
    private boolean wasInWaterMode;

    public AmphibiousCarEntity(EntityType<? extends AmphibiousCarEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public AmphibiousCarEntity(Level level, double x, double y, double z) {
        this(ModEntities.AMPHIBIOUS_CAR.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WATER_MODE, false);
        builder.define(DATA_FORWARD_SPEED, 0.0F);
        builder.define(DATA_STEER, 0.0F);
        builder.define(DATA_BOOSTING, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        if (compound.contains("WaterMode")) {
            this.setWaterMode(compound.getBoolean("WaterMode"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putBoolean("WaterMode", this.isInWaterMode());
    }

    @Override
    public Item getDropItem() {
        return ModItems.AMPHIBIOUS_CAR.get();
    }

    @Override
    public float maxUpStep() {
        // True 4WD off-road capability: smoothly climbs full 1-block hills, stairs, and riverbanks!
        return 1.1F;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return (other.canBeCollidedWith() || other.isPushable()) && !this.isPassengerOfSameVehicle(other);
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof LivingEntity living ? living : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        int index = this.getPassengers().indexOf(entity);
        // Index 0 = driver (left seat), Index 1 = passenger (right seat)
        double sideOffset = (index == 0) ? 0.36D : -0.36D;
        double forwardOffset = -0.10D;
        double yOffset = this.isInWaterMode() ? 0.54D : 0.48D;
        return new Vec3(sideOffset, yOffset, forwardOffset).yRot(-this.getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    public void setInput(boolean forward, boolean backward, boolean left, boolean right, boolean boost) {
        this.inputForward = forward;
        this.inputBackward = backward;
        this.inputLeft = left;
        this.inputRight = right;
        this.inputBoost = boost;
    }

    public boolean isInWaterMode() {
        return this.entityData.get(DATA_WATER_MODE);
    }

    public void setWaterMode(boolean waterMode) {
        this.entityData.set(DATA_WATER_MODE, waterMode);
    }

    public float getSyncedForwardSpeed() {
        return this.entityData.get(DATA_FORWARD_SPEED);
    }

    public void setSyncedForwardSpeed(float speed) {
        this.entityData.set(DATA_FORWARD_SPEED, speed);
    }

    public float getSyncedSteer() {
        return this.entityData.get(DATA_STEER);
    }

    public void setSyncedSteer(float steer) {
        this.entityData.set(DATA_STEER, steer);
    }

    public boolean isBoosting() {
        return this.entityData.get(DATA_BOOSTING);
    }

    public void setBoosting(boolean boosting) {
        this.entityData.set(DATA_BOOSTING, boosting);
    }

    public float getCurrentForwardSpeed() {
        return this.currentForwardSpeed;
    }

    public float getTransformProgress(float partialTick) {
        return Mth.lerp(partialTick, this.prevTransformProgress, this.transformProgress);
    }

    public float getWheelSpinAngle(float partialTick) {
        return Mth.lerp(partialTick, this.prevWheelSpinAngle, this.wheelSpinAngle);
    }

    public float getVisualSteer(float partialTick) {
        return Mth.lerp(partialTick, this.prevVisualSteer, this.visualSteer);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYRot = yRot;
        this.lerpXRot = xRot;
        this.lerpSteps = Math.max(steps, 3);
    }

    private void tickLerp() {
        if (this.isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
        }
        if (this.lerpSteps > 0) {
            this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
            --this.lerpSteps;
        }
    }

    @Override
    public void tick() {
        if (this.getHurtTime() > 0) {
            this.setHurtTime(this.getHurtTime() - 1);
        }
        if (this.getDamage() > 0.0F) {
            this.setDamage(this.getDamage() - 1.0F);
        }

        super.tick();
        this.tickLerp();

        // Clear inputs if nobody is driving
        if (this.getControllingPassenger() == null) {
            this.inputForward = false;
            this.inputBackward = false;
            this.inputLeft = false;
            this.inputRight = false;
            this.inputBoost = false;
        }

        // Detect water beneath / around the chassis
        double waterSurface = this.scanWaterSurfaceY();
        boolean inWaterNow = !Double.isNaN(waterSurface) && waterSurface >= this.getY() + 0.12D;

        if (!this.level().isClientSide) {
            this.setWaterMode(inWaterNow);
            float targetSteer = (this.inputLeft ? 1.0F : 0.0F) - (this.inputRight ? 1.0F : 0.0F);
            this.setSyncedSteer(targetSteer);
            this.setBoosting(this.inputBoost && (this.inputForward || this.inputBackward));
        }

        // Sound cue when switching between 4WD land mode and amphibious paddle-boat mode
        if (inWaterNow != this.wasInWaterMode) {
            this.wasInWaterMode = inWaterNow;
            if (this.level().isClientSide) {
                if (inWaterNow) {
                    this.level().playLocalSound(
                            this.getX(), this.getY(), this.getZ(),
                            SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL,
                            0.7F, 1.25F, false
                    );
                    this.level().playLocalSound(
                            this.getX(), this.getY(), this.getZ(),
                            SoundEvents.GENERIC_SPLASH, SoundSource.NEUTRAL,
                            0.85F, 1.0F, false
                    );
                } else {
                    this.level().playLocalSound(
                            this.getX(), this.getY(), this.getZ(),
                            SoundEvents.PISTON_CONTRACT, SoundSource.NEUTRAL,
                            0.65F, 1.15F, false
                    );
                }
            }
        }

        if (this.isControlledByLocalInstance()) {
            this.tickVehiclePhysics(waterSurface, inWaterNow);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.resetFallDistance();
            if (!this.level().isClientSide) {
                this.setSyncedForwardSpeed(this.currentForwardSpeed);
            }
        } else if (!this.level().isClientSide) {
            // Driven by remote player: keep speed synced for animations & effects
            this.currentForwardSpeed = this.getSyncedForwardSpeed();
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }

        this.checkInsideBlocks();

        if (this.level().isClientSide) {
            this.tickClientAnimationsAndEffects(inWaterNow);
        }
    }

    private void tickVehiclePhysics(double waterSurface, boolean inWaterMode) {
        Vec3 vel = this.getDeltaMovement();
        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        float forwardX = -Mth.sin(yawRad);
        float forwardZ = Mth.cos(yawRad);

        // Project existing horizontal velocity onto the car's facing axis for crisp traction
        float projectedSpeed = (float) (vel.x * forwardX + vel.z * forwardZ);
        this.currentForwardSpeed = Mth.lerp(0.35F, this.currentForwardSpeed, projectedSpeed);

        boolean hasDriver = this.getControllingPassenger() != null;
        boolean boosting = hasDriver && this.inputBoost && this.inputForward;

        // Steering
        float steerInput = 0.0F;
        if (hasDriver) {
            if (this.inputLeft) steerInput -= 1.0F;
            if (this.inputRight) steerInput += 1.0F;
        }

        if (inWaterMode) {
            // FAST AMPHIBIOUS PADDLE-BOAT MODE
            float maxFwd = boosting ? WATER_BOOST_SPEED : WATER_MAX_SPEED;
            float accel = boosting ? WATER_BOOST_ACCEL : WATER_ACCEL;

            if (hasDriver && this.inputForward) {
                this.currentForwardSpeed = Math.min(this.currentForwardSpeed + accel, maxFwd);
            } else if (hasDriver && this.inputBackward) {
                this.currentForwardSpeed = Math.max(this.currentForwardSpeed - accel * 0.9F, WATER_MAX_REVERSE);
            } else {
                this.currentForwardSpeed *= 0.94F; // Smooth water glide
                if (Math.abs(this.currentForwardSpeed) < 0.004F) this.currentForwardSpeed = 0.0F;
            }

            // Differential 4-paddle steering works even at zero speed!
            float turnStrength = WATER_TURN_RATE;
            if (this.currentForwardSpeed < -0.05F) {
                turnStrength = -turnStrength * 0.85F;
            }
            this.deltaRotation = Mth.lerp(0.30F, this.deltaRotation, steerInput * turnStrength);
            this.setYRot(this.getYRot() + this.deltaRotation);

            // Recompute facing vector after turn
            float newYawRad = this.getYRot() * Mth.DEG_TO_RAD;
            double vx = -Mth.sin(newYawRad) * this.currentForwardSpeed;
            double vz = Mth.cos(newYawRad) * this.currentForwardSpeed;

            // Smooth hydroplane buoyancy right on top of the water surface
            double targetY = waterSurface - 0.22D;
            double depthDiff = targetY - this.getY();
            double vy = vel.y * 0.72D + Mth.clamp(depthDiff * 0.28D, -0.25D, 0.38D);

            // Assist climbing straight onto a 1-block riverbank when driving into shore
            if (this.horizontalCollision && this.inputForward) {
                vy = Math.max(vy, 0.18D);
            }

            this.setDeltaMovement(vx, vy, vz);
        } else {
            // 4-WHEEL DRIVE OFF-ROAD LAND MODE
            float maxFwd = boosting ? LAND_BOOST_SPEED : LAND_MAX_SPEED;
            float accel = boosting ? LAND_BOOST_ACCEL : LAND_ACCEL;

            if (hasDriver && this.inputForward) {
                this.currentForwardSpeed = Math.min(this.currentForwardSpeed + accel, maxFwd);
            } else if (hasDriver && this.inputBackward) {
                if (this.currentForwardSpeed > 0.04F) {
                    // Strong 4WD brakes
                    this.currentForwardSpeed *= 0.78F;
                } else {
                    this.currentForwardSpeed = Math.max(this.currentForwardSpeed - accel * 0.75F, LAND_MAX_REVERSE);
                }
            } else {
                this.currentForwardSpeed *= this.onGround() ? 0.89F : 0.97F;
                if (Math.abs(this.currentForwardSpeed) < 0.005F) this.currentForwardSpeed = 0.0F;
            }

            // Speed-coupled 4WD steering (allows tight low-speed turning, reverses naturally in reverse)
            float speedFactor = Mth.clamp(Math.abs(this.currentForwardSpeed) / 0.14F, 0.0F, 1.0F);
            float directionSign = this.currentForwardSpeed < -0.02F ? -1.0F : 1.0F;
            float targetTurn = steerInput * LAND_TURN_RATE * speedFactor * directionSign;
            this.deltaRotation = Mth.lerp(0.35F, this.deltaRotation, targetTurn);
            this.setYRot(this.getYRot() + this.deltaRotation);

            // Recompute facing vector after turn
            float newYawRad = this.getYRot() * Mth.DEG_TO_RAD;
            double vx = -Mth.sin(newYawRad) * this.currentForwardSpeed;
            double vz = Mth.cos(newYawRad) * this.currentForwardSpeed;

            // Gravity
            double vy = this.isNoGravity() ? 0.0D : (vel.y - 0.08D);
            if (this.onGround() && vy < 0.0D) {
                vy = -0.04D;
            }

            this.setDeltaMovement(vx, vy, vz);
        }

        // Prevent horizontal wall sticking from keeping phantom momentum
        if (this.horizontalCollision && !inWaterMode) {
            this.currentForwardSpeed *= 0.55F;
        }
    }

    private void tickClientAnimationsAndEffects(boolean localWaterCheck) {
        this.prevTransformProgress = this.transformProgress;
        this.prevWheelSpinAngle = this.wheelSpinAngle;
        this.prevVisualSteer = this.visualSteer;

        boolean waterMode = this.isControlledByLocalInstance() ? localWaterCheck : this.isInWaterMode();
        float targetTransform = waterMode ? 1.0F : 0.0F;
        if (this.transformProgress < targetTransform) {
            this.transformProgress = Math.min(targetTransform, this.transformProgress + 0.12F);
        } else if (this.transformProgress > targetTransform) {
            this.transformProgress = Math.max(targetTransform, this.transformProgress - 0.12F);
        }

        float speed = this.isControlledByLocalInstance() ? this.currentForwardSpeed : this.getSyncedForwardSpeed();
        // Paddles spin briskly when churning water!
        float spinMultiplier = waterMode ? 2.1F : 1.55F;
        this.wheelSpinAngle += speed * spinMultiplier;

        float targetSteer = this.isControlledByLocalInstance()
                ? ((this.inputLeft ? 1.0F : 0.0F) - (this.inputRight ? 1.0F : 0.0F))
                : this.getSyncedSteer();
        // Straighten wheels out when transformed into side paddles
        targetSteer *= (1.0F - this.transformProgress * 0.85F);
        this.visualSteer = Mth.lerp(0.28F, this.visualSteer, targetSteer);

        // Spawn water paddle splashes & wake particles
        if (waterMode && Math.abs(speed) > 0.08F) {
            float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
            double fwdX = -Mth.sin(yawRad);
            double fwdZ = Mth.cos(yawRad);
            double rightX = -fwdZ;
            double rightZ = fwdX;

            double[] wheelForwardOffsets = { 0.72D, -0.72D };
            double[] wheelSideOffsets = { -0.95D, 0.95D };

            int count = (Math.abs(speed) > 0.75F) ? 2 : 1;
            for (int i = 0; i < count; i++) {
                double fOff = wheelForwardOffsets[this.random.nextInt(2)];
                double sOff = wheelSideOffsets[this.random.nextInt(2)];
                double px = this.getX() + fwdX * fOff + rightX * sOff;
                double py = this.getY() + 0.20D;
                double pz = this.getZ() + fwdZ * fOff + rightZ * sOff;

                this.level().addParticle(
                        ParticleTypes.SPLASH,
                        px, py, pz,
                        -fwdX * speed * 0.35D + (this.random.nextDouble() - 0.5D) * 0.15D,
                        0.18D + Math.abs(speed) * 0.25D,
                        -fwdZ * speed * 0.35D + (this.random.nextDouble() - 0.5D) * 0.15D
                );
            }

            // Whitewater wake trail behind the stern
            double wakeX = this.getX() - fwdX * 1.25D + (this.random.nextDouble() - 0.5D) * 0.7D;
            double wakeZ = this.getZ() - fwdZ * 1.25D + (this.random.nextDouble() - 0.5D) * 0.7D;
            this.level().addParticle(ParticleTypes.BUBBLE_POP, wakeX, this.getY() + 0.12D, wakeZ, 0.0D, 0.04D, 0.0D);

            if (this.tickCount % 7 == 0) {
                this.level().playLocalSound(
                        this.getX(), this.getY(), this.getZ(),
                        SoundEvents.BOAT_PADDLE_WATER, SoundSource.NEUTRAL,
                        0.35F, 1.15F + Math.min(Math.abs(speed), 1.0F) * 0.35F, false
                );
            }
        } else if (!waterMode && Math.abs(speed) > 0.25F && this.onGround()) {
            // Exhaust / off-road dust trail on land
            if (this.tickCount % 3 == 0 || this.isBoosting()) {
                float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
                double fwdX = -Mth.sin(yawRad);
                double fwdZ = Mth.cos(yawRad);
                double px = this.getX() - fwdX * 1.15D + (this.random.nextDouble() - 0.5D) * 0.4D;
                double pz = this.getZ() - fwdZ * 1.15D + (this.random.nextDouble() - 0.5D) * 0.4D;
                this.level().addParticle(
                        this.isBoosting() ? ParticleTypes.CLOUD : ParticleTypes.SMOKE,
                        px, this.getY() + 0.25D, pz,
                        -fwdX * 0.08D, 0.04D, -fwdZ * 0.08D
                );
            }
        }
    }

    private double scanWaterSurfaceY() {
        AABB box = this.getBoundingBox();
        int minX = Mth.floor(box.minX + 0.05D);
        int maxX = Mth.ceil(box.maxX - 0.05D);
        int minY = Mth.floor(box.minY - 0.20D);
        int maxY = Mth.ceil(box.maxY + 0.60D);
        int minZ = Mth.floor(box.minZ + 0.05D);
        int maxZ = Mth.ceil(box.maxZ - 0.05D);

        double highestWater = Double.NaN;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < maxX; x++) {
            for (int z = minZ; z < maxZ; z++) {
                for (int y = maxY; y >= minY; y--) {
                    pos.set(x, y, z);
                    FluidState fluid = this.level().getFluidState(pos);
                    if (fluid.is(FluidTags.WATER)) {
                        double surface = y + fluid.getHeight(this.level(), pos);
                        if (Double.isNaN(highestWater) || surface > highestWater) {
                            highestWater = surface;
                        }
                        break;
                    }
                }
            }
        }
        return highestWater;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        super.positionRider(passenger, callback);
        passenger.setYBodyRot(this.getYRot());
        float delta = Mth.wrapDegrees(passenger.getYRot() - this.getYRot());
        float clamped = Mth.clamp(delta, -105.0F, 105.0F);
        passenger.yRotO += clamped - delta;
        passenger.setYRot(passenger.getYRot() + clamped - delta);
        passenger.setYHeadRot(passenger.getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        float yawRad = this.getYRot() * Mth.DEG_TO_RAD;
        double side = (this.getPassengers().indexOf(passenger) == 0) ? 1.5D : -1.5D;
        double dx = Mth.cos(yawRad) * side;
        double dz = Mth.sin(yawRad) * side;
        return new Vec3(this.getX() + dx, this.getY() + 0.5D, this.getZ() + dz);
    }
}
