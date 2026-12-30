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
      // 16 to 19 were the shade boxes (cut 2026-12-17).
      /** a = tree kind (PuffishLink.CLASS, WEAPON or OTHER), b = points left to spend: a System level brought a skill tree point. */
      public static final int TREE_POINT = 30;
      /** HUD only: a blow was parried. */
      public static final int PARRY = 20;
      /** HUD only: the enemy was staggered. */
      public static final int STAGGER = 21;
      /** HUD only: a small camera shake; a = strength in tenths. */
      public static final int SHAKE = 26;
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
      /** The Spire is cleared. a = its floors. */
      public static final int SPIRE_DONE = 65;
      /** A camp of the Hollow Crown is secured. a = the camp's index. */
      public static final int CAMP_SECURED = 70;
      /** A realm is sealed to this hunter. a = 0 Nether, 1 End; b = the level needed. */
      public static final int REALM_SEALED = 66;
      /** A step of the guide line opens. a = the step (Guide.Step). */
      public static final int GUIDE_NEW = 90;
      /** A step of the guide line is done and paid. a = the step, b = the XP paid. */
      public static final int GUIDE_DONE = 91;
      /** A graded Silent Gear material was won. a = grade (Rank ordinal), b = the item's registry id. */
      public static final int GRADED_DROP = 92;
      public static final Type<SystemMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "system_message"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SystemMessage> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, SystemMessage::kind, ByteBufCodecs.VAR_INT, SystemMessage::a, ByteBufCodecs.VAR_INT, SystemMessage::b, SystemMessage::new
      );

      @Override
      public Type<SystemMessage> type() {
         return TYPE;
      }
   }

   /**
    * Server to client: open the Spire's floor menu. cleared = the floors the world has cleared; mine = the floors whose
    * first-clear reward this hunter has had (bit n-1 for floor n); mates = the hunter's party in joining order, empty
    * when alone.
    */
   public record SpireMenu(int cleared, long mine, java.util.List<Mate> mates, String chooser, boolean called, int look) implements CustomPacketPayload {
      /** {@code chooser}: who chooses, or empty when this hunter does. {@code called}: another member opened it. {@code look}: the floor picked out, or 0. */
      public SpireMenu {
      }

      public SpireMenu(int cleared, long mine, java.util.List<Mate> mates) {
         this(cleared, mine, mates, "", false, 0);
      }

      public static final int LEADER = 1;
      public static final int ONLINE = 2;
      /** In the hall, near enough the dais to go along. */
      public static final int HALL = 4;
      /** The hunter the menu is for. */
      public static final int SELF = 8;

      public record Mate(java.util.UUID id, String name, int flags) {
         public static final StreamCodec<RegistryFriendlyByteBuf, Mate> STREAM_CODEC = StreamCodec.composite(
            net.minecraft.core.UUIDUtil.STREAM_CODEC, Mate::id, ByteBufCodecs.STRING_UTF8, Mate::name, ByteBufCodecs.VAR_INT, Mate::flags, Mate::new
         );

         public boolean is(int flag) {
            return (this.flags & flag) != 0;
         }
      }

      public static final Type<SpireMenu> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire_menu"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SpireMenu> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, SpireMenu::cleared, ByteBufCodecs.VAR_LONG, SpireMenu::mine,
         Mate.STREAM_CODEC.apply(ByteBufCodecs.list(Party.MAX_SIZE)), SpireMenu::mates, ByteBufCodecs.STRING_UTF8, SpireMenu::chooser,
         ByteBufCodecs.BOOL, SpireMenu::called, ByteBufCodecs.VAR_INT, SpireMenu::look, SpireMenu::new
      );

      /** Whether this hunter has had their own first-clear reward for a floor. */
      public boolean taken(int floor) {
         return floor >= 1 && floor <= 64 && (this.mine & 1L << floor - 1) != 0L;
      }

      @Override
      public Type<SpireMenu> type() {
         return TYPE;
      }
   }

   /** Server to client: the floor the party's chooser has picked out in the open floor menu, or 0 to close it. */
   public record SpireLook(int floor) implements CustomPacketPayload {
      public static final Type<SpireLook> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire_look"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SpireLook> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, SpireLook::floor, SpireLook::new);

      @Override
      public Type<SpireLook> type() {
         return TYPE;
      }
   }

   public static java.util.function.Consumer<SpireLook> clientLook = look -> {
   };

   /**
    * Server to client: a yes or no question from the System (a ready check, a summon), or with kind
    * {@link Party#PROMPT_CLOSE} the end of one. The answer comes back as {@link Actions#PROMPT_ANSWER}.
    */
   public record Prompt(int id, int kind, int purpose, int a, int b, int ticks, String who) implements CustomPacketPayload {
      public static final Type<Prompt> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "prompt"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Prompt> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeVarInt(p.id);
         buf.writeVarInt(p.kind);
         buf.writeVarInt(p.purpose);
         buf.writeInt(p.a);
         buf.writeInt(p.b);
         buf.writeVarInt(p.ticks);
         buf.writeUtf(p.who, 256);
      }, buf -> new Prompt(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readInt(), buf.readInt(), buf.readVarInt(), buf.readUtf(256)));

      @Override
      public Type<Prompt> type() {
         return TYPE;
      }
   }

   /** Server to client: the hunter's party as it stands, and (when asked for) the parties near enough to join. */
   public record PartyState(int id, java.util.List<Member> members, java.util.List<Near> near, int flags) implements CustomPacketPayload {
      /** Member flags. */
      public static final int LEADER = 1;
      public static final int ONLINE = 2;
      public static final int SAME_WORLD = 4;
      public static final int DOWN = 8;
      /** The member's answer in a ready check sits above the other flags: 0 none, then {@link Party#WAITING}, YES, NO. */
      public static final int READY_SHIFT = 4;
      /** Party flags. */
      public static final int ENGAGED = 1;
      public static final int CHECKING = 2;
      /** The list of near parties in this packet is current (it is only sent when the page asks). */
      public static final int WITH_NEAR = 4;

      public record Member(java.util.UUID id, String name, int level, int rank, float health, int flags, int x, int z) {
         public boolean is(int flag) {
            return (this.flags & flag) != 0;
         }

         public int ready() {
            return this.flags >> READY_SHIFT & 3;
         }
      }

      /** A party within joining range: its leader's name, its size, how far, and whether it can be joined now. */
      public record Near(int id, String leader, int size, int blocks, int open) {
      }

      public static final Type<PartyState> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "party"));
      public static final StreamCodec<RegistryFriendlyByteBuf, PartyState> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeVarInt(p.id);
         buf.writeVarInt(p.flags);
         buf.writeVarInt(p.members.size());
         for (Member m : p.members) {
            buf.writeUUID(m.id);
            buf.writeUtf(m.name, 64);
            buf.writeVarInt(m.level);
            buf.writeVarInt(m.rank);
            buf.writeFloat(m.health);
            buf.writeVarInt(m.flags);
            buf.writeInt(m.x);
            buf.writeInt(m.z);
         }
         buf.writeVarInt(p.near.size());
         for (Near n : p.near) {
            buf.writeVarInt(n.id);
            buf.writeUtf(n.leader, 64);
            buf.writeVarInt(n.size);
            buf.writeVarInt(n.blocks);
            buf.writeVarInt(n.open);
         }
      }, buf -> {
         int id = buf.readVarInt();
         int flags = buf.readVarInt();
         java.util.List<Member> members = new java.util.ArrayList<>();
         for (int i = buf.readVarInt(); i > 0; i--) {
            members.add(new Member(buf.readUUID(), buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readVarInt(), buf.readInt(), buf.readInt()));
         }
         java.util.List<Near> near = new java.util.ArrayList<>();
         for (int i = buf.readVarInt(); i > 0; i--) {
            near.add(new Near(buf.readVarInt(), buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
         }
         return new PartyState(id, members, near, flags);
      });

      @Override
      public Type<PartyState> type() {
         return TYPE;
      }
   }

   /**
    * Server to client: the camp map, opened at a secured camp's post ({@link Camps#MAP_TRAVEL}, here = that camp) or on
    * death ({@link Camps#MAP_RESPAWN}, here = -1; x and z are where the hunter fell). Every camp is listed, with
    * {@link Camps}'s F_ flags saying which may be chosen.
    */
   public record CampMap(int mode, int here, int x, int z, java.util.List<Entry> entries) implements CustomPacketPayload {
      public record Entry(int index, String name, int x, int z, int flags) {
         public boolean is(int flag) {
            return (this.flags & flag) != 0;
         }
      }

      public static final Type<CampMap> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "camp_map"));
      public static final StreamCodec<RegistryFriendlyByteBuf, CampMap> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeVarInt(p.mode);
         buf.writeVarInt(p.here);
         buf.writeInt(p.x);
         buf.writeInt(p.z);
         buf.writeVarInt(p.entries.size());
         for (Entry e : p.entries) {
            buf.writeVarInt(e.index);
            buf.writeUtf(e.name, 64);
            buf.writeInt(e.x);
            buf.writeInt(e.z);
            buf.writeVarInt(e.flags);
         }
      }, buf -> {
         int mode = buf.readVarInt();
         int here = buf.readVarInt();
         int x = buf.readInt();
         int z = buf.readInt();
         int size = Math.min(buf.readVarInt(), 256);
         java.util.List<Entry> entries = new java.util.ArrayList<>(size);
         for (int i = 0; i < size; i++) {
            entries.add(new Entry(buf.readVarInt(), buf.readUtf(64), buf.readInt(), buf.readInt(), buf.readVarInt()));
         }
         return new CampMap(mode, here, x, z, entries);
      });

      @Override
      public Type<CampMap> type() {
         return TYPE;
      }
   }

   public static java.util.function.Consumer<CampMap> clientCampMap = map -> {
   };

   /** Server to client: the boss ladder, every installed boss with its base health, weakest first. */
   public record BossList(java.util.List<Bosses.Entry> entries) implements CustomPacketPayload {
      public static final Type<BossList> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "bosses"));
      public static final StreamCodec<RegistryFriendlyByteBuf, BossList> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeVarInt(p.entries.size());
         for (Bosses.Entry entry : p.entries) {
            buf.writeUtf(entry.id(), 128);
            buf.writeVarInt(entry.health());
         }
      }, buf -> {
         int size = Math.min(buf.readVarInt(), 1024);
         java.util.List<Bosses.Entry> entries = new java.util.ArrayList<>(size);
         for (int i = 0; i < size; i++) {
            entries.add(new Bosses.Entry(buf.readUtf(128), buf.readVarInt()));
         }
         return new BossList(entries);
      });

      @Override
      public Type<BossList> type() {
         return TYPE;
      }
   }

   public static java.util.function.Consumer<BossList> clientBosses = list -> {
   };

   /** Set by the client entry point. */
   public static java.util.function.Consumer<Prompt> clientPrompt = prompt -> {
   };
   public static java.util.function.Consumer<PartyState> clientParty = state -> {
   };

   /**
    * Server to client, when something in it has changed: the pets and mounts this hunter's party list shows, their own first
    * ({@link PartyPets}). Apart from {@link PartyState}, so that no pet is ever counted as a member.
    */
   public record PetList(java.util.List<Pet> pets) implements CustomPacketPayload {
      public static final int RIDDEN = 1;
      public static final int DOWN = 2;

      /** owner: the hunter it stands with; health: the share it has left. */
      public record Pet(java.util.UUID owner, net.minecraft.network.chat.Component name, int level, float health, int flags) {
         public boolean is(int flag) {
            return (this.flags & flag) != 0;
         }
      }

      public static final Type<PetList> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "party_pets"));
      public static final StreamCodec<RegistryFriendlyByteBuf, PetList> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeVarInt(p.pets.size());
         for (Pet pet : p.pets) {
            buf.writeUUID(pet.owner);
            net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, pet.name);
            buf.writeVarInt(pet.level);
            buf.writeFloat(pet.health);
            buf.writeVarInt(pet.flags);
         }
      }, buf -> {
         int size = Math.min(buf.readVarInt(), 64);
         java.util.List<Pet> pets = new java.util.ArrayList<>(size);
         for (int i = 0; i < size; i++) {
            pets.add(new Pet(buf.readUUID(), net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readFloat(), buf.readVarInt()));
         }
         return new PetList(pets);
      });

      @Override
      public Type<PetList> type() {
         return TYPE;
      }
   }

   public static java.util.function.Consumer<PetList> clientPets = list -> {
   };

   /** Set by the client entry point: opens the floor menu. */
   public static java.util.function.Consumer<SpireMenu> clientMenu = menu -> {
   };

   /**
    * Server to client: a place worth marking (a raid's entrance). The client writes it into chat as a System line with
    * its coordinates, and with a click that adds it to Xaero's Minimap when that mod is there. rank: Rank ordinal.
    */
   public record Mark(String id, String dimension, int x, int y, int z, int rank) implements CustomPacketPayload {
      public static final Type<Mark> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "mark"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Mark> STREAM_CODEC = StreamCodec.of((buf, m) -> {
         buf.writeUtf(m.id, 256);
         buf.writeUtf(m.dimension, 256);
         buf.writeInt(m.x);
         buf.writeInt(m.y);
         buf.writeInt(m.z);
         buf.writeVarInt(m.rank);
      }, buf -> new Mark(buf.readUtf(256), buf.readUtf(256), buf.readInt(), buf.readInt(), buf.readInt(), buf.readVarInt()));

      @Override
      public Type<Mark> type() {
         return TYPE;
      }
   }

   /**
    * A hit a hunter (or their party) landed, for the damage numbers: the target's entity id, the damage, the kind
    * ({@link #NORMAL}, {@link #CRIT}, {@link #SKILL}, {@link #STAGGERED}, plus {@link #PARTY} when it was a party
    * member's), and the skill's colour for skill hits.
    */
   public record Hit(int entity, float amount, int kind, int color) implements CustomPacketPayload {
      public static final int NORMAL = 0;
      public static final int CRIT = 1;
      public static final int SKILL = 2;
      public static final int STAGGERED = 3;
      public static final int PARTY = 8;
      public static final Type<Hit> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "hit"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Hit> STREAM_CODEC = StreamCodec.of((buf, h) -> {
         buf.writeVarInt(h.entity);
         buf.writeFloat(h.amount);
         buf.writeByte(h.kind);
         buf.writeInt(h.color);
      }, buf -> new Hit(buf.readVarInt(), buf.readFloat(), buf.readByte(), buf.readInt()));

      @Override
      public Type<Hit> type() {
         return TYPE;
      }
   }

   /**
    * Server to client, four times a second while there is anything to show: the party members this hunter may see now, and
    * the pings. What is not in the list is gone. Names, levels and ranks come with {@link PartyState}.
    */
   public record Marks(java.util.List<Friend> friends, java.util.List<Ping> pings) implements CustomPacketPayload {
      /** A member in the same world and run, within {@link PartyMarks#RANGE}: their feet, their bars, their class; down: they fell here. */
      public record Friend(java.util.UUID id, double x, double y, double z, float health, float maxHealth, float mana, float maxMana, int job, boolean down) {
      }

      /** kind: {@link PartyMarks#HERE}, DANGER or LOOK; entity: what it hangs on, or -1; left: ticks it still has. */
      public record Ping(int id, java.util.UUID owner, String name, int kind, int entity, double x, double y, double z, int left) {
      }

      public static final Type<Marks> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "marks"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Marks> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeVarInt(p.friends.size());
         for (Friend f : p.friends) {
            buf.writeUUID(f.id);
            buf.writeDouble(f.x);
            buf.writeDouble(f.y);
            buf.writeDouble(f.z);
            buf.writeFloat(f.health);
            buf.writeFloat(f.maxHealth);
            buf.writeFloat(f.mana);
            buf.writeFloat(f.maxMana);
            buf.writeVarInt(f.job);
            buf.writeBoolean(f.down);
         }
         buf.writeVarInt(p.pings.size());
         for (Ping m : p.pings) {
            buf.writeVarInt(m.id);
            buf.writeUUID(m.owner);
            buf.writeUtf(m.name, 64);
            buf.writeVarInt(m.kind);
            buf.writeInt(m.entity);
            buf.writeDouble(m.x);
            buf.writeDouble(m.y);
            buf.writeDouble(m.z);
            buf.writeVarInt(m.left);
         }
      }, buf -> {
         java.util.List<Friend> friends = new java.util.ArrayList<>();
         for (int i = buf.readVarInt(); i > 0; i--) {
            friends.add(new Friend(buf.readUUID(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
               buf.readVarInt(), buf.readBoolean()));
         }
         java.util.List<Ping> pings = new java.util.ArrayList<>();
         for (int i = buf.readVarInt(); i > 0; i--) {
            pings.add(new Ping(buf.readVarInt(), buf.readUUID(), buf.readUtf(64), buf.readVarInt(), buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt()));
         }
         return new Marks(friends, pings);
      });

      @Override
      public Type<Marks> type() {
         return TYPE;
      }
   }

   /** Set by the client entry point. */
   public static java.util.function.Consumer<Marks> clientMarks = marks -> {
   };

   /** Set by the client entry point: shows a {@link Hit}'s damage number. */
   public static java.util.function.Consumer<Hit> clientHit = hit -> {
   };

   /** Set by the client entry point: writes a {@link Mark} into chat. */
   public static java.util.function.Consumer<Mark> clientMark = mark -> {
   };

   /** Set by the client entry point; a dedicated server never receives the packet. */
   public static java.util.function.Consumer<SystemMessage> client = message -> {
   };

   /** Server to client: the lift has set off for a floor and will take this many ticks, 0 when it is over; y is the car's floor. */
   /** The lift: phase 0 stands open, 1 shuts, 2 rides down, 3 rides up, 4 opens; {@code ticks} is how long that takes, {@code depth} the world's last cleared floor. */
   public record LiftRide(int phase, int floor, int ticks, int depth, net.minecraft.core.BlockPos car) implements CustomPacketPayload {
      public static final Type<LiftRide> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "lift_ride"));
      public static final StreamCodec<RegistryFriendlyByteBuf, LiftRide> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, LiftRide::phase, ByteBufCodecs.VAR_INT, LiftRide::floor, ByteBufCodecs.VAR_INT, LiftRide::ticks, ByteBufCodecs.VAR_INT, LiftRide::depth,
         net.minecraft.core.BlockPos.STREAM_CODEC, LiftRide::car, LiftRide::new
      );

      @Override
      public Type<LiftRide> type() {
         return TYPE;
      }
   }

   /** Set by the client entry point. */
   public static java.util.function.Consumer<LiftRide> clientLift = ride -> {
   };

   /** Server to client: the king's bell strikes once; how loud (1 beside it), and whether it is heard from below. */
   public record Toll(float loud, boolean below) implements CustomPacketPayload {
      public static final Type<Toll> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "toll"));
      public static final StreamCodec<RegistryFriendlyByteBuf, Toll> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Toll::loud, ByteBufCodecs.BOOL, Toll::below, Toll::new);

      @Override
      public Type<Toll> type() {
         return TYPE;
      }
   }

   /** Set by the client entry point. */
   public static java.util.function.Consumer<Toll> clientToll = toll -> {
   };

   /** Server to client: what each spell of the spell mods costs in mana, before the hunter's own discounts. */
   public record SpellCosts(java.util.Map<String, Integer> costs) implements CustomPacketPayload {
      public static final Type<SpellCosts> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spell_costs"));
      public static final StreamCodec<RegistryFriendlyByteBuf, SpellCosts> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.map(java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT), SpellCosts::costs, SpellCosts::new
      );

      @Override
      public Type<SpellCosts> type() {
         return TYPE;
      }
   }

