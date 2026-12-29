package dev.anvilcraft.rg.survival.event.listener;

import dev.anvilcraft.rg.survival.SurvivalPlusPlus;
import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure-NeoForge event handlers for Creative & Movement QoL rules:
 * {@code creativeFlySpeed}, {@code creativeNoItemCooldown}, {@code creativeOpenContainerForcibly},
 * {@code safeFlight}, {@code fasterMovement}, {@code maxPlayerBlockInteractionRange},
 * and {@code maxPlayerEntityInteractionRange}.
 */
@EventBusSubscriber(modid = SurvivalPlusPlus.MOD_ID)
public class CreativeAndMovementListener {
    private static final Identifier FASTER_MOVEMENT_ID = Identifier.fromNamespaceAndPath(SurvivalPlusPlus.MOD_ID, "faster_movement");
    private static final Identifier BLOCK_RANGE_ID = Identifier.fromNamespaceAndPath(SurvivalPlusPlus.MOD_ID, "block_interaction_range");
    private static final Identifier ENTITY_RANGE_ID = Identifier.fromNamespaceAndPath(SurvivalPlusPlus.MOD_ID, "entity_interaction_range");
    private static final float VANILLA_FLY_SPEED = 0.05F;
    private static final Set<UUID> MODIFIED_FLY_SPEED_PLAYERS = ConcurrentHashMap.newKeySet();

    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, Optional<MenuProvider>> CHEST_MENU_COMBINER =
        new DoubleBlockCombiner.Combiner<>() {
            @Override
            public @NotNull Optional<MenuProvider> acceptDouble(@NotNull ChestBlockEntity first, @NotNull ChestBlockEntity second) {
                final Container container = new CompoundContainer(first, second);
                return Optional.of(new MenuProvider() {
                    @Override
                    public @Nullable AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
                        if (first.canOpen(player) && second.canOpen(player)) {
                            first.unpackLootTable(inventory.player);
                            second.unpackLootTable(inventory.player);
                            return ChestMenu.sixRows(id, inventory, container);
                        }
                        return null;
                    }

                    @Override
                    public @NotNull Component getDisplayName() {
                        if (first.hasCustomName()) {
                            return first.getDisplayName();
                        }
                        return second.hasCustomName() ? second.getDisplayName() : Component.translatable("container.chestDouble");
                    }
                });
            }

            @Override
            public @NotNull Optional<MenuProvider> acceptSingle(@NotNull ChestBlockEntity single) {
                return Optional.of(single);
            }

