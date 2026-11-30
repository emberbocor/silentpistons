package io.github.emberbocor.silentpistons.mark;

import java.util.ArrayDeque;
import java.util.Deque;

import org.jetbrains.annotations.Nullable;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class PistonMarks {
    // Pistons also move on the client thread of a singleplayer game.
    private static final ThreadLocal<Deque<Move>> MOVES = ThreadLocal.withInitial(ArrayDeque::new);

    private PistonMarks() {
    }

    /**
     * Marks or unmarks the clicked piston.
     *
     * @return whether the click was used and vanilla must not handle it
     */
    public static boolean use(ServerLevel level, ServerPlayer player, ItemStack stack, InteractionHand hand, BlockPos pos) {
        // Waxing is not allowed in Adventure mode either (ItemStack#useOn).
        BlockState state = level.getBlockState(pos);
        if (!player.getAbilities().mayBuild || !isPiston(state)) {
            return false;
        }
        MarkData marks = MarkData.get(level);
        boolean marked = marks.contains(pos.asLong());
        if (!marked && stack.is(Items.HONEYCOMB)) {
            marks.add(pos.asLong());
            stack.consume(1, player);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
            // Include the clicking player because a vanilla client does not predict this click.
            level.levelEvent(null, LevelEvent.PARTICLES_WAX_ON, pos, 0);
            level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        }
        if (marked && isAxe(stack) && !player.isSecondaryUseActive()) {
            marks.remove(pos.asLong());
            level.playSound(null, pos, SoundEvents.AXE_WAX_OFF.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.levelEvent(null, LevelEvent.PARTICLES_WAX_OFF, pos, 0);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
            stack.hurtAndBreak(1, player, hand);
            return true;
        }
        return false;
    }

    private static boolean isAxe(ItemStack stack) {
        Holder<BlockTransformer> transformer = stack.get(DataComponents.BLOCK_TRANSFORMER);
        return transformer != null && transformer.is(BlockTransformers.AXE);
    }

    public static boolean isSilenced(ServerLevel level, BlockPos pos, SoundEvent sound) {
        return (sound == SoundEvents.PISTON_EXTEND || sound == SoundEvents.PISTON_CONTRACT) && MarkData.get(level).contains(pos.asLong());
    }

    public static void blockChanged(ServerLevel level, BlockPos pos, @Nullable BlockState oldState, BlockState newState) {
        if (oldState != null && canHoldMark(oldState) && !keepsMark(oldState, newState)) {
            MarkData.get(level).remove(pos.asLong());
        }
    }

    public static void moveStarted(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            MOVES.get().push(new Move(serverLevel));
        }
    }

    public static void blockMoving(BlockEntity blockEntity) {
        Move move = MOVES.get().peek();
        if (move != null && blockEntity instanceof PistonMovingBlockEntity moving && !moving.isSourcePiston() && isPiston(moving.getMovedState())) {
            BlockPos to = moving.getBlockPos();
            BlockPos from = to.relative(moving.getMovementDirection().getOpposite());
            // Read before any mark changes; an origin that already holds the next moving block still has its mark.
            if (MarkData.get(move.level).contains(from.asLong())) {
                move.from.add(from.asLong());
                move.to.add(to.asLong());
            }
        }
    }

    public static void moveFinished(Level level) {
        if (level instanceof ServerLevel) {
            MOVES.get().pop().apply();
        }
    }

    private static boolean isPiston(BlockState state) {
        return state.is(Blocks.PISTON) || state.is(Blocks.STICKY_PISTON);
    }

    private static boolean canHoldMark(BlockState state) {
        return isPiston(state) || state.is(Blocks.MOVING_PISTON);
    }

    // A retracting piston is a moving piston at its own position until the move ends; a pushed piston arrives as one.
    private static boolean keepsMark(BlockState oldState, BlockState newState) {
        return newState.is(Blocks.MOVING_PISTON)
                || isPiston(newState) && (newState.is(oldState.getBlock()) || oldState.is(Blocks.MOVING_PISTON));
    }

    private static final class Move {
        private final ServerLevel level;
        private final LongList from = new LongArrayList();
        private final LongList to = new LongArrayList();

        private Move(ServerLevel level) {
            this.level = level;
        }

        // All origins first, so a piston that moves into the place of another marked piston keeps its own mark.
        private void apply() {
            MarkData marks = MarkData.get(level);
            from.forEach(marks::remove);
            to.forEach(pos -> {
                if (level.getBlockState(BlockPos.of(pos)).is(Blocks.MOVING_PISTON)) {
                    marks.add(pos);
                }
            });
        }
    }
}