/** Server to client: a piece of the story opens on this hunter's screen, by its number ({@link Lore#number}). */
public record LorePage(int piece) implements CustomPacketPayload {
   public static final Type<LorePage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "lore_page"));
   public static final StreamCodec<RegistryFriendlyByteBuf, LorePage> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, LorePage::piece, LorePage::new);

   @Override
   public Type<LorePage> type() {
      return TYPE;
   }
}

/** Server to client: a piece is new in this hunter's Records, which now hold {@code have} of {@code all}. */
public record LoreNote(int piece, int have, int all) implements CustomPacketPayload {
   public static final Type<LoreNote> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "lore_note"));
   public static final StreamCodec<RegistryFriendlyByteBuf, LoreNote> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, LoreNote::piece,
      ByteBufCodecs.VAR_INT, LoreNote::have, ByteBufCodecs.VAR_INT, LoreNote::all, LoreNote::new);

   @Override
   public Type<LoreNote> type() {
      return TYPE;
   }
}

/** Server to client: {@code who} of the party holds up a page; {@code far}: from somewhere this hunter has not been. */
public record LoreHeld(String who, int piece, boolean far) implements CustomPacketPayload {
   public static final Type<LoreHeld> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "lore_held"));
   public static final StreamCodec<RegistryFriendlyByteBuf, LoreHeld> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), LoreHeld::who,
      ByteBufCodecs.VAR_INT, LoreHeld::piece, ByteBufCodecs.BOOL, LoreHeld::far, LoreHeld::new);

   @Override
   public Type<LoreHeld> type() {
      return TYPE;
   }
}

