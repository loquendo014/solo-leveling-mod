package com.sololeveling;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AbstractPiglinEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import org.joml.Vector3f;

import java.util.Locale;
import java.util.Random;

/** La Saga del Monarca: 6 capítulos de la historia, cada uno con su NPC, su estructura y su jefe. */
public final class Saga {
    public static final int CH = 6;
    private static final Random RNG = new Random();

    private static final String[][] INTRO = {
            {"Esta mazmorra de rango D tenía una segunda puerta escondida... Dentro hay estatuas que se mueven.",
                    "Los mandamientos del templo son claros: adora al dios, alábalo y demuestra tu fe.",
                    "Si pisas el altar dorado, el dios despertará. Yo ya soy viejo... pero tú aún puedes sobrevivir."},
            {"Humano... así que eres tú a quien ha elegido el Sistema.",
                    "Este castillo pertenece a mi pueblo. Cada piso está lleno de demonios hambrientos.",
                    "En la cima espera Baran, el Rey Demonio. Sube la escalera de la torre, si te atreves."},
            {"¡La Puerta Roja se ha cerrado detrás de nosotros! Aquí dentro solo hay nieve y elfos de hielo.",
                    "Su líder, Baruka, nos está cazando uno a uno.",
                    "Cruza el gran arco rojo y enfréntate a él. Es nuestra única salida."},
            {"La isla de Jeju lleva años en manos de las hormigas. Ni los cazadores de rango S pudieron recuperarla.",
                    "Su Rey ha evolucionado. Dicen que habla, y que devora a los cazadores para hacerse más fuerte.",
                    "Entra en el nido y acaba con él en su cámara real."},
            {"Hace años, varios cazadores de rango S dieron su vida para matar a Kamish. Estos son sus huesos.",
                    "Pero su maná no se ha apagado. Sus cenizas todavía arden.",
                    "Si te acercas al esqueleto, despertará. Demuéstrame que eres más fuerte que nosotros."},
            {"Has llegado muy lejos, Jugador. Llevo siglos vigilando este Sistema, esperando a su verdadero dueño.",
                    "Los Monarcas se acercan, liderados por Antares, el Rey de los Dragones.",
                    "Siéntate en el trono y reclama lo que es tuyo. Tu ejército te está esperando."},
    };
    private static final String[] DONE = {
            "Has sobrevivido a la Doble Mazmorra. Ese día, algo dentro de ti cambió para siempre.",
            "Baran ha caído. El castillo del demonio reconoce a su nuevo amo.",
            "La Puerta Roja se abre de nuevo. Todos los cazadores han sobrevivido gracias a ti.",
            "La isla de Jeju es libre. El mundo ya conoce tu nombre.",
            "Kamish vuelve a ser ceniza. Has superado a los cazadores más fuertes de la historia.",
            "Antares ha caído. Eres el Monarca de las Sombras, el rey de los que no tienen descanso."};
    private static final int[] GOLD = {1500, 3000, 5000, 8000, 15000, 50000};
    private static final String[][] REWARDS = {
            {"power_fragment", "kasaka_fang"}, {"demon_heart", "demon_king_dagger"}, {"baruka_dagger", "elixir"},
            {"monarch_helmet", "power_fragment"}, {"kamish_wrath", "monarch_chestplate"}, {"dragon_essence", "monarch_leggings", "monarch_boots"}};

    // ------------------------------------------------------------------ NPCs de la saga (ids 4..9)

