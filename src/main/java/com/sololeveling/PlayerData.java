package com.sololeveling;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Everything the System knows about one player. The server owns it; the owning client gets a copy. */
public final class PlayerData {
   public int level = 1;
   /** XP earned inside the current level. */
   public long xp;
   public int points = Sys.POINTS_PER_LEVEL;
   public final int[] stats = new int[Stat.values().length];
   public float mana = 100.0F;
   /** True once the 1.0.2 scoreboard level has been looked at. */
   public boolean migrated;
   /** Everything added after phase 1 (mastery, skills, quests, job, and so on), by key. Old saves load with it empty. */
   public net.minecraft.nbt.CompoundTag extra = new net.minecraft.nbt.CompoundTag();

   public static final MapCodec<PlayerData> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.INT.fieldOf("level").forGetter(d -> d.level),
            Codec.LONG.fieldOf("xp").forGetter(d -> d.xp),
            Codec.INT.fieldOf("points").forGetter(d -> d.points),
            Codec.INT.listOf().fieldOf("stats").forGetter(d -> java.util.Arrays.stream(d.stats).boxed().toList()),
            Codec.FLOAT.fieldOf("mana").forGetter(d -> d.mana),
            Codec.BOOL.fieldOf("migrated").forGetter(d -> d.migrated),
            net.minecraft.nbt.CompoundTag.CODEC.optionalFieldOf("extra", new net.minecraft.nbt.CompoundTag()).forGetter(d -> d.extra)
         )
         .apply(i, PlayerData::new)
   );

   public static final StreamCodec<RegistryFriendlyByteBuf, PlayerData> STREAM_CODEC = StreamCodec.of((buf, d) -> {
      buf.writeVarInt(d.level);
      buf.writeVarLong(d.xp);
      buf.writeVarInt(d.points);
      for (int rank : d.stats) {
         buf.writeVarInt(rank);
      }
      buf.writeFloat(d.mana);
      buf.writeNbt(d.extra);
   }, buf -> {
      PlayerData d = new PlayerData();
      d.level = buf.readVarInt();
      d.xp = buf.readVarLong();
      d.points = buf.readVarInt();
      for (int i = 0; i < d.stats.length; i++) {
         d.stats[i] = buf.readVarInt();
      }
      d.mana = buf.readFloat();
      net.minecraft.nbt.CompoundTag extra = buf.readNbt();
      d.extra = extra == null ? new net.minecraft.nbt.CompoundTag() : extra;
      return d;
   });

   public PlayerData() {
   }

   private PlayerData(int level, long xp, int points, List<Integer> stats, float mana, boolean migrated, net.minecraft.nbt.CompoundTag extra) {
      this.extra = extra.copy();
      this.level = Math.clamp(level, 1, Sys.MAX_LEVEL);
      this.xp = Math.max(0L, xp);
      this.points = Math.max(0, points);
      for (int i = 0; i < this.stats.length && i < stats.size(); i++) {
         this.stats[i] = Math.clamp(stats.get(i), 0, Stat.values()[i].limit());
      }
      this.mana = mana;
      this.migrated = migrated;
   }

   public int rank(Stat stat) {
      return this.stats[stat.ordinal()];
   }

   /** A whole number kept under {@code key}; 0 when never set. */
   public int num(String key) {
      return this.extra.getInt(key);
   }

   public void num(String key, int value) {
      this.extra.putInt(key, value);
   }

   public int add(String key, int amount) {
      int value = this.num(key) + amount;
      this.extra.putInt(key, value);
      return value;
   }

   public long time(String key) {
      return this.extra.getLong(key);
   }

   public void time(String key, long value) {
      this.extra.putLong(key, value);
   }
}
