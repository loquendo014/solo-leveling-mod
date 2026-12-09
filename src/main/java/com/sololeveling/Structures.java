package com.sololeveling;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Estructuras que el Sistema hace aparecer mientras exploras. */
public final class Structures {
    public static final int OUTPOST = 0, RUINS = 1, SHRINE = 2, TOWER = 3, SAGA0 = 4;
    public static final String[] NAMES = {"Puesto de la Asociación de Cazadores", "Ruinas de una Mazmorra",
            "Santuario de la Estatua", "Torre de Vigilancia Abandonada",
            "Templo de Cartenon", "Castillo del Demonio", "La Puerta Roja", "Nido de Hormigas de Jeju", "Ruinas de Kamish", "Trono del Monarca"};
    private static final int[][] NPC_POS = {{3, 0, 12}, {3, 0, 10}, {3, 0, 8}, {4, 0, 16}, {-5, 0, 16}, {3, 0, 18}};
    private static final Random RNG = new Random();

    static final class B {
        final ServerWorld w;
        final int ox, oy, oz;

        B(ServerWorld w, BlockPos o) {
            this.w = w;
            ox = o.getX();
            oy = o.getY();
            oz = o.getZ();
        }

        void set(int x, int y, int z, BlockState s) {
            w.setBlockState(new BlockPos(ox + x, oy + y, oz + z), s, Block.NOTIFY_LISTENERS);
        }

        void set(int x, int y, int z, Block b) {
            set(x, y, z, b.getDefaultState());
        }

