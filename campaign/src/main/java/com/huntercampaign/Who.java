package com.huntercampaign;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Who is who, for the journal (data/hunter_campaign/who): one or two plain sentences on everybody the hunter has met. A page holds
 * from the step behind which it stands, until the next page of the same person does; who has no page yet is not shown, so nobody
 * and nothing is told early. "if" may ask the story for more.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Who {
   private record Page(String after, String holds, String text) {
   }

   private record One(String name, List<Page> pages) {
   }

   /** Server to client: name and text, by turns, in the order one has met them. */
   public record Known(List<String> people) implements CustomPacketPayload {
      public static final Type<Known> TYPE = new Type<>(Campaign.id("known"));
      static final StreamCodec<RegistryFriendlyByteBuf, Known> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Known::people, Known::new);

      @Override
      public Type<Known> type() {
         return TYPE;
      }
   }

   public static Consumer<Known> known = k -> {
   };
   private static volatile List<One> all = List.of();

   private Who() {
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimpleJsonResourceReloadListener(new Gson(), "who") {
         @Override
         protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            List<One> read = new ArrayList<>();
            for (JsonElement file : new TreeMap<>(files).values()) {
               for (JsonElement one : file.getAsJsonObject().getAsJsonArray("people")) {
                  List<Page> pages = new ArrayList<>();
                  for (JsonElement page : one.getAsJsonObject().getAsJsonArray("pages")) {
                     JsonObject o = page.getAsJsonObject();
                     pages.add(new Page(GsonHelper.getAsString(o, "after"), GsonHelper.getAsString(o, "if", ""), GsonHelper.getAsString(o, "text")));
                  }
                  read.add(new One(GsonHelper.getAsString(one.getAsJsonObject(), "name"), List.copyOf(pages)));
               }
            }
            all = List.copyOf(read);
         }
      });
   }

   public static List<String> of(ServerPlayer hunter) {
      List<String> people = new ArrayList<>();
      Story story = Story.of(hunter);
      for (One one : all) {
         String text = "";
         for (Page page : one.pages) {
            if (Steps.past(hunter, page.after) && story.holds(page.holds)) {
               text = page.text;
            }
         }
         if (!text.isEmpty()) {
            people.add(one.name);
            people.add(text);
         }
      }
      return people;
   }

   static void send(ServerPlayer hunter) {
      PacketDistributor.sendToPlayer(hunter, new Known(of(hunter)));
   }

   /** Pages behind a step that is not there, out of order, or too long. */
   static List<String> faults() {
      List<String> wrong = new ArrayList<>();
      List<String> steps = Steps.road.stream().map(Steps.Step::id).toList();
      for (One one : all) {
         int last = -1;
         for (Page page : one.pages) {
            int at = steps.indexOf(page.after);
            if (at < 0 || at < last || page.text.isBlank() || page.text.length() > 200) {
               wrong.add(one.name + " after " + page.after);
            }
            last = at;
         }
      }
      return wrong;
   }
}
