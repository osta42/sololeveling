package com.hollowcrown;
import java.util.*; import net.minecraft.core.*; import net.minecraft.world.level.EmptyBlockGetter; import net.minecraft.world.level.block.*; import net.minecraft.world.level.block.state.BlockState;
/** Outer camps without the game: guard places (3x3 open, 4 high), ways in, floating blocks, fences, banners. args: camp names; then prints a view list to args "views=<file>". */
public class RuinCheck {
 static Map<Long,BlockState> B; static Camps.Camp C;
 static boolean solid(int x,int y,int z){ BlockState s=B.get(BlockPos.asLong(x,y,z)); if(s==null) return y<=Terrain.height(x,z); return !s.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO).isEmpty() && !(s.getBlock() instanceof CarpetBlock) && !(s.getBlock() instanceof SnowLayerBlock && s.getValue(SnowLayerBlock.LAYERS)<5); }
 static boolean stand(int x,int y,int z,int h){ if(!solid(x,y-1,z)) return false; for(int k=0;k<h;k++) if(solid(x,y+k,z)) return false; return true; }
 public static void main(String[] a) throws Exception { java.io.PrintStream out=System.out;
  net.neoforged.fml.loading.LoadingModList.of(List.of(),List.of(),List.of(),List.of(),Map.of()); net.minecraft.SharedConstants.tryDetectVersion(); net.minecraft.server.Bootstrap.bootStrap();
  StringBuilder views=new StringBuilder(); String vf=null; List<String> names=new ArrayList<>(); for(String s:a) if(s.startsWith("views=")) vf=s.substring(6); else names.add(s);
  for(Camps.Camp c:Camps.ALL){ if(!names.contains(c.name())) continue; C=c; long t0=System.nanoTime(); CampBuild.Plan p=CampBuild.plan(c); B=p.blocks(); OuterCamp o=OuterCamp.of(c); o.draw(); out.printf("== %s: %d blocks%n",c.name(),B.size());
   double[][] sp=o.spots(); int bad=0;
   for(int i=0;i<sp.length;i++){ int x=(int)Math.floor(sp[i][0]),z=(int)Math.floor(sp[i][1]); int hi=-99; StringBuilder why=new StringBuilder(); int y=c.y()+30; while(y>c.y()-6&&!solid(x,y-1,z)) y--; if(y>c.y()+3) why.append(" high "+(y-c.y()));
    for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){ for(int k=(dx==0&&dz==0?0:0);k<4;k++) if(solid(x+dx,y+k,z+dz)) why.append(String.format(" [%d,%d +%d %s]",dx,dz,k,B.get(BlockPos.asLong(x+dx,y+k,z+dz)))); }
    if(why.length()>0){bad++; out.println(" guard "+i+":"+why);} }
   out.println(" guards "+sp.length+", bad "+bad);
   // ways in: walk (2 high, step 1) from the hearth's front out to r 22; the ring there split in openings
   Set<Long> seen=new HashSet<>(); ArrayDeque<int[]> q=new ArrayDeque<>(); int[] s0={(int)Math.floor(sp[0][0]),0,(int)Math.floor(sp[0][1])}; int y0=c.y()+4; while(!solid(s0[0],y0-1,s0[2])) y0--; q.add(new int[]{s0[0],y0,s0[2]}); seen.add(BlockPos.asLong(s0[0],y0,s0[2])); int maxY=0; int R=21; TreeSet<Integer> ang=new TreeSet<>();
   while(!q.isEmpty()){ int[] w=q.poll(); maxY=Math.max(maxY,w[1]-c.y()); for(Direction d:Direction.Plane.HORIZONTAL){ int x=w[0]+d.getStepX(),z=w[2]+d.getStepZ(); double r=Math.hypot(x-c.x(),z-c.z()); if(r>R+1) continue; for(int y=w[1]+1;y>=w[1]-3;y--) if(stand(x,y,z,2)){ if(y>w[1]&&solid(w[0],w[1]+2,w[2])) break; if(seen.add(BlockPos.asLong(x,y,z))) q.add(new int[]{x,y,z}); break; } } }
   // openings: angles at r 12..17 all walkable at ground level
   StringBuilder ring=new StringBuilder(); for(int g=0;g<72;g++){ boolean ok=true; for(double r=9;r<=18;r+=0.5){ int[] uv={(int)Math.round(Math.sin(g*Math.PI/36)*r),(int)Math.round(Math.cos(g*Math.PI/36)*r)}; BlockPos b=o.at(uv[0],0,uv[1]); boolean any=false; for(int y=-1;y<=2;y++) any|=seen.contains(BlockPos.asLong(b.getX(),c.y()+1+y,b.getZ())); ok&=any; } ring.append(ok?'O':'.'); }
   out.println(" open straight lines out (front first, towards +u): "+ring+"  highest reached on foot +"+maxY);
   // floating: 6-neighbour flood from blocks touching the land
   Set<Long> held=new HashSet<>(); ArrayDeque<BlockPos> f=new ArrayDeque<>(); List<BlockPos> all=new ArrayList<>(); for(var e:B.entrySet()) if(!e.getValue().isAir()){ BlockPos b=BlockPos.of(e.getKey()); all.add(b); if(b.getY()<=Terrain.height(b.getX(),b.getZ())+1&&held.add(e.getKey())) f.add(b);} 
   while(!f.isEmpty()){ BlockPos b=f.poll(); boolean st=B.get(b.asLong()).getBlock() instanceof StairBlock||B.get(b.asLong()).getBlock() instanceof SlabBlock; for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){ int m=Math.abs(dx)+Math.abs(dy)+Math.abs(dz); if(m==0||m>2) continue; BlockPos n=b.offset(dx,dy,dz); BlockState s=B.get(n.asLong()); if(s!=null&&!s.isAir()&&(m==1||st&&(s.getBlock() instanceof StairBlock||s.getBlock() instanceof SlabBlock))&&held.add(n.asLong())) f.add(n);} }
   Map<String,Integer> fl=new TreeMap<>(); StringBuilder where=new StringBuilder(); int n=0; for(BlockPos b:all) if(!held.contains(b.asLong())){ fl.merge(BuiltIn(B.get(b.asLong())),1,Integer::sum); if(n++<8){ for(int u=-18;u<=18;u++)for(int v=-18;v<=18;v++){BlockPos q2=o.at(u,0,v); if(q2.getX()==b.getX()&&q2.getZ()==b.getZ()) where.append(" "+u+","+(b.getY()-c.y())+","+v);} } } out.println(" floating "+n+" "+fl+where);
   int nb=0; for(List<BlockPos> l:List.of(p.poleBanners(),p.stakes())) for(BlockPos b:l){ if(!solid(b.getX(),b.getY()-1,b.getZ())||!(B.get(b.asLong())==null||B.get(b.asLong()).isAir())) {out.println(" bad pole/stake "+b);nb++;} }
   Direction back=p.rotation().rotate(Direction.NORTH); for(BlockPos b:p.wallBanners()){ BlockPos w=b.relative(back); BlockState s=B.get(w.asLong()); BlockState h=B.get(b.asLong()), h2=B.get(b.below().asLong()); if(s==null||s.isAir()||!s.isSolid()||h!=null&&!h.isAir()||h2!=null&&!h2.isAir()) {out.println(" bad wall banner "+b+" on "+s+" in "+h+" / "+h2);nb++;} }
   out.println(" banners "+p.wallBanners().size()+" wall "+p.poleBanners().size()+" pole "+p.stakes().size()+" stakes, bad "+nb);
   // views: local u,v,height -> look at local target
   double[][] vs={{26,30,30,0,0,38},{5,40,2.6,3,0,-4},{-20,14,9,-2,-4,8},{20,-24,14,0,0,14},{3,11,2.6,-4,-6,-6}}; String[] vn={"above","road","side","behind","inside"};
   if(c.name().startsWith("pass")) vs[0]=new double[]{-26,-26,30,0,2,38}; for(int i=0;i<vs.length;i++){ BlockPos e=o.at((int)vs[i][0],0,(int)vs[i][1]),l=o.at((int)vs[i][3],0,(int)vs[i][4]); double yaw=Math.toDegrees(Math.atan2(-(l.getX()-e.getX()),l.getZ()-e.getZ())); views.append(String.format("%s-%s %d +%s %d %.1f %s%n",c.name().split("-")[0],vn[i],e.getX(),vs[i][2],e.getZ(),yaw,vs[i][5])); }
  }
  if(vf!=null) java.nio.file.Files.writeString(java.nio.file.Path.of(vf),views.toString()); System.exit(0);
 }
 static String BuiltIn(BlockState s){ return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); }
}
