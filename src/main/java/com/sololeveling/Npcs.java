package com.sololeveling;

import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.village.VillagerProfession;

import java.util.Random;

/** NPCs de la Asociación de Cazadores: contratos, comercio, misiones secundarias y herrería. */
public final class Npcs {
    public static final String[] NAMES = {"Presidente Kang Dae-Ho", "Mercader Park Min-Jae", "Cazadora Seo Ha-Rin", "Maestro Herrero Bae",
            "Veterano Oh Sung-Taek", "Lirael, Demonia de la Torre", "Sanadora Yoon Ji-Ah", "Maestro de Gremio Kwon",
            "Cazador Nacional Marcus Reid", "El Vigía del Sistema"};
    private static final net.minecraft.item.Item[] HELD = {Items.BOOK, Items.EMERALD, Items.DIAMOND_SWORD, Items.IRON_AXE,
            Items.IRON_SWORD, Items.BLAZE_ROD, Items.TOTEM_OF_UNDYING, Items.MAP, Items.NETHERITE_AXE, Items.ECHO_SHARD};
    private static final Formatting[] COLORS = {Formatting.GOLD, Formatting.GREEN, Formatting.LIGHT_PURPLE, Formatting.RED,
            Formatting.AQUA, Formatting.DARK_RED, Formatting.WHITE, Formatting.BLUE, Formatting.YELLOW, Formatting.DARK_PURPLE};
    private static final VillagerProfession[] PROF = {VillagerProfession.LIBRARIAN, VillagerProfession.CARTOGRAPHER,
            VillagerProfession.CLERIC, VillagerProfession.WEAPONSMITH, VillagerProfession.MASON, VillagerProfession.CLERIC,
            VillagerProfession.FLETCHER, VillagerProfession.ARMORER, VillagerProfession.WEAPONSMITH, VillagerProfession.NITWIT};
    private static final Random RNG = new Random();

    public static final EntityType<?>[] BOUNTY = {EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CREEPER,
            EntityType.ENDERMAN, EntityType.WITCH, ModEntities.ANT, EntityType.PILLAGER, EntityType.BLAZE, EntityType.WITHER_SKELETON};
    private static final int[] BOUNTY_RANK = {0, 0, 0, 0, 1, 1, 1, 2, 3, 3};

    record Side(String intro, Item item, EntityType<?> mob, int count, int gold, String reward, int rewardCount, String done) {}

    private static final Side[] SIDE = {
            new Side("Los cazadores del puesto necesitan suministros. ¿Podrías traerme 5 Piedras de Maná?", ModItems.MANA_STONE, null, 5,
                    300, "health_potion", 3, "Gracias. Hueles... distinto a los demás cazadores. No es desagradable."),
            new Side("Se han visto Hormigas Mutantes cerca de aquí. Elimina a 8 antes de que formen una colonia.", null, ModEntities.ANT, 8,
                    500, "elixir", 1, "Impresionante. Ni siquiera estás cansado."),
            new Side("El herrero necesita 16 lingotes de hierro para reforzar las armas del gremio.", Items.IRON_INGOT, null, 16,
                    600, "gate_key", 1, "El Maestro Bae dice que tienes buen ojo para el acero."),
            new Side("Una legión de esqueletos ronda por la noche. Derrota a 20 de ellos.", null, EntityType.SKELETON, 20,
                    800, "power_fragment", 1, "La Asociación ya habla de ti como el cazador que subió de rango E."),
            new Side("Para estudiar las Puertas necesitamos 3 Piedras de Esencia de jefes.", ModItems.ESSENCE_STONE, null, 3,
                    1500, "baruka_dagger", 1, "Esa daga perteneció a un elfo de hielo. Ahora es tuya."),
            new Side("Un Cerbero ha escapado de una Puerta de rango A. Encuéntralo y acaba con él.", null, ModEntities.CERBERUS, 1,
                    3000, "power_fragment", 2, "Nadie en la Asociación podría haberlo hecho solo."),
            new Side("Dicen que el poder de un Monarca se refleja en las estrellas. Tráeme una Estrella del Nether.", Items.NETHER_STAR, null, 1,
                    6000, "demon_king_dagger", 1, "Gracias, Jugador. Ve con cuidado, por favor."),
    };

