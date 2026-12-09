package com.sololeveling;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

import java.util.Random;

/** Las grandes estructuras de la saga, construidas bloque a bloque. */
final class SagaBuild {
    private static final Random RNG = new Random();

    private static double d(int x, int z) {
        return Math.sqrt(x * x + z * z);
    }

    /** Explana un círculo: cimientos debajo y aire encima. */
    static void site(Structures.B b, int r, int h, Block base) {
        for (int x = -r; x <= r; x++)
            for (int z = -r; z <= r; z++) {
                if (d(x, z) > r + 0.5) continue;
                b.fill(x, -6, z, x, -1, z, base);
                b.fill(x, 0, z, x, h, z, Blocks.AIR);
            }
    }

    static void line(Structures.B b, int x1, int y1, int z1, int x2, int y2, int z2, Block bl) {
        int n = Math.max(Math.abs(x2 - x1), Math.max(Math.abs(y2 - y1), Math.abs(z2 - z1)));
        for (int i = 0; i <= n; i++) {
            double t = n == 0 ? 0 : i / (double) n;
            b.set((int) Math.round(x1 + (x2 - x1) * t), (int) Math.round(y1 + (y2 - y1) * t), (int) Math.round(z1 + (z2 - z1) * t), bl);
        }
    }

    // ------------------------------------------------------------------ Capítulo 1: Templo de Cartenon

