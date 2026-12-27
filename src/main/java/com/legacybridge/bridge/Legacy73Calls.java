package com.legacybridge.bridge;

import java.util.HashMap;
import java.util.Map;













public final class Legacy73Calls {

        private static final Map<String, String> NAMES = new HashMap<String, String>();

        public static boolean hasBridge(String owner, String name, String desc) {
                return NAMES.containsKey(key(owner, name, desc));
        }

        public static String bridgeName(String owner, String name, String desc) {
                String n = NAMES.get(key(owner, name, desc));
                return n != null ? n : name;
        }

        static String key(String owner, String name, String desc) {
                return owner + "\t" + name + "\t" + desc;
        }

        static {
                NAMES.put("net/minecraft/client/entity/player/PlayerLocal\tdisplayMobPickerScreen\t(III)V", "net_minecraft_client_entity_player_PlayerLocal_displayMobPickerScreen_4868d30e");
                NAMES.put("net/minecraft/client/entity/player/PlayerLocal\tdisplayWorkbenchScreen\t(III)V", "net_minecraft_client_entity_player_PlayerLocal_displayWorkbenchScreen_4868d30e");
                NAMES.put("net/minecraft/client/net/command/ClientCommandSource\tgetCoordinates\t(Z)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_client_net_command_ClientCommandSource_getCoordinates_98ffb7e5");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tcontinueDestroyBlock\t(IIILnet/minecraft/core/util/helper/Side;DD)V", "net_minecraft_client_player_controller_PlayerController_continueDestroyBlock_51d5a28c");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tplaceItemStackOnTile\t(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;Lnet/minecraft/core/item/ItemStack;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_client_player_controller_PlayerController_placeItemStackOnTile_574a2ec4");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tplayDigSound\t(Lnet/minecraft/core/block/Block;III)V", "net_minecraft_client_player_controller_PlayerController_playDigSound_1833f08e");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tsendDestroyBlockPacket\t(IIILnet/minecraft/core/util/helper/Side;DD)V", "net_minecraft_client_player_controller_PlayerController_sendDestroyBlockPacket_51d5a28c");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tsendStartDigPacket\t(IIILnet/minecraft/core/util/helper/Side;DD)V", "net_minecraft_client_player_controller_PlayerController_sendStartDigPacket_51d5a28c");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tstartDestroyBlock\t(IIILnet/minecraft/core/util/helper/Side;DDZ)V", "net_minecraft_client_player_controller_PlayerController_startDestroyBlock_e8df61c8");
                NAMES.put("net/minecraft/client/player/controller/PlayerController\tuseOrPlaceItemStackOnTile\t(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;Lnet/minecraft/core/item/ItemStack;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_client_player_controller_PlayerController_useOrPlaceItemStackOnTile_574a2ec4");
                NAMES.put("net/minecraft/client/player/controller/PlayerControllerMP\tplaceItemStackOnTile\t(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;Lnet/minecraft/core/item/ItemStack;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_client_player_controller_PlayerControllerMP_placeItemStackOnTile_574a2ec4");
                NAMES.put("net/minecraft/client/player/controller/PlayerControllerMP\tsendDestroyBlockPacket\t(IIILnet/minecraft/core/util/helper/Side;DD)V", "net_minecraft_client_player_controller_PlayerControllerMP_sendDestroyBlockPacket_51d5a28c");
                NAMES.put("net/minecraft/client/player/controller/PlayerControllerMP\tsendStartDigPacket\t(IIILnet/minecraft/core/util/helper/Side;DD)V", "net_minecraft_client_player_controller_PlayerControllerMP_sendStartDigPacket_51d5a28c");
                NAMES.put("net/minecraft/client/player/controller/PlayerControllerMP\tuseOrPlaceItemStackOnTile\t(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;Lnet/minecraft/core/item/ItemStack;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_client_player_controller_PlayerControllerMP_useOrPlaceItemStackOnTile_574a2ec4");
                NAMES.put("net/minecraft/client/render/ParticleEngine\tcrack\t(IIILnet/minecraft/core/util/helper/Side;)V", "net_minecraft_client_render_ParticleEngine_crack_5cc9ddcc");
                NAMES.put("net/minecraft/client/render/ParticleEngine\tdestroy\t(IIIII)V", "net_minecraft_client_render_ParticleEngine_destroy_d18ea7ee");
                NAMES.put("net/minecraft/client/render/block/model/BlockModelGrass\tgetBlockTexture\t(Lnet/minecraft/core/world/WorldSource;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;", "net_minecraft_client_render_block_model_BlockModelGrass_getBlockTexture_394bcbb3");
                NAMES.put("net/minecraft/client/render/block/model/BlockModelSlab\tgetBlockTexture\t(Lnet/minecraft/core/world/WorldSource;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;", "net_minecraft_client_render_block_model_BlockModelSlab_getBlockTexture_394bcbb3");
                NAMES.put("net/minecraft/client/render/block/model/BlockModelStairs\tgetBlockTexture\t(Lnet/minecraft/core/world/WorldSource;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;", "net_minecraft_client_render_block_model_BlockModelStairs_getBlockTexture_394bcbb3");
                NAMES.put("net/minecraft/client/render/block/model/BlockModelStandard\tgetBlockBoundsForItemRender\t()Lnet/minecraft/core/util/phys/AABB;", "net_minecraft_client_render_block_model_BlockModelStandard_getBlockBoundsForItemRender_8c172ada");
                NAMES.put("net/minecraft/client/render/camera/ICamera\tgetPosition\t()Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_client_render_camera_ICamera_getPosition_8d4fefdb");
                NAMES.put("net/minecraft/client/world/WorldClientMP\tremovePositionTypesInBounds\t(IIIIII)V", "net_minecraft_client_world_WorldClientMP_removePositionTypesInBounds_6046c8d5");
                NAMES.put("net/minecraft/core/block/Block\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_Block_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/Block\tcollidesWithEntity\t(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_Block_collidesWithEntity_4442a720");
                NAMES.put("net/minecraft/core/block/Block\tgetAmbientOcclusionStrength\t(Lnet/minecraft/core/world/WorldSource;III)F", "net_minecraft_core_block_Block_getAmbientOcclusionStrength_be9e1183");
                NAMES.put("net/minecraft/core/block/Block\tgetBoundingVolume\t(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/util/phys/BoundingVolume;", "net_minecraft_core_block_Block_getBoundingVolume_b3431d9f");
                NAMES.put("net/minecraft/core/block/Block\tgetBounds\t()Lnet/minecraft/core/util/phys/AABB;", "net_minecraft_core_block_Block_getBounds_8c172ada");
                NAMES.put("net/minecraft/core/block/Block\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_Block_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/Block\tgetSupport\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/core/block/support/ISupport;", "net_minecraft_core_block_Block_getSupport_9cd5838f");
                NAMES.put("net/minecraft/core/block/Block\tisClimbable\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_Block_isClimbable_d8ad275c");
                NAMES.put("net/minecraft/core/block/Block\trenderAsNormalBlockOnCondition\t(Lnet/minecraft/core/world/WorldSource;III)Z", "net_minecraft_core_block_Block_renderAsNormalBlockOnCondition_be9e1197");
                NAMES.put("net/minecraft/core/block/Block\ttriggerEvent\t(Lnet/minecraft/core/world/World;IIIII)V", "net_minecraft_core_block_Block_triggerEvent_620f11b8");
                NAMES.put("net/minecraft/core/block/BlockLogic\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogic_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogic\tcollidesWithEntity\t(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogic_collidesWithEntity_4442a720");
                NAMES.put("net/minecraft/core/block/BlockLogic\tgetAmbientOcclusionStrength\t(Lnet/minecraft/core/world/WorldSource;III)F", "net_minecraft_core_block_BlockLogic_getAmbientOcclusionStrength_be9e1183");
                NAMES.put("net/minecraft/core/block/BlockLogic\tgetBoundingVolume\t(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/util/phys/BoundingVolume;", "net_minecraft_core_block_BlockLogic_getBoundingVolume_b3431d9f");
                NAMES.put("net/minecraft/core/block/BlockLogic\tgetBounds\t()Lnet/minecraft/core/util/phys/AABB;", "net_minecraft_core_block_BlockLogic_getBounds_8c172ada");
                NAMES.put("net/minecraft/core/block/BlockLogic\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogic_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogic\tgetSupport\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/core/block/support/ISupport;", "net_minecraft_core_block_BlockLogic_getSupport_9cd5838f");
                NAMES.put("net/minecraft/core/block/BlockLogic\tisClimbable\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogic_isClimbable_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogic\trenderAsNormalBlockOnCondition\t(Lnet/minecraft/core/world/WorldSource;III)Z", "net_minecraft_core_block_BlockLogic_renderAsNormalBlockOnCondition_be9e1197");
                NAMES.put("net/minecraft/core/block/BlockLogic\ttriggerEvent\t(Lnet/minecraft/core/world/World;IIIII)V", "net_minecraft_core_block_BlockLogic_triggerEvent_620f11b8");
                NAMES.put("net/minecraft/core/block/BlockLogicAlgae\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicAlgae_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicBed\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicBed_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicBrazier\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicBrazier_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicButton\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicButton_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicButtonPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicButtonPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicButtonPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicButtonPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicCactus\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicCactus_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tcheckIfOtherHalfExists\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicChest_checkIfOtherHalfExists_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tgetDirection\t(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/util/helper/Direction;", "net_minecraft_core_block_BlockLogicChest_getDirection_0e16897e");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tgetInventory\t(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/player/inventory/container/Container;", "net_minecraft_core_block_BlockLogicChest_getInventory_d581ffbb");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tisChest\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicChest_isChest_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tisSingleChest\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicChest_isSingleChest_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tisSingleChestWithDirection\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Direction;)Z", "net_minecraft_core_block_BlockLogicChest_isSingleChestWithDirection_36733fdc");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicChest_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tsetDefaultDirection\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicChest_setDefaultDirection_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tsetDirection\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Direction;)V", "net_minecraft_core_block_BlockLogicChest_setDirection_36733fd8");
                NAMES.put("net/minecraft/core/block/BlockLogicChest\tsetType\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/block/BlockLogicChest$Type;)V", "net_minecraft_core_block_BlockLogicChest_setType_7540a6dd");
                NAMES.put("net/minecraft/core/block/BlockLogicChestLegacy\tisLegacyChest\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicChestLegacy_isLegacyChest_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicChestPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicChestPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicChestPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicChestPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicCropsPumpkin\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicCropsPumpkin_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicCropsWheat\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicCropsWheat_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicDoor\tgetBoundsForRotation\t(IZ)Lnet/minecraft/core/util/phys/AABB;", "net_minecraft_core_block_BlockLogicDoor_getBoundsForRotation_8b93c58b");
                NAMES.put("net/minecraft/core/block/BlockLogicDoor\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicDoor_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicDoor\tonPoweredBlockChange\t(Lnet/minecraft/core/world/World;IIIZ)V", "net_minecraft_core_block_BlockLogicDoor_onPoweredBlockChange_3cf8767c");
                NAMES.put("net/minecraft/core/block/BlockLogicDoor\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicDoor_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicDoorPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicDoorPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicDoorPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicDoorPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicFarmland\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicFarmland_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicFence\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicFence_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicFenceChainlink\tisClimbable\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicFenceChainlink_isClimbable_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicFenceGate\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicFenceGate_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicFenceGatePainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicFenceGatePainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicFenceGatePainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicFenceGatePainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicFencePainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicFencePainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicFencePainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicFencePainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicFenceThin\tshouldDrawColumn\t(Lnet/minecraft/core/world/WorldSource;III)Z", "net_minecraft_core_block_BlockLogicFenceThin_shouldDrawColumn_be9e1197");
                NAMES.put("net/minecraft/core/block/BlockLogicFire\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicFire_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicFire\tgetFlammability\t(Lnet/minecraft/core/world/World;IIII)I", "net_minecraft_core_block_BlockLogicFire_getFlammability_3cf8369e");
                NAMES.put("net/minecraft/core/block/BlockLogicFire\tisValidFireLocation\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicFire_isValidFireLocation_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicFire\tsetBurnResult\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicFire_setBurnResult_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicFlag\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicFlag_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicFlower\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicFlower_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicFluid\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicFluid_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicFluid\tfizz\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicFluid_fizz_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicFluid\tgetDepth\t(Lnet/minecraft/core/world/WorldSource;III)I", "net_minecraft_core_block_BlockLogicFluid_getDepth_be9e1186");
                NAMES.put("net/minecraft/core/block/BlockLogicFurnace\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicFurnace_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicFurnaceBlast\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicFurnaceBlast_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicGlowStone\tgetAmbientOcclusionStrength\t(Lnet/minecraft/core/world/WorldSource;III)F", "net_minecraft_core_block_BlockLogicGlowStone_getAmbientOcclusionStrength_be9e1183");
                NAMES.put("net/minecraft/core/block/BlockLogicIce\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicIce_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicJar\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicJar_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicJukebox\tejectRecord\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicJukebox_ejectRecord_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicJukebox\tplayRecord\t(Lnet/minecraft/core/world/World;IIII)V", "net_minecraft_core_block_BlockLogicJukebox_playRecord_3cf836ab");
                NAMES.put("net/minecraft/core/block/BlockLogicLadder\tcanExistAt\t(Lnet/minecraft/core/world/World;IIII)Z", "net_minecraft_core_block_BlockLogicLadder_canExistAt_3cf836af");
                NAMES.put("net/minecraft/core/block/BlockLogicLadder\tgetSideForPlacement\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/core/util/helper/Side;", "net_minecraft_core_block_BlockLogicLadder_getSideForPlacement_5f8b630c");
                NAMES.put("net/minecraft/core/block/BlockLogicLadder\tisClimbable\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicLadder_isClimbable_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicLamp\tinvertLamp\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicLamp_invertLamp_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicLamp\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicLamp_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicLanternFirefly\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicLanternFirefly_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicLanternFirefly\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicLanternFirefly_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicLayerLeaves\taccumulate\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicLayerLeaves_accumulate_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicLayerSnow\taccumulate\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicLayerSnow_accumulate_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesBase\tgetAmbientOcclusionStrength\t(Lnet/minecraft/core/world/WorldSource;III)F", "net_minecraft_core_block_BlockLogicLeavesBase_getAmbientOcclusionStrength_be9e1183");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesCacao\tcanBeansGrow\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicLeavesCacao_canBeansGrow_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesCacao\tharvest\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/player/Player;)Z", "net_minecraft_core_block_BlockLogicLeavesCacao_harvest_7df91a2e");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesCacao\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicLeavesCacao_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesCherry\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicLeavesCherry_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesCherryFlowering\tharvest\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/player/Player;)Z", "net_minecraft_core_block_BlockLogicLeavesCherryFlowering_harvest_7df91a2e");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesCherryFlowering\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicLeavesCherryFlowering_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesEucalyptus\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicLeavesEucalyptus_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesOak\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicLeavesOak_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicLeavesShrub\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicLeavesShrub_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicLever\tflip\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/player/Player;)V", "net_minecraft_core_block_BlockLogicLever_flip_7df91a2a");
                NAMES.put("net/minecraft/core/block/BlockLogicMesh\tcollidesWithEntity\t(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicMesh_collidesWithEntity_4442a720");
                NAMES.put("net/minecraft/core/block/BlockLogicMeshGold\tcollidesWithEntity\t(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicMeshGold_collidesWithEntity_4442a720");
                NAMES.put("net/minecraft/core/block/BlockLogicMobSpawnerDeactivated\tcollidesWithEntity\t(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicMobSpawnerDeactivated_collidesWithEntity_4442a720");
                NAMES.put("net/minecraft/core/block/BlockLogicMoss\tcanMossSpread\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicMoss_canMossSpread_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicMoss\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicMoss_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicMotionSensor\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicMotionSensor_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicMud\tcanFallBelow\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicMud_canFallBelow_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicMushroom\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicMushroom_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicNote\tchangePitch\t(Lnet/minecraft/core/world/World;IIII)V", "net_minecraft_core_block_BlockLogicNote_changePitch_3cf836ab");
                NAMES.put("net/minecraft/core/block/BlockLogicNote\ttriggerEvent\t(Lnet/minecraft/core/world/World;IIIII)V", "net_minecraft_core_block_BlockLogicNote_triggerEvent_620f11b8");
                NAMES.put("net/minecraft/core/block/BlockLogicNote\ttriggerNote\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicNote_triggerNote_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicOreRedstone\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicOreRedstone_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicPlanks\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicPlanks_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicPlanksPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicPlanksPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicPlanksPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicPlanksPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicPortal\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicPortal_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicPortal\tgetColor\t(Lnet/minecraft/core/world/World;III)Lnet/minecraft/core/util/helper/DyeColor;", "net_minecraft_core_block_BlockLogicPortal_getColor_4b2456a6");
                NAMES.put("net/minecraft/core/block/BlockLogicPortal\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicPortal_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicPortal\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicPortal_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicPortal\ttryToCreatePortal\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)Z", "net_minecraft_core_block_BlockLogicPortal_tryToCreatePortal_70f46c4a");
                NAMES.put("net/minecraft/core/block/BlockLogicPressurePlate\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicPressurePlate_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicPressurePlate\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicPressurePlate_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicPressurePlatePainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicPressurePlatePainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicPressurePlatePainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicPressurePlatePainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicPumice\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicPumice_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicPumice\tinLava\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicPumice_inLava_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicPumice\tinWater\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicPumice_inWater_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicPumpkinRedstone\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicPumpkinRedstone_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicRail\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicRail_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicRail\tisRailBlockAt\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicRail_isRailBlockAt_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicRedstone\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicRedstone_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicRepeater\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicRepeater_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicRope\tisClimbable\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicRope_isClimbable_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicRope\tpickUpRope\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/entity/player/Player;)V", "net_minecraft_core_block_BlockLogicRope_pickUpRope_7df91a2a");
                NAMES.put("net/minecraft/core/block/BlockLogicRotatable\tsetDefaultDirection\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicRotatable_setDefaultDirection_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingBase\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingBase_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingBase\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicSaplingBase_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingBirch\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingBirch_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingCacao\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingCacao_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingCherry\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingCherry_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingEucalyptus\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingEucalyptus_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingOak\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingOak_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingPalm\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingPalm_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingPine\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingPine_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingRetro\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingRetro_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingShrub\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingShrub_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSaplingThorn\tgrowTree\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSaplingThorn_growTree_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSign\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicSign_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicSign\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicSign_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicSignPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicSignPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicSignPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicSignPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicSlab\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSlab_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSlab\trenderAsNormalBlockOnCondition\t(Lnet/minecraft/core/world/WorldSource;III)Z", "net_minecraft_core_block_BlockLogicSlab_renderAsNormalBlockOnCondition_be9e1197");
                NAMES.put("net/minecraft/core/block/BlockLogicSlabPaintable\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicSlabPaintable_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicSlabPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicSlabPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicSlabPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicSlabPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicSpikes\tcollidesWithEntity\t(Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicSpikes_collidesWithEntity_4442a720");
                NAMES.put("net/minecraft/core/block/BlockLogicSponge\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicSponge_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSponge\tinHot\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicSponge_inHot_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicSponge\tinWater\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicSponge_inWater_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicStairs\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicStairs_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicStairs\tgetAmbientOcclusionStrength\t(Lnet/minecraft/core/world/WorldSource;III)F", "net_minecraft_core_block_BlockLogicStairs_getAmbientOcclusionStrength_be9e1183");
                NAMES.put("net/minecraft/core/block/BlockLogicStairsPaintable\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicStairsPaintable_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicStairsPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicStairsPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicStairsPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicStairsPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicStone\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicStone_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicSugarcane\tgrowReedOnTop\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicSugarcane_growReedOnTop_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicSugarcane\tonBonemealUsed\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;DD)Z", "net_minecraft_core_block_BlockLogicSugarcane_onBonemealUsed_cf44eddc");
                NAMES.put("net/minecraft/core/block/BlockLogicTNT\tignite\t(Lnet/minecraft/core/world/World;IIIZ)V", "net_minecraft_core_block_BlockLogicTNT_ignite_3cf8767c");
                NAMES.put("net/minecraft/core/block/BlockLogicTorch\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicTorch_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicTorch\tgetDefaultOrientation\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_BlockLogicTorch_getDefaultOrientation_d8ad274b");
                NAMES.put("net/minecraft/core/block/BlockLogicTorchRedstone\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicTorchRedstone_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicTrapDoor\tisClimbable\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogicTrapDoor_isClimbable_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogicTrapDoor\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicTrapDoor_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicTrapDoorPainted\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicTrapDoorPainted_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/BlockLogicTrapDoorPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_BlockLogicTrapDoorPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/BlockLogicTrommel\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicTrommel_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicWireRedstone\tanimationTick\t(Lnet/minecraft/core/world/World;IIILjava/util/Random;)V", "net_minecraft_core_block_BlockLogicWireRedstone_animationTick_5221e644");
                NAMES.put("net/minecraft/core/block/BlockLogicWool\tremoveDye\t(Lnet/minecraft/core/world/World;III)V", "net_minecraft_core_block_BlockLogicWool_removeDye_d8ad2758");
                NAMES.put("net/minecraft/core/block/IPainted\tsetColor\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/DyeColor;)V", "net_minecraft_core_block_IPainted_setColor_70f46c46");
                NAMES.put("net/minecraft/core/block/piston/BlockLogicPistonBase\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_piston_BlockLogicPistonBase_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/piston/BlockLogicPistonBase\ttriggerEvent\t(Lnet/minecraft/core/world/World;IIIII)V", "net_minecraft_core_block_piston_BlockLogicPistonBase_triggerEvent_620f11b8");
                NAMES.put("net/minecraft/core/block/piston/BlockLogicPistonHead\tgetPistonPushReaction\t(Lnet/minecraft/core/world/World;III)I", "net_minecraft_core_block_piston_BlockLogicPistonHead_getPistonPushReaction_d8ad274b");
                NAMES.put("net/minecraft/core/block/support/ISupportable\tgetSupportConstraint\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Lnet/minecraft/core/block/support/ISupport;", "net_minecraft_core_block_support_ISupportable_getSupportConstraint_9cd5838f");
                NAMES.put("net/minecraft/core/block/support/ISupportable\tisSupported\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Z", "net_minecraft_core_block_support_ISupportable_isSupported_a44b4fc6");
                NAMES.put("net/minecraft/core/entity/Mob\tgetPosition\t(FZ)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_core_entity_Mob_getPosition_68d4b4af");
                NAMES.put("net/minecraft/core/entity/Mob\tgetViewVector\t(F)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_core_entity_Mob_getViewVector_0fe331d1");
                NAMES.put("net/minecraft/core/entity/player/Player\tdisplayMobPickerScreen\t(III)V", "net_minecraft_core_entity_player_Player_displayMobPickerScreen_4868d30e");
                NAMES.put("net/minecraft/core/entity/player/Player\tdisplayWorkbenchScreen\t(III)V", "net_minecraft_core_entity_player_Player_displayWorkbenchScreen_4868d30e");
                NAMES.put("net/minecraft/core/entity/vehicle/EntityMinecart\tgetPos\t(DDD)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_core_entity_vehicle_EntityMinecart_getPos_8e8bfc4f");
                NAMES.put("net/minecraft/core/entity/vehicle/EntityMinecart\tgetPosOffs\t(DDDD)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_core_entity_vehicle_EntityMinecart_getPosOffs_0ed90cdb");
                NAMES.put("net/minecraft/core/item/tool/ItemToolHoe\ttill\t(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;)Z", "net_minecraft_core_item_tool_ItemToolHoe_till_1beb8c1c");
                NAMES.put("net/minecraft/core/net/command/CommandSource\tgetCoordinates\t(Z)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_core_net_command_CommandSource_getCoordinates_98ffb7e5");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tgetBlockBiome\t(III)Lnet/minecraft/core/world/biome/Biome;", "net_minecraft_core_world_BlocksContainer_getBlockBiome_56ebd8ff");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tgetBlockMaterial\t(III)Lnet/minecraft/core/block/material/Material;", "net_minecraft_core_world_BlocksContainer_getBlockMaterial_e8817d46");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tgetBrightness\t(IIII)F", "net_minecraft_core_world_BlocksContainer_getBrightness_c4b201a5");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tgetLightBrightness\t(III)F", "net_minecraft_core_world_BlocksContainer_getLightBrightness_4868d2fe");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tgetSavedLightValue\t(Lnet/minecraft/core/enums/LightLayer;III)I", "net_minecraft_core_world_BlocksContainer_getSavedLightValue_551a84de");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tgetTileEntity\t(III)Lnet/minecraft/core/block/entity/TileEntity;", "net_minecraft_core_world_BlocksContainer_getTileEntity_bf6e4238");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tisBlockNormalCube\t(III)Z", "net_minecraft_core_world_BlocksContainer_isBlockNormalCube_4868d312");
                NAMES.put("net/minecraft/core/world/BlocksContainer\tisBlockOpaqueCube\t(III)Z", "net_minecraft_core_world_BlocksContainer_isBlockOpaqueCube_4868d312");
                NAMES.put("net/minecraft/core/world/World\tgetBlockBiome\t(III)Lnet/minecraft/core/world/biome/Biome;", "net_minecraft_core_world_World_getBlockBiome_56ebd8ff");
                NAMES.put("net/minecraft/core/world/World\tgetBlockMaterial\t(III)Lnet/minecraft/core/block/material/Material;", "net_minecraft_core_world_World_getBlockMaterial_e8817d46");
                NAMES.put("net/minecraft/core/world/World\tgetBrightness\t(IIII)F", "net_minecraft_core_world_World_getBrightness_c4b201a5");
                NAMES.put("net/minecraft/core/world/World\tgetLightBrightness\t(III)F", "net_minecraft_core_world_World_getLightBrightness_4868d2fe");
                NAMES.put("net/minecraft/core/world/World\tgetSavedLightValue\t(Lnet/minecraft/core/enums/LightLayer;III)I", "net_minecraft_core_world_World_getSavedLightValue_551a84de");
                NAMES.put("net/minecraft/core/world/World\tgetTileEntity\t(III)Lnet/minecraft/core/block/entity/TileEntity;", "net_minecraft_core_world_World_getTileEntity_bf6e4238");
                NAMES.put("net/minecraft/core/world/World\tisBlockNormalCube\t(III)Z", "net_minecraft_core_world_World_isBlockNormalCube_4868d312");
                NAMES.put("net/minecraft/core/world/World\tisBlockOpaqueCube\t(III)Z", "net_minecraft_core_world_World_isBlockOpaqueCube_4868d312");
                NAMES.put("net/minecraft/core/world/World\tscheduleBlockUpdate\t(IIIII)V", "net_minecraft_core_world_World_scheduleBlockUpdate_d18ea7ee");
                NAMES.put("net/minecraft/core/world/World\tsetLightValue\t(Lnet/minecraft/core/enums/LightLayer;IIII)V", "net_minecraft_core_world_World_setLightValue_4e368b78");
                NAMES.put("net/minecraft/core/world/World\tsetTileEntity\t(IIILnet/minecraft/core/block/entity/TileEntity;)V", "net_minecraft_core_world_World_setTileEntity_9790517e");
                NAMES.put("net/minecraft/core/world/World\thasSignal\t(IIILnet/minecraft/core/util/helper/Side;)Z", "net_minecraft_core_world_World_hasSignal_5cc9ddd0");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetBlockBiome\t(III)Lnet/minecraft/core/world/biome/Biome;", "net_minecraft_core_world_chunk_ChunkCache_getBlockBiome_56ebd8ff");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetBlockLitInteriorSurface\t(III)Z", "net_minecraft_core_world_chunk_ChunkCache_getBlockLitInteriorSurface_4868d312");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetBlockMaterial\t(III)Lnet/minecraft/core/block/material/Material;", "net_minecraft_core_world_chunk_ChunkCache_getBlockMaterial_e8817d46");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetBrightness\t(IIII)F", "net_minecraft_core_world_chunk_ChunkCache_getBrightness_c4b201a5");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetLightBrightness\t(III)F", "net_minecraft_core_world_chunk_ChunkCache_getLightBrightness_4868d2fe");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetSavedLightValue\t(Lnet/minecraft/core/enums/LightLayer;III)I", "net_minecraft_core_world_chunk_ChunkCache_getSavedLightValue_551a84de");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tgetTileEntity\t(III)Lnet/minecraft/core/block/entity/TileEntity;", "net_minecraft_core_world_chunk_ChunkCache_getTileEntity_bf6e4238");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tisBlockNormalCube\t(III)Z", "net_minecraft_core_world_chunk_ChunkCache_isBlockNormalCube_4868d312");
                NAMES.put("net/minecraft/core/world/chunk/ChunkCache\tisBlockOpaqueCube\t(III)Z", "net_minecraft_core_world_chunk_ChunkCache_isBlockOpaqueCube_4868d312");
                NAMES.put("net/minecraft/core/world/generate/feature/WorldFeatureAlgae\tplace\t(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", "net_minecraft_core_world_generate_feature_WorldFeatureAlgae_place_4b8427b0");
                NAMES.put("net/minecraft/core/world/generate/feature/WorldFeatureFire\tplace\t(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", "net_minecraft_core_world_generate_feature_WorldFeatureFire_place_4b8427b0");
                NAMES.put("net/minecraft/core/world/generate/feature/WorldFeatureGlowstoneA\tplace\t(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", "net_minecraft_core_world_generate_feature_WorldFeatureGlowstoneA_place_4b8427b0");
                NAMES.put("net/minecraft/core/world/generate/feature/WorldFeatureGlowstoneB\tplace\t(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", "net_minecraft_core_world_generate_feature_WorldFeatureGlowstoneB_place_4b8427b0");
                NAMES.put("net/minecraft/core/world/generate/feature/WorldFeatureOre\tplace\t(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", "net_minecraft_core_world_generate_feature_WorldFeatureOre_place_4b8427b0");
                NAMES.put("net/minecraft/core/world/generate/feature/WorldFeatureSponge\tplace\t(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", "net_minecraft_core_world_generate_feature_WorldFeatureSponge_place_4b8427b0");
                NAMES.put("net/minecraft/core/world/pathfinder/Path\tgetPos\t(Lnet/minecraft/core/entity/Entity;)Lnet/minecraft/core/util/phys/Vec3;", "net_minecraft_core_world_pathfinder_Path_getPos_14e96797");
                NAMES.put("net/minecraft/core/block/Block\tgetBlockBoundsFromState\t(Lnet/minecraft/core/world/WorldSource;III)Lnet/minecraft/core/util/phys/AABB;", "net_minecraft_core_block_Block_getBlockBoundsFromState_593d9978");
                NAMES.put("net/minecraft/core/block/Block\tcanBlockStay\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_Block_canBlockStay_d8ad275c");
                NAMES.put("net/minecraft/core/block/Block\tonBlockPlacedByMob\t(Lnet/minecraft/core/world/World;IIILnet/minecraft/core/util/helper/Side;Lnet/minecraft/core/entity/Mob;DD)V", "net_minecraft_core_block_Block_onBlockPlacedByMob_e80f732f");
                NAMES.put("net/minecraft/core/block/BlockLogic\tcanBlockStay\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogic_canBlockStay_d8ad275c");
                NAMES.put("net/minecraft/core/block/BlockLogic\tcanPlaceBlockAt\t(Lnet/minecraft/core/world/World;III)Z", "net_minecraft_core_block_BlockLogic_canPlaceBlockAt_d8ad275c");
        }

    public static void net_minecraft_client_entity_player_PlayerLocal_displayMobPickerScreen_4868d30e(net.minecraft.client.entity.player.PlayerLocal target, int x0, int y0, int z0) {
        target.displayMobPickerScreen(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_client_entity_player_PlayerLocal_displayWorkbenchScreen_4868d30e(net.minecraft.client.entity.player.PlayerLocal target, int x0, int y0, int z0) {
        target.displayWorkbenchScreen(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_client_net_command_ClientCommandSource_getCoordinates_98ffb7e5(net.minecraft.client.net.command.ClientCommandSource target, boolean a0) {
        org.joml.Vector3dc v = target.getCoordinates(a0);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static void net_minecraft_client_player_controller_PlayerController_continueDestroyBlock_51d5a28c(net.minecraft.client.player.controller.PlayerController target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0, double a1, double a2) {
        target.continueDestroyBlock(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1, a2);
    }

    public static boolean net_minecraft_client_player_controller_PlayerController_placeItemStackOnTile_574a2ec4(net.minecraft.client.player.controller.PlayerController target, net.minecraft.core.entity.player.Player a0, net.minecraft.core.world.World a1, net.minecraft.core.item.ItemStack a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.placeItemStackOnTile(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_client_player_controller_PlayerController_playDigSound_1833f08e(net.minecraft.client.player.controller.PlayerController target, net.minecraft.core.block.Block a0, int x0, int y0, int z0) {
        target.playDigSound(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_client_player_controller_PlayerController_sendDestroyBlockPacket_51d5a28c(net.minecraft.client.player.controller.PlayerController target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0, double a1, double a2) {
        target.sendDestroyBlockPacket(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1, a2);
    }

    public static void net_minecraft_client_player_controller_PlayerController_sendStartDigPacket_51d5a28c(net.minecraft.client.player.controller.PlayerController target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0, double a1, double a2) {
        target.sendStartDigPacket(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1, a2);
    }

    public static void net_minecraft_client_player_controller_PlayerController_startDestroyBlock_e8df61c8(net.minecraft.client.player.controller.PlayerController target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0, double a1, double a2, boolean a3) {
        target.startDestroyBlock(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1, a2, a3);
    }

    public static boolean net_minecraft_client_player_controller_PlayerController_useOrPlaceItemStackOnTile_574a2ec4(net.minecraft.client.player.controller.PlayerController target, net.minecraft.core.entity.player.Player a0, net.minecraft.core.world.World a1, net.minecraft.core.item.ItemStack a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.useOrPlaceItemStackOnTile(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static boolean net_minecraft_client_player_controller_PlayerControllerMP_placeItemStackOnTile_574a2ec4(net.minecraft.client.player.controller.PlayerControllerMP target, net.minecraft.core.entity.player.Player a0, net.minecraft.core.world.World a1, net.minecraft.core.item.ItemStack a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.placeItemStackOnTile(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_client_player_controller_PlayerControllerMP_sendDestroyBlockPacket_51d5a28c(net.minecraft.client.player.controller.PlayerControllerMP target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0, double a1, double a2) {
        target.sendDestroyBlockPacket(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1, a2);
    }

    public static void net_minecraft_client_player_controller_PlayerControllerMP_sendStartDigPacket_51d5a28c(net.minecraft.client.player.controller.PlayerControllerMP target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0, double a1, double a2) {
        target.sendStartDigPacket(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1, a2);
    }

    public static boolean net_minecraft_client_player_controller_PlayerControllerMP_useOrPlaceItemStackOnTile_574a2ec4(net.minecraft.client.player.controller.PlayerControllerMP target, net.minecraft.core.entity.player.Player a0, net.minecraft.core.world.World a1, net.minecraft.core.item.ItemStack a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.useOrPlaceItemStackOnTile(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_client_render_ParticleEngine_crack_5cc9ddcc(net.minecraft.client.render.ParticleEngine target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0) {
        target.crack(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0);
    }

    public static void net_minecraft_client_render_ParticleEngine_destroy_d18ea7ee(net.minecraft.client.render.ParticleEngine target, int x0, int y0, int z0, int a0, int a1) {
        target.destroy(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0, a1);
    }

    public static net.minecraft.client.render.texture.stitcher.IconCoordinate net_minecraft_client_render_block_model_BlockModelGrass_getBlockTexture_394bcbb3(net.minecraft.client.render.block.model.BlockModelGlass target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getBlockTexture(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static net.minecraft.client.render.texture.stitcher.IconCoordinate net_minecraft_client_render_block_model_BlockModelSlab_getBlockTexture_394bcbb3(net.minecraft.client.render.block.model.BlockModelSlab target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getBlockTexture(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static net.minecraft.client.render.texture.stitcher.IconCoordinate net_minecraft_client_render_block_model_BlockModelStairs_getBlockTexture_394bcbb3(net.minecraft.client.render.block.model.BlockModelStairs target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getBlockTexture(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static org.joml.primitives.AABBd net_minecraft_client_render_block_model_BlockModelStandard_getBlockBoundsForItemRender_8c172ada(net.minecraft.client.render.block.model.BlockModelStandard target) {
        try { return (org.joml.primitives.AABBd) target.getBlockBoundsForItemRender(); }
        catch (ClassCastException e) { return null; }
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_client_render_camera_ICamera_getPosition_8d4fefdb(net.minecraft.client.render.camera.ICamera target) {
        org.joml.Vector3dc v = target.getPosition();
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static void net_minecraft_client_world_WorldClientMP_removePositionTypesInBounds_6046c8d5(net.minecraft.client.world.WorldClientMP target, int x0, int y0, int z0, int x1, int y1, int z1) {
        target.removePositionTypesInBounds(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), new net.minecraft.core.world.pos.TilePos(x1, y1, z1));
    }

    public static void net_minecraft_core_block_Block_animationTick_5221e644(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_Block_collidesWithEntity_4442a720(net.minecraft.core.block.Block target, net.minecraft.core.entity.Entity a0, net.minecraft.core.world.World a1, int x0, int y0, int z0) {
        return target.collidesWithEntity(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static float net_minecraft_core_block_Block_getAmbientOcclusionStrength_be9e1183(net.minecraft.core.block.Block target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.getAmbientOcclusionStrength(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.util.phys.BoundingVolume net_minecraft_core_block_Block_getBoundingVolume_b3431d9f(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getBoundingVolume(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static org.joml.primitives.AABBd net_minecraft_core_block_Block_getBounds_8c172ada(net.minecraft.core.block.Block target) {
        try { return (org.joml.primitives.AABBd) target.getBounds(); }
        catch (ClassCastException e) { return target.getBoundsRaw(); }
    }

    public static int net_minecraft_core_block_Block_getPistonPushReaction_d8ad274b(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.support.ISupport net_minecraft_core_block_Block_getSupport_9cd5838f(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getSupport(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_Block_isClimbable_d8ad275c(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isClimbable(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_Block_renderAsNormalBlockOnCondition_be9e1197(net.minecraft.core.block.Block target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.renderAsNormalBlockOnCondition(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_Block_triggerEvent_620f11b8(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1, int a2) {
        target.triggerEvent(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1, a2);
    }

    public static void net_minecraft_core_block_BlockLogic_animationTick_5221e644(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogic_collidesWithEntity_4442a720(net.minecraft.core.block.BlockLogic target, net.minecraft.core.entity.Entity a0, net.minecraft.core.world.World a1, int x0, int y0, int z0) {
        return target.collidesWithEntity(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static float net_minecraft_core_block_BlockLogic_getAmbientOcclusionStrength_be9e1183(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.getAmbientOcclusionStrength(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.util.phys.BoundingVolume net_minecraft_core_block_BlockLogic_getBoundingVolume_b3431d9f(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getBoundingVolume(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static org.joml.primitives.AABBd net_minecraft_core_block_BlockLogic_getBounds_8c172ada(net.minecraft.core.block.BlockLogic target) {
        try { return (org.joml.primitives.AABBd) target.getBounds(); }
        catch (ClassCastException e) { return target.getBoundsRaw(); }
    }

    public static int net_minecraft_core_block_BlockLogic_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.support.ISupport net_minecraft_core_block_BlockLogic_getSupport_9cd5838f(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getSupport(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogic_isClimbable_d8ad275c(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isClimbable(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogic_renderAsNormalBlockOnCondition_be9e1197(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.renderAsNormalBlockOnCondition(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogic_triggerEvent_620f11b8(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1, int a2) {
        target.triggerEvent(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1, a2);
    }

    public static boolean net_minecraft_core_block_BlockLogicAlgae_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicAlgae target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static int net_minecraft_core_block_BlockLogicBed_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicBed target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicBrazier_animationTick_5221e644(net.minecraft.core.block.BlockLogicBrazier target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicButton_setColor_70f46c46(net.minecraft.core.block.BlockLogicButton target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicButtonPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicButtonPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicButtonPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicButtonPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicCactus_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicCactus target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicChest_checkIfOtherHalfExists_d8ad2758(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.checkIfOtherHalfExists(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.util.helper.Direction net_minecraft_core_block_BlockLogicChest_getDirection_0e16897e(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getDirection(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.player.inventory.container.Container net_minecraft_core_block_BlockLogicChest_getInventory_d581ffbb(net.minecraft.core.world.World world, int x, int y, int z) {
        return net.minecraft.core.block.BlockLogicChest.getInventory(world,new net.minecraft.core.world.pos.TilePos(x,y,z));
    }

    public static net.minecraft.core.player.inventory.container.Container net_minecraft_core_block_BlockLogicChest_getInventory_d581ffbb(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getInventory(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicChest_isChest_d8ad275c(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isChest(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicChest_isSingleChest_d8ad275c(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isSingleChest(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicChest_isSingleChestWithDirection_36733fdc(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Direction a1) {
        return target.isSingleChestWithDirection(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicChest_setColor_70f46c46(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicChest_setDefaultDirection_d8ad2758(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.setDefaultDirection(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicChest_setDefaultDirection_d8ad2758(
            net.minecraft.core.world.World world, int x, int y, int z) {
        net.minecraft.core.block.BlockLogicChest.setDefaultDirection(world, new net.minecraft.core.world.pos.TilePos(x, y, z));
    }

    public static void net_minecraft_core_block_BlockLogicChest_setDirection_36733fd8(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Direction a1) {
        target.setDirection(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicChest_setType_7540a6dd(net.minecraft.core.block.BlockLogicChest target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.block.BlockLogicChest.Type a1) {
        target.setType(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }


    public static void net_minecraft_core_block_BlockLogicChest_setType_7540a6dd(
            net.minecraft.core.world.World world, int x, int y, int z, net.minecraft.core.block.BlockLogicChest.Type type) {
        net.minecraft.core.block.BlockLogicChest.setType(world, new net.minecraft.core.world.pos.TilePos(x,y,z), type);
    }

    public static boolean net_minecraft_core_block_BlockLogicChestLegacy_isLegacyChest_d8ad275c(net.minecraft.core.block.BlockLogicChestLegacy target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isLegacyChest(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicChestPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicChestPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicChestPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicChestPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicCropsPumpkin_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicCropsPumpkin target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static boolean net_minecraft_core_block_BlockLogicCropsWheat_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicCropsWheat target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static org.joml.primitives.AABBd net_minecraft_core_block_BlockLogicDoor_getBoundsForRotation_8b93c58b(net.minecraft.core.block.BlockLogicDoor target, int a0, boolean a1) {
        try { return (org.joml.primitives.AABBd) target.getBoundsForRotation(a0, a1); }
        catch (ClassCastException e) { return null; }
    }

    public static int net_minecraft_core_block_BlockLogicDoor_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicDoor target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicDoor_onPoweredBlockChange_3cf8767c(net.minecraft.core.block.BlockLogicDoor target, net.minecraft.core.world.World a0, int x0, int y0, int z0, boolean a1) {
        target.onPoweredBlockChange(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicDoor_setColor_70f46c46(net.minecraft.core.block.BlockLogicDoor target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicDoorPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicDoorPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicDoorPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicDoorPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicFarmland_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicFarmland target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicFence_setColor_70f46c46(net.minecraft.core.block.BlockLogicFence target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicFenceChainlink_isClimbable_d8ad275c(net.minecraft.core.block.BlockLogicFenceChainlink target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isClimbable(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicFenceGate_setColor_70f46c46(net.minecraft.core.block.BlockLogicFenceGate target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicFenceGatePainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicFenceGatePainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicFenceGatePainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicFenceGatePainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicFencePainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicFencePainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicFencePainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicFencePainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicFenceThin_shouldDrawColumn_be9e1197(net.minecraft.core.block.BlockLogicFenceThin target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.shouldDrawColumn(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicFire_animationTick_5221e644(net.minecraft.core.block.BlockLogicFire target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static int net_minecraft_core_block_BlockLogicFire_getFlammability_3cf8369e(net.minecraft.core.block.BlockLogicFire target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1) {
        return target.getFlammability(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicFire_isValidFireLocation_d8ad275c(net.minecraft.core.block.BlockLogicFire target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isValidFireLocation(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicFire_setBurnResult_d8ad2758(net.minecraft.core.block.BlockLogicFire target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.setBurnResult(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_block_BlockLogicFlag_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicFlag target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicFlower_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicFlower target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicFluid_animationTick_5221e644(net.minecraft.core.block.BlockLogicFluid target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicFluid_fizz_d8ad2758(net.minecraft.core.block.BlockLogicFluid target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.fizz(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_block_BlockLogicFluid_getDepth_be9e1186(net.minecraft.core.block.BlockLogicFluid target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.getDepth(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicFurnace_animationTick_5221e644(net.minecraft.core.block.BlockLogicFurnace target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicFurnaceBlast_animationTick_5221e644(net.minecraft.core.block.BlockLogicFurnaceBlast target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static float net_minecraft_core_block_BlockLogicGlowStone_getAmbientOcclusionStrength_be9e1183(net.minecraft.core.block.BlockLogicGlowStone target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.getAmbientOcclusionStrength(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_block_BlockLogicIce_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicIce target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_block_BlockLogicJar_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicJar target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicJukebox_ejectRecord_d8ad2758(net.minecraft.core.block.BlockLogicJukebox target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.ejectRecord(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicJukebox_playRecord_3cf836ab(net.minecraft.core.block.BlockLogicJukebox target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1) {
        target.playRecord(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicLadder_canExistAt_3cf836af(net.minecraft.core.block.BlockLogicLadder target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1) {
        return target.canExistAt(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static net.minecraft.core.util.helper.Side net_minecraft_core_block_BlockLogicLadder_getSideForPlacement_5f8b630c(net.minecraft.core.block.BlockLogicLadder target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getSideForPlacement(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicLadder_isClimbable_d8ad275c(net.minecraft.core.block.BlockLogicLadder target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isClimbable(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicLamp_invertLamp_d8ad2758(net.minecraft.core.block.BlockLogicLamp target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.invertLamp(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicLamp_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicLamp target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicLanternFirefly_animationTick_5221e644(net.minecraft.core.block.BlockLogicLanternFirefly target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static int net_minecraft_core_block_BlockLogicLanternFirefly_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicLanternFirefly target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicLayerLeaves_accumulate_d8ad2758(net.minecraft.core.block.BlockLogicLayerLeaves target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.accumulate(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicLayerSnow_accumulate_d8ad2758(net.minecraft.core.block.BlockLogicLayerSnow target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.accumulate(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static float net_minecraft_core_block_BlockLogicLeavesBase_getAmbientOcclusionStrength_be9e1183(net.minecraft.core.block.BlockLogicLeavesBase target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.getAmbientOcclusionStrength(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicLeavesCacao_canBeansGrow_d8ad275c(net.minecraft.core.block.BlockLogicLeavesCacao target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.canBeansGrow(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicLeavesCacao_harvest_7df91a2e(net.minecraft.core.block.BlockLogicLeavesCacao target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.entity.player.Player a1) {
        return target.harvest(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicLeavesCacao_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicLeavesCacao target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicLeavesCherry_animationTick_5221e644(net.minecraft.core.block.BlockLogicLeavesCherry target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicLeavesCherryFlowering_harvest_7df91a2e(net.minecraft.core.block.BlockLogicLeavesCherryFlowering target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.entity.player.Player a1) {
        return target.harvest(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicLeavesCherryFlowering_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicLeavesCherryFlowering target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicLeavesEucalyptus_animationTick_5221e644(net.minecraft.core.block.BlockLogicLeavesEucalyptus target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicLeavesOak_animationTick_5221e644(net.minecraft.core.block.BlockLogicLeavesOak target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicLeavesShrub_animationTick_5221e644(net.minecraft.core.block.BlockLogicLeavesShrub target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicLever_flip_7df91a2a(net.minecraft.core.block.BlockLogicLever target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.entity.player.Player a1) {
        target.flip(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicMesh_collidesWithEntity_4442a720(net.minecraft.core.block.BlockLogicMesh target, net.minecraft.core.entity.Entity a0, net.minecraft.core.world.World a1, int x0, int y0, int z0) {
        return target.collidesWithEntity(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicMeshGold_collidesWithEntity_4442a720(net.minecraft.core.block.BlockLogicMeshGold target, net.minecraft.core.entity.Entity a0, net.minecraft.core.world.World a1, int x0, int y0, int z0) {
        return target.collidesWithEntity(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicMobSpawnerDeactivated_collidesWithEntity_4442a720(net.minecraft.core.block.BlockLogicMobSpawnerDeactivated target, net.minecraft.core.entity.Entity a0, net.minecraft.core.world.World a1, int x0, int y0, int z0) {
        return target.collidesWithEntity(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicMoss_canMossSpread_d8ad275c(net.minecraft.core.block.BlockLogicMoss target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.canMossSpread(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicMoss_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicMoss target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicMotionSensor_animationTick_5221e644(net.minecraft.core.block.BlockLogicMotionSensor target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicMud_canFallBelow_d8ad275c(net.minecraft.core.block.BlockLogicMud target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.canFallBelow(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicMushroom_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicMushroom target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicNote_changePitch_3cf836ab(net.minecraft.core.block.BlockLogicNote target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1) {
        target.changePitch(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicNote_triggerEvent_620f11b8(net.minecraft.core.block.BlockLogicNote target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1, int a2) {
        target.triggerEvent(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1, a2);
    }

    public static void net_minecraft_core_block_BlockLogicNote_triggerNote_d8ad2758(net.minecraft.core.block.BlockLogicNote target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.triggerNote(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicOreRedstone_animationTick_5221e644(net.minecraft.core.block.BlockLogicOreRedstone target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicPlanks_setColor_70f46c46(net.minecraft.core.block.BlockLogicPlanks target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicPlanksPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicPlanksPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicPlanksPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicPlanksPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicPortal_animationTick_5221e644(net.minecraft.core.block.BlockLogicPortal target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static net.minecraft.core.util.helper.DyeColor net_minecraft_core_block_BlockLogicPortal_getColor_4b2456a6(net.minecraft.core.block.BlockLogicPortal target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicPortal_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicPortal target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicPortal_setColor_70f46c46(net.minecraft.core.block.BlockLogicPortal target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicPortal_tryToCreatePortal_70f46c4a(net.minecraft.core.block.BlockLogicPortal target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        return target.tryToCreatePortal(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static int net_minecraft_core_block_BlockLogicPressurePlate_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicPressurePlate target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicPressurePlate_setColor_70f46c46(net.minecraft.core.block.BlockLogicPressurePlate target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicPressurePlatePainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicPressurePlatePainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicPressurePlatePainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicPressurePlatePainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicPumice_animationTick_5221e644(net.minecraft.core.block.BlockLogicPumice target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicPumice_inLava_d8ad275c(net.minecraft.core.block.BlockLogicPumice target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.inLava(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicPumice_inWater_d8ad275c(net.minecraft.core.block.BlockLogicPumice target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.inWater(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_block_BlockLogicPumpkinRedstone_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicPumpkinRedstone target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_block_BlockLogicRail_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicRail target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicRail_isRailBlockAt_d8ad275c(net.minecraft.core.block.BlockLogicRail target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isRailBlockAt(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicRedstone_animationTick_5221e644(net.minecraft.core.block.BlockLogicRedstone target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicRepeater_animationTick_5221e644(net.minecraft.core.block.BlockLogicRepeater target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicRope_isClimbable_d8ad275c(net.minecraft.core.block.BlockLogicRope target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isClimbable(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicRope_pickUpRope_7df91a2a(net.minecraft.core.block.BlockLogicRope target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.entity.player.Player a1) {
        target.pickUpRope(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicRotatable_setDefaultDirection_d8ad2758(net.minecraft.core.block.BlockLogicRotatable target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.setDefaultDirection(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicSaplingBase_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingBase target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicSaplingBase_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicSaplingBase target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingBirch_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingBirch target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingCacao_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingCacao target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingCherry_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingCherry target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingEucalyptus_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingEucalyptus target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingOak_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingOak target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingPalm_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingPalm target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingPine_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingPine target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingRetro_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingRetro target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingShrub_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingShrub target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSaplingThorn_growTree_5221e644(net.minecraft.core.block.BlockLogicSaplingThorn target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.growTree(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static int net_minecraft_core_block_BlockLogicSign_getPistonPushReaction_d8ad274b(net.minecraft.core.block.BlockLogicSign target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicSign_setColor_70f46c46(net.minecraft.core.block.BlockLogicSign target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSignPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicSignPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicSignPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicSignPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSlab_animationTick_5221e644(net.minecraft.core.block.BlockLogicSlab target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicSlab_renderAsNormalBlockOnCondition_be9e1197(net.minecraft.core.block.BlockLogicSlab target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.renderAsNormalBlockOnCondition(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicSlabPaintable_setColor_70f46c46(net.minecraft.core.block.BlockLogicSlabPaintable target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSlabPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicSlabPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicSlabPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicSlabPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicSpikes_collidesWithEntity_4442a720(net.minecraft.core.block.BlockLogicSpikes target, net.minecraft.core.entity.Entity a0, net.minecraft.core.world.World a1, int x0, int y0, int z0) {
        return target.collidesWithEntity(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicSponge_animationTick_5221e644(net.minecraft.core.block.BlockLogicSponge target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicSponge_inHot_d8ad275c(net.minecraft.core.block.BlockLogicSponge target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.inHot(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicSponge_inWater_d8ad275c(net.minecraft.core.block.BlockLogicSponge target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.inWater(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicStairs_animationTick_5221e644(net.minecraft.core.block.BlockLogicStairs target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static float net_minecraft_core_block_BlockLogicStairs_getAmbientOcclusionStrength_be9e1183(net.minecraft.core.block.BlockLogicStairs target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        return target.getAmbientOcclusionStrength(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicStairsPaintable_setColor_70f46c46(net.minecraft.core.block.BlockLogicStairsPaintable target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicStairsPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicStairsPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicStairsPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicStairsPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicStone_animationTick_5221e644(net.minecraft.core.block.BlockLogicStone target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicSugarcane_growReedOnTop_d8ad2758(net.minecraft.core.block.BlockLogicSugarcane target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.growReedOnTop(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogicSugarcane_onBonemealUsed_cf44eddc(net.minecraft.core.block.BlockLogicSugarcane target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3, double a4, double a5) {
        return target.onBonemealUsed(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3, a4, a5);
    }

    public static void net_minecraft_core_block_BlockLogicTNT_ignite_3cf8767c(net.minecraft.core.block.BlockLogicTNT target, net.minecraft.core.world.World a0, int x0, int y0, int z0, boolean a1) {
        target.ignite(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicTorch_animationTick_5221e644(net.minecraft.core.block.BlockLogicTorch target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static int net_minecraft_core_block_BlockLogicTorch_getDefaultOrientation_d8ad274b(net.minecraft.core.block.BlockLogicTorch target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getDefaultOrientation(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicTorchRedstone_animationTick_5221e644(net.minecraft.core.block.BlockLogicTorchRedstone target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_BlockLogicTrapDoor_isClimbable_d8ad275c(net.minecraft.core.block.BlockLogicTrapDoor target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.isClimbable(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicTrapDoor_setColor_70f46c46(net.minecraft.core.block.BlockLogicTrapDoor target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicTrapDoorPainted_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicTrapDoorPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_BlockLogicTrapDoorPainted_setColor_70f46c46(net.minecraft.core.block.BlockLogicTrapDoorPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicTrommel_animationTick_5221e644(net.minecraft.core.block.BlockLogicTrommel target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicWireRedstone_animationTick_5221e644(net.minecraft.core.block.BlockLogicWireRedstone target, net.minecraft.core.world.World a0, int x0, int y0, int z0, java.util.Random a1) {
        target.animationTick(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_block_BlockLogicWool_removeDye_d8ad2758(net.minecraft.core.block.BlockLogicWool target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        target.removeDye(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_IPainted_setColor_70f46c46(net.minecraft.core.block.IPainted target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.DyeColor a1) {
        target.setColor(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static int net_minecraft_core_block_piston_BlockLogicPistonBase_getPistonPushReaction_d8ad274b(net.minecraft.core.block.piston.BlockLogicPistonBase target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_piston_BlockLogicPistonBase_triggerEvent_620f11b8(net.minecraft.core.block.piston.BlockLogicPistonBase target, net.minecraft.core.world.World a0, int x0, int y0, int z0, int a1, int a2) {
        target.triggerEvent(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1, a2);
    }

    public static int net_minecraft_core_block_piston_BlockLogicPistonHead_getPistonPushReaction_d8ad274b(net.minecraft.core.block.piston.BlockLogicPistonHead target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.getPistonPushReaction(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.support.ISupport net_minecraft_core_block_support_ISupportable_getSupportConstraint_9cd5838f(net.minecraft.core.block.support.ISupportable target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.getSupportConstraint(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static boolean net_minecraft_core_block_support_ISupportable_isSupported_a44b4fc6(net.minecraft.core.block.support.ISupportable target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1) {
        return target.isSupported(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_core_entity_Mob_getPosition_68d4b4af(net.minecraft.core.entity.Mob target, float a0, boolean a1) {
        org.joml.Vector3dc v = target.getPosition(a0, a1);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_core_entity_Mob_getViewVector_0fe331d1(net.minecraft.core.entity.Mob target, float a0) {
        org.joml.Vector3dc v = target.getViewVector(a0);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static void net_minecraft_core_entity_player_Player_displayMobPickerScreen_4868d30e(net.minecraft.core.entity.player.Player target, int x0, int y0, int z0) {
        target.displayMobPickerScreen(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_entity_player_Player_displayWorkbenchScreen_4868d30e(net.minecraft.core.entity.player.Player target, int x0, int y0, int z0) {
        target.displayWorkbenchScreen(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_core_entity_vehicle_EntityMinecart_getPos_8e8bfc4f(net.minecraft.core.entity.vehicle.EntityMinecart target, double a0, double a1, double a2) {
        org.joml.Vector3dc v = target.getPos(a0, a1, a2);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_core_entity_vehicle_EntityMinecart_getPosOffs_0ed90cdb(net.minecraft.core.entity.vehicle.EntityMinecart target, double a0, double a1, double a2, double a3) {
        org.joml.Vector3dc v = target.getPosOffs(a0, a1, a2, a3);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static boolean net_minecraft_core_item_tool_ItemToolHoe_till_1beb8c1c(net.minecraft.core.item.tool.ItemToolHoe target, net.minecraft.core.item.ItemStack a0, net.minecraft.core.entity.player.Player a1, net.minecraft.core.world.World a2, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a3) {
        return target.till(a0, a1, a2, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a3);
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_core_net_command_CommandSource_getCoordinates_98ffb7e5(net.minecraft.core.net.command.CommandSource target, boolean a0) {
        org.joml.Vector3dc v = target.getCoordinates(a0);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static net.minecraft.core.world.biome.Biome net_minecraft_core_world_BlocksContainer_getBlockBiome_56ebd8ff(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0) {
        return target.getBlockBiome(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.material.Material net_minecraft_core_world_BlocksContainer_getBlockMaterial_e8817d46(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0) {
        return target.getBlockMaterial(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static float net_minecraft_core_world_BlocksContainer_getBrightness_c4b201a5(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0, int a0) {
        return target.getBrightness(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0);
    }

    public static float net_minecraft_core_world_BlocksContainer_getLightBrightness_4868d2fe(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0) {
        return target.getLightBrightness(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_world_BlocksContainer_getSavedLightValue_551a84de(net.minecraft.core.world.BlocksContainer target, net.minecraft.core.enums.LightLayer a0, int x0, int y0, int z0) {
        return target.getSavedLightValue(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.entity.TileEntity net_minecraft_core_world_BlocksContainer_getTileEntity_bf6e4238(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0) {
        return target.getTileEntity(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_BlocksContainer_isBlockNormalCube_4868d312(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0) {
        return target.isBlockNormalCube(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_BlocksContainer_isBlockOpaqueCube_4868d312(net.minecraft.core.world.BlocksContainer target, int x0, int y0, int z0) {
        return target.isBlockOpaqueCube(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.world.biome.Biome net_minecraft_core_world_World_getBlockBiome_56ebd8ff(net.minecraft.core.world.World target, int x0, int y0, int z0) {
        return target.getBlockBiome(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.material.Material net_minecraft_core_world_World_getBlockMaterial_e8817d46(net.minecraft.core.world.World target, int x0, int y0, int z0) {
        return target.getBlockMaterial(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static float net_minecraft_core_world_World_getBrightness_c4b201a5(net.minecraft.core.world.World target, int x0, int y0, int z0, int a0) {
        return target.getBrightness(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0);
    }

    public static float net_minecraft_core_world_World_getLightBrightness_4868d2fe(net.minecraft.core.world.World target, int x0, int y0, int z0) {
        return target.getLightBrightness(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_world_World_getSavedLightValue_551a84de(net.minecraft.core.world.World target, net.minecraft.core.enums.LightLayer a0, int x0, int y0, int z0) {
        return target.getSavedLightValue(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.entity.TileEntity net_minecraft_core_world_World_getTileEntity_bf6e4238(net.minecraft.core.world.World target, int x0, int y0, int z0) {
        return target.getTileEntity(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_World_isBlockNormalCube_4868d312(net.minecraft.core.world.World target, int x0, int y0, int z0) {
        return target.isBlockNormalCube(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_World_isBlockOpaqueCube_4868d312(net.minecraft.core.world.World target, int x0, int y0, int z0) {
        return target.isBlockOpaqueCube(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_world_World_scheduleBlockUpdate_d18ea7ee(net.minecraft.core.world.World target, int a0, int a1, int a2, int a3, int a4) {
        target.scheduleBlockUpdate(a0, a1, a2, a3, (long) a4);
    }

    public static void net_minecraft_core_world_World_setLightValue_4e368b78(net.minecraft.core.world.World target, net.minecraft.core.enums.LightLayer a0, int x0, int y0, int z0, int a1) {
        target.setLightValue(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1);
    }

    public static void net_minecraft_core_world_World_setTileEntity_9790517e(net.minecraft.core.world.World target, int x0, int y0, int z0, net.minecraft.core.block.entity.TileEntity a0) {
        target.setTileEntity(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0);
    }

    public static boolean net_minecraft_core_world_World_hasSignal_5cc9ddd0(net.minecraft.core.world.World target, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a0) {
        return target.hasSignal(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0);
    }

    public static net.minecraft.core.world.biome.Biome net_minecraft_core_world_chunk_ChunkCache_getBlockBiome_56ebd8ff(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.getBlockBiome(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_chunk_ChunkCache_getBlockLitInteriorSurface_4868d312(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.getBlockLitInteriorSurface(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.material.Material net_minecraft_core_world_chunk_ChunkCache_getBlockMaterial_e8817d46(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.getBlockMaterial(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static float net_minecraft_core_world_chunk_ChunkCache_getBrightness_c4b201a5(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0, int a0) {
        return target.getBrightness(new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a0);
    }

    public static float net_minecraft_core_world_chunk_ChunkCache_getLightBrightness_4868d2fe(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.getLightBrightness(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static int net_minecraft_core_world_chunk_ChunkCache_getSavedLightValue_551a84de(net.minecraft.core.world.chunk.ChunkCache target, net.minecraft.core.enums.LightLayer a0, int x0, int y0, int z0) {
        return target.getSavedLightValue(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.block.entity.TileEntity net_minecraft_core_world_chunk_ChunkCache_getTileEntity_bf6e4238(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.getTileEntity(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_chunk_ChunkCache_isBlockNormalCube_4868d312(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.isBlockNormalCube(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_chunk_ChunkCache_isBlockOpaqueCube_4868d312(net.minecraft.core.world.chunk.ChunkCache target, int x0, int y0, int z0) {
        return target.isBlockOpaqueCube(new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_generate_feature_WorldFeatureAlgae_place_4b8427b0(net.minecraft.core.world.generate.feature.WorldFeatureAlgae target, net.minecraft.core.world.World a0, java.util.Random a1, int x0, int y0, int z0) {
        return target.place(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_generate_feature_WorldFeatureFire_place_4b8427b0(net.minecraft.core.world.generate.feature.WorldFeatureFire target, net.minecraft.core.world.World a0, java.util.Random a1, int x0, int y0, int z0) {
        return target.place(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_generate_feature_WorldFeatureGlowstoneA_place_4b8427b0(net.minecraft.core.world.generate.feature.WorldFeatureGlowstone target, net.minecraft.core.world.World a0, java.util.Random a1, int x0, int y0, int z0) {
        return target.place(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_generate_feature_WorldFeatureGlowstoneB_place_4b8427b0(net.minecraft.core.world.generate.feature.WorldFeatureGlowstone target, net.minecraft.core.world.World a0, java.util.Random a1, int x0, int y0, int z0) {
        return target.place(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_generate_feature_WorldFeatureOre_place_4b8427b0(net.minecraft.core.world.generate.feature.WorldFeatureOre target, net.minecraft.core.world.World a0, java.util.Random a1, int x0, int y0, int z0) {
        return target.place(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_world_generate_feature_WorldFeatureSponge_place_4b8427b0(net.minecraft.core.world.generate.feature.WorldFeatureSponge target, net.minecraft.core.world.World a0, java.util.Random a1, int x0, int y0, int z0) {
        return target.place(a0, a1, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static net.minecraft.core.util.phys.Vec3 net_minecraft_core_world_pathfinder_Path_getPos_14e96797(net.minecraft.core.world.pathfinder.Path target, net.minecraft.core.entity.Entity a0) {
        org.joml.Vector3dc v = target.getPos(a0);
        return v == null ? null : net.minecraft.core.util.phys.Vec3.getPermanentVec3(v.x(), v.y(), v.z());
    }

    public static org.joml.primitives.AABBd net_minecraft_core_block_Block_getBlockBoundsFromState_593d9978(net.minecraft.core.block.Block target, net.minecraft.core.world.WorldSource a0, int x0, int y0, int z0) {
        try { return (org.joml.primitives.AABBd) target.getBoundsFromState(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0)); }
        catch (ClassCastException e) { return target.getBoundsRaw(); }
    }

    public static boolean net_minecraft_core_block_Block_canBlockStay_d8ad275c(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.canPlaceAt(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static void net_minecraft_core_block_Block_onBlockPlacedByMob_e80f732f(net.minecraft.core.block.Block target, net.minecraft.core.world.World a0, int x0, int y0, int z0, net.minecraft.core.util.helper.Side a1, net.minecraft.core.entity.Mob a2, double a3, double a4) {
        target.onPlacedByMob(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0), a1, a2, a3, a4);
    }

    public static boolean net_minecraft_core_block_BlockLogic_canBlockStay_d8ad275c(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.canPlaceAt(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

    public static boolean net_minecraft_core_block_BlockLogic_canPlaceBlockAt_d8ad275c(net.minecraft.core.block.BlockLogic target, net.minecraft.core.world.World a0, int x0, int y0, int z0) {
        return target.canPlaceAt(a0, new net.minecraft.core.world.pos.TilePos(x0, y0, z0));
    }

}
