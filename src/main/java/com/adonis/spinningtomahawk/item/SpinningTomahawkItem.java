package com.adonis.spinningtomahawk.item;

import com.adonis.spinningtomahawk.ModEntities;
import com.adonis.spinningtomahawk.SpinningTomahawkMod;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.List;
import java.util.Optional;

public class SpinningTomahawkItem extends Item {
    public static final Tier TIER = new Tier() {
        @Override
        public int getUses() {
            return 500;
        }
        @Override
        public float getSpeed() {
            return 7.0F;
        }
        @Override
        public float getAttackDamageBonus() {
            return 4.0F;
        }
        @Override
        public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
            return BlockTags.INCORRECT_FOR_IRON_TOOL;
        }
        @Override
        public int getEnchantmentValue() {
            return 15;
        }
        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }
    };
    private final float attackDamage;
    private final float attackSpeed;
    public SpinningTomahawkItem(Properties properties) {
        this(properties, 10.0f, -3.2f);
    }
    protected SpinningTomahawkItem(Properties properties, float attackDamage, float attackSpeed) {
        super(properties);
        this.attackDamage = attackDamage;
        this.attackSpeed = attackSpeed;
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                        ResourceLocation.fromNamespaceAndPath(SpinningTomahawkMod.MOD_ID, "base_attack_damage"),
                        attackDamage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(
                        ResourceLocation.fromNamespaceAndPath(SpinningTomahawkMod.MOD_ID, "base_attack_speed"),
                        attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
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
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(pos);
        Optional<BlockState> strip = Optional.ofNullable(state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, false));
        Optional<BlockState> scrape = strip.isPresent() ? Optional.empty() : Optional.ofNullable(state.getToolModifiedState(context, ItemAbilities.AXE_SCRAPE, false));
        Optional<BlockState> waxOff = strip.isPresent() || scrape.isPresent() ? Optional.empty() : Optional.ofNullable(state.getToolModifiedState(context, ItemAbilities.AXE_WAX_OFF, false));
        ItemStack stack = context.getItemInHand();
        Optional<BlockState> result = Optional.empty();
        if (strip.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            result = strip;
        } else if (scrape.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            result = scrape;
        } else if (waxOff.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
            result = waxOff;
        }
        if (result.isPresent()) {
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            }
            level.setBlock(pos, result.get(), 11);
            if (player != null) {
                EquipmentSlot slot = context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, slot);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            EquipmentSlot slot = entity.getMainHandItem() == stack ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, entity, slot);
        }
        return true;
    }
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        EquipmentSlot slot = attacker.getMainHandItem() == stack ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(1, attacker, slot);
        return true;
    }
    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_AXE);
    }
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_AXE) ? TIER.getSpeed() : 1.0F;
    }
    @Override
    public int getEnchantmentValue() {
        return TIER.getEnchantmentValue();
    }
    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return TIER.getRepairIngredient().test(repair);
    }
    @Override
    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return true;
    }
    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        return ItemAbilities.DEFAULT_AXE_ACTIONS.contains(itemAbility);
    }
    public SpinningTomahawkEntity createAxe(ItemStack stack, Level level) {
        SpinningTomahawkEntity axe = new SpinningTomahawkEntity(ModEntities.SPINNING_TOMAHAWK.get(), level);
        axe.setStack(stack);
        return axe;
    }
    public float getAttackDamage() {
        return attackDamage;
    }
    public float getAttackSpeed() {
        return attackSpeed;
    }
    public Tier getTier() {
        return TIER;
    }

    private static final int TOOLTIP_PRIMARY = 0xA8D8FF;
    private static final int TOOLTIP_HIGHLIGHT = 0x4AA8FF;

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (Screen.hasShiftDown()) {
            String tooltipKey = getTooltipKey();
            if (tooltipKey != null) {
                tooltipComponents.addAll(formatTooltipLine(tooltipKey, TOOLTIP_PRIMARY, TOOLTIP_HIGHLIGHT));
            }
        } else {
            tooltipComponents.addAll(formatTooltipLine("tooltip.spinning_tomahawk.hold_for_description",
                    ChatFormatting.DARK_GRAY.getColor(), ChatFormatting.GRAY.getColor()));
        }
    }

    protected String getTooltipKey() {
        return "item.spinning_tomahawk.spinning_tomahawk.tooltip";
    }

    private static List<Component> formatTooltipLine(String translationKey, int primaryColor, int highlightColor) {
        String raw = Component.translatable(translationKey).getString();
        String[] parts = raw.split("_", -1);
        MutableComponent line = Component.empty();
        boolean highlighted = false;
        for (String part : parts) {
            line.append(Component.literal(part)
                    .withStyle(Style.EMPTY.withColor(highlighted ? highlightColor : primaryColor)));
            highlighted = !highlighted;
        }
        return List.of(line);
    }
}
