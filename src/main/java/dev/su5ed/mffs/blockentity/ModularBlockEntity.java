package dev.su5ed.mffs.blockentity;

import dev.su5ed.mffs.MFFSConfig;
import dev.su5ed.mffs.MFFSConfig.UpgradeLimitConfig;
import dev.su5ed.mffs.api.module.Module;
import dev.su5ed.mffs.api.module.ModuleAcceptor;
import dev.su5ed.mffs.api.module.ModuleType;
import dev.su5ed.mffs.setup.ModCapabilities;
import dev.su5ed.mffs.setup.ModModules;
import dev.su5ed.mffs.util.ModUtil;
import dev.su5ed.mffs.util.ObjectCache;
import dev.su5ed.mffs.util.inventory.InventorySlot;
import dev.su5ed.mffs.util.inventory.UpgradeInventorySlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import one.util.streamex.IntStreamEx;
import one.util.streamex.StreamEx;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public abstract class ModularBlockEntity extends FortronBlockEntity implements ModuleAcceptor, ObjectCache {
    private static final String FOTRON_COST_CACHE_KEY = "getFortronCost";
    private static final String MODULE_CACHE_KEY = "getModule_";
    private static final String MODULE_COUNT_CACHE_KEY = "getModuleCount_";
    private static final String MODULE_INSTANCE_CACHE_KEY = "getModuleInstances";

    private final int capacityBoost;
    /**
     * Caching for the module stack data. This is used to reduce calculation time. Cache gets reset
     * when inventory changes.
     */
    private final Map<String, Object> cache = Collections.synchronizedMap(new HashMap<>());

    protected ModularBlockEntity(BlockEntityType<? extends BaseBlockEntity> type, BlockPos pos, BlockState state) {
        this(type, pos, state, 5);
    }

    protected ModularBlockEntity(BlockEntityType<? extends BaseBlockEntity> type, BlockPos pos, BlockState state, int capacityBoost) {
        super(type, pos, state);

        this.capacityBoost = capacityBoost;
    }

    public void consumeCost() {
        if (getFortronCost() > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                this.fortronStorage.extractFortron(getFortronCost(), tx);
                tx.commit();
            }
        }
    }

    @Nullable
    protected UpgradeLimitConfig getLimitConfig() {
        return null;
    }

    public int getModuleLimit(ModuleType<?> module) {
        UpgradeLimitConfig config = getLimitConfig();
        return config != null ? config.getLimit(module) : 0;
    }
    
    public int applyModuleLimit(ModuleType<?> module, int amount) {
        int limit = getModuleLimit(module);
        return limit == 0 ? amount : Math.min(limit, amount);
    }

    protected float getAmplifier() {
        return 1;
    }

    @Override
    public int getBaseFortronTankCapacity() {
        return 500;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        clearCache();
        updateFortronTankCapacity();
    }

    @Override
    protected void onInventoryChanged() {
        super.onInventoryChanged();
        updateFortronTankCapacity();
        // Clears the cache.
        clearCache();
    }

    @Override
    public boolean hasModule(ModuleType<?> module) {
        return cached(MODULE_CACHE_KEY + module.hashCode(), () -> getAllModuleItemsStream()
            .anyMatch(stack -> ModUtil.isModule(stack, module)));
    }

    @Override
    public int getModuleCount(ModuleType<?> module, Collection<InventorySlot> slots) {
        String key = MODULE_COUNT_CACHE_KEY + module.hashCode() + "_" + slots.hashCode();
        return cached(key, () -> {
            int total = getModuleItemsStream(slots)
                .filter(stack -> ModUtil.isModule(stack, module))
                .mapToInt(ItemStack::getCount)
                .sum();
            return applyModuleLimit(module, total);
        });
    }

    @Override
    public Set<ItemStack> getModuleStacks() {
        return getAllModuleItemsStream()
            .filter(ModUtil::isModule)
            .toSet();
    }

    public Set<Module> getModuleInstances() {
        return cached(MODULE_INSTANCE_CACHE_KEY, () -> getModuleItemsStream(List.of())
            .<Module>mapPartial(stack -> Optional.ofNullable(stack.getCapability(ModCapabilities.MODULE_TYPE))
                .map(moduleType -> moduleType.createModule(stack)))
            .toSet());
    }

    @Override
    public StreamEx<ItemStack> getAllModuleItemsStream() {
        return getModuleItemsStream(List.of());
    }

    /**
     * Returns Fortron cost per tick.
     */
    @Override
    public int getFortronCost() {
        return cached(FOTRON_COST_CACHE_KEY, this::doGetFortronCost);
    }

    @Override
    public void clearCache() {
        this.cache.clear();
    }

    @SuppressWarnings("unchecked")
    protected <T> T cached(String key, Supplier<T> calculation) {
        if (MFFSConfig.COMMON.useCache.get()) {
            synchronized (this.cache) {
                Object value = this.cache.get(key);
                if (value == null) {
                    T computed = calculation.get();
                    this.cache.put(key, computed);
                    return computed;
                }
                return (T) value;
            }
        }
        return calculation.get();
    }

    protected int doGetFortronCost() {
        Map<ModuleType<?>, Integer> totals = new HashMap<>();
        for (ItemStack stack : getModuleStacks()) {
            ModuleType<?> type = stack.getCapability(ModCapabilities.MODULE_TYPE);
            if (type != null) {
                totals.put(type, totals.getOrDefault(type, 0) + stack.getCount());
            }
        }
        double total = 0;
        for (Entry<ModuleType<?>, Integer> entry : totals.entrySet()) {
            double cost = entry.getKey().getFortronCost(getAmplifier());
            int count = applyModuleLimit(entry.getKey(), entry.getValue());
            total += cost * count;
        }
        return (int) Math.round(total);
    }

    protected void addModuleSlots(List<? super InventorySlot> list) {
    }

    protected List<InventorySlot> createUpgradeSlots(int count) {
        return createUpgradeSlots(count, ModUtil::isModule, stack -> {
        });
    }

    protected List<InventorySlot> createUpgradeSlots(int count, @Nullable Module.Category category, Consumer<ItemStack> onChanged) {
        return createUpgradeSlots(count, stack -> category == null || ModUtil.isModule(stack, category), onChanged);
    }

    protected List<InventorySlot> createUpgradeSlots(int count, Predicate<ItemStack> filter, Consumer<ItemStack> onChanged) {
        return IntStreamEx.range(count)
            .mapToObj(i -> this.items.addSlot((parent, index) ->
                new UpgradeInventorySlot(this, parent, "upgrade_" + i, InventorySlot.Mode.BOTH, filter, onChanged, false, index)))
            .toList();
    }

    private void updateFortronTankCapacity() {
        int capacity = (getModuleCount(ModModules.CAPACITY) * this.capacityBoost + getBaseFortronTankCapacity()) * FluidInstance.BUCKET_VOLUME;
        this.fortronStorage.setCapacity(capacity);
    }

    private StreamEx<ItemStack> getModuleItemsStream(Collection<InventorySlot> slots) {
        if (slots.isEmpty()) {
            List<InventorySlot> moduleSlots = new ArrayList<>();
            addModuleSlots(moduleSlots);
            return StreamEx.of(moduleSlots).map(InventorySlot::getItem);
        }
        return StreamEx.of(slots).map(InventorySlot::getItem);
    }
}