            @Override
            public @NotNull Optional<MenuProvider> acceptNone() {
                return Optional.empty();
            }
        };

    @SubscribeEvent
    public static void onGameModeChange(@NotNull PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer
            && event.getCurrentGameMode() == GameType.CREATIVE
            && event.getNewGameMode() != GameType.CREATIVE) {
            MODIFIED_FLY_SPEED_PLAYERS.remove(serverPlayer.getUUID());
            if (Math.abs(serverPlayer.getAbilities().getFlyingSpeed() - VANILLA_FLY_SPEED) > 1.0E-5F) {
                serverPlayer.getAbilities().setFlyingSpeed(VANILLA_FLY_SPEED);
                serverPlayer.onUpdateAbilities();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(@NotNull PlayerEvent.PlayerLoggedOutEvent event) {
        MODIFIED_FLY_SPEED_PLAYERS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTickPost(@NotNull PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // creativeFlySpeed
        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.isCreative()) {
                float targetSpeed = (float) (VANILLA_FLY_SPEED * SurvivalPlusPlusServerRules.creativeFlySpeed);
                if (Math.abs(SurvivalPlusPlusServerRules.creativeFlySpeed - 1.0) > 1.0E-5) {
                    MODIFIED_FLY_SPEED_PLAYERS.add(serverPlayer.getUUID());
                } else {
                    MODIFIED_FLY_SPEED_PLAYERS.remove(serverPlayer.getUUID());
                }
                if (Math.abs(serverPlayer.getAbilities().getFlyingSpeed() - targetSpeed) > 1.0E-5F) {
                    serverPlayer.getAbilities().setFlyingSpeed(targetSpeed);
                    serverPlayer.onUpdateAbilities();
                }
            } else if (MODIFIED_FLY_SPEED_PLAYERS.remove(serverPlayer.getUUID())) {
                if (Math.abs(serverPlayer.getAbilities().getFlyingSpeed() - VANILLA_FLY_SPEED) > 1.0E-5F) {
                    serverPlayer.getAbilities().setFlyingSpeed(VANILLA_FLY_SPEED);
                    serverPlayer.onUpdateAbilities();
                }
            }
        }

        // creativeNoItemCooldown
        if (SurvivalPlusPlusServerRules.creativeNoItemCooldown && player.isCreative()) {
            clearCooldown(player, player.getMainHandItem());
            clearCooldown(player, player.getOffhandItem());
        }

        // fasterMovement
        syncModifier(
            player.getAttribute(Attributes.MOVEMENT_SPEED),
            FASTER_MOVEMENT_ID,
            SurvivalPlusPlusServerRules.fasterMovement - 1.0,
            Math.abs(SurvivalPlusPlusServerRules.fasterMovement - 1.0) > 1.0E-5,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        );

        // maxPlayerBlockInteractionRange
        double blockRange = SurvivalPlusPlusServerRules.maxPlayerBlockInteractionRange;
        AttributeInstance blockAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        syncModifier(
            blockAttr,
            BLOCK_RANGE_ID,
            blockAttr != null ? blockRange - blockAttr.getBaseValue() : 0.0,
            blockRange >= 0.0,
            AttributeModifier.Operation.ADD_VALUE
        );

        // maxPlayerEntityInteractionRange
        double entityRange = SurvivalPlusPlusServerRules.maxPlayerEntityInteractionRange;
        AttributeInstance entityAttr = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        syncModifier(
            entityAttr,
            ENTITY_RANGE_ID,
            entityAttr != null ? entityRange - entityAttr.getBaseValue() : 0.0,
            entityRange >= 0.0,
            AttributeModifier.Operation.ADD_VALUE
        );
    }

    @SubscribeEvent
    public static void onRightClickItem(@NotNull PlayerInteractEvent.RightClickItem event) {
        if (SurvivalPlusPlusServerRules.creativeNoItemCooldown && event.getEntity().isCreative()) {
            clearCooldown(event.getEntity(), event.getItemStack());
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(@NotNull PlayerInteractEvent.RightClickBlock event) {
        if (!SurvivalPlusPlusServerRules.creativeOpenContainerForcibly) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        if (level.isClientSide() || !player.isCreative() || player.isSecondaryUseActive()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock chestBlock) {
            boolean blocked = ChestBlock.isChestBlockedAt(level, pos);
            if (!blocked && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
                BlockPos otherPos = pos.relative(ChestBlock.getConnectedDirection(state));
                blocked = ChestBlock.isChestBlockedAt(level, otherPos);
            }
            if (!blocked) {
                return;
            }
            Optional<MenuProvider> provider = chestBlock.combine(state, level, pos, true).apply(CHEST_MENU_COMBINER);
            if (provider.isPresent()) {
                player.openMenu(provider.get());
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        } else if (state.getBlock() instanceof ShulkerBoxBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof ShulkerBoxBlockEntity shulkerBe) {
                if (shulkerBe.getAnimationStatus() != ShulkerBoxBlockEntity.AnimationStatus.CLOSED) {
                    return;
                }
                AABB lidOpenBox = Shulker.getProgressDeltaAabb(
                    1.0F,
                    state.getValue(ShulkerBoxBlock.FACING),
                    0.0F,
                    0.5F,
                    Vec3.atBottomCenterOf(pos)
                ).deflate(1.0E-6);
                if (level.noCollision(lidOpenBox)) {
                    return;
                }
                player.openMenu(shulkerBe);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        } else if (state.getBlock() instanceof EnderChestBlock) {
            BlockPos above = pos.above();
            if (!level.getBlockState(above).isRedstoneConductor(level, above)) {
                return;
            }
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof EnderChestBlockEntity enderChestBe) {
                var enderChest = player.getEnderChestInventory();
                enderChest.setActiveChest(enderChestBe);
                player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> SurvivalPlusPlusServerRules.largeEnderChest
                        ? ChestMenu.sixRows(id, inv, enderChest)
                        : ChestMenu.threeRows(id, inv, enderChest),
                    Component.translatable("container.enderchest")
                ));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(@NotNull LivingIncomingDamageEvent event) {
        if (!SurvivalPlusPlusServerRules.safeFlight) {
            return;
        }
        if (event.getEntity() instanceof Player && event.getSource().is(DamageTypes.FLY_INTO_WALL)) {
            event.setCanceled(true);
        }
    }

    private static void clearCooldown(Player player, ItemStack stack) {
        if (!stack.isEmpty() && player.getCooldowns().isOnCooldown(stack)) {
            player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(stack));
        }
    }

    private static void syncModifier(
        AttributeInstance instance,
        Identifier id,
        double amount,
        boolean enabled,
        AttributeModifier.Operation operation
    ) {
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(id);
        if (!enabled) {
            if (existing != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (existing == null || Math.abs(existing.amount() - amount) > 1.0E-5 || existing.operation() != operation) {
            instance.removeModifier(id);
            instance.addTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
