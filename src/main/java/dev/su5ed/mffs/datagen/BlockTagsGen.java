package dev.su5ed.mffs.datagen;

import dev.su5ed.mffs.MFFSMod;
import dev.su5ed.mffs.setup.ModBlocks;
import dev.su5ed.mffs.setup.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.registries.DeferredBlock;
import one.util.streamex.StreamEx;

import java.util.concurrent.CompletableFuture;

public class BlockTagsGen extends BlockTagsProvider {

    public BlockTagsGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, MFFSMod.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
        tag(ModTags.FORCEFIELD_REPLACEABLE)
            .add(Blocks.SNOW.builtInRegistryHolder().key(), Blocks.VINE.builtInRegistryHolder().key(), Blocks.SHORT_GRASS.builtInRegistryHolder().key(), Blocks.DEAD_BUSH.builtInRegistryHolder().key(), Blocks.GLOW_LICHEN.builtInRegistryHolder().key(), Blocks.SEAGRASS.builtInRegistryHolder().key(), Blocks.TALL_SEAGRASS.builtInRegistryHolder().key(), Blocks.TALL_GRASS.builtInRegistryHolder().key(), Blocks.KELP.builtInRegistryHolder().key(), Blocks.KELP_PLANT.builtInRegistryHolder().key());
        StreamEx.of(ModBlocks.COERCION_DERIVER, ModBlocks.FORTRON_CAPACITOR, ModBlocks.PROJECTOR, ModBlocks.BIOMETRIC_IDENTIFIER, ModBlocks.INTERDICTION_MATRIX)
            .map(DeferredBlock::get)
            .forEach(block -> {
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block.builtInRegistryHolder().key());
                tag(BlockTags.NEEDS_IRON_TOOL).add(block.builtInRegistryHolder().key());
            });
    }

    @Override
    public String getName() {
        return MFFSMod.NAME + " Block Tags";
    }
}
