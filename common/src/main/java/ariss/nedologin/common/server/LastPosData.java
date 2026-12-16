package ariss.nedologin.common.server;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import ariss.nedologin.common.NLConstants;
import ariss.nedologin.common.server.storage.Position;

import java.util.HashMap;

public class LastPosData extends SavedData {
    public static final Position defaultPosition = new Position(0, 255, 0);
    public final HashMap<String, Position> players = new HashMap<>();

    @SuppressWarnings("NullableProblems")
    @Override
    #if MC_VER >= MC_1_21_1
    public CompoundTag save(CompoundTag compoundTag, net.minecraft.core.HolderLookup.Provider registries) {
    #else
    public CompoundTag save(CompoundTag compoundTag) {
    #endif
        CompoundTag playersNbt = new CompoundTag();
        players.forEach((username, lastPos) -> playersNbt.put(username, lastPos.toNBT()));

        compoundTag.put("lastPositions", playersNbt);

        return compoundTag;
    }

    public static LastPosData loadFromNbt(CompoundTag tag) {
        LastPosData state = new LastPosData();

        CompoundTag playersNbt = tag.getCompound("lastPositions");
        playersNbt.getAllKeys().forEach(key -> {
            Position lastPos = Position.fromNBT(playersNbt.getCompound(key));

            state.players.put(key, lastPos);
        });

        return state;
    }

    public static LastPosData create() {
        return new LastPosData();
    }

    public static LastPosData getData(MinecraftServer server) {
        #if MC_VER >= MC_1_21_1
        LastPosData data = server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(LastPosData::create, (tag, registries) -> loadFromNbt(tag), null),
                NLConstants.MODID + "_positions");
        #else
        LastPosData data = server.overworld().getDataStorage().computeIfAbsent(LastPosData::loadFromNbt, LastPosData::create, NLConstants.MODID + "_positions");
        #endif

        data.setDirty();

        return data;
    }

    @SuppressWarnings("DataFlowIssue")
    public static Position getLastPos(LivingEntity player) {
        LastPosData state = getData(player.level().getServer());

        return state.players.computeIfAbsent(player.getName().getString(), name -> defaultPosition);
    }

    @SuppressWarnings("DataFlowIssue")
    public static void setLastPos(LivingEntity player, Position pos) {
        LastPosData state = getData(player.getServer());

        state.players.put(player.getName().getString(), pos);
    }
}