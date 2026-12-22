package dev.su5ed.mffs.setup;

import dev.su5ed.mffs.MFFSMod;
import dev.su5ed.mffs.block.ForceFieldBlockImpl;
import dev.su5ed.mffs.render.*;
import dev.su5ed.mffs.render.model.*;
import dev.su5ed.mffs.render.particle.*;
import dev.su5ed.mffs.screen.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static dev.su5ed.mffs.MFFSMod.location;

@EventBusSubscriber(modid = MFFSMod.MODID, value = Dist.CLIENT)
public final class ModClientSetup {
    private static final Map<Item, LazyRendererFactory> LAZY_RENDERERS = new HashMap<>();
    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(MFFSMod.MODID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(MFFSMod.MODID);
    private static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(MFFSMod.MODID);

    public static void init(IEventBus bus) {
        MENU_SCREENS.registerScreen(ModMenus.COERCION_DERIVER_MENU, CoercionDeriverScreen::new);
        MENU_SCREENS.registerScreen(ModMenus.FORTRON_CAPACITOR_MENU, FortronCapacitorScreen::new);
        MENU_SCREENS.registerScreen(ModMenus.PROJECTOR_MENU, ProjectorScreen::new);
        MENU_SCREENS.registerScreen(ModMenus.BIOMETRIC_IDENTIFIER_MENU, BiometricIdentifierScreen::new);
        MENU_SCREENS.registerScreen(ModMenus.INTERDICTION_MATRIX_MENU, InterdictionMatrixScreen::new);
        MENU_SCREENS.register(bus);

        BLOCK_ENTITY_RENDERERS.registerRenderer(ModObjects.PROJECTOR_BLOCK_ENTITY, ProjectorRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ModObjects.COERCION_DERIVER_BLOCK_ENTITY, CoercionDeriverRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ModObjects.BIOMETRIC_IDENTIFIER_BLOCK_ENTITY, BiometricIdentifierRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ModObjects.FORCE_FIELD_BLOCK_ENTITY, ForceFieldBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.register(bus);

        PARTICLE_PROVIDERS.registerProvider(ModObjects.BEAM_PARTICLE, BeamParticleProvider::new);
        PARTICLE_PROVIDERS.registerProvider(ModObjects.MOVING_HOLOGRAM_PARTICLE, MovingHologramParticleProvider::new);
        PARTICLE_PROVIDERS.register(bus);
    }

    public static void renderLazy(Item item, BlockEntity be, Function<ModelLayerLocation, ModelPart> modelFactory) {
        LazyRendererFactory factory = LAZY_RENDERERS.get(item);
        if (factory != null) {
            factory.apply(be, modelFactory);
        }
    }

    private static void registerLazyRenderers() {
        LAZY_RENDERERS.put(ModItems.CUBE_MODE.get(), ProjectorModeRenderer::renderCubeMode);
        LAZY_RENDERERS.put(ModItems.SPHERE_MODE.get(), ProjectorModeRenderer::renderSphereMode);
        LAZY_RENDERERS.put(ModItems.TUBE_MODE.get(), ProjectorModeRenderer::renderTubeMode);
        LAZY_RENDERERS.put(ModItems.PYRAMID_MODE.get(), ProjectorModeRenderer::renderPyramidMode);
        LAZY_RENDERERS.put(ModItems.CYLINDER_MODE.get(), ProjectorModeRenderer::renderCylinderMode);
        LAZY_RENDERERS.put(ModItems.CUSTOM_MODE.get(), ProjectorModeRenderer::renderCustomMode);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ModClientSetup::registerLazyRenderers);
    }
    
    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        FluidModel.Unbaked fortronModel = new FluidModel.Unbaked(
            new Material(location("fluid/fortron")),
            new Material(location("fluid/fortron")),
            null,
            null
        );
        event.register(ModFluids.FORTRON_FLUID, fortronModel);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ProjectorRotorModel.LAYER_LOCATION, ProjectorRotorModel::createBodyLayer);
        event.registerLayerDefinition(CoercionDeriverTopModel.LAYER_LOCATION, CoercionDeriverTopModel::createBodyLayer);
        event.registerLayerDefinition(ForceCubeModel.LAYER_LOCATION, ForceCubeModel::createBodyLayer);
        event.registerLayerDefinition(ForceTubeModel.LAYER_LOCATION, ForceTubeModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerBlockColor(RegisterColorHandlersEvent.BlockTintSources event) {
        Block forceFieldBlock = ModBlocks.FORCE_FIELD.get();
        event.register(List.of(new ForceFieldBlockTintSource()), forceFieldBlock);
    }

    @SubscribeEvent
    public static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
        event.registerStaticPipeline(ModRenderPipeline.HOLO_TRIANGLE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ModRenderPipeline.HOLO_TEXTURED_TRIANGLE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ModRenderPipeline.HOLO_QUAD, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ModRenderPipeline.BLOCK_FILL, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ModRenderPipeline.BLOCK_OUTLINE, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ModRenderPipeline.HOLO_ENTITY, RenderPassLayouts.COLOR_DEPTH);
        event.registerStaticPipeline(ModRenderPipeline.BEAM_PARTICLE, RenderPassLayouts.COLOR_DEPTH);
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<BlockState, BlockStateModel> models = event.getBakingResult().blockStateModels();
        ModBlocks.FORCE_FIELD.get().getStateDefinition().getPossibleStates().forEach(state ->
            models.computeIfPresent(state, (location, model) -> new ForceFieldBlockModel(model)));
    }

    @SubscribeEvent
    public static void registerParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(ModParticleRenderType.BEAM, BeamParticleGroup::new);
        event.register(ModParticleRenderType.HOLO, MovingHolograpParticleGroup::new);
    }

    private static class ForceFieldBlockTintSource implements BlockTintSource {
        @Override
        public int color(BlockState state) {
            if (state.getValueOrElse(ForceFieldBlockImpl.CAMOUFLAGED, false)) {
                return 0xFFFFFF;
            }
            return 0xFF34fEFF;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                BlockState camo = be.getModelData().get(ForceFieldBlockImpl.CAMOUFLAGE_BLOCK);
                if (camo != null && !camo.is(ModBlocks.FORCE_FIELD)) {
                    BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(camo, 0);
                    if (source != null) {
                        return source.colorInWorld(camo, level, pos);
                    }
                }
            }
            return color(state);
        }
    }

    private ModClientSetup() {
    }
}
