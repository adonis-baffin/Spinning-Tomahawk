package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.entity.BlastSpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BlastSpinningTomahawkItem extends SpinningTomahawkItem {
    public BlastSpinningTomahawkItem(Properties properties) {
        super(properties);
    }

    @Override
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        BlastSpinningTomahawkEntity axe = new BlastSpinningTomahawkEntity(ModEntities.BLAST_SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }

    @Override
    protected String getTooltipKey() {
        return "item.spinning_tomahawk.blast_spinning_tomahawk.tooltip";
    }
}
