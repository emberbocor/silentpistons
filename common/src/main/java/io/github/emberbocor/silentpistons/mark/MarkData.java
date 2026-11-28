package io.github.emberbocor.silentpistons.mark;

import io.github.emberbocor.silentpistons.SilentPistons;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

final class MarkData extends SavedData {
    // No data fix type: the fixes of another kind of saved data must never run on the marks.
    private static final SavedData.Factory<MarkData> FACTORY = new SavedData.Factory<>(MarkData::new, MarkData::load, null);

    private final LongSet positions;

    private MarkData() {
        this(new LongOpenHashSet());
    }

    private MarkData(LongSet positions) {
        this.positions = positions;
    }

    static MarkData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, SilentPistons.MODID);
    }

    boolean contains(long pos) {
        return positions.contains(pos);
    }

    void add(long pos) {
        if (positions.add(pos)) {
            setDirty();
        }
    }

    void remove(long pos) {
        if (positions.remove(pos)) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("positions", positions.toLongArray());
        return tag;
    }

    private static MarkData load(CompoundTag tag, HolderLookup.Provider registries) {
        return new MarkData(new LongOpenHashSet(tag.getLongArray("positions")));
    }
}
