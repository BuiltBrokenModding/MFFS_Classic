package dev.su5ed.mffs.setup;

import dev.su5ed.mffs.MFFSMod;
import dev.su5ed.mffs.util.FluidRegistryObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFluids {
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, MFFSMod.MODID);

    public static final FluidRegistryObject FORTRON = new FluidRegistryObject(Fluid.Properties.of()
        .soundEvent(SoundEvents.BUCKET_FILL)
        .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
        .lightEmission(8));
    public static final DeferredHolder<Fluid, Fluid> FORTRON_FLUID = FLUIDS.register("fortron_fluid", FORTRON.fluid());

    public static void init(IEventBus bus) {
        FLUIDS.register(bus);
    }

    private ModFluids() {
    }
}