    static void cartenon(Structures.B b) {
        site(b, 17, 26, Blocks.STONE_BRICKS);
        for (int x = -15; x <= 15; x++)
            for (int z = -15; z <= 15; z++) {
                double dd = d(x, z);
                if (dd > 15.5) continue;
                Block f = dd < 2.5 ? Blocks.GOLD_BLOCK : ((int) dd) % 4 == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE;
                if (dd > 14) {
                    b.set(x, -1, z, Blocks.STONE_BRICKS);
                    for (int y = 0; y <= 14; y++) {
                        boolean lamp = y == 7 && ((x + z) & 3) == 0;
                        b.set(x, y, z, lamp ? Blocks.SHROOMLIGHT : y % 5 == 0 ? Blocks.CHISELED_STONE_BRICKS
                                : RNG.nextInt(100) < 15 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
                    }
                } else b.set(x, -1, z, f);
            }
        // Cúpula
        double prev = 15.5;
        for (int k = 0; k <= 8; k++) {
            double rk = 15.5 * Math.sqrt(Math.max(0, 1 - (k / 8.0) * (k / 8.0)));
            double thick = Math.max(1.6, prev - rk + 1.2);
            for (int x = -16; x <= 16; x++)
                for (int z = -16; z <= 16; z++) {
                    double dd = d(x, z);
                    if (dd <= rk && (dd > rk - thick || k >= 7))
                        b.set(x, 15 + k, z, (k == 4 && ((x + z) & 3) == 0) ? Blocks.SHROOMLIGHT : Blocks.STONE_BRICKS);
                }
            prev = rk;
        }
        b.set(0, 23, 0, Blocks.GLOWSTONE);
        // Entrada sur
        b.fill(-1, 0, 13, 1, 4, 16, Blocks.AIR);
        b.fill(-2, 5, 14, 2, 5, 15, Blocks.CHISELED_STONE_BRICKS);
        b.fill(-1, 0, 1, 1, 0, 13, Blocks.RED_CARPET);
        // Pilares interiores
        for (int k = 0; k < 8; k++) {
            double a = Math.PI / 8 + k * Math.PI / 4;
            int px = (int) Math.round(Math.cos(a) * 13), pz = (int) Math.round(Math.sin(a) * 13);
            for (int y = 0; y <= 14; y++) b.set(px, y, pz, y == 6 ? Blocks.SHROOMLIGHT : Blocks.QUARTZ_PILLAR);
        }
        // Anillo de estatuas
        for (int i = 0; i < 12; i++) {
            if (i == 3) continue;
            double a = i * Math.PI / 6;
            int sx = (int) Math.round(Math.cos(a) * 10), sz = (int) Math.round(Math.sin(a) * 10);
            Block body = (i & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_DIORITE;
            b.set(sx, 0, sz, Blocks.STONE_BRICKS);
            b.fill(sx, 1, sz, sx, 3, sz, body);
            b.set(sx, 4, sz, Blocks.CHISELED_STONE_BRICKS);
            int ix = sx - (int) Math.signum(sx), iz = sz - (int) Math.signum(sz);
            b.set(ix, 2, iz, (i % 3 == 0) ? Blocks.IRON_BARS : (i % 3 == 1) ? Blocks.CHAIN : Blocks.LIGHTNING_ROD);
        }
        // Dios sentado en su trono (norte)
        b.fill(-4, 0, -14, 4, 2, -10, Blocks.STONE_BRICKS);
        b.fill(-4, 3, -14, 4, 12, -14, Blocks.CHISELED_STONE_BRICKS);
        b.fill(-2, 3, -12, -1, 3, -8, Blocks.POLISHED_ANDESITE);
        b.fill(1, 3, -12, 2, 3, -8, Blocks.POLISHED_ANDESITE);
        b.fill(-2, 0, -8, -1, 2, -8, Blocks.POLISHED_ANDESITE);
        b.fill(1, 0, -8, 2, 2, -8, Blocks.POLISHED_ANDESITE);
        b.fill(-2, 4, -13, 2, 9, -11, Blocks.POLISHED_ANDESITE);
        b.fill(-3, 5, -13, -3, 9, -12, Blocks.POLISHED_ANDESITE);
        b.fill(3, 5, -13, 3, 9, -12, Blocks.POLISHED_ANDESITE);
        b.fill(-3, 4, -12, -3, 4, -9, Blocks.POLISHED_ANDESITE);
        b.fill(3, 4, -12, 3, 4, -9, Blocks.POLISHED_ANDESITE);
        b.fill(-1, 10, -12, 1, 12, -10, Blocks.POLISHED_ANDESITE);
        b.set(-1, 11, -10, Blocks.REDSTONE_BLOCK);
        b.set(1, 11, -10, Blocks.REDSTONE_BLOCK);
        b.fill(-1, 13, -11, 1, 13, -11, Blocks.GOLD_BLOCK);
        b.set(0, 14, -11, Blocks.GOLD_BLOCK);
        // Fachada: escalinata, columnas y frontón
        for (int k = 0; k < 3; k++)
            for (int x = -4 + k; x <= 4 - k; x++) Deco.stairs(b, x, k - 1, 17 - k, Blocks.STONE_BRICK_STAIRS, net.minecraft.util.math.Direction.NORTH, false);
        for (int sx = -4; sx <= 4; sx += 8) {
            Deco.column(b, sx, 17, 0, 7, Blocks.QUARTZ_PILLAR, Blocks.CHISELED_QUARTZ_BLOCK, null);
            Deco.brazier(b, sx, 8, 17, Blocks.CHISELED_STONE_BRICKS, true);
        }
        for (int k = 0; k <= 3; k++)
            for (int x = -5 + k; x <= 5 - k; x++) b.set(x, 6 + k, 16, Blocks.STONE_BRICKS);
        b.set(0, 8, 17, Blocks.REDSTONE_BLOCK);
        // Lámparas colgantes de la cúpula
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + 0.2;
            Deco.chandelier(b, (int) Math.round(Math.cos(a) * 7), 20, (int) Math.round(Math.sin(a) * 7), 7, true);
        }
        Deco.chandelier(b, 0, 23, 0, 9, true);
        // Estrado del altar
        Deco.stairRing(b, 0, 2.5, Blocks.POLISHED_ANDESITE_STAIRS);
        for (int k = 0; k < 4; k++) {
            int cx = k < 2 ? -1 : 1, cz = (k & 1) == 0 ? -1 : 1;
            Deco.candles(b, cx, 0, cz, Blocks.RED_CANDLE);
        }
        // Relieves en los muros (vigas de piedra pulida)
        for (int y = 0; y <= 14; y += 7)
            for (int k = 0; k < 24; k++) {
                double a = k * Math.PI / 12;
                Deco.stairs(b, (int) Math.round(Math.cos(a) * 14), y == 0 ? 3 : y, (int) Math.round(Math.sin(a) * 14), Blocks.STONE_BRICK_STAIRS,
                        Math.abs(Math.cos(a)) > Math.abs(Math.sin(a)) ? (Math.cos(a) > 0 ? net.minecraft.util.math.Direction.WEST : net.minecraft.util.math.Direction.EAST) : (Math.sin(a) > 0 ? net.minecraft.util.math.Direction.NORTH : net.minecraft.util.math.Direction.SOUTH), true);
            }
        // Altar
        b.set(0, 0, 0, Blocks.LODESTONE);
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            b.set((int) Math.round(Math.cos(a) * 6), -1, (int) Math.round(Math.sin(a) * 6), Blocks.SEA_LANTERN);
        }
    }

