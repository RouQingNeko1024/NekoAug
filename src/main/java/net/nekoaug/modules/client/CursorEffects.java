package net.nekoaug.modules.client;

import java.awt.Color;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

/** A window cursor, never an OS scheme or a global input hook. */
public final class CursorEffects extends Module {
   private final BooleanValue replace = new BooleanValue(this,"ReplaceCursor",true);
   private final BooleanValue trail = new BooleanValue(this,"Trail",true);
   private final BooleanValue spark = new BooleanValue(this,"ClickSpark",true);
   private final DoubleValue life = new DoubleValue(this,"TrailMillis",260,60,900,0);
   private final DoubleValue size = new DoubleValue(this,"SparkSize",1,0.4,2.5,2);
   private Cursor arrow, previous;
   private boolean applied, unsupported, down, inside;
   private int px, py;
   private final ArrayDeque<Dot> dots = new ArrayDeque<>();
   private static final class Dot {
      final int x,y; final long start; final boolean burst;
      Dot(int x,int y,long t,boolean b) { this.x=x; this.y=y; start=t; burst=b; }
   }
   public CursorEffects() { super("CursorEffects","CursorEffects",new Color(47,201,255),Categorys.CLIENT); }
   public void onEnable() { onDisable(); }
   public void updateEventSubscriptions() {}
   private void cursor(boolean enable) {
      if (enable == applied || !Mouse.isCreated()) return;
      try {
         if (!enable) {
            if (Mouse.getNativeCursor()==arrow) Mouse.setNativeCursor(previous);
            applied=false;
         } else if (!unsupported) {
            if (arrow==null) {
               IntBuffer pixels=BufferUtils.createIntBuffer(32*32);
               for(int y=31;y>=0;y--) for(int x=0;x<32;x++) {
                  int c=0;
                  if(x>=2 && y>=2 && 2*y>=x+2 && 5*x>=2*y+6 && x+y<=36) {
                     c=0xff145285;
                     if(2*y>=x+5 && 5*x>=2*y+13 && x+y<=33) c=0xfff4ffff;
                     if(2*y>=x+9 && 5*x>=2*y+23 && x+y<=30) c=0xff31cbff;
                  }
                  if(Math.abs(x-22)+Math.abs(y-21)<=4) c=0xff30aeff;
                  pixels.put(c);
               }
               pixels.flip();
               arrow=new Cursor(32,32,2,29,1,pixels,null);
            }
            previous=Mouse.setNativeCursor(arrow);
            applied=true;
         }
      } catch(Exception | LinkageError e) { unsupported=true; }
   }
   public void onDisable() { cursor(false); dots.clear(); inside=false; }
   public void render(int x,int y) {
      if(!isToggled() || mc.currentScreen==null || !Display.isActive() || !Mouse.isCreated() || Mouse.isGrabbed() || !Mouse.isInsideWindow()) {
         if(inside || applied) onDisable();
         return;
      }
      cursor(replace.getValue());
      long now=System.nanoTime()/1000000L;
      boolean click=Mouse.isButtonDown(0)||Mouse.isButtonDown(1);
      if(inside && trail.getValue() && (x!=px || y!=py)) dots.add(new Dot(x,y,now,false));
      if(inside && spark.getValue() && click && !down) dots.add(new Dot(x,y,now,true));
      inside=true; down=click; px=x; py=y;
      while(dots.size()>128) dots.removeFirst();
      if(dots.isEmpty()) return;
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_CURRENT_BIT|GL11.GL_DEPTH_BUFFER_BIT);
      try {
         GL11.glDisable(GL11.GL_TEXTURE_2D); GL11.glDisable(GL11.GL_LIGHTING); GL11.glDisable(GL11.GL_CULL_FACE);
         GL11.glDisable(GL11.GL_ALPHA_TEST); GL11.glDisable(GL11.GL_DEPTH_TEST); GL11.glDepthMask(false);
         GL11.glEnable(GL11.GL_BLEND); GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
         GL11.glBegin(GL11.GL_TRIANGLES);
         try {
            java.util.Iterator<Dot> it=dots.iterator();
            while(it.hasNext()) {
               Dot d=it.next(); double t=(now-d.start)/(d.burst?390.0:life.getValue());
               if(t>=1 || !(d.burst?spark:trail).getValue()) {it.remove();continue;}
               for(int i=0;i<(d.burst?10:1);i++) {
                  double a=i*Math.PI/5+d.start%9, r=d.burst?(4+22*t*(2-t))*size.getValue():0;
                  double cx=d.x+r*Math.cos(a), cy=d.y+r*Math.sin(a), s=(d.burst?3.2:2.2)*(1-t)*size.getValue();
                  GL11.glColor4d(i%3==1?0.9:0.16,0.82,1,0.85*(1-t));
                  for(int k=0;k<3;k++) GL11.glVertex2d(cx+s*Math.cos(a+t*2+k*2.0944),cy+s*Math.sin(a+t*2+k*2.0944));
               }
            }
         } finally {GL11.glEnd();}
      } finally {GL11.glPopAttrib();}
   }
}
