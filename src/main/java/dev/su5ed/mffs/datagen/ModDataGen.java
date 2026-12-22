package dev.su5ed.mffs.datagen;

import dev.su5ed.mffs.MFFSMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = MFFSMod.MODID)
public final class ModDataGen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(ModelsGen::new);
        event.addProvider((output, registries) -> new BlockTagsGen(output, registries));
        event.addProvider((output, registries) -> new ItemTagsGen(output, registries));
        event.addProvider((output, registries) -> new DamageTypeTagsGen(output, registries));
    }

    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.DAMAGE_TYPE, DamageTypeGen::bootstrap);
        event.lootTable(
            new LootTableProvider.SubProviderEntry(LootTableGen.ModBlockLoot::new, LootContextParamSets.BLOCK),
            new LootTableProvider.SubProviderEntry(LootTableGen.ModItemLoot::new, LootContextParamSets.EMPTY)
        );
        event.advancement(AdvancementsGen::new);
        event.recipe(RecipesGen::new);
    }

    private ModDataGen() {}
}
