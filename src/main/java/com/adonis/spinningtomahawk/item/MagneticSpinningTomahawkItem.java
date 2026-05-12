package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.entity.MagneticSpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class MagneticSpinningTomahawkItem extends SpinningTomahawkItem {

    public MagneticSpinningTomahawkItem(Properties properties) {
        super(properties, 10.0f, -3.2f);
    }

    @Override
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        MagneticSpinningTomahawkEntity axe = new MagneticSpinningTomahawkEntity(ModEntities.MAGNETIC_SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }

    @Override
    protected String getTooltipKey() {
        return "item.spinning_tomahawk.magnetic_spinning_tomahawk.tooltip";
    }
}
