package dev.su5ed.mffs.util;

import com.google.common.base.Suppliers;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import java.util.function.Supplier;

public class FluidRegistryObject {
    private final Supplier<Fluid> fluid;

    public FluidRegistryObject(Fluid.Properties properties) {
        this.fluid = Suppliers.memoize(() -> new BaseFlowingFluid(properties, null));
    }

    public Supplier<Fluid> fluid() {
        return this.fluid;
    }

    public Fluid getFluid() {
        return this.fluid.get();
    }
}
