package com.sololeveling;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataState extends PersistentState {
    private final Map<UUID, PlayerData> players = new HashMap<>();
    public final java.util.List<int[]> structs = new java.util.ArrayList<>();
    public final Map<UUID, java.util.List<String>> army = new HashMap<>();
    public final java.util.Set<Long> regions = new java.util.HashSet<>();

    public static java.util.List<String> armyOf(PlayerEntity p) {
        DataState st = get(p.getServer());
        st.markDirty();
        return st.army.computeIfAbsent(p.getUuid(), k -> new java.util.ArrayList<>());
    }

    public static final PersistentState.Type<DataState> TYPE =
            new PersistentState.Type<>(DataState::new, DataState::fromNbt, null);

    public static DataState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "sololeveling");
    }

    public static PlayerData of(PlayerEntity p) {
        MinecraftServer server = p.getServer();
        if (server == null) return new PlayerData();
        DataState st = get(server);
        st.markDirty();
        return st.players.computeIfAbsent(p.getUuid(), k -> new PlayerData());
    }

    public static DataState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        DataState st = new DataState();
        int[] sa = nbt.getIntArray("structs");
        for (int i = 0; i + 4 < sa.length; i += 5) st.structs.add(new int[]{sa[i], sa[i + 1], sa[i + 2], sa[i + 3], sa[i + 4]});
        for (long l : nbt.getLongArray("regions")) st.regions.add(l);
        NbtCompound ac = nbt.getCompound("army");
        for (String key : ac.getKeys()) {
            java.util.List<String> l = new java.util.ArrayList<>();
            net.minecraft.nbt.NbtList nl = ac.getList(key, net.minecraft.nbt.NbtElement.STRING_TYPE);
            for (int i = 0; i < nl.size(); i++) l.add(nl.getString(i));
            try {
                st.army.put(UUID.fromString(key), l);
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String key : nbt.getKeys()) {
            try {
                st.players.put(UUID.fromString(key), PlayerData.fromArray(nbt.getIntArray(key)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return st;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        players.forEach((uuid, d) -> nbt.putIntArray(uuid.toString(), d.toArray()));
        int[] sa = new int[structs.size() * 5];
        for (int i = 0; i < structs.size(); i++) System.arraycopy(structs.get(i), 0, sa, i * 5, 5);
        nbt.putIntArray("structs", sa);
        NbtCompound ac = new NbtCompound();
        army.forEach((uuid, l) -> {
            net.minecraft.nbt.NbtList nl = new net.minecraft.nbt.NbtList();
            for (String s : l) nl.add(net.minecraft.nbt.NbtString.of(s));
            ac.put(uuid.toString(), nl);
        });
        nbt.put("army", ac);
        nbt.putLongArray("regions", regions.stream().mapToLong(Long::longValue).toArray());
        return nbt;
    }
}
