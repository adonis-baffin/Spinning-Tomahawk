package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.entity.FrostSpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class FrostSpinningTomahawkItem extends SpinningTomahawkItem {
    public FrostSpinningTomahawkItem(Properties properties) {
        super(properties);
    }

    @Override
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        FrostSpinningTomahawkEntity axe = new FrostSpinningTomahawkEntity(ModEntities.FROST_SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }

    @Override
    protected String getTooltipKey() {
        return "item.spinning_tomahawk.frost_spinning_tomahawk.tooltip";
    }
}
