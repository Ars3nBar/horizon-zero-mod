package com.horizonzero.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.World;

public class HorizonState extends PersistentState {
    public boolean worldInitialized = false;
    public int radioCount = 0;
    public int photoCount = 0;
    public int audioCount = 0;
    public boolean completed = false;
    public BlockPos basePos = BlockPos.ORIGIN;

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putBoolean("worldInitialized", worldInitialized);
        nbt.putInt("radioCount", radioCount);
        nbt.putInt("photoCount", photoCount);
        nbt.putInt("audioCount", audioCount);
        nbt.putBoolean("completed", completed);
        nbt.putLong("basePos", basePos.asLong());
        return nbt;
    }

    public static HorizonState createFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        HorizonState state = new HorizonState();
        state.worldInitialized = tag.getBoolean("worldInitialized");
        state.radioCount = tag.getInt("radioCount");
        state.photoCount = tag.getInt("photoCount");
        state.audioCount = tag.getInt("audioCount");
        state.completed = tag.getBoolean("completed");
        state.basePos = BlockPos.fromLong(tag.getLong("basePos"));
        return state;
    }

    private static final Type<HorizonState> TYPE = new Type<>(
            HorizonState::new,
            HorizonState::createFromNbt,
            null
    );

    public static HorizonState getServerState(ServerWorld world) {
        MinecraftServer server = world.getServer();
        ServerWorld overworld = server.getWorld(World.OVERWORLD);
        PersistentStateManager manager = overworld.getPersistentStateManager();
        HorizonState state = manager.getOrCreate(TYPE, "horizon_zero_state");
        state.markDirty();
        return state;
    }

    public void addRadioEvidence() {
        if (radioCount < 10) radioCount++;
        markDirty();
    }

    public void addPhotoEvidence() {
        if (photoCount < 10) photoCount++;
        markDirty();
    }

    public void addAudioEvidence() {
        if (audioCount < 10) audioCount++;
        markDirty();
    }

    public void checkCompletion(ServerWorld world) {
        if (!completed && radioCount >= 10 && photoCount >= 10 && audioCount >= 10) {
            completed = true;
            markDirty();
            for (ServerPlayerEntity player : world.getPlayers()) {
                world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.MASTER, 1.0f, 1.0f);
                player.sendMessage(Text.literal("§8=========================================="), false);
                player.sendMessage(Text.literal("§a§l[ЦЕНТР СВЯЗИ]: ВСЕ 10 УЛИК, СНИМКОВ И ЗАПИСЕЙ ПОЛУЧЕНЫ!"), false);
                player.sendMessage(Text.literal("§fПротокол «Горизонт-0» полностью выполнен. Мод пройден!"), false);
                player.sendMessage(Text.literal("§7Внимание: Колоссы всё ещё остаются в секторе. Будьте осторожны."), false);
                player.sendMessage(Text.literal("§8=========================================="), false);
            }
        }
    }
}
