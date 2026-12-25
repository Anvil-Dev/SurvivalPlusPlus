package dev.anvilcraft.rg.survival;

import dev.anvilcraft.rg.RollingGateCategories;
import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.server.RGServerRules;

@RGServerRules(value = "survival_plus_plus", languages = {"zh_cn", "en_us"})
public class SurvivalPlusPlusServerRules {
    // 广播死亡位置
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean broadcastDeathPosition = false;

    // 游戏内简单计算器
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.CREATIVE
        }
    )
    public static boolean simpleInGameCalculator = false;

    //创造玩家无碰撞检测
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.CREATIVE,
            RollingGateCategories.CLIENT
        }
    )
    public static boolean creativeNoClip = false;

    // 经验吸收无冷却
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean xpNoCooldown = false;

    // 树叶快速腐烂
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean fastLeafDecay = false;

    // 大木桶
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL,
            RollingGateCategories.EXPERIMENTAL
        }
    )
    public static boolean largeBarrel = false;

    // 禁止苦力怕破坏
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean antiCreeperGriefing = false;

    // 禁止恶魂破坏
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean antiGhastGriefing = false;

    // 禁止末影人破坏
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean antiEnderManGriefing = false;

    // 禁止末影龙破坏
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean antiEnderDragonGriefing = false;

    // 设置LC值为多少高度时的值
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        },
        serialize = "qnmd_lc"
    )
    public static int qnmdLC = -1;

    // 在堆肥桶中下蹲时有多少分之一的概率增加一级堆肥等级
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static int easyBoneMeal = -1;

    // 村民无视难度转化为僵尸村民
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean villagersAlwaysConvert = false;

    // 快乐恶魂在云中加速
    @Rule(
        categories = {
            SurvivalPlusPlus.MOD_ID,
            RollingGateCategories.SURVIVAL
        }
    )
    public static boolean happyGhastAccelerateInCloud = false;

    // ==================== Validators ====================

    public static class CreativeFlySpeedValidator extends dev.anvilcraft.rg.api.RGValidator.DoubleValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Double, Double> getRange() {
            return java.util.Map.entry(0.1, 20.0);
        }
    }

    public static class FasterMovementValidator extends dev.anvilcraft.rg.api.RGValidator.DoubleValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Double, Double> getRange() {
            return java.util.Map.entry(0.1, 10.0);
        }
    }

    public static class InteractionRangeValidator extends dev.anvilcraft.rg.api.RGValidator.DoubleValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Double, Double> getRange() {
            return java.util.Map.entry(-1.0, 64.0);
        }
    }

    public static class FurnaceSmeltingTimeValidator extends dev.anvilcraft.rg.api.RGValidator.IntegerValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Integer, Integer> getRange() {
            return java.util.Map.entry(-1, 72000);
        }
    }

    public static class MaxSpongeSuckValidator extends dev.anvilcraft.rg.api.RGValidator.IntegerValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Integer, Integer> getRange() {
            return java.util.Map.entry(1, 4096);
        }
    }

    public static class MaxSpongeRangeValidator extends dev.anvilcraft.rg.api.RGValidator.IntegerValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Integer, Integer> getRange() {
            return java.util.Map.entry(1, 64);
        }
    }

    public static class ScaffoldingDistanceValidator extends dev.anvilcraft.rg.api.RGValidator.IntegerValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Integer, Integer> getRange() {
            return java.util.Map.entry(0, 7);
        }
    }

    public static class NetherPortalMaxSizeValidator extends dev.anvilcraft.rg.api.RGValidator.IntegerValidator {
        @Override
        public @org.jetbrains.annotations.NotNull java.util.Map.Entry<Integer, Integer> getRange() {
            return java.util.Map.entry(3, 128);
        }
    }

    // ==================== Creative & Movement QoL ====================

    @Rule(
        allowed = {"1.0", "2.0", "4.0", "8.0"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.CREATIVE},
        validator = CreativeFlySpeedValidator.class
    )
    public static double creativeFlySpeed = 1.0;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean creativeNoItemCooldown = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.CREATIVE})
    public static boolean creativeOpenContainerForcibly = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean safeFlight = false;

    @Rule(
        allowed = {"1.0", "1.5", "2.0", "3.0"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = FasterMovementValidator.class
    )
    public static double fasterMovement = 1.0;

    @Rule(
        allowed = {"-1.0", "6.0", "8.0", "16.0"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = InteractionRangeValidator.class
    )
    public static double maxPlayerBlockInteractionRange = -1.0;

    @Rule(
        allowed = {"-1.0", "5.0", "8.0", "16.0"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = InteractionRangeValidator.class
    )
    public static double maxPlayerEntityInteractionRange = -1.0;

    // ==================== Inventory, Villagers & Gear ====================

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean stackableShulkerBoxes = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean flippinCactus = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean missingTools = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean infiniteTrades = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean stackableDiscounts = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean easyRefreshTrades = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean quickVillagerLevelUp = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean powerfulExpMending = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean largeEnderChest = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean itemAntiExplosion = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean undyingCoral = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean sneakToEditSign = false;

    @Rule(
        allowed = {"-1", "1", "20", "100", "200"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = FurnaceSmeltingTimeValidator.class
    )
    public static int furnaceSmeltingTimeController = -1;

    // ==================== Farmland, World & Renewables ====================

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean farmlandTrampledDisabled = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean turtleEggTrampledDisabled = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableSponges = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableCoral = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableBlackstone = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableDeepslate = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableIce = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableSand = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableNetherrack = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableEndstone = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableWitherSkeletons = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableDragonEgg = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableDragonHead = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableElytra = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean renewableNetheriteScrap = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean betterBonemeal = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean blazeMeal = false;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean chickenShearing = false;

    @Rule(
        allowed = {"64", "128", "256", "512"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = MaxSpongeSuckValidator.class
    )
    public static int maxSpongeSuck = 64;

    @Rule(
        allowed = {"7", "10", "14", "20"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = MaxSpongeRangeValidator.class
    )
    public static int maxSpongeRange = 7;

    @Rule(
        allowed = {"0", "3", "5", "7"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = ScaffoldingDistanceValidator.class
    )
    public static int scaffoldingDistance = 7;

    @Rule(categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL})
    public static boolean cryingObsidianNetherPortal = false;

    @Rule(
        allowed = {"21", "32", "48", "64"},
        categories = {SurvivalPlusPlus.MOD_ID, RollingGateCategories.SURVIVAL},
        validator = NetherPortalMaxSizeValidator.class
    )
    public static int netherPortalMaxSize = 21;
}
