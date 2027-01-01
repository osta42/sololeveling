package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What a hunter on the causeway hears, as something that can be seen, and the fog about them. */
public final class Chapter5Net {
   /** What a sound means. Each has a colour and a word of its own (client/Chapter5Hud). */
   public static final int BELLS = 0, VOICE = 1, HORN = 2, HUSH = 3, IRON = 4;

   /** A sound from there, for so many ticks. */
   public record Sign(int kind, float x, float y, float z, int ticks) implements CustomPacketPayload {
      public static final Type<Sign> TYPE = new Type<>(Campaign.id("c5_sign"));
      static final StreamCodec<RegistryFriendlyByteBuf, Sign> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sign::kind, ByteBufCodecs.FLOAT, Sign::x, ByteBufCodecs.FLOAT, Sign::y, ByteBufCodecs.FLOAT, Sign::z,
         ByteBufCodecs.VAR_INT, Sign::ticks, Sign::new);

      @Override
      public Type<Sign> type() {
         return TYPE;
      }
   }

   /** How thick the fog is, 0 to 1, for so long if nothing more is said about it; hush: every other sound is gone. */
   public record Air(float fog, int ticks, boolean hush) implements CustomPacketPayload {
      public static final Type<Air> TYPE = new Type<>(Campaign.id("c5_air"));
      static final StreamCodec<RegistryFriendlyByteBuf, Air> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Air::fog, ByteBufCodecs.VAR_INT, Air::ticks, ByteBufCodecs.BOOL, Air::hush, Air::new);

      @Override
      public Type<Air> type() {
         return TYPE;
      }
   }

   public static Consumer<Sign> signed = sign -> {
   };
   public static Consumer<Air> aired = air -> {
   };

   private Chapter5Net() {
   }

   static void init(IEventBus bus) {
      bus.addListener((RegisterPayloadHandlersEvent event) -> {
         var all = event.registrar("1");
         all.playToClient(Sign.TYPE, Sign.CODEC, (sign, context) -> context.enqueueWork(() -> signed.accept(sign)));
         all.playToClient(Air.TYPE, Air.CODEC, (air, context) -> context.enqueueWork(() -> aired.accept(air)));
      });
   }

   static void sign(ServerPlayer hunter, int kind, Vec3 at, int ticks) {
      PacketDistributor.sendToPlayer(hunter, new Sign(kind, (float)at.x, (float)at.y, (float)at.z, ticks));
   }

   static void air(ServerPlayer hunter, double fog, int ticks, boolean hush) {
      PacketDistributor.sendToPlayer(hunter, new Air((float)fog, ticks, hush));
   }
}