    public static void talk(ServerPlayerEntity p, int id) {
        PlayerData d = DataState.of(p);
        int c = id - 4;
        String name = Npcs.NAMES[id];
        Formatting col = Formatting.AQUA;
        p.sendMessage(Text.literal("━━━━━━ Capítulo " + (c + 1) + ": " + S.SAGA_TITLE[c] + " ━━━━━━").formatted(Formatting.DARK_AQUA), false);
        if (d.sagaCh > c) {
            say(p, name, col, DONE[c]);
            return;
        }
        if (d.sagaCh < c) {
            say(p, name, col, "Todavía no es tu momento. Vuelve cuando el Sistema te lo indique.");
            return;
        }
        if (d.sagaStep == 0) {
            for (String line : INTRO[c]) say(p, name, col, line);
            p.sendMessage(Text.literal(" [Aceptar misión]").styled(s -> s.withColor(Formatting.YELLOW).withBold(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/sistema npc " + id + " 1"))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(S.SAGA_GOAL[c])))), false);
        } else {
            say(p, name, col, "Ya sabes lo que tienes que hacer: " + S.SAGA_GOAL[c].toLowerCase(Locale.ROOT) + ".");
        }
        Fx.sound(p, SoundEvents.ENTITY_VILLAGER_AMBIENT, 0.6f, 0.9f);
    }

    private static void say(ServerPlayerEntity p, String name, Formatting col, String text) {
        p.sendMessage(Text.literal("[" + name + "] ").formatted(col, Formatting.BOLD)
                .append(Text.literal(text).formatted(Formatting.WHITE).styled(s -> s.withBold(false))), false);
    }

    public static void action(ServerPlayerEntity p, int id, int op) {
        PlayerData d = DataState.of(p);
        int c = id - 4;
        if (op == 1 && d.sagaCh == c && d.sagaStep == 0) {
            d.sagaStep = 1;
            Fx.title(p, Text.literal("MISIÓN DE LA SAGA").formatted(Formatting.AQUA, Formatting.BOLD),
                    Text.literal(S.SAGA_GOAL[c]).formatted(Formatting.GRAY), 10, 60, 15);
            Fx.sound(p, SoundEvents.BLOCK_BEACON_ACTIVATE, 1f, 0.8f);
            Leveling.sync(p);
        } else talk(p, id);
    }

    // ------------------------------------------------------------------ cada segundo

    public static void second(ServerPlayerEntity p, int t) {
        PlayerData d = DataState.of(p);
        if (d.awakened == 0 || d.sagaCh >= CH) return;
        MinecraftServer server = p.getServer();
        ServerWorld w = server.getOverworld();
        if (p.getWorld() != w) return;
        int c = d.sagaCh;
        if (d.sagaPlaced == 0) {
            if (d.level < S.SAGA_LEVEL[c] || t % 200 != 0) return;
            double a = RNG.nextDouble() * Math.PI * 2, dist = 260 + RNG.nextInt(160);
            d.sagaX = (int) (p.getX() + Math.cos(a) * dist);
            d.sagaZ = (int) (p.getZ() + Math.sin(a) * dist);
            d.sagaPlaced = 2;
            d.sagaStep = 0;
            Fx.title(p, Text.literal("CAPÍTULO " + (c + 1)).formatted(Formatting.AQUA, Formatting.BOLD),
                    Text.literal(S.SAGA_TITLE[c]).formatted(Formatting.WHITE), 15, 70, 20);
            Fx.sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 0.6f);
            Fx.msg(p, Text.literal("Ha comenzado un nuevo capítulo de la saga. Viaja siguiendo la flecha del HUD (" + d.sagaX + " " + d.sagaZ + ") y habla con ").formatted(Formatting.WHITE)
                    .append(Text.literal(Npcs.NAMES[4 + c]).formatted(Formatting.AQUA, Formatting.BOLD)).append(Text.literal(".").formatted(Formatting.WHITE)));
            return;
        }
        if (d.sagaPlaced == 2) {
            if (t % 100 != 0) return;
            int[] e = Structures.buildSaga(w, Structures.SAGA0 + c, d.sagaX, d.sagaZ);
            if (e != null) {
                d.sagaX = e[0];
                d.sagaZ = e[2];
                d.sagaPlaced = 1;
                Leveling.sync(p);
            }
            return;
        }
        int[] e = Structures.find(server, Structures.SAGA0 + c, d.sagaX, d.sagaZ);
        if (e == null) {
            d.sagaPlaced = 0;
            return;
        }
        if (c == 2 && p.squaredDistanceTo(e[0], e[1], e[2]) < 48 * 48) {
            DustParticleEffect red = new DustParticleEffect(new Vector3f(1f, 0.05f, 0.05f), 2f);
            w.spawnParticles(red, e[0] + 0.5, e[1] + 4.5, e[2] + 0.5, 60, 1.6, 2.2, 0.15, 0);
            w.spawnParticles(ParticleTypes.SNOWFLAKE, p.getX(), p.getY() + 3, p.getZ(), 30, 6, 2, 6, 0.01);
        }
        if (d.sagaStep != 1) return;
        trigger(w, p, e, c);
        if (t % 200 == 0 && e[4] == 2 && w.getEntitiesByClass(MobEntity.class, new Box(e[0] - 90, e[1] - 30, e[2] - 90, e[0] + 90, e[1] + 80, e[2] + 90),
                m -> m.getCommandTags().contains("sl_saga_" + c)).isEmpty()) {
            e[4] = c == 1 ? 1 : 0;
        }
    }

    private static boolean at(ServerPlayerEntity p, int[] e, double ox, double oy, double oz, double r, double minDy) {
        double dx = p.getX() - (e[0] + ox + 0.5), dz = p.getZ() - (e[2] + oz + 0.5), dy = p.getY() - (e[1] + oy);
        return dx * dx + dz * dz < r * r && dy >= minDy && dy < 6;
    }

    private static void trigger(ServerWorld w, ServerPlayerEntity p, int[] e, int c) {
        switch (c) {
            case 0 -> {
                if (e[4] == 0 && at(p, e, 0, 0, 0, 1.5, 0.5)) {
                    e[4] = 2;
                    announce(w, e, "EL DIOS HA DESPERTADO", "Adora al dios. Alaba al dios. Demuestra tu fe.");
                    boss(w, e, c, ModEntities.STONE_GOLEM, 0, 0, -6, "Estatua del Dios", 650, 2.3, "sl_trial");
                    for (int i = 0; i < 6; i++) {
                        double a = i * Math.PI / 3 + 0.5;
                        minion(w, e, c, ModEntities.STONE_GOLEM, Math.cos(a) * 8, 0, Math.sin(a) * 8, "Estatua Guardiana", 90, 0.9);
                    }
                }
            }
            case 1 -> {
                if (e[4] == 0 && at(p, e, 0, 0, 0, 14, -2)) {
                    e[4] = 1;
                    EntityType<?>[] floors = {EntityType.PIGLIN_BRUTE, EntityType.WITHER_SKELETON, EntityType.BLAZE, ModEntities.BLOOD_KNIGHT};
                    for (int k = 1; k <= 4; k++)
                        for (int i = 0; i < 3; i++) {
                            double a = i * Math.PI * 2 / 3;
                            minion(w, e, c, floors[k - 1], Math.cos(a) * 3, 8 * k + 1, Math.sin(a) * 3, "Demonio de la Torre", 0, 0);
                        }
                    Fx.msg(p, Text.literal("Los demonios de la torre han despertado. Sube hasta la cima.").formatted(Formatting.DARK_RED));
                    Fx.sound(p, SoundEvents.ENTITY_WITHER_AMBIENT, 1f, 0.6f);
                } else if (e[4] == 1 && at(p, e, 0, SagaBuild.CASTLE_TOP, 0, 9, 0.5)) {
                    e[4] = 2;
                    announce(w, e, "BARAN, REY DE LOS DEMONIOS", "El señor del castillo desciende de su trono");
                    boss(w, e, c, ModEntities.BARAN, 0, SagaBuild.CASTLE_TOP + 1, 2, "Baran, Rey de los Demonios", 900, 1.4);
                }
            }
            case 2 -> {
                if (e[4] == 0 && at(p, e, 0, 0, 0, 2.2, -1)) {
                    e[4] = 2;
                    announce(w, e, "LA PUERTA ROJA SE HA CERRADO", "Baruka, el Elfo de Hielo, te ha encontrado");
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, false, false));
                    MobEntity bk = boss(w, e, c, EntityType.STRAY, 0, 0, -9, "Baruka, Elfo de Hielo", 500, 1.6);
                    if (bk != null) {
                        bk.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, StatusEffectInstance.INFINITE, 1, true, false));
                        bk.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, StatusEffectInstance.INFINITE, 2, true, false));
                    }
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4;
                        minion(w, e, c, EntityType.STRAY, Math.cos(a) * 10, 0, Math.sin(a) * 10, "Elfo de Hielo", 40, 0);
                    }
                }
            }
            case 3 -> {
                if (e[4] == 0 && at(p, e, 0, 0, -2, 4, -1)) {
                    e[4] = 2;
                    announce(w, e, "EL REY HORMIGA", "La bestia que aprendió a hablar");
                    boss(w, e, c, ModEntities.ANT_KING, 0, 0, -5, "Rey Hormiga", 1100, 2.4);
                    for (int i = 0; i < 6; i++) {
                        double a = i * Math.PI / 3;
                        minion(w, e, c, ModEntities.ANT, Math.cos(a) * 6, 0, Math.sin(a) * 6 - 2, null, 0, 0);
                    }
                }
            }
            case 4 -> {
                if (e[4] == 0 && at(p, e, 0, 0, 0, 8, -2)) {
                    e[4] = 2;
                    announce(w, e, "LAS CENIZAS SE AGITAN", "Kamish, el Dragón Calamidad, ha vuelto a la vida");
                    w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, e[0] + 6.5, e[1] + 2, e[2] + 14.5, 3, 2, 1, 2, 0);
                    boss(w, e, c, ModEntities.KAMISH, 6, 0, 14, "Kamish, el Dragón Calamidad", 1800, 3.0);
                }
            }
            default -> {
                if (e[4] == 0 && at(p, e, 0, 6, -18, 1.6, -0.5)) {
                    e[4] = 2;
                    announce(w, e, "ANTARES, REY DE LOS DRAGONES", "El último Monarca ha venido a por tu trono");
                    for (int i = 0; i < 4; i++) {
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(w);
                        if (bolt == null) continue;
                        bolt.setCosmetic(true);
                        bolt.refreshPositionAfterTeleport(e[0] + RNG.nextInt(21) - 10, e[1], e[2] + RNG.nextInt(21) - 4);
                        w.spawnEntity(bolt);
                    }
                    boss(w, e, c, ModEntities.ANTARES, 0, 0, 6, "Antares, Rey de los Dragones", 3200, 4.0);
                    Shadows.summon(p);
                }
            }
        }
    }

    private static void announce(ServerWorld w, int[] e, String title, String sub) {
        for (ServerPlayerEntity o : w.getPlayers()) {
            if (o.squaredDistanceTo(e[0], e[1], e[2]) > 80 * 80) continue;
            Fx.title(o, Text.literal(title).formatted(Formatting.DARK_RED, Formatting.BOLD), Text.literal(sub).formatted(Formatting.GRAY, Formatting.ITALIC), 10, 70, 20);
            Fx.sound(o, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1f, 0.6f);
        }
    }

    private static MobEntity spawn(ServerWorld w, int[] e, EntityType<?> type, double x, double y, double z, double hp, double scale) {
        Entity en = type.create(w);
        if (!(en instanceof MobEntity m)) return null;
        m.refreshPositionAndAngles(e[0] + x + 0.5, e[1] + y, e[2] + z + 0.5, RNG.nextFloat() * 360, 0);
        m.initialize(w, w.getLocalDifficulty(m.getBlockPos()), SpawnReason.EVENT, null);
        if (hp > 0) {
            EntityAttributeInstance h = m.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            if (h != null) h.setBaseValue(hp);
        }
        if (scale > 0) {
            EntityAttributeInstance s = m.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
            if (s != null) s.setBaseValue(scale);
        }
        EntityAttributeInstance fr = m.getAttributeInstance(EntityAttributes.GENERIC_FOLLOW_RANGE);
        if (fr != null) fr.setBaseValue(48);
        m.setHealth(m.getMaxHealth());
        m.setPersistent();
        if (m instanceof AbstractPiglinEntity pg) pg.setImmuneToZombification(true);
        w.spawnParticles(ParticleTypes.LARGE_SMOKE, m.getX(), m.getY() + 1, m.getZ(), 30, 0.6, 1, 0.6, 0.03);
        return m;
    }

    private static MobEntity boss(ServerWorld w, int[] e, int c, EntityType<?> type, double x, double y, double z, String name,
                                  double hp, double scale, String... extra) {
        MobEntity m = spawn(w, e, type, x, y, z, hp, scale);
        if (m == null) return null;
        m.setCustomName(Text.literal(name).formatted(Formatting.GOLD, Formatting.BOLD));
        m.setCustomNameVisible(true);
        m.addCommandTag("sl_boss");
        m.addCommandTag("sl_saga");
        m.addCommandTag("sl_saga_" + c);
        for (String tag : extra) m.addCommandTag(tag);
        m.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, StatusEffectInstance.INFINITE, 0, true, false));
        w.spawnEntity(m);
        return m;
    }

    private static void minion(ServerWorld w, int[] e, int c, EntityType<?> type, double x, double y, double z, String name, double hp, double scale) {
        MobEntity m = spawn(w, e, type, x, y, z, hp, scale);
        if (m == null) return;
        if (name != null) m.setCustomName(Text.literal(name).formatted(Formatting.RED));
        m.addCommandTag("sl_saga_" + c);
        m.addCommandTag("sl_magic");
        w.spawnEntity(m);
    }

    // ------------------------------------------------------------------ fin de capítulo

    public static void onBossKilled(ServerWorld w, LivingEntity boss) {
        int c = -1;
        for (int i = 0; i < CH; i++) if (boss.getCommandTags().contains("sl_saga_" + i)) c = i;
        if (c < 0) return;
        for (ServerPlayerEntity p : w.getPlayers()) {
            PlayerData d = DataState.of(p);
            if (d.sagaCh == c && d.sagaStep == 1 && p.squaredDistanceTo(boss) < 96 * 96) complete(p, c);
        }
    }

    private static void complete(ServerPlayerEntity p, int c) {
        PlayerData d = DataState.of(p);
        d.sagaCh = c + 1;
        d.sagaStep = 0;
        d.sagaPlaced = 0;
        d.gold += GOLD[c];
        for (String r : REWARDS[c]) Market.give(p, r, 1);
        d.points += 5 + c * 2;
        Fx.title(p, Text.literal("CAPÍTULO " + (c + 1) + " COMPLETADO").formatted(Formatting.GOLD, Formatting.BOLD),
                Text.literal(S.SAGA_TITLE[c]).formatted(Formatting.YELLOW), 10, 80, 20);
        Fx.sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 0.8f);
        Fx.part(p, ParticleTypes.TOTEM_OF_UNDYING, 1, 120, 1, 0.5);
        Fx.msg(p, Text.literal(DONE[c]).formatted(Formatting.GOLD, Formatting.ITALIC));
        Fx.msg(p, Text.literal("Recompensas: +" + GOLD[c] + " de oro, +" + (5 + c * 2) + " puntos y objetos legendarios.").formatted(Formatting.YELLOW));
        Leveling.addXp(p, 500 * (c + 1) * (c + 1));
        if (c == CH - 1) ending(p);
        else if (d.level < S.SAGA_LEVEL[c + 1])
            Fx.msg(p, Text.literal("El siguiente capítulo comenzará al alcanzar el nivel " + S.SAGA_LEVEL[c + 1] + ".").formatted(Formatting.GRAY));
        Leveling.sync(p);
    }

    private static void ending(ServerPlayerEntity p) {
        MinecraftServer s = p.getServer();
        s.getPlayerManager().broadcast(Fx.sys().append(p.getDisplayName().copy().formatted(Formatting.WHITE))
                .append(Text.literal(" ha completado la Saga del Monarca. ¡Ha nacido el MONARCA DE LAS SOMBRAS!").formatted(Formatting.DARK_PURPLE).styled(st -> st.withBold(false))), false);
        for (ServerPlayerEntity o : s.getPlayerManager().getPlayerList()) {
            Fx.title(o, Text.literal("FIN DE LA SAGA").formatted(Formatting.DARK_PURPLE, Formatting.BOLD),
                    Text.literal("¡Levántate, Monarca de las Sombras!").formatted(Formatting.LIGHT_PURPLE), 20, 120, 40);
            Fx.sound(o, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 0.5f);
        }
        for (int i = 0; i < 8; i++) {
            s.getCommandManager().executeWithPrefix(s.getCommandSource().withSilent(), String.format(Locale.ROOT,
                    "summon minecraft:firework_rocket %.1f %.1f %.1f {LifeTime:%d,FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":{flight_duration:2,explosions:[{shape:\"large_ball\",colors:[I;11141290,5570815,16777215],has_trail:true,has_twinkle:true}]}}}}",
                    p.getX() + RNG.nextInt(11) - 5, p.getY() + 1, p.getZ() + RNG.nextInt(11) - 5, 20 + RNG.nextInt(20)));
        }
        Fx.part(p, ParticleTypes.SCULK_SOUL, 1, 400, 4, 0.05);
    }

    public static void print(ServerPlayerEntity p) {
        PlayerData d = DataState.of(p);
        if (d.sagaCh >= CH) {
            Fx.msg(p, Text.literal("Has completado la Saga del Monarca.").formatted(Formatting.DARK_PURPLE));
            return;
        }
        int c = d.sagaCh;
        Fx.msg(p, Text.literal("Saga · Capítulo " + (c + 1) + "/" + CH + ": " + S.SAGA_TITLE[c]).formatted(Formatting.AQUA, Formatting.BOLD));
        if (d.level < S.SAGA_LEVEL[c]) p.sendMessage(Text.literal("   Requiere nivel " + S.SAGA_LEVEL[c]).formatted(Formatting.GRAY), false);
        else if (d.sagaPlaced == 0) p.sendMessage(Text.literal("   El Sistema está buscando la ubicación...").formatted(Formatting.GRAY), false);
        else if (d.sagaPlaced == 2) p.sendMessage(Text.literal("   Viaja hasta " + d.sagaX + " " + d.sagaZ + ". La estructura aparecerá cuando te acerques.").formatted(Formatting.GRAY), false);
        else p.sendMessage(Text.literal("   " + (d.sagaStep == 0 ? "Habla con " + Npcs.NAMES[4 + c] : S.SAGA_GOAL[c])
                + " · " + d.sagaX + " " + d.sagaZ).formatted(Formatting.GRAY), false);
    }

    private Saga() {}
}
