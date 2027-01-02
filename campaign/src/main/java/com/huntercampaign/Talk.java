package com.huntercampaign;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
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
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Talk with answers. Each talk is a file, data/hunter_campaign/talk/NAME.json: nodes with one to three short lines and up to
 * four answers; an answer may need something the story remembers ("if"), make it remember ("set"), lead on ("to") or do
 * something ("do"). Without "to" the talk ends. The server walks through it; the client only shows it.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Talk {
   record Line(String when, String say) {
   }

   record Answer(String when, String say, String to, Map<String, String> set, String act) {
   }

   record Node(String who, List<Line> lines, List<Answer> answers, String act) {
   }

   record Script(String start, Map<String, Node> nodes, Map<String, List<String>> passing) {
   }

   private record Open(Script script, String node, int serial, int speaker, List<Answer> answers) {
   }

   /** Server to client: lines and answers; no lines closes the window. */
   public record Show(int serial, int speaker, String who, List<String> lines, List<String> answers) implements CustomPacketPayload {
      public static final Type<Show> TYPE = new Type<>(Campaign.id("show"));
      static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Show::serial, ByteBufCodecs.INT, Show::speaker, ByteBufCodecs.STRING_UTF8, Show::who,
         ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Show::lines, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Show::answers, Show::new);

      @Override
      public Type<Show> type() {
         return TYPE;
      }
   }

   /** Server to client: a line in passing, shown above the hotbar. */
   public record Passing(String who, String line) implements CustomPacketPayload {
      public static final Type<Passing> TYPE = new Type<>(Campaign.id("passing"));
      static final StreamCodec<RegistryFriendlyByteBuf, Passing> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Passing::who, ByteBufCodecs.STRING_UTF8, Passing::line, Passing::new);

      @Override
      public Type<Passing> type() {
         return TYPE;
      }
   }

   /** Client to server: the answer picked, -1 for going away. */
   public record Pick(int serial, int answer) implements CustomPacketPayload {
      public static final Type<Pick> TYPE = new Type<>(Campaign.id("pick"));
      static final StreamCodec<RegistryFriendlyByteBuf, Pick> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pick::serial, ByteBufCodecs.INT, Pick::answer, Pick::new);

      @Override
      public Type<Pick> type() {
         return TYPE;
      }
   }

   /** Set by the client. */
   public static Consumer<Show> shown = show -> {
   };
   public static Consumer<Passing> passed = line -> {
   };

   static volatile Map<String, Script> scripts = Map.of();
   private static final Map<UUID, Open> OPEN = new HashMap<>();
   private static final Map<String, Integer> SAID = new HashMap<>();
   private static int serials;

   private Talk() {
   }

   static void packets(RegisterPayloadHandlersEvent event) {
      var registrar = event.registrar("1");
      registrar.playToClient(Show.TYPE, Show.CODEC, (payload, context) -> shown.accept(payload));
      registrar.playToClient(Passing.TYPE, Passing.CODEC, (payload, context) -> passed.accept(payload));
      registrar.playToClient(Steps.Goal.TYPE, Steps.Goal.CODEC, (payload, context) -> Steps.goal.accept(payload));
      registrar.playToClient(Who.Known.TYPE, Who.Known.CODEC, (payload, context) -> Who.known.accept(payload));
      registrar.playToClient(Steps.Card.TYPE, Steps.Card.CODEC, (payload, context) -> Steps.card.accept(payload));
      registrar.playToClient(Steps.Fell.TYPE, Steps.Fell.CODEC, (payload, context) -> Steps.fell.accept(payload));
      registrar.playToServer(Pick.TYPE, Pick.CODEC, (payload, context) -> {
         if (context.player() instanceof ServerPlayer hunter) {
            pick(hunter, payload.serial(), payload.answer());
         }
      });
   }

   // ---------------------------------------------------------------- the files

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimpleJsonResourceReloadListener(new Gson(), "talk") {
         @Override
         protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<String, Script> read = new HashMap<>();
            files.forEach((id, file) -> {
               if (id.getNamespace().equals(Campaign.MODID)) {
                  try {
                     read.put(id.getPath(), script(file.getAsJsonObject()));
                  } catch (RuntimeException e) {
                     Campaign.LOG.error("[campaign] the talk {} cannot be read", id, e);
                  }
               }
            });
            scripts = Map.copyOf(read);
         }
      });
   }

   private static Script script(JsonObject file) {
      Map<String, Node> nodes = new LinkedHashMap<>();
      if (file.has("nodes")) {
         file.getAsJsonObject("nodes").entrySet().forEach(e -> nodes.put(e.getKey(), node(e.getValue().getAsJsonObject(), GsonHelper.getAsString(file, "who", ""))));
      }
      Map<String, List<String>> passing = new HashMap<>();
      if (file.has("passing")) {
         file.getAsJsonObject("passing").entrySet().forEach(e -> passing.put(e.getKey(), e.getValue().getAsJsonArray().asList().stream().map(JsonElement::getAsString).toList()));
      }
      return new Script(GsonHelper.getAsString(file, "start", "start"), nodes, passing);
   }

   private static Node node(JsonObject o, String who) {
      List<Line> lines = new ArrayList<>();
      for (JsonElement line : o.getAsJsonArray("say")) {
         lines.add(line.isJsonObject() ? new Line(GsonHelper.getAsString(line.getAsJsonObject(), "if", ""), GsonHelper.getAsString(line.getAsJsonObject(), "say")) : new Line("", line.getAsString()));
      }
      List<Answer> answers = new ArrayList<>();
      for (JsonElement one : GsonHelper.getAsJsonArray(o, "answers", new JsonArray())) {
         JsonObject a = one.getAsJsonObject();
         Map<String, String> set = new HashMap<>();
         if (a.has("set")) {
            a.getAsJsonObject("set").entrySet().forEach(e -> set.put(e.getKey(), e.getValue().getAsString()));
         }
         answers.add(new Answer(GsonHelper.getAsString(a, "if", ""), GsonHelper.getAsString(a, "say"), GsonHelper.getAsString(a, "to", ""), set, GsonHelper.getAsString(a, "do", "")));
      }
      return new Node(GsonHelper.getAsString(o, "who", who), lines, answers, GsonHelper.getAsString(o, "do", ""));
   }

   /** What is wrong with the talks: roads to nowhere, nodes nobody reaches, too much said at once. The test wants none. */
   public static List<String> faults() {
      List<String> wrong = new ArrayList<>();
      scripts.forEach((id, script) -> {
         if (script.nodes.isEmpty() && !script.passing.isEmpty()) {
            return; // only lines in passing, no talk
         }
         Set<String> reached = new HashSet<>();
         List<String> next = new ArrayList<>(List.of(script.start));
         while (!next.isEmpty()) {
            String name = next.removeLast();
            Node node = script.nodes.get(name);
            if (node == null) {
               wrong.add(id + ": there is no node " + name);
            } else if (reached.add(name)) {
               node.answers.stream().map(Answer::to).filter(to -> !to.isEmpty()).forEach(next::add);
               long always = node.lines.stream().filter(line -> line.when.isEmpty()).count();
               if (node.lines.isEmpty() || always > 3) {
                  wrong.add(id + "/" + name + ": " + always + " lines");
               }
               if (node.answers.size() > 6 || !node.answers.isEmpty() && node.answers.stream().noneMatch(a -> a.when.isEmpty())) {
                  wrong.add(id + "/" + name + ": too many answers, or maybe none at all");
               }
               node.lines.stream().filter(line -> line.say.length() > 160).forEach(line -> wrong.add(id + "/" + name + ": a line of " + line.say.length() + " letters"));
               node.answers.stream().filter(a -> a.say.length() > 48).forEach(a -> wrong.add(id + "/" + name + ": an answer of " + a.say.length() + " letters"));
            }
         }
         script.nodes.keySet().stream().filter(name -> !reached.contains(name)).forEach(name -> wrong.add(id + ": nobody reaches " + name));
      });
      return wrong;
   }

   // ---------------------------------------------------------------- talking

   public static boolean open(ServerPlayer hunter, net.minecraft.world.entity.Entity speaker, String id) {
      Script script = scripts.get(id);
      if (script == null) {
         Campaign.LOG.warn("[campaign] there is no talk {}", id);
         return false;
      }
      show(hunter, script, script.start, speaker == null ? -1 : speaker.getId());
      return true;
   }

   private static void show(ServerPlayer hunter, Script script, String name, int speaker) {
      Node node = script.nodes.get(name);
      if (node == null) {
         close(hunter);
         return;
      }
      Story story = Story.of(hunter);
      List<String> lines = node.lines.stream().filter(line -> story.holds(line.when)).map(Line::say).toList();
      List<Answer> answers = node.answers.stream().filter(answer -> story.holds(answer.when)).toList();
      Open open = new Open(script, name, ++serials, speaker, answers);
      OPEN.put(hunter.getUUID(), open);
      act(hunter, node.act);
      PacketDistributor.sendToPlayer(hunter, new Show(open.serial, speaker, node.who, lines, answers.stream().map(Answer::say).toList()));
   }

   public static void pick(ServerPlayer hunter, int serial, int picked) {
      Open open = OPEN.get(hunter.getUUID());
      if (open == null || open.serial != serial) {
         return; // an answer to something no longer on the screen
      }
      if (picked < 0 || picked >= open.answers.size()) {
         OPEN.remove(hunter.getUUID());
         return;
      }
      Answer answer = open.answers.get(picked);
      answer.set.forEach(Story.of(hunter)::set);
      act(hunter, answer.act);
      if (answer.to.isEmpty()) {
         close(hunter);
      } else {
         show(hunter, open.script, answer.to, open.speaker);
      }
   }

   /** What a talk's "do" can ask for beyond the few here: by its beginning ("foes.cold."), given the whole word. */
   public static final Map<String, java.util.function.BiConsumer<ServerPlayer, String>> ACTS = new java.util.concurrent.ConcurrentHashMap<>();

   private static void act(ServerPlayer hunter, String act) {
      if (act.startsWith("done.")) { // "done.post": that step of the story is over
         Steps.done(hunter, act.substring(5));
         return;
      }
      Tess tess = Company.tess(hunter);
      switch (act) {
         case "" -> {
         }
         case "tess.join" -> Company.join(hunter);
         case "tess.wait" -> {
            if (tess != null) {
               Company.waits(hunter, tess, true);
            }
         }
         case "tess.come" -> {
            if (tess != null) {
               Company.waits(hunter, tess, false);
            }
         }
         default -> {
            var more = ACTS.entrySet().stream().filter(e -> act.startsWith(e.getKey())).findFirst().orElse(null);
            if (more != null) {
               more.getValue().accept(hunter, act);
            } else {
               Campaign.LOG.warn("[campaign] a talk wants {}, which nobody knows", act);
            }
         }
      }
   }

   public static boolean talking(ServerPlayer hunter) {
      return OPEN.containsKey(hunter.getUUID());
   }

   /** Where the talk stands, for the test. */
   public static String node(ServerPlayer hunter) {
      return OPEN.containsKey(hunter.getUUID()) ? OPEN.get(hunter.getUUID()).node : "";
   }

   public static int serial(ServerPlayer hunter) {
      return OPEN.containsKey(hunter.getUUID()) ? OPEN.get(hunter.getUUID()).serial : -1;
   }

   public static void close(ServerPlayer hunter) {
      if (OPEN.remove(hunter.getUUID()) != null) {
         PacketDistributor.sendToPlayer(hunter, new Show(0, -1, "", List.of(), List.of()));
      }
   }

   static void forget(UUID hunter) {
      OPEN.remove(hunter);
   }

   public static void passing(ServerPlayer hunter, String who, String id, String occasion) {
      Script script = scripts.get(id);
      List<String> lines = script == null ? List.of() : script.passing.getOrDefault(occasion, List.of());
      if (!lines.isEmpty()) {
         PacketDistributor.sendToPlayer(hunter, new Passing(who, lines.get(SAID.merge(id + occasion, 1, Integer::sum) % lines.size())));
      }
   }
}
