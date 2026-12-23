package nuclearscience.common.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class QuantumCapacitorData extends SavedData {
    public static final String DATANAME = "quantumcapacitordata";

    /**
     * The stored shape is
     * {@code {"list":[{"uuid":<four ints>,"entrylist":[{"frequency":<int>,"joules":<double>}]}}}.
     * The uuid entry keeps its historical four-int encoding: {@link UUIDUtil#CODEC}
     * is an INT_STREAM codec and NBT serialises that as an IntArrayTag, exactly
     * like the removed {@code CompoundTag#putUUID}. Do not swap it for a string
     * uuid or a {@code BlockPos.CODEC}-style int list - existing worlds would stop
     * loading.
     */
    public static final Codec<QuantumCapacitorData> CODEC = RecordCodecBuilder.create(instance -> instance
	    .group(Codec.list(CapacitorEntry.CODEC).fieldOf("list").forGetter(QuantumCapacitorData::writeEntries))
	    .apply(instance, QuantumCapacitorData::readEntries));

    // MC 26.1: SavedDataType is a record keyed by an Identifier (the String-taking
    // overloads are gone). Namespaced with the mod id; no released 26.1 worlds
    // exist,
    // so there is no legacy save-file name to preserve.
    public static final SavedDataType<QuantumCapacitorData> TYPE = new SavedDataType<QuantumCapacitorData>(
	    net.minecraft.resources.Identifier.fromNamespaceAndPath(nuclearscience.NuclearScience.ID, DATANAME),
	    QuantumCapacitorData::new, CODEC);

    public HashMap<UUID, HashMap<Integer, Double>> powermapping = new HashMap<>();

    public QuantumCapacitorData() {
    }

    public static @Nullable QuantumCapacitorData get(Level world) {
	if (world instanceof ServerLevel sl)
	    return sl.getDataStorage().computeIfAbsent(TYPE);
	return null;
    }

    private static List<CapacitorEntry> writeEntries(QuantumCapacitorData data) {
	List<CapacitorEntry> entries = new ArrayList<>();
	for (Entry<UUID, HashMap<Integer, Double>> en : data.powermapping.entrySet()) {
	    List<Energy> entrylist = new ArrayList<>();
	    for (Entry<Integer, Double> entryInside : en.getValue().entrySet())
		entrylist.add(new Energy(entryInside.getKey(), entryInside.getValue()));
	    entries.add(new CapacitorEntry(en.getKey(), entrylist));
	}
	return entries;
    }

    private static QuantumCapacitorData readEntries(List<CapacitorEntry> entries) {
	QuantumCapacitorData data = new QuantumCapacitorData();
	for (CapacitorEntry capacitor : entries) {
	    HashMap<Integer, Double> info = new HashMap<>();
	    for (Energy energy : capacitor.entrylist())
		info.put(energy.frequency(), energy.joules());
	    data.powermapping.put(capacitor.uuid(), info);
	}
	return data;
    }

    record CapacitorEntry(UUID uuid, List<Energy> entrylist) {
	static final Codec<CapacitorEntry> CODEC = RecordCodecBuilder.create(instance -> instance
		.group(UUIDUtil.CODEC.fieldOf("uuid").forGetter(CapacitorEntry::uuid),
			Codec.list(Energy.CODEC).fieldOf("entrylist").forGetter(CapacitorEntry::entrylist))
		.apply(instance, CapacitorEntry::new));
    }

    record Energy(int frequency, double joules) {
	static final Codec<Energy> CODEC = RecordCodecBuilder
		.create(instance -> instance.group(Codec.INT.fieldOf("frequency").forGetter(Energy::frequency),
			Codec.DOUBLE.fieldOf("joules").forGetter(Energy::joules)).apply(instance, Energy::new));
    }

    @Override
    public boolean isDirty() {
	return true;
    }

    public double getJoules(UUID uuid, int frequency) {
	if (powermapping.containsKey(uuid)) {
	    HashMap<Integer, Double> value = powermapping.get(uuid);
	    if (value.containsKey(frequency))
		return value.get(frequency);
	    value.put(frequency, (double) 0);
	    return 0;
	}
	powermapping.put(uuid, new HashMap<>());
	powermapping.get(uuid).put(frequency, 0.0);
	return 0;
    }

    public void setJoules(UUID uuid, int frequency, double value) {
	getJoules(uuid, frequency); // load
	powermapping.get(uuid).put(frequency, value);
    }

}
