package com.hollowcrown;
import java.util.*; import java.util.concurrent.atomic.*; import java.util.stream.*;
/**
 * Checks every block Flora sets on the open ash: off roads, camps and places, nothing hanging in the air, how high each
 * form stands, and that the land is the same whatever order its chunks are made in. About 20 seconds.
 *   javac -d <out> -cp <classes> hollowcrown/tools/FloraCheck.java ; java -cp "<out>;<classes>" com.hollowcrown.FloraCheck
 */
public class FloraCheck {
  record V(int x,int y,int z){}
  public static void main(String[] a) throws Exception {
    int n=3000/Flora.CELL+1; int road=0,camp=0,site=0,beyond=0,pieces=0; long blocks=0; Map<String,int[]> fl=new TreeMap<>(); Map<String,int[]> tops=new TreeMap<>();
    var gm=Flora.class.getDeclaredMethod("group",int.class,int.class); gm.setAccessible(true);
    for(int cx=-n;cx<=n;cx++)for(int cz=-n;cz<=n;cz++){ Object g=gm.invoke(null,cx,cz); List<String> names=Flora.list(cx,cz); var pm=g.getClass().getDeclaredMethod("pieces"); pm.setAccessible(true); List<?> ps=(List<?>)pm.invoke(g); int q=0;
      for(Object p:ps){ String nm=names.get(q++).replaceAll(" -?\\d+ -?\\d+$",""); Object[] f=new Object[4]; int i=0; for(String s:new String[]{"shape","x","y","z"}){var m=p.getClass().getDeclaredMethod(s);m.setAccessible(true);f[i++]=m.invoke(p);} Trees.Shape s=(Trees.Shape)f[0]; int X=(int)f[1],Y=(int)f[2],Z=(int)f[3]; pieces++; blocks+=s.x.length;
        boolean r=false,c=false,w=false,b=false; Map<V,Boolean> v=new HashMap<>(); int top=0;
        for(int k=0;k<s.x.length;k++){int x=X+s.x[k],y=Y+s.y[k],z=Z+s.z[k]; r|=Terrain.trail(x,z)<4; c|=Camps.near(x,z,0); w|=Waste.near(x,z,0); int ox=Math.floorDiv(x,Flora.CELL),d=Math.max(Math.max(cx*Flora.CELL-x,x-cx*Flora.CELL-Flora.CELL),Math.max(cz*Flora.CELL-z,z-cz*Flora.CELL-Flora.CELL)); b|=d>30; int h=Terrain.height(x,z); v.put(new V(x,y,z),y<=h+1); top=Math.max(top,y-Terrain.height(X,Z)); }
        if(r)road++; if(c)camp++; if(w)site++; if(b)beyond++; int[] t=tops.computeIfAbsent(nm,z->new int[]{99,0,0,0}); t[0]=Math.min(t[0],top);t[1]=Math.max(t[1],top);t[2]+=top;t[3]++;
        // loose parts
        Set<V> seen=new HashSet<>(); for(V o:v.keySet()){ if(!seen.add(o))continue; Deque<V> st=new ArrayDeque<>(List.of(o)); boolean gnd=false; int cnt=0; while(!st.isEmpty()){V e=st.pop();cnt++;gnd|=v.get(e);for(int dx=-1;dx<2;dx++)for(int dy=-1;dy<2;dy++)for(int dz=-1;dz<2;dz++){V u=new V(e.x+dx,e.y+dy,e.z+dz);if(v.containsKey(u)&&seen.add(u))st.push(u);}} if(!gnd){int[] l=fl.computeIfAbsent(nm,z->new int[2]);l[0]++;l[1]+=cnt; if(l[0]==1)System.out.println("floats: "+names.get(q-1)+" at "+o);} } } }
    System.out.println("pieces "+pieces+" blocks "+blocks+"; over road "+road+" camp "+camp+" place "+site+" beyond "+beyond); fl.forEach((k,l)->System.out.println("  loose "+k+" "+l[0]+" parts "+l[1]+" blocks")); tops.forEach((k,t)->System.out.printf("  %s: %d to %d high, mean %.1f (%d)%n",k,t[0],t[1],t[2]/(double)t[3],t[3]));
    // order: two walks, one of them on two threads, over 40 x 40 chunks in crater and orchard land
    var mf=Flora.class.getDeclaredField("MADE"); mf.setAccessible(true); Map<?,?> made=(Map<?,?>)mf.get(null); int bad=0;
    for(int[] at:new int[][]{{-1750,-1050},{-1700,1100}}){ made.clear(); long[] one=IntStream.range(0,900).mapToLong(i->hash(at,i)).toArray(); made.clear(); long[] two=new long[900]; IntStream.range(0,900).map(i->899-i).parallel().forEach(i->two[i]=hash(at,i)); for(int i=0;i<900;i++)if(one[i]!=two[i])bad++; } System.out.println("chunks that differ by order: "+bad);
  }
  static long hash(int[] at,int i){ long[] s={1}; Land.build((at[0]>>4)*16+(i%30-15)*16,(at[1]>>4)*16+(i/30-15)*16,new Land.Sink(){public void fill(int x,int z,int t,int m){}public void set(int x,int y,int z,int m){s[0]=s[0]*1000003+x*31L+y*17L+z*7L+m;}public void add(int x,int y,int z,int m){set(x,y,z,m);}}); return s[0]; }
}
