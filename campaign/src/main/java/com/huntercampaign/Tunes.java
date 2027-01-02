package com.huntercampaign;

import com.huntercampaign.people.Folk;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Stage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Which of the campaign's own music fits what the hunter is doing (campaign/music makes it, client/TunesClient plays it): a fight, the
 * scene that plays, the town, the road. Nothing fits: the game's own music has its turn. Bosses are seen by their bar, at the client.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Tunes {
   /** How a step of the story sounds. tense, sad and ending only while a scene of that step plays; the others also on the way there. */
   private static final Map<String, String> STEPS = new HashMap<>();
   private static final Map<UUID, String> SENT = new HashMap<>();
   private static final Map<UUID, Integer> FOUGHT = new HashMap<>();
   /** Called with what the server wants to hear; the client puts itself in here. */
   public static Consumer<String> take = track -> {
   };

   static {
      steps("travel", "cart town c2_plan c2_bar c2_road c2_home line red c4_road c4_clinkers c4_home c5_road c6_inn c6_ray c6_foot c7_pass c7_west c8_home");
      steps("town", "roof home c2_greer trade c4_yard c4_work c4_supper c4_spar c5_day");
      steps("explore", "way pit c2_wat round cellar c4_tips c4_cold c5_camp c5_wall c6_mist c6_town c7_up c8_down c8_5 c8_10 c8_12 c8_15 c8_18 c8_19");
      steps("tense", "tollmen toll post ruddock c2_village c2_cross c2_lodger lamps motley drain c4_pour c4_truth c5_night c5_boss c7_bridge c7_doors c8_20");
      steps("sad", "scales c2_supper c2_choice washing book phial c4_greer c4_choice c5_ivo c5_fire c5_dawn c5_after c6_night c7_throne c7_who");
      steps("ending", "c8_up c8_ring");
   }

   private Tunes() {
   }

   private static void steps(String track, String ids) {
      for (String id : ids.split(" ")) {
         STEPS.put(id, track);
      }
   }

   public record Tune(String track) implements CustomPacketPayload {
      public static final Type<Tune> TYPE = new Type<>(Campaign.id("tune"));
      static final StreamCodec<RegistryFriendlyByteBuf, Tune> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Tune::track, Tune::new);

      @Override
      public Type<Tune> type() {
         return TYPE;
      }
   }

   static void init(IEventBus bus) {
      bus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1").playToClient(Tune.TYPE, Tune.CODEC, (tune, context) -> context.enqueueWork(() -> take.accept(tune.track()))));
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (event.getServer().getTickCount() % 10 != 0) {
         return;
      }
      for (ServerPlayer hunter : event.getServer().getPlayerList().getPlayers()) {
         String track = wanted(hunter);
         if (!track.equals(SENT.put(hunter.getUUID(), track))) {
            PacketDistributor.sendToPlayer(hunter, new Tune(track));
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      SENT.remove(event.getEntity().getUUID());
      FOUGHT.remove(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      SENT.clear();
      FOUGHT.clear();
   }

   /** The track's name, or empty. */
   public static String wanted(ServerPlayer hunter) {
      String step = Steps.now(hunter);
      if (step.isEmpty() || hunter.level().dimension().location().getPath().equals("gates")) { // the gates have sounds of their own
         return "";
      }
      int now = hunter.server.getTickCount();
      if (fought(hunter)) {
         FOUGHT.put(hunter.getUUID(), now);
      }
      if (now - FOUGHT.getOrDefault(hunter.getUUID(), -1000) < 120) {
         return "battle";
      }
      Play plays = Stage.of(hunter);
      String track = STEPS.getOrDefault(plays == null ? step : plays.scene.step, "");
      boolean mood = track.equals("tense") || track.equals("sad") || track.equals("ending");
      if (mood && plays != null) {
         return track;
      }
      if (hunter.level().dimension() == Level.OVERWORLD) {
         Spots.Spot house = Spots.get(hunter.serverLevel(), "town.posthouse.bed");
         if (house != null && house.at().distanceToSqr(hunter.position()) < 70.0 * 70.0) {
            return "town";
         }
      }
      return mood ? "explore" : track;
   }

   /** Somebody of ours means this hunter or who is with them harm, close by. */
   private static boolean fought(ServerPlayer hunter) {
      return !hunter.level().getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(28.0, 14.0, 28.0), one -> {
         LivingEntity at = one.getTarget();
         return one.isAlive() && !one.isNoAi() && at != null && at.isAlive() && (at == hunter || at instanceof Tess || at instanceof Folk) && !(one instanceof Tess) && !(one instanceof Folk) && ours(one);
      }).isEmpty();
   }

   private static boolean ours(Mob one) {
      String from = BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).getNamespace();
      return from.equals(Campaign.MODID) || from.equals("solo_leveling") || from.equals("hollow_crown") || from.equals("hollowcrown");
   }
}
