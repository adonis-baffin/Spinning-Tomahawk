package com.adonis.spinningtomahawk;

import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.Vec3;

public class SpinningTomahawkDispenseBehavior extends DefaultDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        Level level = source.level();
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        BlockPos spawnPos = source.pos().relative(direction);
        SpinningTomahawkEntity axe = createAxe(stack, level);
        if (axe == null) return stack;
        axe.setPos(spawnPos.getX() + 0.5, spawnPos.getY() + 0.5, spawnPos.getZ() + 0.5);
        axe.setYRot(direction.toYRot());
        axe.setXRot(direction == Direction.UP ? -90 : direction == Direction.DOWN ? 90 : 0);
        Vec3 motion = Vec3.atLowerCornerOf(direction.getNormal()).scale(1.5);
        axe.setDeltaMovement(motion);
        if (source.blockEntity() instanceof DispenserBlockEntity dispenser) {
            axe.setDispenserPos(source.pos());
            for (int i = 0; i < dispenser.getContainerSize(); i++) {
                ItemStack slotStack = dispenser.getItem(i);
                if (slotStack == stack || ItemStack.isSameItemSameComponents(slotStack, stack)) {
                    axe.setDispenserSlot(i);
                    break;
                }
            }
        }
        level.addFreshEntity(axe);
        stack.shrink(1);
        return stack;
    }
    private SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        if (stack.getItem() instanceof com.adonis.spinningtomahawk.item.SpinningTomahawkItem item) {
            return item.createAxe(stack, level);
        }
        return null;
    }
}
