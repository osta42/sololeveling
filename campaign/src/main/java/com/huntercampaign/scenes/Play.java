package com.huntercampaign.scenes;

import com.huntercampaign.Company;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.sololeveling.Net;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** A scene while it plays for one hunter: where it stands, who is in it, and what a beat can do. */
public final class Play {
   public ServerPlayer hunter;
   public final Scene scene;
   int at;
   /** Ticks since this beat began. */
   public int age;
   boolean begun, skip;
   int broken;
   /** How long the line just said takes to read. */
   int reading, read;
   /** Whoever the hunter last used, until a beat has asked. */
   String used = "";
   /** Somebody's place of waking after a fall; null: the game's own death. */
   Spots.Spot wake;
   public Consumer<Play> woken;
   /** What a beat wants to remember until the scene is over. */
   public final Map<String, Object> notes = new HashMap<>();
   final Map<String, Mob> cast = new LinkedHashMap<>();
   final List<Entity> props = new ArrayList<>();
   /** Done when the scene is over or cut off: what it changed in the world for a while. */
   final List<Runnable> closing = new ArrayList<>();
   Scenes.Hud hud = Scenes.Hud.NONE;
   private Scenes.Hud sent;
   private List<String> way = List.of();
   private List<Scenes.Mark> marked = List.of();
   private List<String> sides = List.of();

   Play(ServerPlayer hunter, Scene scene) {
      this.hunter = hunter;
      this.scene = scene;
   }

   public ServerLevel level() {
      return this.hunter.serverLevel();
   }

   public Story story() {
      return Story.of(this.hunter);
   }

   // ---------------------------------------------------------------- where

   /** The spot of this name. Where nothing of that name has been built, the hunter's own place: a scene goes on all the same. */
   public Spots.Spot spot(String name) {
      Spots.Spot spot = Spots.get(this.level(), name);
      if (spot == null) {
         Stage.missing(name);
         return new Spots.Spot(this.hunter.position(), this.hunter.getYRot());
      }
      return spot;
   }

   public boolean has(String name) {
      return Spots.get(this.level(), name) != null;
   }

   /** Is the hunter there? Heights may differ by six. */
   public boolean at(String spot, double near) {
      Vec3 at = this.spot(spot).at();
      return this.hunter.position().subtract(at).horizontalDistanceSqr() < near * near && Math.abs(this.hunter.getY() - at.y) < 6.0;
   }

   // ---------------------------------------------------------------- who

   /** Somebody of the scene; made where the hunter is if nobody brought them. */
   public Mob actor(String who) {
      Mob one = who.equals("tess") ? Company.join(this.hunter) : this.cast.get(who);
      if (one == null || one.isRemoved()) {
         one = Cast.find(this, who);
      }
      if (one == null) {
         Vec3 at = Company.spot(this.hunter);
         one = Cast.make(this.level(), who, new Spots.Spot(at, this.hunter.getYRot() + 180.0F));
      }
      this.cast.put(who, one);
      return one;
   }

   public boolean in(String who) {
      return this.cast.containsKey(who) && !this.cast.get(who).isRemoved();
   }

   public Entity body(String who) {
      return who.equals("hunter") ? this.hunter : this.actor(who);
   }

   public Mob bring(String who, String spot) {
      return this.bring(who, this.spot(spot));
   }

   public Mob bring(String who, Spots.Spot spot) {
      Mob one = who.equals("tess") ? Company.join(this.hunter) : Cast.find(this, who);
      if (one == null) {
         one = Cast.make(this.level(), who, spot);
      }
      this.cast.put(who, one);
      Cast.place(one, spot);
      return one;
   }

   public void free(String who) {
      Mob one = this.cast.remove(who);
      if (one != null) {
         Cast.free(one, this.hunter);
      }
   }

   public void leave(String who, String spot, double pace) {
      Mob one = this.cast.remove(who);
      if (one != null) {
         Stage.leaves(one, this.spot(spot), pace);
      }
   }

   /** Something that lies or stands here for this scene only. */
   public <T extends Entity> T prop(T one, Vec3 at, float yaw) {
      one.moveTo(at.x, at.y, at.z, yaw, 0.0F);
      this.level().addFreshEntity(one);
      this.props.add(one);
      return one;
   }

   /** The hunter has used this one or this thing since somebody last asked. */
   public boolean used(String what) {
      if (this.used.equals(what)) {
         this.used = "";
         return true;
      }
      return false;
   }

   // ---------------------------------------------------------------- talk

