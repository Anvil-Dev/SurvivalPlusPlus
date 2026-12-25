package dev.anvilcraft.rg.survival.event.listener;

import dev.anvilcraft.rg.survival.SurvivalPlusPlus;
import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Pure-NeoForge event handlers for Farmland, World & Renewable rules:
 * {@code farmlandTrampledDisabled}, {@code renewableSponges}, {@code renewableCoral},
 * {@code renewableBlackstone}, {@code renewableDeepslate}, {@code renewableIce},
 * {@code renewableSand}, {@code renewableNetherrack}, {@code renewableEndstone},
 * {@code renewableWitherSkeletons}, {@code renewableDragonEgg}, {@code renewableDragonHead},
 * {@code renewableElytra}, {@code renewableNetheriteScrap}, {@code betterBonemeal},
 * {@code blazeMeal}, and {@code chickenShearing}.
 */
@EventBusSubscriber(modid = SurvivalPlusPlus.MOD_ID)
public class WorldAndRenewableListener {
    private static final Block[] CORAL_BLOCKS = {
        Blocks.TUBE_CORAL_BLOCK,
        Blocks.BRAIN_CORAL_BLOCK,
        Blocks.BUBBLE_CORAL_BLOCK,
        Blocks.FIRE_CORAL_BLOCK,
        Blocks.HORN_CORAL_BLOCK
    };

