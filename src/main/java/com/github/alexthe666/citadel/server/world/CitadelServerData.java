package com.github.alexthe666.citadel.server.world;

import com.github.alexthe666.citadel.server.tick.ServerTickRateTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import javax.annotation.Nonnull;

public class CitadelServerData extends SavedData {

    private static final Identifier IDENTIFIER = Identifier.fromNamespaceAndPath("citadel", "citadel_world_data");

    private MinecraftServer server;

    private ServerTickRateTracker tickRateTracker = null;

    public CitadelServerData(MinecraftServer server) {
        super();
        this.server = server;
    }


    public static SavedDataType<CitadelServerData> factory(MinecraftServer server) {
        return new SavedDataType<>(IDENTIFIER, () -> new CitadelServerData(server), CompoundTag.CODEC.xmap(tag -> load(server, tag), CitadelServerData::save));
    }

    @Nonnull
    public static CitadelServerData get(MinecraftServer server) {
        CitadelServerData data = server.getDataStorage().computeIfAbsent(factory(server));
        data.setDirty();
        return data;
    }

    public static CitadelServerData load(MinecraftServer server, CompoundTag tag) {
        CitadelServerData data = new CitadelServerData(server);
        if(tag.contains("TickRateTracker")){
            data.tickRateTracker = new ServerTickRateTracker(server, tag.getCompoundOrEmpty("TickRateTracker"));
        }else{
            data.tickRateTracker = new ServerTickRateTracker(server);
        }
        return data;
    }

    public ServerTickRateTracker getOrCreateTickRateTracker(){
        if(tickRateTracker == null){
            tickRateTracker = new ServerTickRateTracker(server);
        }
        return tickRateTracker;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if(tickRateTracker != null){
            tag.put("TickRateTracker", tickRateTracker.toTag());
        }
        return tag;
    }
}
