package com.adonis.spinningtomahawk;

import com.adonis.spinningtomahawk.client.SpinningTomahawkRenderer;
import com.adonis.spinningtomahawk.entity.EnderSpinningTomahawkEntity;
import com.adonis.spinningtomahawk.entity.SpinningTomahawkEntity;
import com.adonis.spinningtomahawk.item.EnderSpinningTomahawkItem;
import com.adonis.spinningtomahawk.network.ModMessages;
import com.adonis.spinningtomahawk.network.packet.EnderRecallC2SPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@Mod(SpinningTomahawkMod.MOD_ID)
public class SpinningTomahawkMod {
    public static final String MOD_ID = "spinning_tomahawk";

    public SpinningTomahawkMod(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_MODE_TABS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        modEventBus.register(ModMessages.class);

        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> {
            event.enqueueWork(() -> {
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.ENDER_SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.BERSERKER_SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.BLAST_SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.MAGNETIC_SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.FROST_SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
                net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.ULTIMATE_SPINNING_TOMAHAWK.get(), new SpinningTomahawkDispenseBehavior());
            });
        });

        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (event.getHand() != InteractionHand.MAIN_HAND) return;
            Player player = event.getEntity();
            if (tryEnderRecall(player)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
                event.registerEntityRenderer(ModEntities.SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
                event.registerEntityRenderer(ModEntities.FROST_SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
                event.registerEntityRenderer(ModEntities.ENDER_SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
                event.registerEntityRenderer(ModEntities.BERSERKER_SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
                event.registerEntityRenderer(ModEntities.MAGNETIC_SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
                event.registerEntityRenderer(ModEntities.BLAST_SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
                event.registerEntityRenderer(ModEntities.ULTIMATE_SPINNING_TOMAHAWK.get(), SpinningTomahawkRenderer::new);
            });
            NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickEmpty event) -> {
                if (event.getHand() != InteractionHand.MAIN_HAND) return;
                PacketDistributor.sendToServer(new EnderRecallC2SPacket());
            });
        }
    }

    public static boolean tryEnderRecall(Player player) {
        if (player.level().isClientSide) return false;

        AABB searchBox = player.getBoundingBox().inflate(25);
        List<EnderSpinningTomahawkEntity> found = player.level().getEntitiesOfClass(EnderSpinningTomahawkEntity.class, searchBox,
                axe -> axe.isAlive()
                        && axe.getOwner().isPresent()
                        && axe.getOwner().get().equals(player.getUUID()));

        if (!found.isEmpty()) {
            EnderSpinningTomahawkEntity axe = found.get(0);
            Vec3 pos = axe.position();

            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 64, 0.25, 0.5, 0.25, 1.0);
                serverLevel.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 0.5, pos.z, 64, 0.25, 0.5, 0.25, 1.0);
            }

            player.teleportTo(pos.x, pos.y, pos.z);
            player.fallDistance = 0.0f;

            ItemStack axeStack = axe.getStack();
            if (!axeStack.isEmpty() && axeStack.isDamageableItem()) {
                axeStack.setDamageValue(axeStack.getDamageValue() + 1);
                if (axeStack.getDamageValue() >= axeStack.getMaxDamage()) {
                    axeStack.shrink(1);
                }
            }
            axe.returnItemToOwner();
            axe.setCaught(true);
            axe.discard();
            return true;
        }
        return false;
    }
}
