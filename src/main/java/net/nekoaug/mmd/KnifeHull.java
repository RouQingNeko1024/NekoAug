package net.nekoaug.mmd;

import java.io.*;
import java.util.zip.GZIPInputStream;

/** Each rigid knife part stores offsets to the closest exterior voxel in its own bind space. */
public final class KnifeHull {
   private final Grid[] grids;
   public KnifeHull(String name,int parts) throws IOException {
      grids=new Grid[parts];
      try(DataInputStream in=new DataInputStream(new GZIPInputStream(KnifeHull.class.getResourceAsStream("/assets/nekoaug/cs2/"+name+".hull")))) {
         for(int i=0;i<parts;i++) grids[i]=new Grid(in);
      }
   }
   void update(float[] pose) { for(int i=1;i<grids.length;i++) grids[i].set(pose,i*7); }
   void resolve(float[] p) { for(Grid grid:grids) grid.resolve(p); }
   private static final class Grid {
      final float ox,oy,oz,step;
      final int nx,ny,nz;
      final byte[] data;
      float a=1,b,c,d,e=1,f,g,h,i=1,tx,ty,tz;
      Grid(DataInputStream in) throws IOException {
         ox=in.readFloat();oy=in.readFloat();oz=in.readFloat();step=in.readFloat();
         nx=in.readInt();ny=in.readInt();nz=in.readInt();
         if(nx<=0 || ny<=0 || nz<=0 || nx>512 || ny>512 || nz>512 || nx*ny*nz>16000000) throw new IOException("grid dimensions");
         data=new byte[nx*ny*nz*3];in.readFully(data);
      }
      void set(float[] p,int k) {
         tx=p[k];ty=p[k+1];tz=p[k+2];float x=p[k+3],y=p[k+4],z=p[k+5],w=p[k+6];
         a=1-2*(y*y+z*z);b=2*(x*y-z*w);c=2*(x*z+y*w);
         d=2*(x*y+z*w);e=1-2*(x*x+z*z);f=2*(y*z-x*w);
         g=2*(x*z-y*w);h=2*(y*z+x*w);i=1-2*(x*x+y*y);
      }
      void resolve(float[] p) {
         float x=p[0]-tx,y=p[1]-ty,z=p[2]-tz;
         int u=Math.round((a*x+d*y+g*z-ox)/step); if(u<0 || u>=nx) return;
         int v=Math.round((b*x+e*y+h*z-oy)/step); if(v<0 || v>=ny) return;
         int w=Math.round((c*x+f*y+i*z-oz)/step); if(w<0 || w>=nz) return;
         int at=((u*ny+v)*nz+w)*3;
         float l=data[at]*step,m=data[at+1]*step,n=data[at+2]*step;
         p[0]+=a*l+b*m+c*n;p[1]+=d*l+e*m+f*n;p[2]+=g*l+h*m+i*n;
      }
   }
}
