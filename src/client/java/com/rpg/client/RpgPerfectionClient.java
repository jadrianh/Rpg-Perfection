package com.rpg.client;

import com.rpg.RpgPerfection;
import com.rpg.client.netcode.ClientDialogueNetcode;
import com.rpg.client.update.UpdateChecker;
import com.rpg.client.render.armor.BarrelChestplateArmorModelRenderer;
import com.rpg.client.render.armor.BarrelChestplateItemModelRenderer;
import com.rpg.client.render.armor.SimpleAzItemRenderer;
import com.rpg.client.render.balloon.TreasureBalloonModel;
import com.rpg.client.render.balloon.TreasureBalloonRenderer;
import com.rpg.client.render.bear.GrizzlyBearModel;
import com.rpg.client.render.bear.GrizzlyBearRenderer;
import com.rpg.client.render.boss.voras.VorasBabyRenderer;
import com.rpg.client.render.boss.voras.VorasBossRenderer;
import com.rpg.client.render.boss.voras.VorasCrateRenderer;
import com.rpg.client.render.boss.voras.VorasEggSacRenderer;
import com.rpg.client.render.boss.voras.VorasLegRenderer;
import com.rpg.client.render.boss.voras.VorasTombstoneRenderer;
import com.rpg.client.render.boss.voras.VorasUndeadBossRenderer;
import com.rpg.client.render.crocodile.CrocodileModel;
import com.rpg.client.render.crocodile.CrocodileRenderer;
import com.rpg.client.render.illager.EnchanterModel;
import com.rpg.client.render.illager.EnchanterRenderer;
import com.rpg.client.render.illager.IceChunkModel;
import com.rpg.client.render.illager.IceChunkRenderer;
import com.rpg.client.render.illager.IceologerModel;
import com.rpg.client.render.illager.IceologerRenderer;
import com.rpg.client.render.marine.CrabModel;
import com.rpg.client.render.marine.CrabRenderer;
import com.rpg.client.render.marine.JellyfishModel;
import com.rpg.client.render.marine.JellyfishRenderer;
import com.rpg.client.render.marine.TideguardModel;
import com.rpg.client.render.marine.TideguardRenderer;
import com.rpg.client.render.zombee.ZombeeModel;
import com.rpg.client.render.zombee.ZombeeRenderer;
import com.rpg.client.render.cave.RatModel;
import com.rpg.client.render.cave.RatRenderer;
import com.rpg.client.render.cave.DeeperModel;
import com.rpg.client.render.cave.DeeperRenderer;
import com.rpg.client.render.cave.EvendeeperModel;
import com.rpg.client.render.wanderingeye.WanderingEyeModel;
import com.rpg.client.render.cave.EvendeeperRenderer;
import com.rpg.client.render.npc.DynamicAzNpcRenderer;
import com.rpg.client.render.soul_corrupted.SoulCorruptedCreeperRenderer;
import com.rpg.client.render.soul_corrupted.SoulCorruptedSkeletonRenderer;
import com.rpg.client.render.soul_corrupted.SoulCorruptedZombieRenderer;
import com.rpg.client.render.spider.DungeonSpiderRenderer;
import com.rpg.client.render.spider.SpiderModelLayers;
import com.rpg.client.render.spider.SpiderWebModel;
import com.rpg.client.render.spider.SpiderWebProjectileModel;
import com.rpg.client.render.spider.SpiderWebProjectileRenderer;
import com.rpg.client.render.spider.SpiderWebRenderer;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.client.render.tiger.TigerModel;
import com.rpg.client.render.tiger.TigerRenderer;
import com.rpg.client.render.black_bear.BlackBearRenderer;
import com.rpg.client.render.ice_golem.IceGolemRenderer;
import com.rpg.client.render.sand_golem.SandGolemRenderer;
import com.rpg.client.render.sand_golem.SandstoneBoulderRenderer;
import com.rpg.client.render.goblin.DynamiteProjectileRenderer;
import com.rpg.client.render.werewolf.WerewolfModel;
import com.rpg.client.render.werewolf.WerewolfRenderer;
import com.rpg.client.render.dragullager.DragullagerModel;
import com.rpg.client.render.dragullager.DragullagerRenderer;
import com.rpg.client.render.predator.dragullager.VampireBatRenderer;
import com.rpg.client.render.wanderingeye.WanderingEyeRenderer;
import com.rpg.client.resource.NpcModelReloadListener;
import mod.azure.azurelib.render.armor.AzArmorRenderer;
import mod.azure.azurelib.render.armor.AzArmorRendererConfig;
import mod.azure.azurelib.render.armor.AzArmorRendererPipeline;
import mod.azure.azurelib.render.armor.AzArmorRendererRegistry;
import mod.azure.azurelib.render.item.AzItemRendererConfig;
import mod.azure.azurelib.render.item.AzItemRendererRegistry;
import com.rpg.client.ui.blacksmith.BlacksmithScreen;
import com.rpg.client.ui.cooking.GrillScreen;
import com.rpg.client.ui.hud.EmeraldBadgeRenderer;
import com.rpg.client.render.architecture.RopeKnotBlockEntityRenderer;
import com.rpg.client.render.architecture.BookPileBlockEntityRenderer;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModBlocks;
import com.rpg.registry.ModBlockEntities;
import com.rpg.registry.ModMenuTypes;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import java.util.List;
import com.rpg.client.ui.hud.EmeraldBankHudOverlay;
import com.rpg.equipment.armorset.ArmorSetManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