    private static final String[] GOODS = {"2 Diamantes", "Lingote de Netherita", "Tótem de la Inmortalidad", "4 Perlas de Ender",
            "Manzana Dorada Encantada", "16 Botellas de Experiencia"};
    private static final Item[] GOODS_ITEM = {Items.DIAMOND, Items.NETHERITE_INGOT, Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL,
            Items.ENCHANTED_GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE};
    private static final int[] GOODS_N = {2, 1, 1, 4, 1, 16};
    private static final int[] GOODS_PRICE = {300, 2500, 1500, 200, 4000, 400};

    public static void spawn(ServerWorld w, int id, double x, double y, double z) {
        NpcEntity v = ModEntities.NPC.create(w);
        if (v == null) return;
        v.refreshPositionAndAngles(x, y, z, 0, 0);
        v.setHeadYaw(0);
        v.setBodyYaw(0);
        v.setSkin(id);
        v.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, new ItemStack(HELD[id]));
        v.setPersistent();
        v.setCustomName(Text.literal(NAMES[id]).formatted(COLORS[id], Formatting.BOLD));
        v.setCustomNameVisible(true);
        v.addCommandTag("sl_npc");
        v.addCommandTag("sl_npc_" + id);
        w.spawnEntity(v);
    }

    public static int idOf(net.minecraft.entity.Entity e) {
        for (int i = 0; i < NAMES.length; i++) if (e.getCommandTags().contains("sl_npc_" + i)) return i;
        return -1;
    }

    private static boolean near(ServerPlayerEntity p, int id) {
        return !p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class, p.getBoundingBox().expand(8),
                v -> v.getCommandTags().contains("sl_npc_" + id)).isEmpty();
    }

    private static MutableText btn(String label, int id, int op, String hover) {
        return Text.literal(" [" + label + "]").styled(s -> s.withColor(Formatting.YELLOW).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/sistema npc " + id + " " + op))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(hover))));
    }

    private static void say(ServerPlayerEntity p, int id, String text) {
        p.sendMessage(Text.literal("[" + NAMES[id] + "] ").formatted(COLORS[id], Formatting.BOLD)
                .append(Text.literal(text).formatted(Formatting.WHITE).styled(s -> s.withBold(false))), false);
    }

    private static boolean pay(ServerPlayerEntity p, int gold) {
        PlayerData d = DataState.of(p);
        if (d.gold < gold) {
            Fx.bar(p, Text.literal("Oro insuficiente (" + d.gold + "/" + gold + ")").formatted(Formatting.RED));
            Fx.sound(p, SoundEvents.ENTITY_VILLAGER_NO, 0.6f, 1f);
            return false;
        }
        d.gold -= gold;
        return true;
    }

    // ------------------------------------------------------------------ diálogo

    public static void talk(ServerPlayerEntity p, int id) {
        if (id >= 4) {
            Saga.talk(p, id);
            return;
        }
        PlayerData d = DataState.of(p);
        p.sendMessage(Text.literal("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━").formatted(Formatting.DARK_AQUA), false);
        Fx.sound(p, SoundEvents.ENTITY_VILLAGER_AMBIENT, 0.6f, 1.1f);
        switch (id) {
            case 0 -> {
                if (d.bType == 0) {
                    say(p, 0, "Cazador de rango " + S.RANKS[d.rank()] + ". La Asociación tiene contratos para ti.");
                    p.sendMessage(btn("Pedir contrato", 0, 1, "Recibe un contrato de caza").append(btn("Evaluación", 0, 3, "Pide una evaluación de tu poder")), false);
                } else {
                    String name = S.BOUNTY_NAMES[d.bType - 1];
                    if (d.bProg >= d.bTarget) {
                        say(p, 0, "¡Excelente trabajo! Has eliminado a " + d.bTarget + " " + name + ".");
                        p.sendMessage(btn("Cobrar recompensa", 0, 2, "Recibe oro y XP"), false);
                    } else {
                        say(p, 0, "Tu contrato: elimina " + name + " (" + d.bProg + "/" + d.bTarget + ").");
                        p.sendMessage(btn("Abandonar contrato", 0, 4, "Renuncia al contrato actual").append(btn("Evaluación", 0, 3, "Pide una evaluación")), false);
                    }
                }
            }
            case 1 -> {
                say(p, 1, "¡Cazador! He conseguido unas cosas que te pueden servir. Tienes " + d.gold + " de oro.");
                MutableText row = Text.empty();
                for (int i = 0; i < GOODS.length; i++) {
                    row.append(btn(GOODS[i] + " · " + GOODS_PRICE[i], 1, i + 1, "Comprar " + GOODS[i] + " por " + GOODS_PRICE[i] + " de oro"));
                    if (i == 2) {
                        p.sendMessage(row, false);
                        row = Text.empty();
                    }
                }
                p.sendMessage(row, false);
            }
            case 2 -> {
                if (d.sideStage >= SIDE.length) {
                    say(p, 2, "Ya has hecho más que suficiente. Eres el cazador más fuerte que conozco.");
                    break;
                }
                Side q = SIDE[d.sideStage];
                say(p, 2, q.intro());
                String prog = q.item() != null
                        ? "Tienes " + p.getInventory().count(q.item()) + "/" + q.count()
                        : "Progreso " + Math.min(d.sideProg, q.count()) + "/" + q.count();
                p.sendMessage(Text.literal("   Misión " + (d.sideStage + 1) + "/" + SIDE.length + " · " + prog
                        + " · Recompensa: " + q.gold() + " de oro y un objeto").formatted(Formatting.GRAY), false);
                p.sendMessage(btn(q.item() != null ? "Entregar" : "Informar", 2, 1, "Completa la misión"), false);
            }
            default -> {
                ItemStack st = p.getMainHandStack();
                if (!st.isDamageable()) {
                    say(p, 3, "Ponte el arma o herramienta en la mano y te la dejo como nueva. O mejor que nueva.");
                    break;
                }
                int lvl = sharpLevel(p, st);
                say(p, 3, "Buen acero. Afilado actual: " + lvl + ". ¿Qué hacemos con ella?");
                MutableText row = btn("Reparar · 60", 3, 1, "Repara por completo el objeto de tu mano");
                if (lvl < 10) row.append(btn("Afilar a " + (lvl + 1) + " · " + upgradeCost(lvl) + (lvl >= 5 ? " + Esencia" : ""), 3, 2,
                        "Sube el nivel de Afilado (máx. 10)"));
                p.sendMessage(row, false);
            }
        }
    }

    private static int upgradeCost(int lvl) {
        return 250 * (lvl + 1);
    }

    private static RegistryEntry<Enchantment> sharp(ServerPlayerEntity p) {
        return p.getServerWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.SHARPNESS).orElse(null);
    }

    private static int sharpLevel(ServerPlayerEntity p, ItemStack st) {
        RegistryEntry<Enchantment> e = sharp(p);
        return e == null ? 0 : EnchantmentHelper.getLevel(e, st);
    }

    public static void action(ServerPlayerEntity p, int id, int op) {
        if (id < 0 || id >= NAMES.length || !near(p, id)) {
            Fx.bar(p, Text.literal("Estás demasiado lejos.").formatted(Formatting.GRAY));
            return;
        }
        PlayerData d = DataState.of(p);
        if (op == 0) {
            talk(p, id);
            return;
        }
        if (id >= 4) {
            Saga.action(p, id, op);
            return;
        }
        switch (id) {
            case 0 -> {
                if (op == 1 && d.bType == 0) {
                    int rank = d.rank();
                    int i;
                    do i = RNG.nextInt(BOUNTY.length); while (BOUNTY_RANK[i] > rank);
                    d.bType = i + 1;
                    d.bProg = 0;
                    d.bTarget = BOUNTY_RANK[i] >= 3 ? 6 + RNG.nextInt(5) : 10 + RNG.nextInt(11);
                    say(p, 0, "Contrato asignado: elimina " + d.bTarget + " " + S.BOUNTY_NAMES[i] + ". Vuelve cuando termines.");
                    Fx.sound(p, SoundEvents.ITEM_BOOK_PAGE_TURN, 1f, 1f);
                } else if (op == 2 && d.bType > 0 && d.bProg >= d.bTarget) {
                    int gold = d.bTarget * (25 + BOUNTY_RANK[d.bType - 1] * 20);
                    d.gold += gold;
                    d.bountiesDone++;
                    d.bType = 0;
                    say(p, 0, "Aquí tienes tu pago: " + gold + " de oro. Contratos completados: " + d.bountiesDone + ".");
                    if (d.bountiesDone % 5 == 0) {
                        Market.give(p, "gate_key", 1);
                        Market.give(p, "random_box", 1);
                        say(p, 0, "Por tu constancia, la Asociación te entrega una Llave de Mazmorra y una Caja Aleatoria.");
                    }
                    Fx.sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.7f, 1.3f);
                    Leveling.addXp(p, gold / 2);
                } else if (op == 3) {
                    int power = d.str + d.vit + d.agi + d.per + d.intel;
                    say(p, 0, power > 400 ? "Tu poder mágico... no puedo medirlo. Es como mirar al abismo."
                            : power > 200 ? "Tu poder supera al de cualquier cazador de rango S que haya conocido."
                            : power > 100 ? "Tu crecimiento es imposible. Nadie se reevalúa así." : "Tienes potencial. Sigue cazando.");
                    p.sendMessage(Text.literal("   Nivel " + d.level + " · Poder total " + power + " · Contratos " + d.bountiesDone).formatted(Formatting.GRAY), false);
                } else if (op == 4 && d.bType > 0) {
                    d.bType = 0;
                    say(p, 0, "Entendido. Contrato cancelado.");
                }
            }
            case 1 -> {
                int i = op - 1;
                if (i < 0 || i >= GOODS.length || !pay(p, GOODS_PRICE[i])) return;
                p.getInventory().offerOrDrop(new ItemStack(GOODS_ITEM[i], GOODS_N[i]));
                say(p, 1, "¡Un placer hacer negocios contigo, cazador!");
                Fx.sound(p, SoundEvents.ENTITY_VILLAGER_YES, 0.7f, 1.2f);
            }
            case 2 -> {
                if (d.sideStage >= SIDE.length) return;
                Side q = SIDE[d.sideStage];
                if (q.item() != null) {
                    if (p.getInventory().count(q.item()) < q.count()) {
                        say(p, 2, "Todavía no tienes suficiente. Necesito " + q.count() + ".");
                        return;
                    }
                    p.getInventory().remove(s -> s.isOf(q.item()), q.count(), p.playerScreenHandler.getCraftingInput());
                } else if (d.sideProg < q.count()) {
                    say(p, 2, "Aún no has terminado. Progreso " + d.sideProg + "/" + q.count() + ".");
                    return;
                }
                say(p, 2, q.done());
                d.gold += q.gold();
                Market.give(p, q.reward(), q.rewardCount());
                d.sideStage++;
                d.sideProg = 0;
                Fx.title(p, Text.literal("MISIÓN SECUNDARIA COMPLETADA").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
                        Text.literal("+" + q.gold() + " de oro").formatted(Formatting.YELLOW), 5, 40, 10);
                Fx.sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.2f);
                Leveling.addXp(p, 150 * d.sideStage);
            }
            default -> {
                ItemStack st = p.getMainHandStack();
                if (!st.isDamageable()) {
                    say(p, 3, "No veo nada que pueda trabajar en tu mano.");
                    return;
                }
                if (op == 1) {
                    if (!pay(p, 60)) return;
                    st.setDamage(0);
                    say(p, 3, "Como nueva.");
                } else if (op == 2) {
                    RegistryEntry<Enchantment> e = sharp(p);
                    int lvl = sharpLevel(p, st);
                    if (e == null || lvl >= 10) return;
                    if (lvl >= 5 && p.getInventory().count(ModItems.ESSENCE_STONE) < 1) {
                        say(p, 3, "Para pasar de 5 necesito una Piedra de Esencia para templar el filo.");
                        return;
                    }
                    if (!pay(p, upgradeCost(lvl))) return;
                    if (lvl >= 5) p.getInventory().remove(s -> s.isOf(ModItems.ESSENCE_STONE), 1, p.playerScreenHandler.getCraftingInput());
                    ItemEnchantmentsComponent.Builder b = new ItemEnchantmentsComponent.Builder(EnchantmentHelper.getEnchantments(st));
                    b.set(e, lvl + 1);
                    EnchantmentHelper.set(st, b.build());
                    say(p, 3, "¡Hecho! Afilado " + (lvl + 1) + ". Ese filo corta hasta las sombras.");
                }
                Fx.sound(p, SoundEvents.BLOCK_ANVIL_USE, 0.8f, 1f);
            }
        }
        Leveling.sync(p);
    }

    public static void onKill(ServerPlayerEntity p, EntityType<?> type) {
        PlayerData d = DataState.of(p);
        if (d.bType > 0 && BOUNTY[d.bType - 1] == type && d.bProg < d.bTarget && ++d.bProg == d.bTarget) {
            Fx.msg(p, Text.literal("Contrato completado. Vuelve con el Presidente Kang para cobrar.").formatted(Formatting.GOLD));
            Fx.sound(p, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 0.6f);
        }
        if (d.sideStage < SIDE.length) {
            Side q = SIDE[d.sideStage];
            if (q.mob() == type && d.sideProg < q.count() && ++d.sideProg == q.count()) {
                Fx.msg(p, Text.literal("Misión secundaria lista. Vuelve con la Cazadora Seo Ha-Rin.").formatted(Formatting.LIGHT_PURPLE));
            }
        }
    }

    private Npcs() {}
}
