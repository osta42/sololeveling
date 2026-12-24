package com.hollowcrown;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
/**
 * The two foot camps of camp-foot-b (frost-foot, ember-foot) without the game: reach, ways in, guard places, floating blocks,
 * what rails, lanterns and ladders hold on to, banner places, and a plan of heights. Started by hollowcrown/tools/foot-check.sh.
 */
public final class FootCheck{
 static Map<Long,BlockState> B; 
 static BlockState at(int x,int y,int z){BlockState s=B.get(BlockPos.asLong(x,y,z)); return s!=null?s:y<=Terrain.height(x,z)?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState();}
 static double top(BlockState s){var v=s.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);return v.isEmpty()?0:v.max(Direction.Axis.Y);}
 static boolean pass(int x,int y,int z){return top(at(x,y,z))==0;}
 /** feet cell y passable-ish, head free, something under */
 static boolean stand(int x,int y,int z){double t=top(at(x,y,z)); return t<=0.5&&pass(x,y+1,z)&&(t>0||top(at(x,y-1,z))>=0.8&&top(at(x,y-1,z))<=1);}
 public static void main(String[] a){
  net.neoforged.fml.loading.LoadingModList.of(List.of(),List.of(),List.of(),List.of(),Map.of());
  net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();
  for(String name:List.of("frost-foot","ember-foot")){
   Camps.Camp c=Camps.ALL.stream().filter(k->k.name().equals(name)).findFirst().get();
   OuterCamp o=OuterCamp.of(c); CampBuild.Plan p=o.build(); B=p.blocks();
   System.out.println("== "+name+" mirror "+o.mirror+" rot "+o.rotation+" blocks "+B.size());
   Map<BlockPos,int[]> uv=new HashMap<>(); for(int u=-34;u<=34;u++)for(int v=-34;v<=34;v++){BlockPos q=o.at(u,0,v);uv.put(new BlockPos(q.getX(),0,q.getZ()),new int[]{u,v});}
   // reach
   int far=0;for(long k:B.keySet()){int x=BlockPos.getX(k)-c.x(),z=BlockPos.getZ(k)-c.z();if(Math.abs(x)>23||Math.abs(z)>23)far++;} System.out.println("past reach: "+far);
   // walk from outside
   Set<BlockPos> seen=new HashSet<>();ArrayDeque<BlockPos> q=new ArrayDeque<>();
   for(int i=0;i<360;i+=2){int x=c.x()+(int)(30*Math.cos(Math.toRadians(i))),z=c.z()+(int)(30*Math.sin(Math.toRadians(i)));BlockPos s=new BlockPos(x,Terrain.height(x,z)+1,z);if(seen.add(s))q.add(s);}
   while(!q.isEmpty()){BlockPos s=q.poll();
     boolean lad=at(s.getX(),s.getY(),s.getZ()).getBlock() instanceof LadderBlock;
     List<BlockPos> next=new ArrayList<>(); for(Direction d:Direction.Plane.HORIZONTAL)for(int dy=1;dy>=-3;dy--){BlockPos n=s.relative(d).above(dy);
       if(Math.abs(n.getX()-c.x())>33||Math.abs(n.getZ()-c.z())>33)break; if(!pass(n.getX(),n.getY()+1,n.getZ()))break; if(dy==1&&!pass(s.getX(),s.getY()+2,s.getZ()))continue; if(stand(n.getX(),n.getY(),n.getZ())||at(n.getX(),n.getY(),n.getZ()).getBlock() instanceof LadderBlock){next.add(n);break;} if(top(at(n.getX(),n.getY(),n.getZ()))>0)break;}
     if(lad||at(s.getX(),s.getY()+1,s.getZ()).getBlock() instanceof LadderBlock)next.add(s.above()); 
     for(BlockPos n:next)if(seen.add(n))q.add(n);}
   // ways in: distinct arcs at r 12 and 17 and 21 where walkable
   for(int r:new int[]{14,18,22}){StringBuilder sb=new StringBuilder();for(int i=0;i<72;i++){double an=Math.toRadians(i*5-90);BlockPos w=o.at((int)Math.round(r*Math.cos(an)),0,(int)Math.round(r*Math.sin(an)));boolean ok=false;for(int dy=-2;dy<=3;dy++)ok|=seen.contains(w.above(dy));sb.append(ok?'.':'#');}System.out.println("ring "+r+" (from back, turning right, 5 deg): "+sb);}
   int i=0;for(double[] g:o.spots()){int x=(int)Math.floor(g[0]),z=(int)Math.floor(g[1]);int y=c.y()+8;int[] w=uv.get(new BlockPos(x,0,z));String bad="";
     int lie=Terrain.height(x,z);for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){int gy=Terrain.height(x+dx,z+dz);for(int dy=2;dy<=4;dy++)if(top(at(x+dx,lie+dy,z+dz))>0)bad+=" block "+(dx)+","+dy+","+dz+" "+at(x+dx,lie+dy,z+dz).getBlock().getDescriptionId();if(top(at(x+dx,lie+1,z+dz))>0&&gy<=lie)bad+=" low "+dx+","+dz+" "+at(x+dx,lie+1,z+dz).getBlock().getDescriptionId();}
     boolean reach=seen.contains(new BlockPos(x,lie+1,z));if(lie>c.y()+1)bad+=" HIGH";
     System.out.println("guard "+i+++" "+w[0]+","+w[1]+(reach?"":" NOT REACHED")+bad);}
   // floating
   Set<Long> done=new HashSet<>();for(Map.Entry<Long,BlockState> e:B.entrySet()){if(e.getValue().isAir()||done.contains(e.getKey()))continue;boolean ground=false;ArrayDeque<Long> st=new ArrayDeque<>(List.of(e.getKey()));done.add(e.getKey());List<Long> part=new ArrayList<>();
     while(!st.isEmpty()){long k=st.poll();part.add(k);BlockPos s=BlockPos.of(k);for(Direction d:Direction.values()){BlockPos n=s.relative(d);BlockState b=B.get(n.asLong());if(b==null){if(n.getY()<=Terrain.height(n.getX(),n.getZ()))ground=true;}else if(!b.isAir()&&done.add(n.asLong()))st.add(n.asLong());}}
     if(!ground){BlockPos s=BlockPos.of(part.get(0));int[] w=uv.get(new BlockPos(s.getX(),0,s.getZ()));System.out.println("FLOAT "+part.size()+" at u,v "+w[0]+","+w[1]+" dy "+(s.getY()-c.y())+" "+e.getValue());}}
   // support for things that need it, and floating falling blocks
   Map<String,Integer> weak=new TreeMap<>();for(Map.Entry<Long,BlockState> e:B.entrySet()){BlockPos s=BlockPos.of(e.getKey());BlockState b=e.getValue();int[] w=uv.get(new BlockPos(s.getX(),0,s.getZ()));BlockState dn=at(s.getX(),s.getY()-1,s.getZ());String t=null;
     if(b.getBlock() instanceof FallingBlock&&dn.isAir())t="falls";
     if((b.getBlock() instanceof BaseRailBlock||b.getBlock() instanceof CarpetBlock||b.getBlock() instanceof CandleBlock||b.getBlock() instanceof SnowLayerBlock)&&top(dn)<1)t="no floor";
     if(b.getBlock() instanceof LanternBlock&&b.getValue(LanternBlock.HANGING)&&at(s.getX(),s.getY()+1,s.getZ()).isAir())t="hangs from air";
     if(b.getBlock() instanceof LadderBlock){BlockPos k=s.relative(b.getValue(LadderBlock.FACING).getOpposite());if(!at(k.getX(),k.getY(),k.getZ()).isFaceSturdy(EmptyBlockGetter.INSTANCE,BlockPos.ZERO,b.getValue(LadderBlock.FACING)))t="ladder without wall";}
     if(t!=null)System.out.println(t+": "+b.getBlock().getDescriptionId()+" "+w[0]+","+w[1]+" dy "+(s.getY()-c.y()));}
   Direction f=p.rotation().rotate(Direction.SOUTH);
   for(BlockPos s:p.wallBanners())System.out.println("wall banner free "+at(s.getX(),s.getY(),s.getZ()).isAir()+" below free "+at(s.getX(),s.getY()-1,s.getZ()).isAir()+" behind "+at(s.relative(f.getOpposite()).getX(),s.getY(),s.relative(f.getOpposite()).getZ()));
   for(BlockPos s:p.poleBanners())System.out.println("pole banner free "+at(s.getX(),s.getY(),s.getZ()).isAir()+" on "+at(s.getX(),s.getY()-1,s.getZ()).getBlock());
   for(BlockPos s:p.stakes())System.out.println("stake free "+at(s.getX(),s.getY(),s.getZ()).isAir()+" on "+at(s.getX(),s.getY()-1,s.getZ()).getBlock());
   // plan: collision over the ground: height map with letters; walkable '.', unreachable space ' '
   for(int v=-23;v<=23;v++){StringBuilder sb=new StringBuilder(String.format("%4d ",v));for(int u=-23;u<=23;u++){BlockPos w=o.at(u,0,v);int l=Terrain.height(w.getX(),w.getZ());int h=0;for(int dy=16;dy>0;dy--)if(top(at(w.getX(),l+dy,w.getZ()))>0){h=dy;break;}boolean walk=false;for(int dy=-1;dy<=4;dy++)walk|=seen.contains(new BlockPos(w.getX(),l+dy,w.getZ()));sb.append(u==0&&v==0?'W':h==0?(walk?'.':'x'):walk&&h>3?'o':h>9?(char)('A'+h-10):(char)('0'+h));}System.out.println(sb);}
  }}}
