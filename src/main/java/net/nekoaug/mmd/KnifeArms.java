package net.nekoaug.mmd;

import java.io.*;
import java.util.*;
import java.nio.*;
import net.nekoaug.mmd.core.model.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

/** Retarget the viewmodel in weapon-local coordinates, without changing the world animator. */
final class KnifeArms {
   private PmxModel owner;
   private final Frame[] frames=new Frame[46];
   private final float[] bind=new float[138], xyz=new float[3];
   private final List<Point> points=new ArrayList<>();
   private final List<IntBuffer> batches=new ArrayList<>();
   private FloatBuffer vertices;
   private static final String[] fingers={"人指","中指","薬指","小指","親指"};

   private static float length(float x,float y,float z) { return (float)Math.sqrt(x*x+y*y+z*z); }
   private static final class Frame {
      final int joint,end,side;
      final float[] rest=new float[12], live=new float[12];
      Frame(int j,int e,int s,float[] bind) { joint=j; end=e; side=s; basis(bind,0,rest); }
      // Longitudinal axis follows the segment; transverse axis follows the knuckle line.
      void basis(float[] a,int offset,float[] b) {
         int p=offset+joint*3,q=offset+end*3,i=offset+side*66+6,k=i+36;
         float x=a[q]-a[p],y=a[q+1]-a[p+1],z=a[q+2]-a[p+2];
         float len=Math.max(.00001f,length(x,y,z));
         float u=a[k]-a[i],v=a[k+1]-a[i+1],w=a[k+2]-a[i+2];
         float nx=y*w-z*v,ny=z*u-x*w,nz=x*v-y*u;
         float norm=Math.max(.0000001f,length(nx,ny,nz)); nx/=norm;ny/=norm;nz/=norm;
         b[0]=x;b[1]=y;b[2]=z;
         b[3]=(ny*z-nz*y)/len;b[4]=(nz*x-nx*z)/len;b[5]=(nx*y-ny*x)/len;
         b[6]=nx;b[7]=ny;b[8]=nz;b[9]=a[p];b[10]=a[p+1];b[11]=a[p+2];
      }
   }
   private static final class Influence {
      final Frame frame;
      final float x,y,z,weight;
      Influence(Frame frame,float[] pos,float scale,float weight) {
         this.frame=frame;this.weight=weight;
         float[] b=frame.rest;float u=pos[0]-b[9],v=pos[1]-b[10],w=-pos[2]-b[11];
         x=(u*b[0]+v*b[1]+w*b[2])/Math.max(.00001f,b[0]*b[0]+b[1]*b[1]+b[2]*b[2]);
         y=(u*b[3]+v*b[4]+w*b[5])*scale;z=(u*b[6]+v*b[7]+w*b[8])*scale;
      }
   }
   private static final class Point {
      final Influence[] bones; final float u,v;
      Point(List<Influence> list,PmxVertex vert) { bones=list.toArray(new Influence[0]);u=vert.uv[0];v=vert.uv[1]; }
   }
   private boolean side(PmxModel model,int side,int[] joints) {
      String prefix=side==0?"右":"左";int base=22*side;
      Map<String,Integer> ids=new HashMap<>();
      for(int i=0;i<model.bones.size();i++) {
         String name=model.bones.get(i).name;
         if(name!=null && name.startsWith(prefix)) ids.put(java.text.Normalizer.normalize(name.substring(1),java.text.Normalizer.Form.NFKC).replace("人差指","人指").replace("肘","ひじ"),i);
      }
      String[] names=new String[23]; names[0]="ひじ";names[1]="手首";names[22]="腕";
      for(int f=0;f<5;f++) for(int k=0;k<4;k++) names[2+4*f+k]=fingers[f]+(k==3?"先":Integer.toString(k+(f==4?0:1)));
      for(int k=0;k<23;k++) {
         int j=k==22?44+side:base+k;Integer id=ids.get(names[k]);int p=j*3;
         if(id==null) {
            if(k<2 || k>=22 || (k-2)%4!=3) return false;
            for(int d=0;d<3;d++) bind[p+d]=2*bind[p+d-3]-bind[p+d-6];
         } else {
            float[] v=model.bones.get(id).position;bind[p]=v[0];bind[p+1]=v[1];bind[p+2]=-v[2];
            joints[id]=k>=2 && k<22 && (k-2)%4==3?j-1:j;
         }
      }
      for(Map.Entry<String,Integer> e:ids.entrySet()) {
         if(e.getKey().startsWith("手捩")) joints[e.getValue()]=base;
         if(e.getKey().startsWith("腕捩")) joints[e.getValue()]=44+side;
      }
      frames[44+side]=new Frame(44+side,base,side,bind);
      for(int k=0;k<22;k++) if(k<2 || (k-2)%4!=3) frames[base+k]=new Frame(base+k,base+(k==1?6:k+1),side,bind);
      return true;
   }
   void prepare(PmxModel model) {
      owner=model;points.clear();batches.clear();Arrays.fill(frames,null);
      int[] joints=new int[model.bones.size()];Arrays.fill(joints,-1);
      if(!side(model,0,joints) || !side(model,1,joints)) return;
      int[] remap=new int[model.vertices.size()];Arrays.fill(remap,-1);
      for(int i=0;i<remap.length;i++) {
         PmxVertex v=model.vertices.get(i); if(v.boneIndices==null || v.uv==null) continue;
         List<Influence> list=null;float sum=0;
         for(int k=0;k<v.boneIndices.length;k++) {
            int id=v.boneIndices[k]; if(id<0 || id>=joints.length || joints[id]<0) continue;
            // PMX BDEF2 and SDEF store only the first of two complementary weights.
            float weight=v.boneWeights==null?1:k<v.boneWeights.length?v.boneWeights[k]:
                  k==1 && v.boneWeights.length==1?1-v.boneWeights[0]:0;
            if(weight<=0) continue;
            Frame f=frames[joints[id]];float[] palm=frames[22*f.side+1].rest;
            float scale=.098f/Math.max(.01f,length(palm[0],palm[1],palm[2]));
            if(list==null) list=new ArrayList<>();list.add(new Influence(f,v.position,scale,weight));sum+=weight;
         }
         if(sum>=.15f) { remap[i]=points.size();points.add(new Point(list,v)); }
      }
      vertices=BufferUtils.createFloatBuffer(points.size()*5);int cursor=0;
      for(PmxMaterial mat:model.materials) {
         int end=Math.min(model.indices.size(),cursor+mat.vertexCount);int[] tmp=new int[end-cursor];int n=0;
         for(int i=cursor;i+2<end;i+=3) {
            int x=remap[model.indices.get(i)],y=remap[model.indices.get(i+1)],z=remap[model.indices.get(i+2)];
            if(x>=0 && y>=0 && z>=0) {tmp[n++]=x;tmp[n++]=y;tmp[n++]=z;}
         }
         cursor=end;IntBuffer batch=null;
         if(n>0) {batch=BufferUtils.createIntBuffer(n);batch.put(tmp,0,n).flip();} batches.add(batch);
      }
   }
   void skin(float[] pose,int parts,KnifeHull hull) {
      for(Frame f:frames) if(f!=null) f.basis(pose,parts*7,f.live);
      vertices.clear();if(hull!=null) hull.update(pose);
      for(Point point:points) {
         float x=0,y=0,z=0,sum=0;
         for(Influence b:point.bones) {
            float[] a=b.frame.live;sum+=b.weight;
            x+=(a[9]+a[0]*b.x+a[3]*b.y+a[6]*b.z)*b.weight;
            y+=(a[10]+a[1]*b.x+a[4]*b.y+a[7]*b.z)*b.weight;
            z+=(a[11]+a[2]*b.x+a[5]*b.y+a[8]*b.z)*b.weight;
         }
         xyz[0]=x/sum;xyz[1]=y/sum;xyz[2]=z/sum; if(hull!=null) hull.resolve(xyz);
         vertices.put(point.u).put(point.v).put(xyz);
      }
      vertices.flip();
   }
   private final float[] relaxed=new float[138];
   boolean emptyHand(PmxModel model,File dir,float equip,float swing) {
      if(owner!=model) prepare(model);
      if(points.isEmpty()) return false;
      float phase=Math.max(0,Math.min(1,swing));
      float reach=(float)Math.pow(Math.sin(Math.PI*Math.sqrt(phase)),2);
      float lift=(float)Math.sin(phase*Math.PI);
      for(int side=0;side<2;side++) {
         float sign=side==0?1:-1, drive=side==0?reach:-.12f*lift;
         float x=sign*(.245f-.105f*drive),y=-.214f+.118f*drive-equip*.48f,z=-.455f-.235f*drive;
         set(44+side,sign*.265f,-.265f-equip*.48f,-.035f);
         set(side*22,sign*(.326f-.08f*drive),-.316f+.098f*drive-equip*.48f,-.204f-.167f*drive);
         set(side*22+1,x,y,z);
         // A loose fist closes along three phalanges; the thumb rests across the fingers.
         for(int finger=0;finger<4;finger++) {
            float u=x+sign*.014f,v=y+.052f-finger*.023f,w=z-.086f+finger*.003f;
            int id=side*22+2+finger*4;set(id,u,v,w);
            for(int k=1;k<=3;k++) {
               double angle=.42+.99*(k-1)+.22*drive;
               float len=(k==1?.038f:k==2?.026f:.021f)*(finger==3?.8f:1f);
               u-=sign*len*(float)Math.sin(angle);w-=len*(float)Math.cos(angle);
               set(id+k,u,v-.002f*k,w);
            }
         }
         int thumb=side*22+18;
         set(thumb,x-sign*.015f,y+.042f,z-.021f);
         set(thumb+1,x-sign*.043f,y+.06f,z-.048f);
         set(thumb+2,x-sign*.056f,y+.048f,z-.08f);
         set(thumb+3,x-sign*.057f,y+.021f,z-.095f);
      }
      draw(model,dir,relaxed,0,null);return true;
   }
   private void set(int joint,float x,float y,float z) {
      relaxed[3*joint]=x;relaxed[3*joint+1]=y;relaxed[3*joint+2]=z;
   }
   void draw(PmxModel model,File dir,float[] pose,int parts,KnifeHull hull) {
      if(owner!=model) prepare(model);
      if(points.isEmpty()) return;
      skin(pose,parts,hull);
      drawMesh(model,dir);
      if(net.nekoaug.ClientManagers.moduleManager!=null && net.nekoaug.ClientManagers.moduleManager.shadow!=null)
         net.nekoaug.ClientManagers.moduleManager.shadow.captureMmdArms(() -> drawMesh(model,dir));
   }
   private void drawMesh(PmxModel model,File dir) {
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_TEXTURE_BIT|GL11.GL_CURRENT_BIT|GL11.GL_DEPTH_BUFFER_BIT);
      GL11.glPushClientAttrib(GL11.GL_CLIENT_VERTEX_ARRAY_BIT);
      try {
         GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER,0); GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER,0);
         GL11.glEnable(GL11.GL_DEPTH_TEST);GL11.glDepthMask(true);GL11.glDisable(GL11.GL_LIGHTING);GL11.glDisable(GL11.GL_CULL_FACE);
         GL13.glClientActiveTexture(GL13.GL_TEXTURE0);
         GL11.glInterleavedArrays(GL11.GL_T2F_V3F,0,vertices);
         for(int i=0;i<batches.size();i++) {
            IntBuffer batch=batches.get(i); if(batch==null) continue;
            PmxMaterial mat=model.materials.get(i);float[] d=mat.diffuse;
            if(d!=null && d.length>=4 && d[3]<=.01f) continue;
            int t=mat.textureIndex;int tex=t>=0 && t<model.textures.size()?MmdTextureCache.glId(dir,model.textures.get(t)):0;
            if(tex>0) {GL11.glEnable(GL11.GL_TEXTURE_2D);GL11.glBindTexture(GL11.GL_TEXTURE_2D,tex);} else GL11.glDisable(GL11.GL_TEXTURE_2D);
            if(d!=null && d.length>=4) GL11.glColor4f(d[0],d[1],d[2],d[3]);else GL11.glColor4f(1,1,1,1);
            GL11.glDrawElements(GL11.GL_TRIANGLES,batch);
         }
      } finally { GL11.glPopClientAttrib();GL11.glPopAttrib(); }
   }
}
