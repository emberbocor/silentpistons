package io.github.emberbocor.silentpistons.mark;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.LongStream;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

import io.github.emberbocor.silentpistons.SilentPistons;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;

final class MarkData extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Codec<MarkData> CODEC = Codec.LONG_STREAM.fieldOf("positions").codec()
            .xmap(positions -> new MarkData(new LongOpenHashSet(positions.toArray())), data -> LongStream.of(data.positions.toLongArray()));
    // No data fix type: the fixes of another kind of saved data must never run on the marks.
    private static final SavedDataType<MarkData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(SilentPistons.MODID, "marks"), MarkData::new, CODEC, null);

    private final LongSet positions;

    private MarkData() {
        this(new LongOpenHashSet());
    }

    private MarkData(LongSet positions) {
        this.positions = positions;
    }

    static MarkData get(ServerLevel level) {
        SavedDataStorage storage = level.getDataStorage();
        MarkData data = storage.get(TYPE);
        if (data == null) {
            data = readLegacy(level);
            storage.set(TYPE, data);
        }
        return data;
    }

    // The vanilla file upgrade leaves custom saved data in the old dimension folders.
    private static MarkData readLegacy(ServerLevel level) {
        Path file = legacyFolder(level).resolve("data").resolve(SilentPistons.MODID + ".dat");
        if (Files.exists(file)) {
            try {
                return CODEC.parse(NbtOps.INSTANCE, NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).get("data")).getOrThrow();
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Could not read piston marks from {}", file, e);
            }
        }
        return new MarkData();
    }

    private static Path legacyFolder(ServerLevel level) {
        Path root = level.getServer().getWorldPath(LevelResource.ROOT);
        ResourceKey<Level> dimension = level.dimension();
        if (dimension == Level.OVERWORLD) {
            return root;
        }
        if (dimension == Level.NETHER) {
            return root.resolve("DIM-1");
        }
        if (dimension == Level.END) {
            return root.resolve("DIM1");
        }
        return dimension.identifier().resolveAgainst(root.resolve("dimensions"));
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
}
