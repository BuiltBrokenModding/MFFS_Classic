package dev.su5ed.mffs.blockentity;

import dev.su5ed.mffs.api.Activatable;
import dev.su5ed.mffs.api.card.CoordLink;
import dev.su5ed.mffs.api.card.FrequencyCard;
import dev.su5ed.mffs.api.security.BiometricIdentifier;
import dev.su5ed.mffs.api.security.BiometricIdentifierLink;
import dev.su5ed.mffs.block.BaseEntityBlock;
import dev.su5ed.mffs.setup.ModCapabilities;
import dev.su5ed.mffs.util.*;
import dev.su5ed.mffs.util.inventory.InventorySlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidInstance;
import one.util.streamex.StreamEx;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public abstract class FortronBlockEntity extends InventoryBlockEntity implements BiometricIdentifierLink, Activatable {
    public final InventorySlot frequencySlot;

    public final FortronStorageImpl fortronStorage;

    private boolean markSendFortron = true;
    private boolean active;
    protected int animation;

    protected FortronBlockEntity(BlockEntityType<? extends BaseBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);

        this.fortronStorage = new FortronStorageImpl(this, getBaseFortronTankCapacity() * FluidInstance.BUCKET_VOLUME, this::setChanged);
        this.frequencySlot = addSlot("frequency", InventorySlot.Mode.BOTH, ModUtil::isCard, this::onFrequencySlotChanged);
    }

    public int getAnimation() {
        return this.animation;
    }

    public void setMarkSendFortron(boolean markSendFortron) {
        this.markSendFortron = markSendFortron;
    }

    /**
     * @return The initial fortron tank capacity in buckets
     */
    public int getBaseFortronTankCapacity() {
        return 1;
    }

    protected List<ItemStack> getCards() {
        return List.of(this.frequencySlot.getItem());
    }

    protected void animate() {
        if (isActive()) {
            this.animation++;
        }
    }

    protected void onFrequencySlotChanged(ItemStack stack) {
        FrequencyCard card = stack.getCapability(ModCapabilities.FREQUENCY_CARD);
        if (card != null) {
            card.setFrequency(this.fortronStorage.getFrequency());
        }
    }

    @Override
    public boolean isActive() {
        return this.level.isClientSide() ? getBlockState().getValue(BaseEntityBlock.ACTIVE) : this.active || this.level.hasNeighborSignal(this.worldPosition);
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        FrequencyGrid.instance().register(this.fortronStorage);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        FrequencyGrid.instance().unregister(this.fortronStorage);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        unregisterFromFrequencyGrids();
    }

    private void unregisterFromFrequencyGrids() {
        if (this.level != null) {
            FrequencyGrid.instance(this.level.isClientSide()).unregister(this.fortronStorage);
        } else {
            FrequencyGrid.instance(false).unregister(this.fortronStorage);
            FrequencyGrid.instance(true).unregister(this.fortronStorage);
        }
    }

    @Override
    public void tickServer() {
        super.tickServer();

        BlockState state = getBlockState();
        boolean active = isActive();
        if (state.getValue(BaseEntityBlock.ACTIVE) != active) {
            this.level.setBlockAndUpdate(this.worldPosition, state.setValue(BaseEntityBlock.ACTIVE, active));
        }
    }

    @Override
    public void tickClient() {
        super.tickClient();

        animate();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);

        if (this.markSendFortron) {
            // Let remaining Fortron escape.
            Fortron.transferFortron(this.fortronStorage, FrequencyGrid.instance().get(this.level, this.worldPosition, 100, this.fortronStorage.getFrequency()), TransferMode.DRAIN, Integer.MAX_VALUE);
        }
        this.level.invalidateCapabilities(this.worldPosition);
    }

    @Override
    protected void loadCommonTag(ValueInput input) {
        super.loadCommonTag(input);

        input.child("fortronStorage").ifPresent(this.fortronStorage::deserialize);
        this.active = input.getBooleanOr("active", false);
    }

    @Override
    protected void saveCommonTag(ValueOutput output) {
        super.saveCommonTag(output);

        output.putChild("fortronStorage", this.fortronStorage);
        output.putBoolean("active", this.active);
    }

    @Override
    public Set<BiometricIdentifier> getBiometricIdentifiers() {
        return StreamEx.of(getCards())
            .mapPartial(stack -> {
                if (stack.getItem() instanceof CoordLink link) {
                    return Optional.ofNullable(link.getLink(stack))
                        .map(this.level::getBlockEntity)
                        .map(be -> be.getLevel().getCapability(ModCapabilities.BIOMETRIC_IDENTIFIER, be.getBlockPos(), be.getBlockState(), be, null));
                }
                return Optional.empty();
            })
            .append(StreamEx.of(FrequencyGrid.instance().get(this.fortronStorage.getFrequency()))
                .mapPartial(storage -> {
                    BlockEntity be = storage.getOwner();
                    return Optional.ofNullable(be.getLevel().getCapability(ModCapabilities.BIOMETRIC_IDENTIFIER, be.getBlockPos(), be.getBlockState(), be, null));
                }))
            .toSet();
    }
}
