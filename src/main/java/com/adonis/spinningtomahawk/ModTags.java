package com.adonis.spinningtomahawk;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static class Blocks {
        public static final TagKey<Block> TOMAHAWK_PASS_THROUGH = create("tomahawk_pass_through");

        private static TagKey<Block> create(String path) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(SpinningTomahawkMod.MOD_ID, path));
        }
    }
}
