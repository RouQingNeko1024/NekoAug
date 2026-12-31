package net.nekoaug.modules.client;

import java.io.DataInputStream;
import java.io.IOException;
import org.lwjgl.opengl.GL11;

/** Absolute camera pose for the weapon; remaining poses are relative to its rigid grip. */
final class KnifeMotion {
   final int parts;
   final byte[] groups;
   final float[] pose;
   private final float[] from, frames;
   private final java.util.Map<String,Clip> clips=new java.util.LinkedHashMap<>();
   private Clip current;
   private String action;
   private long start,lastSample;
   private double previousStrike,lastStrike;
   private double duration, fade;
   private int cycle;
   private static final class Clip {
      final int count;
      final float seconds;
      final float[] data;
      Clip(DataInputStream in,int stride) throws IOException {
         count=in.readInt(); seconds=in.readFloat();
         if(count<2 || count>5000 || !(seconds>0 && seconds<100)) throw new IOException("clip length");
         data=new float[stride*count];
         for(int i=0;i<data.length;i++) data[i]=in.readFloat();
      }
   }
   KnifeMotion(DataInputStream in,int triangles,DataInputStream tracks) throws IOException {
      parts=in.readInt(); in.readFloat();
      if(parts<1 || parts>8 || in.readInt()!=triangles) throw new IOException("knife rig");
      groups=new byte[triangles]; in.readFully(groups);
      for(byte b:groups) if(b<0 || b>=parts) throw new IOException("knife group");
      pose=new float[7*parts+138]; from=pose.clone();
      int n=tracks.readInt(); if(n<1 || n>64) throw new IOException("clip count");
      for(int i=0;i<n;i++) clips.put(tracks.readUTF(),new Clip(tracks,pose.length));
      frames=clips.get("idle1").data; reset();
   }
   void reset() { previousStrike=lastStrike=0; current=null; action=""; System.arraycopy(frames,0,pose,0,pose.length); }
   boolean inspecting() { return action.startsWith("lookat") && !action.endsWith("cancel"); }
   boolean drawing() { return action.startsWith("draw"); }
   String choose(String... options) {
      int n=0; for(String s:options) if(clips.containsKey(s)) n++;
      if(n==0) return "idle1";
      int index=Math.floorMod(cycle++,n);
      for(String s:options) if(clips.containsKey(s) && index--==0) return s;
      return "idle1";
   }
   void play(String name,double millis,long now) {
      sample(now);
      begin(name,millis,now,false);
   }
   void begin(String name,double millis,long now,boolean fresh) {
      System.arraycopy(pose,0,from,0,pose.length);
      previousStrike=fresh?0:lastStrike; action=name; current=clips.get(name); start=now;
      duration=millis>0?millis*1e6:current.seconds*1e9;
      fade=fresh?0:Math.min(85000000,duration*.17);
   }
   void interrupt(long now) {
      if(action.equals("lookat02_transfix")) play("lookat02_transfixcancel",0,now);
      else play("idle1",0,now);
   }
   // Normalized shortest-path interpolation avoids spinning when consecutive clips use opposite quaternion signs.
   private void blend(int dst,float[] a,int x,float[] b,int y,float t) {
      for(int k=0;k<3;k++) pose[dst+k]=a[x+k]*(1-t)+b[y+k]*t;
      float dot=0, norm=0;
      for(int k=3;k<7;k++) dot+=a[x+k]*b[y+k];
      for(int k=3;k<7;k++) {
         float v=a[x+k]*(1-t)+b[y+k]*(dot<0?-t:t);
         pose[dst+k]=v; norm+=v*v;
      }
      float inv=(float)(1/Math.sqrt(norm));
      for(int k=3;k<7;k++) pose[dst+k]*=inv;
   }
   private static float smooth(double x) { x=Math.min(1,Math.max(0,x)); return (float)(x*x*(3-2*x)); }
   double sample(long now) {
      lastSample=now;
      if(current==null) begin("idle1",0,now,false);
      if(now-start>=duration) begin(choose("idle1","idle2"),0,now,false);
      double frame=Math.max(0,(now-start)/duration)*(current.count-1);
      int a=Math.min(current.count-2,(int)frame),x=a*pose.length,y=x+pose.length;
      float t=(float)(frame-a),enter=fade==0?1:smooth((now-start)/fade);
      float[] data=current.data;
      for(int i=0;i<parts*7;i+=7) {
         blend(i,data,x+i,data,y+i,t);
         if(enter<1) blend(i,from,i,pose,i,enter);
      }
      for(int i=parts*7;i<pose.length;i++) {
         float value=data[x+i]*(1-t)+data[y+i]*t;
         pose[i]=from[i]*(1-enter)+value*enter;
      }
      return action.startsWith("idle")?1-enter:enter*smooth((duration-now+start)/Math.min(85000000,duration*.15));
   }
   private static void rotate(float[] v,int i,boolean inverse) {
      double n=Math.sqrt(v[i+3]*v[i+3]+v[i+4]*v[i+4]+v[i+5]*v[i+5]);
      if(n>1e-6) GL11.glRotated((inverse?-2:2)*Math.toDegrees(Math.atan2(n,v[i+6])),v[i+3],v[i+4],v[i+5]);
   }
   void apply(boolean bone,float equip,double guard) {
      if(bone) {
         GL11.glRotated(guard*50,0,0,1);
         GL11.glRotated(-55+guard*25,0,1,0); GL11.glRotated(-50,1,0,0);
         rotate(frames,0,true); rotate(pose,0,false);
      } else {
         // Keep the whole rig together. Move the weapon away from the near plane
         // during strikes, including the crossfade into the following idle.
         double strike=action.startsWith("light") || action.startsWith("heavy") ? 1 : 0;
         double t=fade==0?1:smooth((lastSample-start)/fade);
         strike=previousStrike+(strike-previousStrike)*t;
         lastStrike=strike;
         double y=pose[1]-.055-equip*.5+.11*guard;
         GL11.glTranslated(pose[0]+.062-.065*guard+.045*strike,
               y-strike*Math.max(.075,y+.155),Math.min(-.46,pose[2]+.035*guard)-.16*strike);
         GL11.glRotated(-32*guard,0,0,1); rotate(pose,0,false);
      }
   }
   void draw(int list) {
      GL11.glCallList(list);
      for(int part=1;part<parts;part++) {
         int i=part*7;
         GL11.glPushMatrix();
         try {
            GL11.glTranslatef(pose[i],pose[i+1],pose[i+2]); rotate(pose,i,false); GL11.glCallList(list+part);
         } finally { GL11.glPopMatrix(); }
      }
   }
}
