package com.sololeveling;

import net.minecraft.block.*;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.Random;

/** Herramientas de decoración para construir estructuras detalladas. */
final class Deco {
    static final Random RNG = new Random();

    static void stairs(Structures.B b, int x, int y, int z, Block st, Direction facing, boolean top) {
        b.set(x, y, z, st.getDefaultState().with(StairsBlock.FACING, facing).with(StairsBlock.HALF, top ? BlockHalf.TOP : BlockHalf.BOTTOM));
    }

    static void slab(Structures.B b, int x, int y, int z, Block sl, boolean top) {
        b.set(x, y, z, sl.getDefaultState().with(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM));
    }

    /** Coloca un bloque conectable (cristal, vallas, muros) y lo conecta con sus vecinos. */
    static void shaped(Structures.B b, int x, int y, int z, Block bl) {
        BlockPos pos = new BlockPos(b.ox + x, b.oy + y, b.oz + z);
        BlockState s = Block.postProcessState(bl.getDefaultState(), b.w, pos);
        b.w.setBlockState(pos, s, Block.NOTIFY_LISTENERS);
    }

    /** Cadena colgando del techo con un farol al final. */
    static void chandelier(Structures.B b, int x, int yTop, int z, int len, boolean soul) {
        for (int i = 1; i < len; i++) b.set(x, yTop - i, z, Blocks.CHAIN);
        b.set(x, yTop - len, z, (soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN).getDefaultState().with(LanternBlock.HANGING, true));
    }

    static void brazier(Structures.B b, int x, int y, int z, Block base, boolean soul) {
        b.set(x, y, z, base);
        b.set(x, y + 1, z, soul ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE);
    }

    static void banner(Structures.B b, int x, int y, int z, Block wallBanner, Direction facing) {
        b.set(x, y, z, wallBanner.getDefaultState().with(WallBannerBlock.FACING, facing));
    }

    /** Columna con basa y capitel. */
    static void column(Structures.B b, int x, int z, int y0, int y1, Block body, Block cap, Block baseSlab) {
        for (int y = y0; y <= y1; y++) b.set(x, y, z, body);
        b.set(x, y1, z, cap);
        b.set(x, y0, z, cap);
        if (baseSlab != null)
            for (Direction d : Direction.Type.HORIZONTAL) {
                Structures.B bb = b;
                bb.set(x + d.getOffsetX(), y0, z + d.getOffsetZ(), baseSlab.getDefaultState().with(SlabBlock.TYPE, SlabType.BOTTOM));
            }
    }

    static void candles(Structures.B b, int x, int y, int z, Block candle) {
        b.set(x, y, z, candle.getDefaultState().with(CandleBlock.CANDLES, 1 + RNG.nextInt(4)).with(CandleBlock.LIT, true));
    }

    static void leaves(Structures.B b, int x, int y, int z, Block l) {
        b.set(x, y, z, l.getDefaultState().with(LeavesBlock.PERSISTENT, true));
    }

    /** Anillo de escalones alrededor de un punto (escalinata circular). */
    static void stairRing(Structures.B b, int y, double r, Block st) {
        int ri = (int) Math.ceil(r) + 1;
        for (int x = -ri; x <= ri; x++)
            for (int z = -ri; z <= ri; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d < r - 0.5 || d >= r + 0.5) continue;
                Direction f = Math.abs(x) >= Math.abs(z) ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH);
                stairs(b, x, y, z, st, f, false);
            }
    }

    private Deco() {}
}
