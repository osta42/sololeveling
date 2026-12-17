package com.sololeveling;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Packets. Player data itself travels through the attachment's own sync. */
public final class Net {
   private Net() {
   }

   /** Client to server: spend points on a stat. */
   public record Allocate(int stat, int ranks) implements CustomPacketPayload {
      public static final Type<Allocate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "allocate"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Allocate> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, Allocate::stat, ByteBufCodecs.VAR_INT, Allocate::ranks, Allocate::new
      );

      @Override
      public Type<Allocate> type() {
         return TYPE;
      }
   }

   /** Client to server: one of {@link Actions}. */
   public record Action(int op, int a, int b) implements CustomPacketPayload {
      public static final Type<Action> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "action"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Action> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, Action::op, ByteBufCodecs.INT, Action::a, ByteBufCodecs.INT, Action::b, Action::new
      );

      @Override
      public Type<Action> type() {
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
      /** a = skill ordinal: a skill has unlocked. */
      public static final int SKILL_NEW = 5;
      /** a = skill ordinal, b = new level. */
      public static final int SKILL_UP = 6;
      /** a = passive ordinal, b = new level. */
      public static final int PASSIVE_UP = 7;
      /** a = runes now held. */
      public static final int RUNE = 8;
      /** A new daily quest. */
      public static final int QUEST_NEW = 9;
      /** a = task ordinal: one task finished. */
      public static final int QUEST_TASK = 10;
      /** Every task finished; the reward waits. */
      public static final int QUEST_DONE = 11;
      /** a = stat points, b = XP. */
      public static final int QUEST_CLAIMED = 12;
      /** Level 40 reached without a job. */
      public static final int JOB_OPEN = 13;
      /** a = job ordinal: its trial began. */
      public static final int JOB_TRIAL = 14;
      /** a = job ordinal: the job is theirs. */
      public static final int JOB = 15;
      /** a = chance in percent: a kill left a remnant to bind. */
      public static final int SHADE_REMNANT = 16;
      /** a = shades held, b = capacity. */
      public static final int SHADE_BOUND = 17;
      /** a = attempts left. */
      public static final int SHADE_FAILED = 18;
      /** a = shades held, b = capacity. */
      public static final int SHADE_FULL = 19;
      /** HUD only: a blow was parried. */
      public static final int PARRY = 20;
      /** HUD only: the enemy was staggered. */
      public static final int STAGGER = 21;
      /** a = rank ordinal: its trial can be taken. */
      public static final int TRIAL_OPEN = 22;
      /** a = wave, b = rank ordinal. */
      public static final int TRIAL_WAVE = 23;
      /** a = rank ordinal, b = seconds until another try. */
      public static final int TRIAL_FAILED = 24;
      /** a = 0 peaceful, 1 too soon; b = seconds left. */
      public static final int TRIAL_REFUSED = 25;
      /** The fog wall (Mistward). a = level needed, b = the hunter's level: the quest is set. */
      public static final int FOG_QUEST = 60;
      /** a = level needed, b = the hunter's level: the fog ahead will turn them back. */
      public static final int FOG_WARN = 61;
      /** The fog threw the hunter out. */
      public static final int FOG_THROWN = 62;
      /** An ender pearl did not carry the hunter through the fog. */
      public static final int FOG_PEARL = 63;
      /** The skill is earned and the fog lifts. */
      public static final int MISTWARD = 64;
      public static final Type<SystemMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "system_message"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SystemMessage> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, SystemMessage::kind, ByteBufCodecs.VAR_INT, SystemMessage::a, ByteBufCodecs.VAR_INT, SystemMessage::b, SystemMessage::new
      );

      @Override
      public Type<SystemMessage> type() {
         return TYPE;
      }
   }

   /** Server to client: open the Spire's floor menu. cleared = the floors the hunter has cleared. */
   public record SpireMenu(int cleared) implements CustomPacketPayload {
      public static final Type<SpireMenu> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire_menu"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SpireMenu> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, SpireMenu::cleared, SpireMenu::new);

      @Override
      public Type<SpireMenu> type() {
         return TYPE;
      }
   }

   /** Set by the client entry point: opens the floor menu. */
   public static java.util.function.IntConsumer clientMenu = cleared -> {
   };

   /** Set by the client entry point; a dedicated server never receives the packet. */
   public static java.util.function.Consumer<SystemMessage> client = message -> {
   };

   static void register(RegisterPayloadHandlersEvent event) {
      var registrar = event.registrar("1");
      registrar.playToServer(Allocate.TYPE, Allocate.STREAM_CODEC, (payload, context) -> {
         Stat[] stats = Stat.values();
         if (context.player() instanceof ServerPlayer player && payload.stat() >= 0 && payload.stat() < stats.length) {
            Sys.allocate(player, stats[payload.stat()], Math.clamp(payload.ranks(), 1, 5));
         }
      });
      registrar.playToServer(Action.TYPE, Action.STREAM_CODEC, (payload, context) -> {
         if (context.player() instanceof ServerPlayer player) {
            Actions.handle(player, payload.op(), payload.a(), payload.b());
         }
      });
      registrar.playToClient(SystemMessage.TYPE, SystemMessage.STREAM_CODEC, (payload, context) -> client.accept(payload));
      registrar.playToClient(SpireMenu.TYPE, SpireMenu.STREAM_CODEC, (payload, context) -> clientMenu.accept(payload.cleared()));
   }
}
