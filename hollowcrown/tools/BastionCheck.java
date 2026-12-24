package com.hollowcrown;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
/** Walks the fallen bastion (WasteBastion) without the game: from four starts outside, jump 1 block, drop 4, body one column and 1.8 high. Then looks for
 * floating pieces and loose powder. Arguments: a word to print the plan, then spots x h z to look at. Started by hollowcrown/tools/bastion-check.sh. */
public final class BastionCheck {
 static WastePiece p; static int y0;
 static BlockState at(int x,int y,int z){ BlockState s=p.get(x,y,z); if(s!=null)return s; return y<=p.ground(x,z)?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState();}
 static double top(int x,int y,int z){ BlockState s=at(x,y,z); if(s.isAir()||s.is(Blocks.LADDER))return 0; var v=s.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO); return v.isEmpty()?0:v.max(Direction.Axis.Y);}
 static double low(int x,int y,int z){ BlockState s=at(x,y,z); if(s.isAir()||s.is(Blocks.LADDER))return 9; var v=s.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO); return v.isEmpty()?9:v.min(Direction.Axis.Y);}
 /** feet height if one can stand with feet inside or on top of cell y */
 static double feet(int x,int y,int z){ double t=top(x,y,z); if(t==0){ double b=top(x,y-1,z); if(b<1) return -1; t=0;} else if(t>=1) return -1; double f=y+t;
  for(int h=y+(t>0?1:0);h<f+1.8;h++){ double l=low(x,h,z); if(h+l<f+1.8) return -1;} return f; }
 public static void main(String[] a){ net.neoforged.fml.loading.LoadingModList.of(List.of(),List.of(),List.of(),List.of(),Map.of()); net.minecraft.SharedConstants.tryDetectVersion(); java.io.PrintStream out=System.out; net.minecraft.server.Bootstrap.bootStrap();
  long t0=System.nanoTime(); p=WastePiece.of(Waste.site("fallen-bastion")); y0=p.y0; out.println("built ms "+(System.nanoTime()-t0)/1000000+" y0 "+y0);
  int[][] starts={{49,0},{-49,20},{-49,-20},{8,-49}};
  int R=50,LO=y0-12,H=60; 
  for(int[] st:starts){ Map<Long,double[]> seen=new HashMap<>(); ArrayDeque<int[]> q=new ArrayDeque<>(); 
   for(int y=y0+15;y>y0-10;y--){ double f=feet(st[0],y,st[1]); if(f>0){q.add(new int[]{st[0],y,st[1]}); seen.put(BlockPos.asLong(st[0],y,st[1]),new double[]{f}); break;} }
   while(!q.isEmpty()){ int[] c=q.poll(); double f=seen.get(BlockPos.asLong(c[0],c[1],c[2]))[0];
    for(Direction d:Direction.Plane.HORIZONTAL){ int x=c[0]+d.getStepX(),z=c[2]+d.getStepZ(); if(Math.abs(x)>R||Math.abs(z)>R)continue;
     for(int y=c[1]+2;y>=c[1]-4;y--){ double g=feet(x,y,z); if(g<0)continue; if(g>f+1.2)continue;
       boolean ok=true; double hi=Math.max(f,g)+1.8; // both columns clear between
       for(int h=(int)Math.ceil(Math.min(f,g)+0.01);h<hi;h++){ if(h>=f+ (g<f?0:1.8)-0.0 && g>f && h+low(c[0],h,c[2])<hi) ok=false; if(g<f && h>g && h+low(x,h,z)<hi && top(x,h,z)>0) ok=false; }
       if(!ok)continue; long k=BlockPos.asLong(x,y,z); if(!seen.containsKey(k)){seen.put(k,new double[]{g});q.add(new int[]{x,y,z});} } }
    for(int s:new int[]{1,-1}){ if(at(c[0],c[1],c[2]).is(Blocks.LADDER)||at(c[0],c[1]+s,c[2]).is(Blocks.LADDER)){ int y=c[1]+s; long k=BlockPos.asLong(c[0],y,c[2]); if(top(c[0],y,c[2])==0&&!seen.containsKey(k)){seen.put(k,new double[]{y});q.add(new int[]{c[0],y,c[2]});} } }
   }
   StringBuilder b=new StringBuilder("from "+st[0]+","+st[1]+" cells "+seen.size()+": ");
   String[] names={"chestGate","chestCasemate","vault","walkSE","walkNE","gateTop","chamber","keep7","keep14","keep21","casemateNE","hall","cellar","northTower12"};
   int[][] t={{30,17,-10},{31,1,24},{-17,-6,-2},{33,13,25},{33,13,-25},{31,28,12},{28,17,0},{0,8,3},{0,15,3},{0,22,-9},{31,1,-23},{-2,1,0},{-1,-6,3},{30,13,-8}};
   for(int i=0;i<t.length;i++){ boolean hit=false; for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=0;dy<=1;dy++) hit|=seen.containsKey(BlockPos.asLong(t[i][0]+dx,y0+t[i][1]+dy,t[i][2]+dz)); b.append(names[i]).append(hit?" yes, ":" NO, "); }
   out.println(b);
   if(st[0]==49){ // plan of the lowest reached standing height above the yard
    for(int z=-50;z<=50;z+=2){StringBuilder r=new StringBuilder(); for(int x=-50;x<=50;x++){ char ch=solidAt(x,z)?'#':'.'; for(int h=-1;h<=13;h++) if(seen.containsKey(BlockPos.asLong(x,y0+h,z))){ch=h<=1?' ':h<10?(char)('0'+h):'w';break;} r.append(ch);} if(a.length>0) out.println(r);} }
  }
  // spots given on the command line: is there room and footing
  for(int i=1;i+2<a.length;i+=3){int x=Integer.parseInt(a[i]),h=Integer.parseInt(a[i+1]),z=Integer.parseInt(a[i+2]); out.println("spot "+x+" "+h+" "+z+" feet "+(feet(x,y0+h,z)-y0)+" "+at(x,y0+h,z)+" / "+at(x,y0+h-1,z));}
  // floaters: pieces joined to nothing
  Set<Long> all=new HashSet<>(); for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++)for(int y=y0-9;y<y0+50;y++) if(!at(x,y,z).isAir()) all.add(BlockPos.asLong(x,y,z));
  ArrayDeque<Long> q=new ArrayDeque<>(); for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++){long k=BlockPos.asLong(x,y0-9,z); if(all.remove(k))q.add(k);}
  while(!q.isEmpty()){BlockPos c=BlockPos.of(q.poll()); for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++){long k=BlockPos.asLong(c.getX()+dx,c.getY()+dy,c.getZ()+dz); if(all.remove(k))q.add(k);}}
  out.println("floating "+all.size()); int n=0; for(long k:all){ if(n++>25)break; BlockPos c=BlockPos.of(k); out.println("  "+c.getX()+" "+(c.getY()-y0)+" "+c.getZ()+" "+at(c.getX(),c.getY(),c.getZ()).getBlock()); }
  int fall=0; for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++)for(int y=y0-8;y<y0+45;y++){ BlockState s=p.get(x,y,z); if(s!=null&&s.getBlock() instanceof FallingBlock&&at(x,y-1,z).isAir()){ if(fall++<5) out.println("falling "+x+" "+(y-y0)+" "+z);} } out.println("unsupported falling blocks "+fall);
  System.exit(0);
 }
 static boolean solidAt(int x,int z){return top(x,y0+2,z)>0;}
}
