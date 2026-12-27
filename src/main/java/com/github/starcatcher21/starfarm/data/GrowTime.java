package com.github.starcatcher21.starfarm.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class GrowTime {
    public static final Codec<GrowTime> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockState.CODEC.fieldOf("plant").forGetter(GrowTime::getPlant),
            Codec.INT.fieldOf("growTime").forGetter(GrowTime::getGrowTime),
            Codec.INT.optionalFieldOf("regrowTime", 0).forGetter(GrowTime::getRegrowTime)
    ).apply(instance, GrowTime::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrowTime> PACKET_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
    public static List<GrowTime> list = new ArrayList<>();

    public final BlockState PLANT;
    public final int GROWTIME;
    public final int REGROWTIME;

    private BlockState getPlant() {
        return this.PLANT;
    }

    private int getGrowTime() {
        return this.GROWTIME;
    }

    private int getRegrowTime() {
        return this.REGROWTIME;
    }

    public GrowTime(BlockState plant, int growTime, int regrowTime) {
        PLANT = plant;
        GROWTIME = growTime;
        REGROWTIME = regrowTime;
        list.add(this);
    }

    public GrowTime(BlockState plant, int growTime) {
        this(plant, growTime, 0);
    }

    public boolean gen(Level world, BlockPos pos) {
        return true;
    }
}