public class RpgPerfectionClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        com.rpg.client.jei.GrillRecipeClientCache.registerReceiver();
        UpdateChecker.initialize();

        // 1. Recargador de definiciones de modelos
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "npc_models_reloader"),
            new NpcModelReloadListener()
        );

        // 2. Registro del renderizador de AzureLib para el NPC y renderizador nativo del Tigre, Oso Grizzly y Cocodrilo
        ModelLayerRegistry.registerModelLayer(ModModelLayers.TIGER, TigerModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.GRIZZLY_BEAR, GrizzlyBearModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.CROCODILE, CrocodileModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.ENCHANTER, EnchanterModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.ICEOLOGER, IceologerModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.ICE_CHUNK, IceChunkModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SpiderModelLayers.SPIDER_WEB, SpiderWebModel::getTexturedModelData);
        ModelLayerRegistry.registerModelLayer(SpiderModelLayers.SPIDER_WEB_PROJECTILE, SpiderWebProjectileModel::getTexturedModelData);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.TREASURE_BALLOON, TreasureBalloonModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.WEREWOLF, WerewolfModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.DRAGULLAGER, DragullagerModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.CRAB, CrabModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.JELLYFISH, JellyfishModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.TIDEGUARD, TideguardModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.ZOMBEE, ZombeeModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.RAT, RatModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.DEEPER, DeeperModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.EVENDEEPER, EvendeeperModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayers.WANDERING_EYE, WanderingEyeModel::createBodyLayer);
        EntityRenderers.register(ModEntities.TIGER, TigerRenderer::new);
        EntityRenderers.register(ModEntities.SEAT, com.rpg.client.render.deco.SeatEntityRenderer::new);
        EntityRenderers.register(ModEntities.GRIZZLY_BEAR, GrizzlyBearRenderer::new);
        EntityRenderers.register(ModEntities.CROCODILE, CrocodileRenderer::new);
        EntityRenderers.register(ModEntities.ENCHANTER, EnchanterRenderer::new);
        EntityRenderers.register(ModEntities.ICEOLOGER, IceologerRenderer::new);
        EntityRenderers.register(ModEntities.ICE_CHUNK, IceChunkRenderer::new);
        EntityRenderers.register(ModEntities.DUNGEON_SPIDER, DungeonSpiderRenderer::new);
        EntityRenderers.register(ModEntities.SPIDER_WEB, SpiderWebRenderer::new);
        EntityRenderers.register(ModEntities.SPIDER_WEB_PROJECTILE, SpiderWebProjectileRenderer::new);
        EntityRenderers.register(ModEntities.TREASURE_BALLOON, TreasureBalloonRenderer::new);
        EntityRenderers.register(ModEntities.CRAB, CrabRenderer::new);
        EntityRenderers.register(ModEntities.JELLYFISH, JellyfishRenderer::new);
        EntityRenderers.register(ModEntities.TIDEGUARD, TideguardRenderer::new);
        EntityRenderers.register(ModEntities.TIDEGUARD_WATER_PROJECTILE, NoopRenderer::new);
        EntityRenderers.register(ModEntities.ZOMBEE, ZombeeRenderer::new);
        EntityRenderers.register(ModEntities.RAT, RatRenderer::new);
        EntityRenderers.register(ModEntities.DEEPER, DeeperRenderer::new);
        EntityRenderers.register(ModEntities.EVENDEEPER, EvendeeperRenderer::new);
        EntityRenderers.register(RpgPerfection.NPC_ENTITY, DynamicAzNpcRenderer::new);

        // Registro de Mobs Corruptos de Alma
        EntityRenderers.register(ModEntities.SOUL_CORRUPTED_ZOMBIE, SoulCorruptedZombieRenderer::new);
        EntityRenderers.register(ModEntities.SOUL_CORRUPTED_SKELETON, SoulCorruptedSkeletonRenderer::new);
        EntityRenderers.register(ModEntities.SOUL_CORRUPTED_CREEPER, SoulCorruptedCreeperRenderer::new);

        // Registro de Mobs Tanda 2 (Black Bear, Ice Golem, Werewolf, Dragullager, Sangre y Vampiro)
        EntityRenderers.register(ModEntities.BLACK_BEAR, BlackBearRenderer::new);
        EntityRenderers.register(ModEntities.ICE_GOLEM, IceGolemRenderer::new);
        EntityRenderers.register(ModEntities.SAND_GOLEM, SandGolemRenderer::new);
        EntityRenderers.register(ModEntities.SANDSTONE_BOULDER, SandstoneBoulderRenderer::new);
        EntityRenderers.register(ModEntities.DYNAMITE_PROJECTILE, DynamiteProjectileRenderer::new);
        EntityRenderers.register(ModEntities.WEREWOLF, WerewolfRenderer::new);
        EntityRenderers.register(ModEntities.DRAGULLAGER, DragullagerRenderer::new);
        EntityRenderers.register(ModEntities.BLOOD_PROJECTILE, NoopRenderer::new);
        EntityRenderers.register(ModEntities.VAMPIRE_BAT, VampireBatRenderer::new);
        EntityRenderers.register(ModEntities.WANDERING_EYE, WanderingEyeRenderer::new);

        // Registro de Mobs de Ice Cave y Desert Cave
        com.rpg.client.caves.ice.IceCaveClient.init();
        com.rpg.client.caves.desert.DesertCaveClient.init();

        // Patrullas goblin (SPEC-17)
        com.rpg.client.render.goblin.GoblinRenderers.register();

        // Orco elite
        com.rpg.client.render.orc.OrcRenderers.register();

        // Renderizador de Rope Knot (renderiza el fence/wall subyacente)
        BlockEntityRendererRegistry.register(
            ModBlockEntities.ROPE_KNOT_BLOCK_ENTITY,
            RopeKnotBlockEntityRenderer::new
        );

        // Renderizador de Book Pile (1:1 Supplementaries con rotaciones, variantes y glint)
        BlockEntityRendererRegistry.register(
            ModBlockEntities.BOOK_PILE_BLOCK_ENTITY,
            BookPileBlockEntityRenderer::new
        );

        // Renderizador de Trampa para Peces (cebo en el fondo y pez nadando en el centro)
        BlockEntityRendererRegistry.register(
            ModBlockEntities.FISHTRAP_BLOCK_ENTITY,
            com.rpg.client.render.fishtrap.FishtrapBlockEntityRenderer::new
        );

        BlockEntityRendererRegistry.register(
            ModBlockEntities.LAMPOST_BLOCK_ENTITY,
            com.rpg.client.render.deco.LampostRenderer::new
        );

        BlockEntityRendererRegistry.register(
            ModBlockEntities.BANNER_BLOCK_ENTITY,
            com.rpg.client.render.deco.BannerRenderer::new
        );

        // Renderizador de Vasijas Decoradas personalizadas (materiales y terracota vidriada)
        BlockEntityRendererRegistry.register(
            net.minecraft.world.level.block.entity.BlockEntityTypes.DECORATED_POT,
            com.rpg.client.renderer.pot.CustomDecoratedPotRenderer::new
        );

        // Renderizador animado de AzureLib para el Cofre de Tesoro unificado
        BlockEntityRendererRegistry.register(
            ModBlockEntities.TREASURE_CHEST_BLOCK_ENTITY,
            com.rpg.client.render.treasure.TreasureChestRenderer::new
        );

        // Registro de partículas de alma ascendente (Soul y Crimson)
        net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(
            com.rpg.registry.ModParticleTypes.SOUL_ASCENDING,
            com.rpg.client.particle.SoulAscendingParticle.Provider::new
        );
        net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry.getInstance().register(
            com.rpg.registry.ModParticleTypes.CRIMSON_ASCENDING,
            com.rpg.client.particle.CrimsonAscendingParticle.Provider::new
        );

        // Registro de proyectiles y entidades de Voras (Fase 2)
        EntityRenderers.register(ModEntities.VORAS_VENOM_PROJECTILE, NoopRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_WEB_PROJECTILE, NoopRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_EGG_SAC, VorasEggSacRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_BABY, VorasBabyRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_LEG, VorasLegRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_TOMBSTONE, VorasTombstoneRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_CRATE, VorasCrateRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_BOSS, VorasBossRenderer::new);
        EntityRenderers.register(ModEntities.VORAS_UNDEAD_BOSS, VorasUndeadBossRenderer::new);

        MenuScreens.register(ModMenuTypes.GRILL_MENU, GrillScreen::new);
        MenuScreens.register(ModMenuTypes.BLACKSMITH_MENU, BlacksmithScreen::new);
        com.rpg.blacksmith.menu.BlacksmithMenu.clientBalanceSupplier = com.rpg.client.economy.ClientBankData::getBalance;
        MenuScreens.register(ModMenuTypes.SHOP_MENU, com.rpg.client.ui.shop.ShopScreen::new);
        MenuScreens.register(ModMenuTypes.BACKPACK_MENU, com.rpg.client.ui.backpack.BackpackScreen::new);
        MenuScreens.register(ModMenuTypes.SATCHEL_MENU, com.rpg.client.ui.satchel.SatchelScreen::new);

        // Tintado por bioma para las hojas de Baobab y Palmera
        BlockColorRegistry.register(
            List.of(BlockTintSources.foliage()),
            ModBlocks.BAOBAB_LEAVES,
            ModBlocks.PALM_LEAVES
        );

        // 3. Receptores de red del cliente para dialogos, banco y artefactos
        ClientDialogueNetcode.registerReceivers();
        com.rpg.client.netcode.ClientArtifactNetcode.registerReceivers();
        com.rpg.client.netcode.ClientDungeonNetcode.registerReceivers();
        com.rpg.client.netcode.ClientBloodMoonNetcode.registerReceivers();
        com.rpg.client.netcode.ClientTreasureChestNetcode.register();
        com.rpg.client.key.ArtifactKeyBindings.init();
        com.rpg.client.key.BackpackKeyBinding.init();
        com.rpg.client.key.SatchelKeyBinding.init();
        com.rpg.client.key.PresetRecoveryKeyBinding.init();
        com.rpg.client.netcode.ClientTemperatureNetcode.registerReceivers();
        // 3a. Ticks de cliente para hotkeys, zoom e iluminacion dinamica
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            com.rpg.client.key.ArtifactKeyBindings.clientTick(client);
            com.rpg.client.key.BackpackKeyBinding.clientTick(client);
            com.rpg.client.key.SatchelKeyBinding.clientTick(client);
            com.rpg.client.render.zoom.SpyglassZoomHandler.clientTick();
            com.rpg.client.render.light.DynamicLightingEngine.clientTick(client);
        });

        // 3b. Capa de renderizado 3D de artefactos y mochilas para el jugador
        com.rpg.client.render.backpack.BackpackModelRegistry.registerModelLoadingPlugin();
        com.rpg.client.render.satchel.SatchelModelRegistry.registerModelLoadingPlugin();

        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer<?> avatarRenderer) {
                registrationHelper.register(new com.rpg.client.render.artifact.ArtifactRenderLayer(
                    (net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel>) (Object) avatarRenderer,
                    context
                ));
                registrationHelper.register(new com.rpg.client.render.backpack.BackpackRenderLayer(
                    (net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel>) (Object) avatarRenderer,
                    context
                ));
                registrationHelper.register(new com.rpg.client.render.satchel.SatchelRenderLayer(
                    (net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.AvatarRenderState, net.minecraft.client.model.player.PlayerModel>) (Object) avatarRenderer,
                    context
                ));
            } else if (entityRenderer instanceof net.minecraft.client.renderer.entity.WanderingTraderRenderer traderRenderer) {
                registrationHelper.register(new com.rpg.client.render.backpack.WanderingTraderBackpackRenderLayer(
                    traderRenderer,
                    context
                ));
            }
        });

        // 4. Inyeccion del HUD de esmeraldas en la interfaz del juego
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "emerald_hud"),
            new EmeraldBankHudOverlay()
        );

        // 4b. Inyeccion del HUD y overlay de Furia (Guante de Furia)
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rage_hud"),
            new com.rpg.client.combat.RageHudOverlay()
        );

        // 4c. Inyeccion del HUD y overlay de la Bolsa (Satchel)
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_hotbar"),
            new com.rpg.client.render.satchel.SatchelHotbarOverlay()
        );

        // 4d. Inyeccion del HUD de temperatura
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "temperature_hud"),
            new com.rpg.client.ui.hud.TemperatureHudOverlay()
        );

        // 5. Inyeccion del badge de saldo exclusivamente en el inventario del jugador (survival)
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof InventoryScreen) {
                ScreenEvents.afterExtract(screen).register((scr, extractor, mouseX, mouseY, delta) -> {
                    EmeraldBadgeRenderer.render(extractor, scr, mouseX, mouseY);
                });
            }
        });

        // 6. Registro de renderizadores de armaduras e items de AzureLib (Set Caballero Barril)
        Identifier helmetGeo = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/wooden_bucket_helmet.geo.json");
        Identifier helmetTex = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/models/armor/wooden_bucket_helmet.png");

        Identifier chestplateGeo = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "geo/barrel_chestplate.geo.json");
        Identifier chestplateTex = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/models/armor/barrel_chestplate.png");

        // Renderizadores de Armadura en el jugador (HumanoidArmorLayer)
        AzArmorRenderer helmetArmorRenderer = new AzArmorRenderer(
            AzArmorRendererConfig.builder(helmetGeo, helmetTex).build()
        );
        AzArmorRendererRegistry.register(ModItems.WOODEN_BUCKET_HELMET, () -> helmetArmorRenderer);

        AzArmorRenderer chestplateArmorRenderer = new AzArmorRenderer(
            AzArmorRendererConfig.builder(chestplateGeo, chestplateTex)
                .setModelRenderer((pipeline, layer) -> new BarrelChestplateArmorModelRenderer((AzArmorRendererPipeline) pipeline, layer))
                .build()
        );
        AzArmorRendererRegistry.register(ModItems.BARREL_CHESTPLATE, () -> chestplateArmorRenderer);

        // Renderizadores de Item 3D en Inventario/Manos (SpecialModelRenderer)
        SimpleAzItemRenderer helmetItemRenderer = new SimpleAzItemRenderer(
            AzItemRendererConfig.builder(helmetGeo, helmetTex)
                .setPrerenderEntry(context -> {
                    context.poseStack().translate(0, -33.0f / 16f, 0);
                    return context;
                })
                .build()
        );
        AzItemRendererRegistry.register(ModItems.WOODEN_BUCKET_HELMET, () -> helmetItemRenderer);

        SimpleAzItemRenderer chestplateItemRenderer = new SimpleAzItemRenderer(
            AzItemRendererConfig.builder(chestplateGeo, chestplateTex)
                .setModelRenderer((pipeline, layer) -> new BarrelChestplateItemModelRenderer((mod.azure.azurelib.render.item.AzItemRendererPipeline) pipeline, layer))
                .setPrerenderEntry(context -> {
                    context.poseStack().translate(0, -18.0f / 16f, 0);
                    return context;
                })
                .build()
        );
        AzItemRendererRegistry.register(ModItems.BARREL_CHESTPLATE, () -> chestplateItemRenderer);

        SimpleAzItemRenderer treasureChestItemRenderer = new SimpleAzItemRenderer(
            AzItemRendererConfig.builder(
                stack -> com.rpg.client.render.treasure.TreasureChestRenderer.GEO,
                stack -> com.rpg.treasure.item.TreasureChestBlockItem.getVariant(stack).getTextureLocation()
            )
                .setScale(0.73F)
                .setPrerenderEntry(context -> {
                    context.poseStack().translate(0.0f, -0.15f, 0.0f);
                    return context;
                })
                .build()
        );
        AzItemRendererRegistry.register(ModItems.TREASURE_CHEST, () -> treasureChestItemRenderer);

        // Contador reactivo de piezas de set equipadas para tooltips (únicamente equipadas en armadura)
        ArmorSetManager.setClientPieceCounter(set -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return 0;
            return ArmorSetManager.countEquippedPieces(mc.player, set);
        });

        // Tooltip para armas imbuidas con la Runa de Hielo
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (stack.getOrDefault(com.rpg.registry.ModDataComponents.ICE_IMBUED, false)) {
                lines.add(net.minecraft.network.chat.Component.translatable("rpg.tooltip.ice_imbued").withStyle(net.minecraft.ChatFormatting.AQUA));
            }
        });

        // Detección de Ctrl + Clic derecho para extraer cebo de Fishtrap
        net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide() && hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                boolean isCtrlDown = com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_LCONTROL)
                    || com.mojang.blaze3d.platform.InputConstants.isKeyDown(com.mojang.blaze3d.platform.InputConstants.KEY_RCONTROL)
                    || (mc.options != null && mc.options.keySprint.isDown());

                if (isCtrlDown) {
                    net.minecraft.core.BlockPos pos = hitResult.getBlockPos();
                    if (world.getBlockState(pos).getBlock() instanceof com.rpg.block.FishtrapBlock) {
                        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new com.rpg.netcode.Payloads.ExtractFishtrapBaitPayload(pos));
                        return net.minecraft.world.InteractionResult.SUCCESS;
                    }
                }
            }
            return net.minecraft.world.InteractionResult.PASS;
        });
    }
}
