package com.huntercampaign;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The main road of the story, step after step (data/hunter_campaign/steps, one file a chapter, in the order of their
 * names). Where the hunter is stands in their {@link Story} as "step", so it is saved with them the moment it changes.
 * Each step has one goal in plain words, and one entry for the journal once it is done.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Steps {
   record Step(String chapter, String name, String id, String goal, String lasting, String where, int xp, String journal) {
   }

   /** Server to client: the chapter, the goal now (may be empty), the goal that lasts, the journal so far; fresh: the goal has just changed. */
   public record Goal(String chapter, String goal, String lasting, List<String> journal, boolean fresh) implements CustomPacketPayload {
      public static final Type<Goal> TYPE = new Type<>(Campaign.id("goal"));
      static final StreamCodec<RegistryFriendlyByteBuf, Goal> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Goal::chapter, ByteBufCodecs.STRING_UTF8, Goal::goal, ByteBufCodecs.STRING_UTF8,
         Goal::lasting, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Goal::journal, ByteBufCodecs.BOOL, Goal::fresh, Goal::new);

      @Override
      public Type<Goal> type() {
         return TYPE;
      }
   }

   /** Server to client: a card over the whole screen, white on black. */
   public record Card(String small, String large) implements CustomPacketPayload {
      public static final Type<Card> TYPE = new Type<>(Campaign.id("card"));
      static final StreamCodec<RegistryFriendlyByteBuf, Card> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Card::small, ByteBufCodecs.STRING_UTF8, Card::large, Card::new);

      @Override
      public Type<Card> type() {
         return TYPE;
      }
   }

   /** Server to client: the hunter is on the ground for this long, and hears little. */
   public record Fell(int ticks) implements CustomPacketPayload {
      public static final Type<Fell> TYPE = new Type<>(Campaign.id("fell"));
      static final StreamCodec<RegistryFriendlyByteBuf, Fell> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Fell::ticks, Fell::new);

      @Override
      public Type<Fell> type() {
         return TYPE;
      }
   }

   public static Consumer<Fell> fell = f -> {
   };
   public static Consumer<Goal> goal = g -> {
   };
   public static Consumer<Card> card = c -> {
   };
   static volatile List<Step> road = List.of();

   private Steps() {
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimpleJsonResourceReloadListener(new Gson(), "steps") {
         @Override
         protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            List<Step> read = new ArrayList<>();
            String lasting = "";
            for (JsonElement file : new TreeMap<>(files).values()) {
               JsonObject chapter = file.getAsJsonObject();
               for (JsonElement one : chapter.getAsJsonArray("steps")) {
                  JsonObject o = one.getAsJsonObject();
                  read.add(new Step(GsonHelper.getAsString(chapter, "chapter"), GsonHelper.getAsString(chapter, "name"), GsonHelper.getAsString(o, "id"), GsonHelper.getAsString(o, "goal"), lasting,
                     GsonHelper.getAsString(o, "where"), GsonHelper.getAsInt(o, "xp"), GsonHelper.getAsString(o, "journal")));
                  lasting = GsonHelper.getAsString(o, "long", lasting); // holds from the next step on
               }
            }
            road = List.copyOf(read);
         }
      });
   }

   private static int index(String id) {
      for (int i = 0; i < road.size(); i++) {
         if (road.get(i).id.equals(id)) {
            return i;
         }
      }
      return -1;
   }

   /** The step the hunter is at; empty before the story and after its last step so far. */
   public static String now(ServerPlayer hunter) {
      return Story.of(hunter).get("step");
   }

   public static void begin(ServerPlayer hunter) {
      if (now(hunter).isEmpty() && !road.isEmpty()) {
         go(hunter, 0);
      }
   }

   private static void go(ServerPlayer hunter, int i) {
      Story story = Story.of(hunter);
      Ease.forget(hunter);
      story.set("step", i < road.size() ? road.get(i).id : "end");

      if (i < road.size()) {
         story.set("where", road.get(i).where);
      }
      send(hunter, true);
   }

   /** This step is done: its XP, its entry, and on to the next. Anything but the step the hunter is at does nothing, so nothing is paid twice. */
   public static boolean done(ServerPlayer hunter, String id) {
      int i = index(id);
      if (i < 0 || !now(hunter).equals(id)) {
         return false;
      }
      if (road.get(i).xp > 0) {
         Sys.addXp(hunter, road.get(i).xp, false);
      }
      go(hunter, i + 1);
      return true;
   }

   /** Whether this step lies behind the hunter. */
   public static boolean past(ServerPlayer hunter, String id) {
      String now = now(hunter);
      return index(id) >= 0 && (now.equals("end") || index(now) > index(id));
   }

   /** For building: to this step, without what lies between. */
   public static boolean jump(ServerPlayer hunter, String id) {
      if (index(id) >= 0) {
         go(hunter, index(id));
      }
      return index(id) >= 0;
   }

   static Goal state(ServerPlayer hunter, boolean fresh) {
      String id = now(hunter);
      int i = id.equals("end") ? road.size() : index(id);
      if (i < 0) {
         return new Goal("", "", "", List.of(), false);
      }
      Step step = road.get(Math.min(i, road.size() - 1));
      return new Goal(step.chapter + ": " + step.name, i < road.size() ? step.goal : "", step.lasting, road.subList(0, i).stream().map(Step::journal).toList(), fresh);
   }

   static void send(ServerPlayer hunter, boolean fresh) {
      PacketDistributor.sendToPlayer(hunter, state(hunter, fresh));
      Who.send(hunter);
   }

   public static void fell(ServerPlayer hunter, int ticks) {
      Ease.fell(hunter);
      PacketDistributor.sendToPlayer(hunter, new Fell(ticks));
   }

   public static void card(ServerPlayer hunter, String small, String large) {
      PacketDistributor.sendToPlayer(hunter, new Card(small, large));
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         send(hunter, false);
      }
   }

   static List<String> faults() {
      List<String> wrong = new ArrayList<>();
      java.util.Set<String> ids = new java.util.HashSet<>();
      for (Step step : road) {
         if (!ids.add(step.id)) {
            wrong.add(step.id + " is there twice");
         }
         if (step.goal.length() > 48 || step.journal.isBlank() || step.journal.length() > 260) {
            wrong.add(step.id + ": its goal or its entry is too long, or empty");
         }
      }
      wrong.addAll(Who.faults());
      return wrong;
   }
}