/** Server to client: the porter's hint ({@code answer} false) or answer to a question, only ever sent to a hunter who may see it. */
public record LoreLetter(int question, boolean answer, String text) implements CustomPacketPayload {
   public static final Type<LoreLetter> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "lore_letter"));
   public static final StreamCodec<RegistryFriendlyByteBuf, LoreLetter> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, LoreLetter::question,
      ByteBufCodecs.BOOL, LoreLetter::answer, ByteBufCodecs.stringUtf8(2048), LoreLetter::text, LoreLetter::new);

   @Override
   public Type<LoreLetter> type() {
      return TYPE;
   }
}

/** Set by the client entry point: what there is to read. */
public static java.util.function.Consumer<LorePage> clientLorePage = page -> {
};
public static java.util.function.Consumer<LoreNote> clientLoreNote = note -> {
};
public static java.util.function.Consumer<LoreHeld> clientLoreHeld = held -> {
};
public static java.util.function.Consumer<LoreLetter> clientLoreLetter = letter -> {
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
      registrar.playToClient(SpireMenu.TYPE, SpireMenu.STREAM_CODEC, (payload, context) -> clientMenu.accept(payload));
      registrar.playToClient(SpireLook.TYPE, SpireLook.STREAM_CODEC, (payload, context) -> clientLook.accept(payload));
      registrar.playToClient(Prompt.TYPE, Prompt.STREAM_CODEC, (payload, context) -> clientPrompt.accept(payload));
      registrar.playToClient(PartyState.TYPE, PartyState.STREAM_CODEC, (payload, context) -> clientParty.accept(payload));
      registrar.playToClient(PetList.TYPE, PetList.STREAM_CODEC, (payload, context) -> clientPets.accept(payload));
      registrar.playToClient(CampMap.TYPE, CampMap.STREAM_CODEC, (payload, context) -> clientCampMap.accept(payload));
      registrar.playToClient(BossList.TYPE, BossList.STREAM_CODEC, (payload, context) -> clientBosses.accept(payload));
      registrar.playToClient(Mark.TYPE, Mark.STREAM_CODEC, (payload, context) -> clientMark.accept(payload));
      registrar.playToClient(Marks.TYPE, Marks.STREAM_CODEC, (payload, context) -> clientMarks.accept(payload));
      registrar.playToClient(Hit.TYPE, Hit.STREAM_CODEC, (payload, context) -> clientHit.accept(payload));
      registrar.playToClient(LiftRide.TYPE, LiftRide.STREAM_CODEC, (payload, context) -> clientLift.accept(payload));
      registrar.playToClient(Toll.TYPE, Toll.STREAM_CODEC, (payload, context) -> clientToll.accept(payload));
      registrar.playToClient(LorePage.TYPE, LorePage.STREAM_CODEC, (payload, context) -> clientLorePage.accept(payload));
      registrar.playToClient(LoreNote.TYPE, LoreNote.STREAM_CODEC, (payload, context) -> clientLoreNote.accept(payload));
      registrar.playToClient(LoreHeld.TYPE, LoreHeld.STREAM_CODEC, (payload, context) -> clientLoreHeld.accept(payload));
      registrar.playToClient(LoreLetter.TYPE, LoreLetter.STREAM_CODEC, (payload, context) -> clientLoreLetter.accept(payload));
      registrar.playToClient(SpellCosts.TYPE, SpellCosts.STREAM_CODEC, (payload, context) -> Spells.costTable(payload.costs()));
   }
}
