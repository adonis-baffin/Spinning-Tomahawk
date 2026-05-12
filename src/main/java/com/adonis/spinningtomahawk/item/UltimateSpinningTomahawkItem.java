package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.UltimateSpinningTomahawkEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class UltimateSpinningTomahawkItem extends SpinningTomahawkItem {
    public UltimateSpinningTomahawkItem(Properties properties) {
        super(properties, 23.0f, -3.2f);
    }

    @Override
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        UltimateSpinningTomahawkEntity axe = new UltimateSpinningTomahawkEntity(ModEntities.ULTIMATE_SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }

    @Override
    protected String getTooltipKey() {
        return "item.spinning_tomahawk.ultimate_spinning_tomahawk.tooltip";
    }
}
