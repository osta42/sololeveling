package com.sololeveling;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Packets. Player data itself travels through the attachment's own sync. */
public final class Net {
   private Net() {
   }

   /** Client to server: spend points on a stat. */
   public record Allocate(int stat, int ranks) implements CustomPacketPayload {
      public static final Type<Allocate> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "allocate"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Allocate> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, Allocate::stat, ByteBufCodecs.VAR_INT, Allocate::ranks, Allocate::new
      );

      @Override
      public Type<Allocate> type() {
         return TYPE;
      }
   }

   /** Server to client: show a System box. {@code a} and {@code b} depend on the kind. */
   public record SystemMessage(int kind, int a, int b) implements CustomPacketPayload {
      /** a = new level, b = points gained. */
      public static final int LEVEL_UP = 0;
      /** a = rank ordinal. */
      public static final int RANK_UP = 1;
      /** a = level carried over, b = points to spend. */
      public static final int MIGRATED = 2;
      /** a = weapon type ordinal, b = new mastery level. */
      public static final int MASTERY_UP = 3;
      /** Not a box: the combo counter. a = hits, b = ticks it lasts. */
      public static final int COMBO = 4;
      public static final Type<SystemMessage> TYPE = new Type<>(Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "system_message"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SystemMessage> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, SystemMessage::kind, ByteBufCodecs.VAR_INT, SystemMessage::a, ByteBufCodecs.VAR_INT, SystemMessage::b, SystemMessage::new
      );

      @Override
      public Type<SystemMessage> type() {
         return TYPE;
      }
   }

   static void register(RegisterPayloadHandlersEvent event) {
      var registrar = event.registrar("1");
      registrar.playToServer(Allocate.TYPE, Allocate.STREAM_CODEC, (payload, context) -> {
         Stat[] stats = Stat.values();
         if (context.player() instanceof ServerPlayer player && payload.stat() >= 0 && payload.stat() < stats.length) {
            Sys.allocate(player, stats[payload.stat()], Math.clamp(payload.ranks(), 1, 5));
         }
      });
      registrar.playToClient(SystemMessage.TYPE, SystemMessage.STREAM_CODEC);
   }
}
