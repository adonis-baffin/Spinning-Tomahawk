package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.entity.EnderSpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class EnderSpinningTomahawkItem extends SpinningTomahawkItem {

    public EnderSpinningTomahawkItem(Properties properties) {
        super(properties, 3.0f, -3.2f);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                AABB searchBox = player.getBoundingBox().inflate(25);
                List<EnderSpinningTomahawkEntity> found = level.getEntitiesOfClass(EnderSpinningTomahawkEntity.class, searchBox,
                        axe -> axe.isAlive() && axe.getOwner().isPresent() && axe.getOwner().get().equals(player.getUUID()));

                if (!found.isEmpty()) {
                    EnderSpinningTomahawkEntity nearest = found.get(0);
                    double nearestDist = nearest.distanceToSqr(player);
                    for (int i = 1; i < found.size(); i++) {
                        double dist = found.get(i).distanceToSqr(player);
                        if (dist < nearestDist) {
                            nearestDist = dist;
                            nearest = found.get(i);
                        }
                    }

                    Vec3 pos = nearest.position();
                    player.teleportTo(pos.x, pos.y, pos.z);
                    player.fallDistance = 0.0f;

                    ItemStack axeStack = nearest.getStack();
                    if (!axeStack.isEmpty() && axeStack.isDamageableItem()) {
                        axeStack.setDamageValue(axeStack.getDamageValue() + 1);
                        if (axeStack.getDamageValue() >= axeStack.getMaxDamage()) {
                            axeStack.shrink(1);
                        }
                    }
                    nearest.returnItemToOwner();
                    nearest.setCaught(true);
                    nearest.discard();
                    return InteractionResultHolder.success(stack);
                }
            }

            SpinningTomahawkEntity axe = createAxe(stack, level);
            axe.setYRot(player.getYRot());
            axe.setXRot(player.getXRot());
            Vec3 look = player.getLookAngle();
            axe.setDeltaMovement(look.scale(1.5));
            double y = player.getEyeY() - 0.2;
            axe.setPos(player.getX(), y, player.getZ());
            axe.setOwner(player);
            axe.setThrownHand(hand);
            level.addFreshEntity(axe);

            int countBefore = stack.getCount();
            stack.shrink(1);
            player.setItemInHand(hand, stack.isEmpty() ? ItemStack.EMPTY : stack);

            if (player.getAbilities().instabuild && countBefore > 0) {
                int countAfter = stack.getCount();
                level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 1, () -> {
                    ItemStack current = player.getItemInHand(hand);
                    if (current.is(this) && current.getCount() == countBefore) {
                        current.setCount(countAfter);
                        if (current.isEmpty()) {
                            player.setItemInHand(hand, ItemStack.EMPTY);
                        }
                    }
                }));
            }
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        EnderSpinningTomahawkEntity axe = new EnderSpinningTomahawkEntity(ModEntities.ENDER_SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }

    @Override
    protected String getTooltipKey() {
        return "item.spinning_tomahawk.ender_spinning_tomahawk.tooltip";
    }
}
