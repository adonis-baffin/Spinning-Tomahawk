package com.adonis.spinningtomahawk;

import com.adonis.spinningtomahawk.item.SpinningTomahawkItem;
import com.adonis.spinningtomahawk.item.EnderSpinningTomahawkItem;
import com.adonis.spinningtomahawk.item.BerserkerSpinningTomahawkItem;
import com.adonis.spinningtomahawk.item.BlastSpinningTomahawkItem;
import com.adonis.spinningtomahawk.item.FrostSpinningTomahawkItem;
import com.adonis.spinningtomahawk.item.MagneticSpinningTomahawkItem;
import com.adonis.spinningtomahawk.item.UltimateSpinningTomahawkItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(SpinningTomahawkMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SpinningTomahawkMod.MOD_ID);

    public static final DeferredHolder<Item, Item> SPINNING_TOMAHAWK = ITEMS.register("spinning_tomahawk",
            () -> new SpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<Item, Item> ENDER_SPINNING_TOMAHAWK = ITEMS.register("ender_spinning_tomahawk",
            () -> new EnderSpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<Item, Item> BERSERKER_SPINNING_TOMAHAWK = ITEMS.register("berserker_spinning_tomahawk",
            () -> new BerserkerSpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<Item, Item> BLAST_SPINNING_TOMAHAWK = ITEMS.register("blast_spinning_tomahawk",
            () -> new BlastSpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<Item, Item> MAGNETIC_SPINNING_TOMAHAWK = ITEMS.register("magnetic_spinning_tomahawk",
            () -> new MagneticSpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<Item, Item> FROST_SPINNING_TOMAHAWK = ITEMS.register("frost_spinning_tomahawk",
            () -> new FrostSpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<Item, Item> ULTIMATE_SPINNING_TOMAHAWK = ITEMS.register("ultimate_spinning_tomahawk",
            () -> new UltimateSpinningTomahawkItem(new Item.Properties().stacksTo(1).durability(500)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPINNING_TOMAHAWK_TAB = CREATIVE_MODE_TABS.register("spinning_tomahawk_tab",
            () -> CreativeModeTab.builder()
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup.spinning_tomahawk"))
                    .icon(() -> new net.minecraft.world.item.ItemStack(SPINNING_TOMAHAWK.get()))
                    .displayItems((params, output) -> {
                        // === RELEASED IN v1.0 ===
                        output.accept(SPINNING_TOMAHAWK.get());
                        output.accept(ENDER_SPINNING_TOMAHAWK.get());
                        output.accept(BERSERKER_SPINNING_TOMAHAWK.get());

                        // === RESTORED ===
                        output.accept(BLAST_SPINNING_TOMAHAWK.get());
                        output.accept(MAGNETIC_SPINNING_TOMAHAWK.get());
                        output.accept(FROST_SPINNING_TOMAHAWK.get());
                        output.accept(ULTIMATE_SPINNING_TOMAHAWK.get());
                    })
                    .build());
}