   public void say(String who, String talk, String occasion) {
      String line = Lines.pick(talk, occasion);
      this.reading = 30 + line.length() * 9 / 10;
      if (!line.isEmpty()) {
         PacketDistributor.sendToPlayer(this.hunter, new Talk.Passing(Cast.name(who), line));
      }
      if (this.in(who)) {
         Cast.talks(this.cast.get(who), this.hunter);
      }
   }

   public void open(String who, String talk) {
      if (!Talk.open(this.hunter, who.isEmpty() ? null : this.actor(who), talk)) {
         Stage.missing("talk " + talk);
      }
      if (!who.isEmpty()) {
         Cast.face(this.actor(who), this.hunter);
      }
   }

   public boolean talking() {
      return Talk.talking(this.hunter);
   }

   public void hush() {
      Talk.close(this.hunter);
   }

   // ---------------------------------------------------------------- the hunter's screen

   public void aim(String goal) {
      this.hud = new Scenes.Hud(goal, this.hud.lines(), this.hud.ticked(), this.hud.bare(), this.hud.skip());
   }

   public void list(String... lines) {
      this.hud = new Scenes.Hud(this.hud.aim(), List.of(lines), 0, this.hud.bare(), this.hud.skip());
   }

   /** Ticks or clears a box of the list. True if that was new. */
   public boolean tick(int line, boolean done) {
      int ticked = done ? this.hud.ticked() | 1 << line : this.hud.ticked() & ~(1 << line);
      boolean other = ticked != this.hud.ticked();
      this.hud = new Scenes.Hud(this.hud.aim(), this.hud.lines(), ticked, this.hud.bare(), this.hud.skip());
      return other && done;
   }

   /** Nothing on the screen but the world and what is said. */
   public void bare(boolean bare) {
      this.hud = new Scenes.Hud(this.hud.aim(), this.hud.lines(), this.hud.ticked(), bare, this.hud.skip());
   }

   public boolean bare() {
      return this.hud.bare();
   }

   void skippable(boolean skip) {
      this.hud = new Scenes.Hud(this.hud.aim(), this.hud.lines(), this.hud.ticked(), this.hud.bare(), skip);
   }

   public void way(String... to) {
      this.way = List.of(to);
   }

   /** Sends what has changed. */
   void tell(boolean again) {
      if (again || !this.hud.equals(this.sent)) {
         this.sent = this.hud;
         PacketDistributor.sendToPlayer(this.hunter, this.hud);
      }
      List<Scenes.Mark> marks = new ArrayList<>();
      for (String to : this.way) {
         if (to.startsWith("@")) { // somebody
            Mob one = this.cast.get(to.substring(1));
            if (one != null && !one.isRemoved()) {
               marks.add(new Scenes.Mark(one.getX(), one.getY() + one.getBbHeight() + 0.7, one.getZ(), one.getId(), Scenes.Mark.GOAL));
            }
         } else if (to.startsWith("#")) { // a thing of the scene, by its note
            if (this.notes.get(to.substring(1)) instanceof Thing thing && !thing.isRemoved()) {
               marks.add(new Scenes.Mark(thing.getX(), thing.getY() + 1.4, thing.getZ(), -1, Scenes.Mark.GOAL));
            }
         } else if (this.has(to)) {
            Vec3 at = this.spot(to).at();
            marks.add(new Scenes.Mark(at.x, at.y + 2.4, at.z, -1, Scenes.Mark.GOAL));
         }
      }
      marks.addAll(Sides.marks(this.hunter));
      Sides.MARKS.forEach(more -> marks.addAll(more.apply(this.hunter)));
      List<String> sides = new ArrayList<>(Sides.lines(this.hunter));
      Sides.LINES.forEach(more -> sides.addAll(more.apply(this.hunter)));
      if (again || !marks.equals(this.marked) || !sides.equals(this.sides)) {
         this.marked = marks;
         this.sides = sides;
         PacketDistributor.sendToPlayer(this.hunter, new Scenes.Way(marks, sides));
      }
   }

   // ---------------------------------------------------------------- sounds

   public void bell(float loud) {
      PacketDistributor.sendToPlayer(this.hunter, new Net.Toll(loud, false));
   }

   /** at: a spot, "@somebody", or empty for the hunter's own ears. */
   public void sound(SoundEvent what, String at, float loud, float pitch) {
      Vec3 from = at.isEmpty() ? this.hunter.position() : at.startsWith("@") ? this.actor(at.substring(1)).position() : this.spot(at).at();
      this.level().playSound(null, from.x, from.y, from.z, what, SoundSource.NEUTRAL, loud, pitch);
   }

   public void give(net.minecraft.world.item.ItemStack stack) {
      this.hunter.getInventory().placeItemBackInInventory(stack);
   }
}