    @SubscribeEvent
    public static void onFarmlandTrample(@NotNull BlockEvent.FarmlandTrampleEvent event) {
        if (SurvivalPlusPlusServerRules.farmlandTrampledDisabled) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityStruckByLightning(@NotNull EntityStruckByLightningEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        // renewableSponges: Guardian -> ElderGuardian
        if (SurvivalPlusPlusServerRules.renewableSponges
            && event.getEntity() instanceof Guardian guardian
            && !(guardian instanceof ElderGuardian)) {
            ElderGuardian elder = EntityTypes.ELDER_GUARDIAN.create(level, EntitySpawnReason.CONVERSION);
            if (elder != null) {
                elder.snapTo(guardian.getX(), guardian.getY(), guardian.getZ(), guardian.getYRot(), guardian.getXRot());
                if (guardian.hasCustomName()) {
                    elder.setCustomName(guardian.getCustomName());
                }
                guardian.discard();
                level.addFreshEntity(elder);
                event.setCanceled(true);
                return;
            }
        }
        // renewableWitherSkeletons: Skeleton -> WitherSkeleton
        if (SurvivalPlusPlusServerRules.renewableWitherSkeletons
            && event.getEntity() instanceof Skeleton skeleton) {
            WitherSkeleton wither = EntityTypes.WITHER_SKELETON.create(level, EntitySpawnReason.CONVERSION);
            if (wither != null) {
                wither.snapTo(skeleton.getX(), skeleton.getY(), skeleton.getZ(), skeleton.getYRot(), skeleton.getXRot());
                if (skeleton.hasCustomName()) {
                    wither.setCustomName(skeleton.getCustomName());
                }
                skeleton.discard();
                level.addFreshEntity(wither);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onFluidPlaceBlock(@NotNull BlockEvent.FluidPlaceBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockState newState = event.getNewState();
        BlockPos pos = event.getPos();

        // renewableBlackstone: basalt or cobblestone fluid generation in Nether -> blackstone
        if (SurvivalPlusPlusServerRules.renewableBlackstone
            && level.dimension() == Level.NETHER
            && (newState.is(Blocks.BASALT) || newState.is(Blocks.COBBLESTONE))) {
            event.setNewState(Blocks.BLACKSTONE.defaultBlockState());
            return;
        }
        // renewableEndstone: cobblestone/stone fluid generation in End -> end stone
        if (SurvivalPlusPlusServerRules.renewableEndstone
            && level.dimension() == Level.END
            && (newState.is(Blocks.COBBLESTONE) || newState.is(Blocks.STONE))) {
            event.setNewState(Blocks.END_STONE.defaultBlockState());
            return;
        }
        // renewableDeepslate: cobblestone/stone fluid generation below Y=0 -> deepslate
        if (SurvivalPlusPlusServerRules.renewableDeepslate && pos.getY() < 0) {
            if (newState.is(Blocks.COBBLESTONE)) {
                event.setNewState(Blocks.COBBLED_DEEPSLATE.defaultBlockState());
            } else if (newState.is(Blocks.STONE)) {
                event.setNewState(Blocks.DEEPSLATE.defaultBlockState());
            }
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(@NotNull EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getEntity() instanceof FallingBlockEntity falling)) {
            return;
        }
        if (!falling.getBlockState().is(BlockTags.ANVIL)) {
            return;
        }
        BlockPos below = falling.blockPosition().below();
        BlockState belowState = level.getBlockState(below);

        // renewableSand: falling anvil crushes cobblestone -> sand
        if (SurvivalPlusPlusServerRules.renewableSand && belowState.is(Blocks.COBBLESTONE)) {
            level.setBlock(below, Blocks.SAND.defaultBlockState(), 3);
        }
        // renewableIce: falling anvil crushes ice -> packed ice -> blue ice
        if (SurvivalPlusPlusServerRules.renewableIce) {
            if (belowState.is(Blocks.ICE)) {
                level.setBlock(below, Blocks.PACKED_ICE.defaultBlockState(), 3);
            } else if (belowState.is(Blocks.PACKED_ICE)) {
                level.setBlock(below, Blocks.BLUE_ICE.defaultBlockState(), 3);
            }
        }
    }

    @SubscribeEvent
    public static void onBonemeal(@NotNull BonemealEvent event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getState();

        // renewableCoral: bonemeal underwater coral/calcite grows coral cluster
        if (SurvivalPlusPlusServerRules.renewableCoral
            && (state.is(BlockTags.CORAL_BLOCKS) || state.is(Blocks.CALCITE))
            && level.getBlockState(pos.above()).is(Blocks.WATER)) {
            if (level instanceof ServerLevel serverLevel) {
                RandomSource rand = serverLevel.getRandom();
                Block coral = state.is(BlockTags.CORAL_BLOCKS)
                    ? state.getBlock()
                    : CORAL_BLOCKS[rand.nextInt(CORAL_BLOCKS.length)];
                for (int i = 0; i < 4; i++) {
                    BlockPos target = pos.offset(rand.nextInt(3) - 1, rand.nextInt(2) + 1, rand.nextInt(3) - 1);
                    if (serverLevel.getBlockState(target).is(Blocks.WATER)) {
                        serverLevel.setBlock(target, coral.defaultBlockState(), 3);
                    }
                }
            }
            event.setSuccessful(true);
            return;
        }

        // betterBonemeal: sugarcane, cactus, lily pad, nether wart
        if (SurvivalPlusPlusServerRules.betterBonemeal) {
            if (state.is(Blocks.SUGAR_CANE) || state.is(Blocks.CACTUS)) {
                BlockPos top = pos;
                while (level.getBlockState(top.above()).is(state.getBlock())) {
                    top = top.above();
                }
                if (level.getBlockState(top.above()).isAir()) {
                    if (!level.isClientSide()) {
                        level.setBlock(top.above(), state.getBlock().defaultBlockState(), 3);
                    }
                    event.setSuccessful(true);
                }
            } else if (state.is(Blocks.LILY_PAD)) {
                if (!level.isClientSide()) {
                    Block.popResource(level, pos, new ItemStack(Items.LILY_PAD));
                }
                event.setSuccessful(true);
            } else if (state.is(Blocks.NETHER_WART)) {
                int age = state.getValue(NetherWartBlock.AGE);
                if (age < NetherWartBlock.MAX_AGE) {
                    if (!level.isClientSide()) {
                        level.setBlock(pos, state.setValue(NetherWartBlock.AGE, age + 1), 2);
                    }
                    event.setSuccessful(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(@NotNull PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();

        // blazeMeal: blaze powder grows nether wart
        if (SurvivalPlusPlusServerRules.blazeMeal && stack.is(Items.BLAZE_POWDER) && state.is(Blocks.NETHER_WART)) {
            int age = state.getValue(NetherWartBlock.AGE);
            if (age < NetherWartBlock.MAX_AGE) {
                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(NetherWartBlock.AGE, age + 1), 2);
                    level.levelEvent(1505, pos, 0);
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }
        }

        // renewableNetherrack: fire charge converts cobblestone to netherrack
        if (SurvivalPlusPlusServerRules.renewableNetherrack && stack.is(Items.FIRE_CHARGE) && state.is(Blocks.COBBLESTONE)) {
            if (!level.isClientSide()) {
                level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), 3);
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(@NotNull ProjectileImpactEvent event) {
        if (!SurvivalPlusPlusServerRules.renewableNetherrack) {
            return;
        }
        if (event.getEntity() instanceof SmallFireball fireball
            && fireball.level() instanceof ServerLevel level
            && event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
            BlockPos pos = ((BlockHitResult) event.getRayTraceResult()).getBlockPos();
            if (level.getBlockState(pos).is(Blocks.COBBLESTONE)) {
                level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), 3);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(@NotNull PlayerInteractEvent.EntityInteract event) {
        if (!SurvivalPlusPlusServerRules.chickenShearing) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!(stack.is(Items.SHEARS) || stack.is(Tags.Items.TOOLS_SHEAR))) {
            return;
        }
        if (event.getTarget() instanceof Chicken chicken && !chicken.isBaby() && chicken.isAlive()) {
            Player player = event.getEntity();
            if (player.level() instanceof ServerLevel serverLevel) {
                chicken.hurtServer(serverLevel, serverLevel.damageSources().generic(), 1.0F);
                chicken.spawnAtLocation(serverLevel, Items.FEATHER);
                serverLevel.playSound(null, chicken.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1.0F, 1.0F);
                stack.hurtAndBreak(1, player, event.getHand().asEquipmentSlot());
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(@NotNull LivingDeathEvent event) {
        if (!SurvivalPlusPlusServerRules.renewableDragonEgg) {
            return;
        }
        if (event.getEntity() instanceof EnderDragon dragon && dragon.level() instanceof ServerLevel level && level.dimension() == Level.END) {
            BlockPos eggPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO);
            if (level.getBlockState(eggPos).isAir()) {
                level.setBlockAndUpdate(eggPos, Blocks.DRAGON_EGG.defaultBlockState());
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(@NotNull LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        // renewableSand: Husks drop sand
        if (SurvivalPlusPlusServerRules.renewableSand && entity instanceof Husk) {
            addDrop(event, level, entity, new ItemStack(Items.SAND, 1 + level.getRandom().nextInt(2)));
        }
        // renewableDragonHead: EnderDragon drops dragon head
        if (SurvivalPlusPlusServerRules.renewableDragonHead && entity instanceof EnderDragon) {
            addDrop(event, level, entity, new ItemStack(Items.DRAGON_HEAD));
        }
        // renewableElytra: Shulker or Phantom killed by Shulker drops Elytra
        if (SurvivalPlusPlusServerRules.renewableElytra) {
            if (entity instanceof Phantom && event.getSource().getEntity() instanceof Shulker) {
                addDrop(event, level, entity, new ItemStack(Items.ELYTRA));
            } else if (entity instanceof Shulker && level.getRandom().nextFloat() < 0.05F) {
                addDrop(event, level, entity, new ItemStack(Items.ELYTRA));
            }
        }
        // renewableNetheriteScrap: PiglinBrute / ZombifiedPiglin drops Netherite Scrap
        if (SurvivalPlusPlusServerRules.renewableNetheriteScrap) {
            if (entity instanceof PiglinBrute && level.getRandom().nextFloat() < 0.25F) {
                addDrop(event, level, entity, new ItemStack(Items.NETHERITE_SCRAP));
            } else if (entity instanceof ZombifiedPiglin && level.getRandom().nextFloat() < 0.01F) {
                addDrop(event, level, entity, new ItemStack(Items.NETHERITE_SCRAP));
            }
        }
    }

    private static void addDrop(LivingDropsEvent event, ServerLevel level, LivingEntity entity, ItemStack stack) {
        event.getDrops().add(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), stack));
    }
}
