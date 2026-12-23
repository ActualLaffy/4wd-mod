package com.amphibicar.item;

import com.amphibicar.entity.AmphibiousCarEntity;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

public class AmphibiousCarItem extends Item {
    private static final Predicate<Entity> ENTITY_PREDICATE =
            EntitySelector.NO_SPECTATORS.and(Entity::isPickable);

    public AmphibiousCarItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hitResult.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.pass(stack);
        }

        Vec3 viewVec = player.getViewVector(1.0F);
        List<Entity> colliding = level.getEntities(
                player,
                player.getBoundingBox().expandTowards(viewVec.scale(5.0D)).inflate(1.0D),
                ENTITY_PREDICATE
        );
        if (!colliding.isEmpty()) {
            Vec3 eyePos = player.getEyePosition();
            for (Entity entity : colliding) {
                AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
                if (box.contains(eyePos)) {
                    return InteractionResultHolder.pass(stack);
                }
            }
        }

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            Vec3 loc = hitResult.getLocation();
            AmphibiousCarEntity car = new AmphibiousCarEntity(level, loc.x, loc.y + 0.1D, loc.z);
            car.setYRot(player.getYRot());

            if (!level.noCollision(car, car.getBoundingBox())) {
                return InteractionResultHolder.fail(stack);
            }

            if (!level.isClientSide) {
                level.addFreshEntity(car);
                level.gameEvent(player, GameEvent.ENTITY_PLACE, loc);
                stack.consume(1, player);
            }

            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return InteractionResultHolder.pass(stack);
    }
}