    // ------------------------------------------------------------------ Capítulo 2: Castillo del Demonio

    static final int CASTLE_TOP = 40;

    static void castle(Structures.B b) {
        site(b, 12, 48, Blocks.BLACKSTONE);
        for (int x = -12; x <= 12; x++)
            for (int z = -12; z <= 12; z++) {
                double dd = d(x, z);
                if (dd <= 12.5) b.set(x, -1, z, dd < 8.5 ? Blocks.POLISHED_BLACKSTONE : RNG.nextBoolean() ? Blocks.BLACKSTONE : Blocks.NETHER_BRICKS);
                if (dd > 8.5) continue;
                for (int y = 0; y < CASTLE_TOP; y++) {
                    if (dd > 7.2) {
                        boolean window = (y % 8 == 3 || y % 8 == 4) && (x == 0 || z == 0);
                        boolean lamp = y % 8 == 6 && Math.abs(x) == Math.abs(z);
                        b.set(x, y, z, window ? Blocks.RED_STAINED_GLASS : lamp ? Blocks.SHROOMLIGHT
                                : y % 8 == 0 ? Blocks.RED_NETHER_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS);
                    } else if (y > 0 && y % 8 == 0 && dd <= 5) b.set(x, y, z, Blocks.NETHER_BRICKS);
                }
                b.set(x, CASTLE_TOP, z, Blocks.POLISHED_BLACKSTONE);
                if (dd > 7.2 && ((x + z) & 1) == 0) b.fill(x, CASTLE_TOP + 1, z, x, CASTLE_TOP + 2, z, Blocks.RED_NETHER_BRICKS);
            }
        // Muralla exterior con almenas y garitas
        for (int x = -12; x <= 12; x++)
            for (int z = -12; z <= 12; z++) {
                double dd = d(x, z);
                if (dd > 11.4 && dd <= 12.4) {
                    for (int y = 0; y <= 4; y++) b.set(x, y, z, y == 0 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
                    if (((x + z) & 1) == 0) b.set(x, 5, z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
                }
            }
        for (int x = -12; x <= 12; x++)
            for (int z = -12; z <= 12; z++) if (b.w != null && d(x, z) > 11.4 && d(x, z) <= 12.4 && ((x + z) & 1) == 0) Deco.shaped(b, x, 5, z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
        b.fill(-2, 0, 11, 2, 4, 13, Blocks.AIR);
        b.fill(-3, 5, 11, 3, 6, 12, Blocks.RED_NETHER_BRICKS);
        for (int y = 0; y <= 4; y++) Deco.shaped(b, -2, y, 12, Blocks.IRON_BARS);
        Deco.brazier(b, -4, 0, 13, Blocks.GILDED_BLACKSTONE, false);
        Deco.brazier(b, 4, 0, 13, Blocks.GILDED_BLACKSTONE, false);
        // Contrafuertes
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + Math.PI / 8;
            int px = (int) Math.round(Math.cos(a) * 9), pz = (int) Math.round(Math.sin(a) * 9);
            for (int y = 0; y < 14; y++) b.set(px, y, pz, Blocks.POLISHED_BLACKSTONE_BRICKS);
            Deco.slab(b, px, 14, pz, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false);
        }
        // Estandartes rojos en la torre
        for (int y = 12; y <= 30; y += 9) {
            Deco.banner(b, 0, y, 9, Blocks.RED_WALL_BANNER, net.minecraft.util.math.Direction.SOUTH);
            Deco.banner(b, 0, y, -9, Blocks.RED_WALL_BANNER, net.minecraft.util.math.Direction.NORTH);
            Deco.banner(b, 9, y, 0, Blocks.RED_WALL_BANNER, net.minecraft.util.math.Direction.EAST);
            Deco.banner(b, -9, y, 0, Blocks.RED_WALL_BANNER, net.minecraft.util.math.Direction.WEST);
        }
        // Pisos amueblados: mazmorra, biblioteca, armería y salón
        for (int x = -4; x <= 4; x += 8)
            for (int y = 9; y <= 11; y++) for (int z = -3; z <= 3; z++) Deco.shaped(b, x, y, z, Blocks.IRON_BARS);
        b.fill(-3, 17, -4, 3, 19, -4, Blocks.BOOKSHELF);
        b.fill(-3, 17, 4, 3, 19, 4, Blocks.BOOKSHELF);
        b.set(0, 17, 0, Blocks.LECTERN);
        b.set(-3, 25, -3, Blocks.ANVIL);
        b.set(3, 25, -3, Blocks.GRINDSTONE);
        b.set(-3, 25, 3, Blocks.SMITHING_TABLE);
        b.chest(3, 25, 3, "chests/bastion_other");
        b.fill(-1, 32, -4, 1, 32, 4, Blocks.RED_CARPET);
        b.chest(0, 33, -4, "chests/nether_bridge");
        for (int k = 1; k <= 4; k++) Deco.chandelier(b, 2, 8 * k + 7, 2, 3, true);
        // Puerta
        b.fill(-1, 0, 7, 1, 3, 8, Blocks.AIR);
        b.fill(-2, 4, 8, 2, 4, 8, Blocks.GILDED_BLACKSTONE);
        // Escalera en espiral (bloques de un escalón)
        for (int i = 0; i <= CASTLE_TOP; i++) {
            double a = i * Math.PI * 2 / 16;
            for (double r = 5.8; r <= 6.9; r += 1.0) {
                int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
                b.set(x, i, z, Blocks.BLACKSTONE);
                if (i >= CASTLE_TOP - 4 && i < CASTLE_TOP) b.set(x, CASTLE_TOP, z, Blocks.AIR);
            }
        }
        for (int k = 1; k <= 4; k++) b.set(0, 8 * k + 1, 0, Blocks.SOUL_LANTERN);
        // Torretas y trono en la cima
        for (int sx = -5; sx <= 5; sx += 10)
            for (int sz = -5; sz <= 5; sz += 10) {
                b.fill(sx, CASTLE_TOP + 1, sz, sx, CASTLE_TOP + 5, sz, Blocks.RED_NETHER_BRICKS);
                b.set(sx, CASTLE_TOP + 6, sz, Blocks.SHROOMLIGHT);
            }
        b.fill(-1, CASTLE_TOP + 1, -6, 1, CASTLE_TOP + 1, -5, Blocks.GILDED_BLACKSTONE);
        b.fill(-1, CASTLE_TOP + 2, -6, 1, CASTLE_TOP + 4, -6, Blocks.GILDED_BLACKSTONE);
        b.set(0, CASTLE_TOP + 5, -6, Blocks.GOLD_BLOCK);
    }

    // ------------------------------------------------------------------ Capítulo 3: La Puerta Roja

    static void redGate(Structures.B b) {
        site(b, 17, 16, Blocks.PACKED_ICE);
        for (int x = -17; x <= 17; x++)
            for (int z = -17; z <= 17; z++) {
                double dd = d(x, z);
                if (dd > 17.5) continue;
                b.set(x, -1, z, RNG.nextInt(100) < 20 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK);
                if (dd > 15.5 && RNG.nextInt(100) < 70) b.fill(x, 0, z, x, 1 + RNG.nextInt(5), z, Blocks.BLUE_ICE);
            }
        for (int s = 0; s < 11; s++) {
            double a = RNG.nextDouble() * Math.PI * 2, r = 6 + RNG.nextDouble() * 8;
            int sx = (int) Math.round(Math.cos(a) * r), sz = (int) Math.round(Math.sin(a) * r);
            if (Math.abs(sx) <= 5 && Math.abs(sz) <= 2) continue;
            int h = 4 + RNG.nextInt(7);
            for (int y = 0; y < h; y++) {
                int w = y < h / 3 ? 1 : 0;
                b.fill(sx - w, y, sz - w, sx + w, y, sz + w, Blocks.PACKED_ICE);
            }
        }
        // El gran arco rojo
        b.fill(-5, 0, -1, -4, 10, 1, Blocks.RED_NETHER_BRICKS);
        b.fill(4, 0, -1, 5, 10, 1, Blocks.RED_NETHER_BRICKS);
        b.fill(-5, 10, -1, 5, 11, 1, Blocks.RED_NETHER_BRICKS);
        b.fill(-3, 9, 0, 3, 9, 0, Blocks.CRIMSON_HYPHAE);
        b.fill(-1, 12, 0, 1, 12, 0, Blocks.REDSTONE_BLOCK);
        b.set(-5, 12, 0, Blocks.REDSTONE_BLOCK);
        b.set(5, 12, 0, Blocks.REDSTONE_BLOCK);
        b.fill(-1, -1, -6, 1, -1, 12, Blocks.RED_CONCRETE);
        b.set(-4, 0, 3, Blocks.CAMPFIRE);
        b.set(4, 0, 3, Blocks.CAMPFIRE);
        // Campamento de cazadores atrapados
        for (int t = -1; t <= 1; t += 2) {
            int cx = 9 * t, cz = 7;
            for (int k = 0; k <= 2; k++)
                for (int z = cz - 2; z <= cz + 2; z++) {
                    b.set(cx - 2 + k, k, z, Blocks.WHITE_WOOL);
                    b.set(cx + 2 - k, k, z, Blocks.LIGHT_GRAY_WOOL);
                }
            b.fill(cx, 0, cz - 2, cx, 1, cz + 2, Blocks.AIR);
            b.set(cx, 0, cz + 3, Blocks.BARREL);
            b.set(cx + t, 0, cz + 3, Blocks.BARREL);
            b.set(cx - t, 0, cz - 3, Blocks.BLUE_BED);
        }
        b.chest(-9, 0, 4, "chests/igloo_chest");
        for (int k = 0; k < 6; k++) {
            int lx = -12 + k * 5;
            Deco.shaped(b, lx, 0, -10, Blocks.SPRUCE_FENCE);
            Deco.shaped(b, lx, 1, -10, Blocks.SPRUCE_FENCE);
            b.set(lx, 2, -10, Blocks.SOUL_LANTERN);
        }
        for (int i = 0; i < 60; i++) {
            int x = RNG.nextInt(31) - 15, z = RNG.nextInt(31) - 15;
            if (Math.abs(x) <= 5 && Math.abs(z) <= 1) continue;
            b.set(x, 0, z, Blocks.SNOW.getDefaultState().with(net.minecraft.block.SnowBlock.LAYERS, 1 + RNG.nextInt(3)));
        }
    }

    // ------------------------------------------------------------------ Capítulo 4: Nido de hormigas de Jeju

    static void anthill(Structures.B b) {
        site(b, 18, 15, Blocks.DIRT);
        Block[] shell = {Blocks.COARSE_DIRT, Blocks.BROWN_TERRACOTTA, Blocks.PACKED_MUD, Blocks.MUD_BRICKS};
        for (int x = -18; x <= 18; x++)
            for (int z = -18; z <= 18; z++) {
                double dd = d(x, z);
                if (dd > 18.5) continue;
                b.set(x, -1, z, dd < 12 ? (RNG.nextInt(100) < 12 ? Blocks.HONEYCOMB_BLOCK : Blocks.PACKED_MUD) : Blocks.COARSE_DIRT);
                for (int y = 0; y <= 12; y++) {
                    double rk = 14 * Math.sqrt(Math.max(0, 1 - (y / 12.5) * (y / 12.5)));
                    if (dd <= rk && (dd > rk - 2.2 || y >= 12)) {
                        boolean lamp = y == 4 && dd > rk - 1.2 && ((x + z) & 3) == 0;
                        b.set(x, y, z, lamp ? Blocks.SHROOMLIGHT : shell[RNG.nextInt(shell.length)]);
                    }
                }
            }
        b.fill(-1, 0, 9, 1, 2, 15, Blocks.AIR);
        b.fill(-1, 0, 9, 1, 0, 15, Blocks.AIR);
        // Cámara real
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3;
            int px = (int) Math.round(Math.cos(a) * 7), pz = (int) Math.round(Math.sin(a) * 7);
            b.fill(px, 0, pz, px, 6, pz, Blocks.HONEYCOMB_BLOCK);
        }
        for (int i = 0; i < 14; i++) b.set(RNG.nextInt(9) - 4, 0, -6 - RNG.nextInt(4), Blocks.SNIFFER_EGG);
        b.fill(-2, -1, -3, 2, -1, -1, Blocks.HONEY_BLOCK);
        // Galerías laterales y restos de cazadores
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 6; k++) b.fill(s * (5 + k), 0, -k, s * (5 + k), 2, -k + 1, Blocks.AIR);
            b.chest(s * 10, 0, -5, "chests/abandoned_mineshaft");
        }
        for (int i = 0; i < 8; i++) {
            double a = RNG.nextDouble() * Math.PI * 2, r = 4 + RNG.nextDouble() * 5;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            b.set(x, 0, z, RNG.nextBoolean() ? Blocks.BONE_BLOCK : Blocks.COBWEB);
        }
        Deco.stairRing(b, -1 + 1, 3.5, Blocks.MUD_BRICK_STAIRS);
        b.set(0, 0, -5, Blocks.HONEYCOMB_BLOCK);
        for (int y = 6; y <= 10; y++) b.set(0, y, 0, Blocks.HONEYCOMB_BLOCK);
        Deco.chandelier(b, 0, 11, -3, 4, false);
        b.spawner(-8, 0, 0, "sololeveling:ant");
        b.spawner(8, 0, 0, "sololeveling:ant");
    }

    // ------------------------------------------------------------------ Capítulo 5: Ruinas de Kamish

    static void kamishRuins(Structures.B b) {
        site(b, 19, 16, Blocks.BLACKSTONE);
        Block[] ash = {Blocks.BLACKSTONE, Blocks.BASALT, Blocks.SOUL_SOIL, Blocks.GRAVEL, Blocks.TUFF};
        for (int x = -19; x <= 19; x++)
            for (int z = -19; z <= 19; z++) {
                if (d(x, z) > 19.5) continue;
                Block f = ash[RNG.nextInt(ash.length)];
                b.set(x, -1, z, f);
                if (f == Blocks.SOUL_SOIL && RNG.nextInt(100) < 25) b.set(x, 0, z, Blocks.SOUL_FIRE);
            }
        Block bone = Blocks.BONE_BLOCK;
        for (int z = -10; z <= 16; z++) {
            int y = z < -6 ? 4 + (-6 - z) / 4 : z <= 6 ? 4 : Math.max(1, 4 - (z - 6) / 3);
            b.set(0, y, z, bone);
        }
        for (int z = -6; z <= 6; z += 2)
            for (int a = 0; a <= 180; a += 12) {
                double r = Math.toRadians(a);
                b.set((int) Math.round(Math.cos(r) * 4), (int) Math.round(Math.sin(r) * 4), z, bone);
            }
        b.fill(-2, 3, -15, 2, 6, -11, bone);
        b.set(-2, 5, -13, Blocks.AIR);
        b.set(2, 5, -13, Blocks.AIR);
        b.set(-2, 5, -14, Blocks.SOUL_FIRE);
        b.fill(-2, 1, -18, 2, 1, -12, bone);
        line(b, -2, 6, -11, -4, 10, -7, bone);
        line(b, 2, 6, -11, 4, 10, -7, bone);
        for (int s = -1; s <= 1; s += 2) {
            line(b, 3 * s, 4, -5, 10 * s, 10, -2, bone);
            line(b, 10 * s, 10, -2, 16 * s, 1, 4, bone);
            line(b, 10 * s, 10, -2, 15 * s, 0, -7, bone);
            line(b, 10 * s, 10, -2, 13 * s, 0, 9, bone);
            line(b, 4 * s, 3, -4, 5 * s, 0, -4, bone);
            line(b, 4 * s, 3, 6, 5 * s, 0, 7, bone);
        }
        for (int i = 0; i < 10; i++) b.set(RNG.nextInt(9) - 4, 0, -6 + RNG.nextInt(12), Blocks.GOLD_BLOCK);
        b.chest(-6, 0, -10, "chests/stronghold_corridor");
        b.chest(6, 0, -10, "chests/ancient_city");
        // Armas rotas de los cazadores caídos y columnas de basalto
        for (int i = 0; i < 12; i++) {
            double a = RNG.nextDouble() * Math.PI * 2, r = 8 + RNG.nextDouble() * 9;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            int kind = RNG.nextInt(3);
            if (kind == 0) for (int y = 0; y < 2 + RNG.nextInt(4); y++) b.set(x, y, z, Blocks.BASALT);
            else if (kind == 1) Deco.shaped(b, x, 0, z, Blocks.IRON_BARS);
            else b.set(x, 0, z, Blocks.CHAIN);
        }
        for (int k = 0; k < 5; k++) {
            int x = -16 + k * 8;
            Deco.brazier(b, x, 0, 17, Blocks.POLISHED_BLACKSTONE, true);
        }
        for (int z = -8; z <= 8; z += 4) b.set(0, 5, z, Blocks.SOUL_LANTERN.getDefaultState().with(net.minecraft.block.LanternBlock.HANGING, true));
    }

    // ------------------------------------------------------------------ Capítulo 6: Trono del Monarca

    static void throne(Structures.B b) {
        site(b, 21, 22, Blocks.BLACKSTONE);
        for (int x = -21; x <= 21; x++)
            for (int z = -21; z <= 21; z++) {
                double dd = d(x, z);
                if (dd > 21.5) continue;
                b.set(x, -1, z, ((int) dd) % 5 == 0 ? Blocks.CRYING_OBSIDIAN : (x + z & 1) == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
            }
        for (int t = 0; t <= 5; t++) b.fill(-(9 - t), t, -20, 9 - t, t, -8 - 2 * t, t % 2 == 0 ? Blocks.OBSIDIAN : Blocks.POLISHED_BLACKSTONE_BRICKS);
        b.fill(-1, 6, -19, 1, 11, -19, Blocks.BLACK_CONCRETE);
        b.fill(-1, 12, -19, 1, 12, -19, Blocks.GOLD_BLOCK);
        b.set(-1, 13, -19, Blocks.GOLD_BLOCK);
        b.set(1, 13, -19, Blocks.GOLD_BLOCK);
        b.set(0, 14, -19, Blocks.AMETHYST_BLOCK);
        b.fill(-2, 6, -19, -2, 7, -18, Blocks.POLISHED_BLACKSTONE);
        b.fill(2, 6, -19, 2, 7, -18, Blocks.POLISHED_BLACKSTONE);
        for (int k = 0; k < 10; k++) {
            double a = k * Math.PI / 5 + Math.PI / 10;
            int px = (int) Math.round(Math.cos(a) * 17), pz = (int) Math.round(Math.sin(a) * 17);
            for (int y = 0; y <= 10; y++) b.set(px, y, pz, y % 4 == 3 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN);
            b.set(px, 11, pz, Blocks.SOUL_LANTERN);
        }
        // Ejército de sombras petrificado a ambos lados del camino
        for (int z = -4; z <= 16; z += 4)
            for (int sx = -5; sx <= 5; sx += 10) {
                b.fill(sx, 0, z, sx, 1, z, Blocks.POLISHED_BLACKSTONE);
                b.set(sx, 2, z, Blocks.BLACK_CONCRETE);
                b.set(sx, 3, z, Blocks.AMETHYST_CLUSTER);
                b.set(sx + (sx < 0 ? 1 : -1), 1, z, Blocks.IRON_BARS);
            }
        b.fill(-1, -1, -7, 1, -1, 20, Blocks.PURPLE_CONCRETE);
        // Bordes de la escalinata con escalones y estandartes morados
        for (int t = 0; t <= 5; t++) {
            int zf = -8 - 2 * t + 1;
            for (int x = -(9 - t); x <= 9 - t; x++) Deco.stairs(b, x, t, zf, Blocks.POLISHED_BLACKSTONE_STAIRS, net.minecraft.util.math.Direction.NORTH, false);
        }
        for (int x = -6; x <= 6; x += 3) Deco.banner(b, x, 9, -20, Blocks.PURPLE_WALL_BANNER, net.minecraft.util.math.Direction.SOUTH);
        // Arcos entre los pilares
        for (int k = 0; k < 10; k++) {
            double a1 = k * Math.PI / 5 + Math.PI / 10, a2 = a1 + Math.PI / 5;
            for (int s = 1; s < 8; s++) {
                double a = a1 + (a2 - a1) * s / 8.0;
                int y = 10 + (int) Math.round(Math.sin(Math.PI * s / 8.0) * 3);
                b.set((int) Math.round(Math.cos(a) * 17), y, (int) Math.round(Math.sin(a) * 17), Blocks.POLISHED_BLACKSTONE_BRICKS);
            }
        }
        for (int k = 0; k < 10; k++) {
            double a = k * Math.PI / 5;
            Deco.chandelier(b, (int) Math.round(Math.cos(a) * 17), 12, (int) Math.round(Math.sin(a) * 17), 2, true);
        }
        Deco.brazier(b, -3, 6, -18, Blocks.CRYING_OBSIDIAN, true);
        Deco.brazier(b, 3, 6, -18, Blocks.CRYING_OBSIDIAN, true);
        for (int i = 0; i < 20; i++) b.set(RNG.nextInt(31) - 15, 0, RNG.nextInt(25) - 4, Blocks.AMETHYST_CLUSTER);
    }

    private SagaBuild() {}
}