        void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
                for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                    for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) set(x, y, z, b);
        }

        void disc(int y, double r, Block b) {
            int ri = (int) Math.ceil(r);
            for (int x = -ri; x <= ri; x++)
                for (int z = -ri; z <= ri; z++) if (x * x + z * z <= r * r) set(x, y, z, b);
        }

        void cmd(String fmt, int x, int y, int z, Object... extra) {
            Object[] args = new Object[3 + extra.length];
            args[0] = ox + x;
            args[1] = oy + y;
            args[2] = oz + z;
            System.arraycopy(extra, 0, args, 3, extra.length);
            MinecraftServer s = w.getServer();
            s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), String.format(Locale.ROOT, fmt, args));
        }

        void chest(int x, int y, int z, String loot) {
            cmd("setblock %d %d %d minecraft:chest[facing=south]{LootTable:\"minecraft:%s\"}", x, y, z, loot);
        }

        void spawner(int x, int y, int z, String id) {
            cmd("setblock %d %d %d minecraft:spawner{SpawnData:{entity:{id:\"%s\"}}}", x, y, z, id);
        }
    }

    // ------------------------------------------------------------------ registro

    private static List<int[]> list(MinecraftServer s) {
        DataState st = DataState.get(s);
        st.markDirty();
        return st.structs;
    }

    private static boolean near(MinecraftServer s, double x, double z, double r, int type) {
        for (int[] e : list(s)) {
            if (type >= 0 && e[3] != type) continue;
            double dx = e[0] - x, dz = e[2] - z;
            if (dx * dx + dz * dz < r * r) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ ciclo

    public static void second(MinecraftServer server, int t) {
        ServerWorld w = server.getOverworld();
        // Santuarios: activar la prueba al pisar el altar
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.isSpectator()) continue;
            for (int[] e : list(server)) {
                if (e[3] != SHRINE || e[4] != 0) continue;
                double dx = p.getX() - (e[0] + 0.5), dz = p.getZ() - (e[2] + 0.5), dy = p.getY() - e[1];
                if (dx * dx + dz * dz < 2.2 && dy > 0.5 && dy < 3) {
                    e[4] = 1;
                    trial(w, e);
                }
            }
        }
        if (t % 400 != 0) return;
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.isSpectator() || DataState.of(p).awakened == 0) continue;
            if (!near(server, p.getX(), p.getZ(), 900, OUTPOST)) {
                tryPlace(w, p, OUTPOST, 25, 45);
                continue;
            }
            if (near(server, p.getX(), p.getZ(), 220, -1) || RNG.nextInt(100) >= 45) continue;
            int r = RNG.nextInt(100);
            tryPlace(w, p, r < 45 ? RUINS : r < 75 ? TOWER : SHRINE, 70, 105);
        }
    }

    public static void ensureOutpost(ServerPlayerEntity p) {
        if (p.getWorld() != p.getServer().getOverworld()) return;
        if (!near(p.getServer(), p.getX(), p.getZ(), 900, OUTPOST)) tryPlace(p.getServerWorld(), p, OUTPOST, 25, 40);
    }

    public static int[] placeSaga(ServerWorld w, ServerPlayerEntity p, int type) {
        return tryPlace(w, p, type, 60, 95);
    }

    public static int[] find(MinecraftServer s, int type, int x, int z) {
        for (int[] e : list(s)) if (e[3] == type && e[0] == x && e[2] == z) return e;
        return null;
    }

    private static int[] tryPlace(ServerWorld w, ServerPlayerEntity p, int type, int minD, int maxD) {
        boolean saga = type >= SAGA0;
        int ext = saga || type == OUTPOST ? 24 : 12;
        for (int attempt = 0; attempt < 8; attempt++) {
            double a = RNG.nextDouble() * Math.PI * 2, dist = minD + RNG.nextInt(maxD - minD + 1);
            int x = (int) Math.floor(p.getX() + Math.cos(a) * dist), z = (int) Math.floor(p.getZ() + Math.sin(a) * dist);
            boolean loaded = true;
            for (int ex = -ext; ex <= ext && loaded; ex += ext)
                for (int ez = -ext; ez <= ext && loaded; ez += ext)
                    loaded = w.isChunkLoaded((x + ex) >> 4, (z + ez) >> 4);
            if (!loaded) continue;
            int y = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= w.getSeaLevel() - 1 || !w.getBlockState(new BlockPos(x, y - 1, z)).getFluidState().isEmpty()) continue;
            int lo = y, hi = y;
            for (int sx = -6; sx <= 6; sx += 6)
                for (int sz = -6; sz <= 6; sz += 6) {
                    int h = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + sx, z + sz);
                    lo = Math.min(lo, h);
                    hi = Math.max(hi, h);
                }
            if (!saga && hi - lo > 7) continue;
            BlockPos o = new BlockPos(x, y, z);
            B b = new B(w, o);
            switch (type) {
                case OUTPOST -> outpost(b);
                case RUINS -> ruins(b);
                case SHRINE -> shrine(b);
                case TOWER -> tower(b);
                case SAGA0 -> SagaBuild.cartenon(b);
                case SAGA0 + 1 -> SagaBuild.castle(b);
                case SAGA0 + 2 -> SagaBuild.redGate(b);
                case SAGA0 + 3 -> SagaBuild.anthill(b);
                case SAGA0 + 4 -> SagaBuild.kamishRuins(b);
                default -> SagaBuild.throne(b);
            }
            if (saga) {
                int[] np = NPC_POS[type - SAGA0];
                Npcs.spawn(w, 4 + type - SAGA0, x + np[0] + 0.5, y + np[1], z + np[2] + 0.5);
            }
            int[] rec = new int[]{x, y, z, type, 0};
            list(w.getServer()).add(rec);
            Fx.msg(p, Text.literal("Estructura detectada: ").formatted(Formatting.WHITE)
                    .append(Text.literal(NAMES[type]).formatted(Formatting.GOLD, Formatting.BOLD))
                    .append(Text.literal(" en " + x + " " + y + " " + z).formatted(Formatting.YELLOW)));
            Fx.sound(p, SoundEvents.BLOCK_BEACON_POWER_SELECT, 0.6f, 1.8f);
            return rec;
        }
        return null;
    }

    // ------------------------------------------------------------------ edificios

    private static void outpost(B b) {
        // Plaza
        for (int x = -13; x <= 13; x++)
            for (int z = -10; z <= 14; z++) {
                b.fill(x, -5, z, x, -1, z, Blocks.STONE_BRICKS);
                b.fill(x, 0, z, x, 14, z, Blocks.AIR);
                boolean path = Math.abs(x) <= 1 && z > 6;
                b.set(x, -1, z, path ? Blocks.POLISHED_ANDESITE : (x + z & 3) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
            }
        // Cuartel: 17x13, dos alturas
        for (int x = -8; x <= 8; x++)
            for (int z = -6; z <= 6; z++) {
                b.set(x, -1, z, (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
                boolean edge = Math.abs(x) == 8 || Math.abs(z) == 6;
                if (!edge) continue;
                boolean post = (Math.abs(x) == 8 && Math.abs(z) == 6) || (Math.abs(z) == 6 && x % 4 == 0) || (Math.abs(x) == 8 && z % 3 == 0);
                for (int y = 0; y <= 9; y++) {
                    Block bl = post ? Blocks.STRIPPED_DARK_OAK_LOG : y == 0 ? Blocks.DEEPSLATE_TILES : y == 5 ? Blocks.DARK_OAK_PLANKS : Blocks.SMOOTH_QUARTZ;
                    b.set(x, y, z, bl);
                }
            }
        // Ventanas altas
        for (int x = -6; x <= 6; x++) {
            if (x % 4 == 0) continue;
            for (int y = 2; y <= 3; y++) {
                Deco.shaped(b, x, y, -6, Blocks.GLASS_PANE);
                if (Math.abs(x) > 2) Deco.shaped(b, x, y, 6, Blocks.GLASS_PANE);
            }
            for (int y = 6; y <= 8; y++) {
                Deco.shaped(b, x, y, -6, Blocks.GLASS_PANE);
                Deco.shaped(b, x, y, 6, Blocks.GLASS_PANE);
            }
        }
        for (int z = -4; z <= 4; z++) {
            if (z % 3 == 0) continue;
            for (int y = 2; y <= 3; y++) {
                Deco.shaped(b, -8, y, z, Blocks.GLASS_PANE);
                Deco.shaped(b, 8, y, z, Blocks.GLASS_PANE);
            }
        }
        // Puerta doble con marco
        b.fill(-1, 0, 6, 1, 3, 6, Blocks.AIR);
        b.fill(-2, 4, 6, 2, 4, 6, Blocks.CHISELED_QUARTZ_BLOCK);
        Deco.banner(b, -2, 3, 7, Blocks.BLUE_WALL_BANNER, net.minecraft.util.math.Direction.SOUTH);
        Deco.banner(b, 2, 3, 7, Blocks.BLUE_WALL_BANNER, net.minecraft.util.math.Direction.SOUTH);
        // Escalinata de entrada
        for (int x = -2; x <= 2; x++) Deco.stairs(b, x, -1, 7, Blocks.STONE_BRICK_STAIRS, net.minecraft.util.math.Direction.NORTH, false);
        // Tejado a dos aguas
        for (int k = 0; k <= 6; k++) {
            for (int x = -9; x <= 9; x++) {
                Deco.stairs(b, x, 10 + k, -7 + k, Blocks.DEEPSLATE_TILE_STAIRS, net.minecraft.util.math.Direction.SOUTH, false);
                Deco.stairs(b, x, 10 + k, 7 - k, Blocks.DEEPSLATE_TILE_STAIRS, net.minecraft.util.math.Direction.NORTH, false);
                if (k > 0) {
                    b.set(x, 10 + k - 1, -7 + k, Blocks.DEEPSLATE_TILES);
                    b.set(x, 10 + k - 1, 7 - k, Blocks.DEEPSLATE_TILES);
                }
            }
            for (int z = -6 + k; z <= 6 - k; z++) {
                b.set(-8, 10 + k, z, Blocks.SMOOTH_QUARTZ);
                b.set(8, 10 + k, z, Blocks.SMOOTH_QUARTZ);
            }
        }
        b.fill(-9, 16, 0, 9, 16, 0, Blocks.DEEPSLATE_TILE_SLAB);
        b.fill(-8, 10, -6, 8, 10, 6, Blocks.AIR);
        b.fill(-7, 9, -5, 7, 9, 5, Blocks.DARK_OAK_PLANKS);
        // Entreplanta (balcón interior)
        for (int x = -7; x <= 7; x++)
            for (int z = -5; z <= 5; z++)
                if (Math.abs(x) >= 5 || z <= -3) Deco.slab(b, x, 5, z, Blocks.DARK_OAK_SLAB, false);
        for (int x = -4; x <= 4; x++) Deco.shaped(b, x, 5, -2, Blocks.DARK_OAK_FENCE);
        for (int z = -2; z <= 5; z++) {
            Deco.shaped(b, -4, 5, z, Blocks.DARK_OAK_FENCE);
            Deco.shaped(b, 4, 5, z, Blocks.DARK_OAK_FENCE);
        }
        b.fill(-4, 5, 6, 4, 5, 6, Blocks.SMOOTH_QUARTZ);
        Deco.chandelier(b, 0, 9, 1, 4, false);
        Deco.chandelier(b, -6, 9, -4, 2, false);
        Deco.chandelier(b, 6, 9, -4, 2, false);
        Deco.chandelier(b, 0, 9, -4, 2, false);
        // Mostrador del Presidente
        for (int x = -2; x <= 2; x++) Deco.stairs(b, x, 0, -2, Blocks.DARK_OAK_STAIRS, net.minecraft.util.math.Direction.SOUTH, true);
        b.set(-2, 1, -2, Blocks.LECTERN);
        Deco.candles(b, 2, 1, -2, Blocks.WHITE_CANDLE);
        b.fill(-7, 0, -5, -3, 3, -5, Blocks.BOOKSHELF);
        b.fill(3, 0, -5, 7, 3, -5, Blocks.BOOKSHELF);
        Deco.banner(b, 0, 3, -5, Blocks.BLUE_WALL_BANNER, net.minecraft.util.math.Direction.SOUTH);
        b.set(0, 6, -5, Blocks.CHISELED_BOOKSHELF);
        // Tienda (oeste) y forja (este)
        b.set(-7, 0, 0, Blocks.BARREL);
        b.set(-7, 1, 0, Blocks.BARREL);
        b.set(-7, 0, 1, Blocks.BARREL);
        b.set(-7, 0, 4, Blocks.CHEST);
        b.set(-5, 0, 3, Blocks.CARTOGRAPHY_TABLE);
        b.set(-7, 0, -1, Blocks.POTTED_FERN);
        b.set(7, 0, 0, Blocks.ANVIL);
        b.set(7, 0, 1, Blocks.SMITHING_TABLE);
        b.set(7, 0, 2, Blocks.BLAST_FURNACE);
        b.set(7, 1, 2, Blocks.BLAST_FURNACE);
        b.set(7, 0, 3, Blocks.GRINDSTONE);
        b.set(5, 0, 4, Blocks.ENCHANTING_TABLE);
        b.chest(7, 0, 4, "chests/village/village_weaponsmith");
        b.set(-7, 0, -4, Blocks.POTTED_BLUE_ORCHID);
        b.set(7, 0, -4, Blocks.POTTED_BLUE_ORCHID);
        b.fill(-1, 0, -1, 1, 0, 5, Blocks.BLUE_CARPET);
        // Exterior: farolas, fuente, setos y bandera
        for (int[] l : new int[][]{{-4, 9}, {4, 9}, {-11, -3}, {11, -3}, {-4, 13}, {4, 13}}) {
            b.set(l[0], 0, l[1], Blocks.POLISHED_ANDESITE);
            Deco.shaped(b, l[0], 1, l[1], Blocks.DARK_OAK_FENCE);
            Deco.shaped(b, l[0], 2, l[1], Blocks.DARK_OAK_FENCE);
            b.set(l[0], 3, l[1], Blocks.LANTERN);
        }
        for (int x = -10; x <= -7; x++)
            for (int z = 9; z <= 12; z++) b.set(x, 0, z, (x == -10 || x == -7 || z == 9 || z == 12) ? Blocks.STONE_BRICK_WALL : Blocks.WATER);
        for (int x = -10; x <= -7; x++)
            for (int z = 9; z <= 12; z++) if (x == -10 || x == -7 || z == 9 || z == 12) Deco.shaped(b, x, 0, z, Blocks.STONE_BRICK_WALL);
        b.set(-9, -1, 10, Blocks.SEA_LANTERN);
        for (int x = 7; x <= 11; x++)
            for (int z = 9; z <= 11; z++) if ((x + z) % 2 == 0) Deco.leaves(b, x, 0, z, Blocks.AZALEA_LEAVES);
        b.set(9, 0, 13, Blocks.FLOWERING_AZALEA);
        for (int y = 0; y <= 8; y++) Deco.shaped(b, 11, y, 7, Blocks.IRON_BARS);
        b.set(11, 9, 7, Blocks.GOLD_BLOCK);
        for (int y = 6; y <= 8; y++) b.set(12, y, 7, Blocks.BLUE_WOOL);
        b.set(13, 7, 7, Blocks.BLUE_WOOL);
        b.set(13, 8, 7, Blocks.WHITE_WOOL);
        for (int x = -11; x <= -9; x++) Deco.stairs(b, x, 0, 3, Blocks.DARK_OAK_STAIRS, net.minecraft.util.math.Direction.SOUTH, false);
        for (int x = 9; x <= 11; x++) Deco.stairs(b, x, 0, 3, Blocks.DARK_OAK_STAIRS, net.minecraft.util.math.Direction.SOUTH, false);
        Npcs.spawn(b.w, 0, b.ox + 0.5, b.oy, b.oz - 3.5);
        Npcs.spawn(b.w, 1, b.ox - 5.5, b.oy, b.oz + 1.5);
        Npcs.spawn(b.w, 2, b.ox + 3.5, b.oy, b.oz + 3.5);
        Npcs.spawn(b.w, 3, b.ox + 5.5, b.oy, b.oz + 1.5);
    }

    private static void ruins(B b) {
        Block[] floor = {Blocks.MOSSY_COBBLESTONE, Blocks.CRACKED_STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS};
        for (int x = -7; x <= 7; x++)
            for (int z = -7; z <= 7; z++) {
                if (x * x + z * z > 46) continue;
                b.fill(x, -4, z, x, -2, z, Blocks.COBBLESTONE);
                b.set(x, -1, z, floor[RNG.nextInt(floor.length)]);
                b.fill(x, 0, z, x, 7, z, Blocks.AIR);
            }
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            int px = (int) Math.round(Math.cos(a) * 5.5), pz = (int) Math.round(Math.sin(a) * 5.5);
            int h = 1 + RNG.nextInt(5);
            b.fill(px, 0, pz, px, h, pz, RNG.nextBoolean() ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS);
            if (k % 2 == 1) {
                int mx = (int) Math.round(Math.cos(a + 0.39) * 5.7), mz = (int) Math.round(Math.sin(a + 0.39) * 5.7);
                b.fill(mx, 0, mz, mx, RNG.nextInt(3), mz, Blocks.STONE_BRICKS);
            }
        }
        for (int i = 0; i < 7; i++) b.set(RNG.nextInt(9) - 4, RNG.nextInt(3), RNG.nextInt(9) - 4, Blocks.COBWEB);
        String[] mobs = {"minecraft:zombie", "minecraft:skeleton", "minecraft:spider", "sololeveling:ant"};
        b.set(0, -1, 0, Blocks.CHISELED_STONE_BRICKS);
        b.spawner(0, 0, 0, mobs[RNG.nextInt(mobs.length)]);
        b.chest(2, 0, 0, "chests/simple_dungeon");
        b.chest(-2, 0, 1, "chests/ruined_portal");
    }

    private static void tower(B b) {
        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d <= 3.5) b.fill(x, -4, z, x, -1, z, Blocks.STONE_BRICKS);
                if (d > 4.6) continue;
                for (int y = 0; y <= 16; y++) {
                    Block bl = Blocks.AIR;
                    if (y <= 13 && d > 2.5 && d <= 3.5) bl = RNG.nextInt(100) < 25 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE;
                    else if (y == 14 && d <= 4.5) bl = Blocks.STONE_BRICKS;
                    else if (y == 15 && d > 3.5 && ((x + z) & 1) == 0) bl = Blocks.COBBLESTONE;
                    b.set(x, y, z, bl);
                }
            }
        BlockState ladder = Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.SOUTH);
        for (int y = 0; y <= 14; y++) b.set(0, y, -2, ladder);
        b.fill(0, 0, 3, 0, 1, 3, Blocks.AIR);
        for (int y = 5; y <= 9; y += 4) {
            b.set(3, y, 0, Blocks.AIR);
            b.set(-3, y, 0, Blocks.AIR);
        }
        b.set(0, 15, 1, Blocks.LANTERN);
        b.chest(1, 15, 0, "chests/pillager_outpost");
        for (int i = -1; i <= 1; i += 2) {
            MobEntity m = EntityType.SKELETON.create(b.w);
            if (m == null) continue;
            m.refreshPositionAndAngles(b.ox + i * 2 + 0.5, b.oy + 15, b.oz + 1.5, 0, 0);
            m.initialize(b.w, b.w.getLocalDifficulty(m.getBlockPos()), SpawnReason.STRUCTURE, null);
            m.setPersistent();
            m.setCustomName(Text.literal("Centinela").formatted(Formatting.RED));
            b.w.spawnEntity(m);
        }
    }

    private static void shrine(B b) {
        for (int x = -9; x <= 9; x++)
            for (int z = -9; z <= 9; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 8.5) continue;
                b.fill(x, -4, z, x, -2, z, Blocks.STONE_BRICKS);
                b.set(x, -1, z, d < 2 ? Blocks.QUARTZ_BRICKS : d > 7 ? Blocks.CHISELED_STONE_BRICKS : (((int) d) % 3 == 0 ? Blocks.SMOOTH_STONE : Blocks.POLISHED_ANDESITE));
                b.fill(x, 0, z, x, 15, z, Blocks.AIR);
            }
        // Estatua del Dios
        b.fill(-2, 0, -7, 2, 1, -5, Blocks.STONE_BRICKS);
        b.fill(-1, 2, -6, -1, 5, -6, Blocks.POLISHED_ANDESITE);
        b.fill(1, 2, -6, 1, 5, -6, Blocks.POLISHED_ANDESITE);
        b.fill(-1, 6, -6, 1, 10, -6, Blocks.POLISHED_ANDESITE);
        b.fill(-2, 7, -6, -2, 10, -6, Blocks.POLISHED_ANDESITE);
        b.fill(2, 7, -6, 2, 10, -6, Blocks.POLISHED_ANDESITE);
        b.set(-2, 7, -5, Blocks.POLISHED_ANDESITE);
        b.set(2, 7, -5, Blocks.POLISHED_ANDESITE);
        b.fill(-1, 11, -6, 1, 13, -6, Blocks.POLISHED_ANDESITE);
        b.set(-1, 12, -6, Blocks.REDSTONE_BLOCK);
        b.set(1, 12, -6, Blocks.REDSTONE_BLOCK);
        b.fill(-1, 14, -6, 1, 14, -6, Blocks.GOLD_BLOCK);
        b.set(0, 0, 0, Blocks.LODESTONE);
        for (int k = 0; k < 6; k++) {
            double a = Math.PI / 6 + k * Math.PI / 3;
            int px = (int) Math.round(Math.cos(a) * 7), pz = (int) Math.round(Math.sin(a) * 7);
            b.fill(px, 0, pz, px, 3, pz, Blocks.QUARTZ_PILLAR);
            b.set(px, 4, pz, Blocks.SOUL_LANTERN);
        }
    }

    private static void trial(ServerWorld w, int[] e) {
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (p.squaredDistanceTo(e[0], e[1], e[2]) > 40 * 40) continue;
            Fx.title(p, Text.literal("PRUEBA DEL SANTUARIO").formatted(Formatting.DARK_RED, Formatting.BOLD),
                    Text.literal("Adora al dios. Alaba al dios. Demuestra tu fe.").formatted(Formatting.GRAY, Formatting.ITALIC), 10, 70, 20);
            Fx.sound(p, SoundEvents.ENTITY_WITHER_SPAWN, 0.6f, 0.6f);
        }
        spawnStatue(w, e, 0, -3, "Estatua del Dios", 420, 1.7, true);
        spawnStatue(w, e, -5, -1, "Estatua Guardiana", 110, 0.9, false);
        spawnStatue(w, e, 5, -1, "Estatua Guardiana", 110, 0.9, false);
        w.spawnParticles(ParticleTypes.LARGE_SMOKE, e[0] + 0.5, e[1] + 2, e[2] - 4.5, 80, 2, 2, 2, 0.05);
    }

    private static void spawnStatue(ServerWorld w, int[] e, int dx, int dz, String name, double hp, double scale, boolean boss) {
        MobEntity m = ModEntities.STONE_GOLEM.create(w);
        if (m == null) return;
        m.refreshPositionAndAngles(e[0] + dx + 0.5, e[1], e[2] + dz + 0.5, 0, 0);
        m.initialize(w, w.getLocalDifficulty(m.getBlockPos()), SpawnReason.EVENT, null);
        EntityAttributeInstance h = m.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (h != null) h.setBaseValue(hp);
        EntityAttributeInstance s = m.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
        if (s != null) s.setBaseValue(scale);
        m.setHealth(m.getMaxHealth());
        m.setPersistent();
        m.setCustomName(Text.literal(name).formatted(boss ? Formatting.GOLD : Formatting.GRAY, Formatting.BOLD));
        m.setCustomNameVisible(boss);
        if (boss) {
            m.addCommandTag("sl_boss");
            m.addCommandTag("sl_trial");
        }
        w.spawnEntity(m);
    }

    public static void printNearby(ServerPlayerEntity p) {
        List<int[]> all = new ArrayList<>(list(p.getServer()));
        all.sort((a, c) -> Double.compare(p.squaredDistanceTo(a[0], a[1], a[2]), p.squaredDistanceTo(c[0], c[1], c[2])));
        Fx.msg(p, Text.literal("Estructuras conocidas (" + all.size() + "):").formatted(Formatting.GOLD));
        for (int i = 0; i < Math.min(8, all.size()); i++) {
            int[] e = all.get(i);
            int dist = (int) Math.sqrt(p.squaredDistanceTo(e[0], e[1], e[2]));
            p.sendMessage(Text.literal(" • " + NAMES[e[3]] + (e[3] == SHRINE && e[4] == 1 ? " (superado)" : ""))
                    .formatted(Formatting.WHITE)
                    .append(Text.literal("  " + e[0] + " " + e[1] + " " + e[2] + " · " + dist + " bloques").formatted(Formatting.GRAY)), false);
        }
    }

    private Structures() {}
}
