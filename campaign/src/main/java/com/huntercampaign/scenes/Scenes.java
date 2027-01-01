package com.huntercampaign.scenes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What happens when: the stage ({@link Stage}) and the scenes of the chapters. What goes to the hunter's screen stands here. */
public final class Scenes {
   /**
    * Server to client: another goal line than the step's own (or empty), small lines under it with the boxes ticked so far, whether
    * everything else leaves the screen, and whether what plays now can be skipped.
    */
   public record Hud(String aim, List<String> lines, int ticked, boolean bare, boolean skip) implements CustomPacketPayload {
      public static final Hud NONE = new Hud("", List.of(), 0, false, false);
      public static final Type<Hud> TYPE = new Type<>(Campaign.id("scene_hud"));
      static final StreamCodec<RegistryFriendlyByteBuf, Hud> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Hud::aim, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Hud::lines, ByteBufCodecs.VAR_INT,
         Hud::ticked, ByteBufCodecs.BOOL, Hud::bare, ByteBufCodecs.BOOL, Hud::skip, Hud::new);

      @Override
      public Type<Hud> type() {
         return TYPE;
      }
   }

   /** A quiet mark over a place, or over somebody (on, then it goes with them). */
   public record Mark(double x, double y, double z, int on, int kind) {
      public static final int GOAL = 0, SIDE = 1;
      static final StreamCodec<RegistryFriendlyByteBuf, Mark> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Mark::x, ByteBufCodecs.DOUBLE, Mark::y, ByteBufCodecs.DOUBLE, Mark::z, ByteBufCodecs.INT, Mark::on,
         ByteBufCodecs.VAR_INT, Mark::kind, Mark::new);
   }

   /** Server to client: every mark there is now, and a line for each side story under way. */
   public record Way(List<Mark> marks, List<String> sides) implements CustomPacketPayload {
      public static final Type<Way> TYPE = new Type<>(Campaign.id("scene_way"));
      static final StreamCodec<RegistryFriendlyByteBuf, Way> CODEC = StreamCodec.composite(Mark.CODEC.apply(ByteBufCodecs.list()), Way::marks, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Way::sides, Way::new);

      @Override
      public Type<Way> type() {
         return TYPE;
      }
   }

   /** Server to client: the picture goes black in so many ticks, stays so, and comes back. */
   public record Dark(int in, int hold, int out) implements CustomPacketPayload {
      public static final Type<Dark> TYPE = new Type<>(Campaign.id("scene_dark"));
      static final StreamCodec<RegistryFriendlyByteBuf, Dark> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Dark::in, ByteBufCodecs.VAR_INT, Dark::hold, ByteBufCodecs.VAR_INT, Dark::out, Dark::new);

      @Override
      public Type<Dark> type() {
         return TYPE;
      }
   }

   /** Client to server: on with it. */
   public record Skip() implements CustomPacketPayload {
      public static final Type<Skip> TYPE = new Type<>(Campaign.id("scene_skip"));
      static final StreamCodec<RegistryFriendlyByteBuf, Skip> CODEC = StreamCodec.unit(new Skip());

      @Override
      public Type<Skip> type() {
         return TYPE;
      }
   }

   /** Server to client: the System's first window, in the middle of the air. */
   public record Greet() implements CustomPacketPayload {
      public static final Type<Greet> TYPE = new Type<>(Campaign.id("scene_greet"));
      static final StreamCodec<RegistryFriendlyByteBuf, Greet> CODEC = StreamCodec.unit(new Greet());

      @Override
      public Type<Greet> type() {
         return TYPE;
      }
   }

   public static Runnable greet = () -> {
   };
   public static Consumer<Hud> hud = h -> {
   };
   public static Consumer<Way> way = w -> {
   };
   public static Consumer<Dark> dark = d -> {
   };

   private Scenes() {
   }

   public static void init(IEventBus bus) {
      Props.init();
      Chapter1.init();
      Others.init();
      Sides.init();
      bus.addListener((RegisterPayloadHandlersEvent event) -> {
         var registrar = event.registrar("1");
         registrar.playToClient(Hud.TYPE, Hud.CODEC, (payload, context) -> hud.accept(payload));
         registrar.playToClient(Way.TYPE, Way.CODEC, (payload, context) -> way.accept(payload));
         registrar.playToClient(Dark.TYPE, Dark.CODEC, (payload, context) -> dark.accept(payload));
         registrar.playToClient(Greet.TYPE, Greet.CODEC, (payload, context) -> greet.run());
         registrar.playToServer(Skip.TYPE, Skip.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer hunter) {
               Stage.skip(hunter);
            }
         });
      });
      NeoForge.EVENT_BUS.addListener(Scenes::onCommands);
      NeoForge.EVENT_BUS.addListener((EntityMountEvent event) -> {
         if (event.isDismounting() && event.getEntityBeingMounted() instanceof Wagon wagon && wagon.locked && !wagon.isRemoved()) {
            event.setCanceled(true);
         }
      });
   }

   static void greet(ServerPlayer hunter) {
      PacketDistributor.sendToPlayer(hunter, new Greet());
   }

   static void dark(ServerPlayer hunter, int in, int hold, int out) {
      PacketDistributor.sendToPlayer(hunter, new Dark(in, hold, out));
   }

   /** /campaign start: the story from its beginning. /campaign play STEP [MARK]: that step where it begins. /campaign skip. /campaign field: a bare field with every spot, here. */
   private static void onCommands(RegisterCommandsEvent event) {
      var word = StringArgumentType.word();
      event.getDispatcher().register(Commands.literal("campaign").requires(source -> source.hasPermission(2))
         .then(Commands.literal("start").executes(context -> {
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            Chapter1.forget(hunter);
            return Stage.jump(hunter, "cart", "") ? 1 : 0;
         }))
         .then(Commands.literal("skip").executes(context -> {
            Stage.skip(context.getSource().getPlayerOrException());
            return 1;
         }))
         .then(Commands.literal("field").executes(context -> {
            Ground.build(context.getSource().getServer().overworld(), context.getSource().getPlayerOrException().blockPosition());
            return 1;
         }))
         .then(Commands.literal("play").then(Commands.argument("step", word).suggests((c, b) -> SharedSuggestionProvider.suggest(Scene.ALL.keySet(), b))
            .executes(context -> Stage.jump(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "step"), "") ? 1 : 0)
            .then(Commands.argument("mark", word).suggests((c, b) -> {
               Scene scene = Scene.ALL.get(StringArgumentType.getString(c, "step"));
               return SharedSuggestionProvider.suggest(scene == null ? List.<String>of() : scene.marks(), b);
            }).executes(context -> Stage.jump(context.getSource().getPlayerOrException(), StringArgumentType.getString(context, "step"), StringArgumentType.getString(context, "mark")) ? 1 : 0)))));
   }

   static boolean at(ServerPlayer hunter, String step) {
      return Steps.now(hunter).equals(step);
   }
}
