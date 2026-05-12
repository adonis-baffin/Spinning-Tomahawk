package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.entity.BerserkerSpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BerserkerSpinningTomahawkItem extends SpinningTomahawkItem {

    public BerserkerSpinningTomahawkItem(Properties properties) {
        super(properties, 12.0f, -3.2f);
    }

    @Override
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        BerserkerSpinningTomahawkEntity axe = new BerserkerSpinningTomahawkEntity(ModEntities.BERSERKER_SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }

    @Override
    protected String getTooltipKey() {
        return "item.spinning_tomahawk.berserker_spinning_tomahawk.tooltip";
    }
}
