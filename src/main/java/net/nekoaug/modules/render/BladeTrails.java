package net.nekoaug.modules.render;

import java.awt.Color;
import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.nekoaug.ClientManagers;
import net.nekoaug.settings.*;
import static org.lwjgl.opengl.GL11.*;

/** World-space, depth-tested blade trails. Capture position and direction once, not the target. */
final class BladeTrails {
   private final Minecraft game=Minecraft.getMinecraft();
   private final BooleanValue enabled, swords, glow, echo, sparks, theme;
   private final StringValue style, trigger;
   private final DoubleValue length, thickness, life, opacity, tilt, travel;
   private final ColorSetting start, end;
   private final ArrayDeque<Cut> cuts=new ArrayDeque<>();
   private boolean reverse;
   private static final class Cut {
      int world, tick;
      double x,y,z,yaw,pitch,sign;
   }
   BladeTrails(AttackEffects m) {
      enabled=new BooleanValue(m,"BladeFX",true);
      style=new StringValue(m,"BladeStyle","Crescent",new String[]{"Crescent","Cross","Rift"});
      trigger=new StringValue(m,"BladeTrigger","Attack",new String[]{"Attack","Swing"});
      swords=new BooleanValue(m,"SwordOnly",true);
      glow=new BooleanValue(m,"BladeGlow",true);
      echo=new BooleanValue(m,"Afterimage",true);
      sparks=new BooleanValue(m,"Shards",true);
      theme=new BooleanValue(m,"SyncJumpTheme",true);
      start=new ColorSetting(m,"BladeStart",new Color(63,223,255));
      end=new ColorSetting(m,"BladeEnd",new Color(164,97,255));
      length=new DoubleValue(m,"BladeLength",2.05,.4,4,2);
      thickness=new DoubleValue(m,"BladeWidth",.082,.01,.32,3);
      life=new DoubleValue(m,"BladeTicks",9,3,30,0);
      opacity=new DoubleValue(m,"BladeOpacity",.86,.05,1,2);
      tilt=new DoubleValue(m,"BladeTilt",29,0,90,0);
      travel=new DoubleValue(m,"BladeTravel",.32,0,2,2);
      for(Setting v:new Setting[]{style,trigger,swords,glow,echo,sparks,theme,length,thickness,life,opacity,tilt,travel}) v.withVisibility(enabled::getValue);
      start.withVisibility(() -> enabled.getValue() && !theme.getValue());
      end.withVisibility(() -> enabled.getValue() && !theme.getValue());
   }
   void clear(){cuts.clear();reverse=false;}
   void emit(Entity target) {
      EntityPlayer p=game.thePlayer;
      if(!enabled.getValue() || p==null || game.theWorld==null || (target==null)!="Swing".equals(trigger.getSelectedValue()))return;
      ItemStack held=p.getHeldItem();
      if(swords.getValue() && (held==null || !(held.getItem() instanceof ItemSword)))return;
      Cut c=new Cut();c.world=System.identityHashCode(game.theWorld);c.tick=p.ticksExisted;
      c.sign=(reverse=!reverse)?1:-1;
      if(target!=null){
         c.x=target.posX;c.y=target.posY+target.height*.59;c.z=target.posZ;
         c.yaw=Math.atan2(p.posX-c.x,c.z-p.posZ);
         double front=target.width*.55+.06;
         c.x+=Math.sin(c.yaw)*front;c.z-=Math.cos(c.yaw)*front;
      }else{
         c.yaw=Math.toRadians(p.rotationYaw);c.pitch=Math.toRadians(p.rotationPitch);
         double d=1.55*Math.cos(c.pitch);
         c.x=p.posX-Math.sin(c.yaw)*d;c.z=p.posZ+Math.cos(c.yaw)*d;
         c.y=p.posY+p.getEyeHeight()-.18-1.55*Math.sin(c.pitch);
      }
      if(cuts.size()>=16)cuts.removeFirst();
      cuts.addLast(c);
   }
   void render(float partial){
      EntityPlayer p=game.thePlayer;
      if(!enabled.getValue() || p==null || game.theWorld==null){clear();return;}
      if(cuts.isEmpty())return;
      int world=System.identityHashCode(game.theWorld);
      cuts.removeIf(c -> c.world!=world || p.ticksExisted<c.tick || p.ticksExisted-c.tick>=life.getValue());
      if(cuts.isEmpty())return;
      RenderManager camera=game.getRenderManager();
      Color a=theme.getValue()?ClientManagers.moduleManager.jumpCircle.themeColor(0):start.getColor(0);
      Color b=theme.getValue()?ClientManagers.moduleManager.jumpCircle.themeColor(5):end.getColor(0);
      glPushAttrib(GL_ENABLE_BIT|GL_CURRENT_BIT|GL_DEPTH_BUFFER_BIT|GL_COLOR_BUFFER_BIT|GL_LIGHTING_BIT);
      try {
         glDisable(GL_TEXTURE_2D); glDisable(GL_LIGHTING); glDisable(GL_ALPHA_TEST); glDisable(GL_CULL_FACE);
         glEnable(GL_DEPTH_TEST); glDepthMask(false); glEnable(GL_BLEND); glBlendFunc(GL_SRC_ALPHA,GL_ONE);glShadeModel(GL_SMOOTH);
         for(Cut c:cuts){
            double t=Math.max(0,(p.ticksExisted-c.tick+partial)/life.getValue());
            glPushMatrix();
            try {
               glTranslated(c.x-camera.viewerPosX,c.y-camera.viewerPosY,c.z-camera.viewerPosZ);
               glRotated(-Math.toDegrees(c.yaw),0,1,0); glRotated(Math.toDegrees(c.pitch),1,0,0);
               glTranslated(0,0,travel.getValue()*t-.09);
               glRotated(c.sign*tilt.getValue(),0,0,1);
               draw(t,c.sign,a,b);
               if("Cross".equals(style.getSelectedValue()) && t>.12){
                  glRotated(-c.sign*2*Math.max(25,tilt.getValue()),0,0,1);
                  draw((t-.12)/.88,-c.sign,b,a);
               }
            } finally {glPopMatrix();}
         }
      } finally {glPopAttrib();}
   }
   private void draw(double t,double sign,Color a,Color b){
      double alpha=opacity.getValue()*Math.pow(1-t,1.45);
      double span=length.getValue()*(.88+.23*t),width=thickness.getValue()*(1-.62*t);
      double from=Math.max(0,(t-.31)/.69),to=1-Math.pow(Math.max(0,1-t*3.5),3);
      double bend="Rift".equals(style.getSelectedValue())?0:.155*span;
      if(glow.getValue()){
         strip(from,to,sign,span,bend,width*3.6,0,alpha*.095,a,b);
         strip(from,to,sign,span,bend,width*1.85,0,alpha*.24,a,b);
      }
      strip(from,to,sign,span,bend,width,0,alpha*.75,a,b);
      strip(from,to,sign,span,bend,width*.22,.14*width,alpha,Color.WHITE,Color.WHITE);
      if(echo.getValue())strip(from,Math.max(from,to-.075),sign,span,bend*.84,width*.16,-width*(1.4+t),alpha*.67,b,a);
      if(sparks.getValue()){
         glBegin(GL_TRIANGLES);
         for(int i=1;i<=13;i++){
            double u=(i*.618034)%1;if(u>to)continue;
            double x=sign*(u-.5)*span,y=bend*(1-4*(u-.5)*(u-.5));
            double dy=((i&1)==0?1:-1)*(.06+t*(.17+.07*(i%5)));
            double r=width*(.065+.025*(i%3));
            color(a,b,u,alpha*.88);glVertex3d(x-r,y+dy,0);glVertex3d(x+r,y+dy,0);
            color(a,b,u,0);glVertex3d(x-sign*r*4,y+dy*.42,0);
         }
         glEnd();
      }
   }
   private static void strip(double from,double to,double sign,double span,double bend,double width,double offset,double alpha,Color a,Color b){
      if(to<=from)return;
      glBegin(GL_TRIANGLE_STRIP);
      for(int i=0;i<=48;i++){
         double v=i/48.,u=from+(to-from)*v,x=(u-.5)*sign,curve=1-4*x*x;
         double taper=Math.sin(Math.PI*v),y=bend*curve+offset,z=-bend*.53*curve;
         color(a,b,u,alpha*taper);
         glVertex3d(x*span,y+width*taper*.52,z);glVertex3d(x*span,y-width*taper*.48,z);
      }
      glEnd();
   }
   private static void color(Color a,Color b,double t,double alpha){
      double s=1-t;
      glColor4d((s*a.getRed()+t*b.getRed())/255,(s*a.getGreen()+t*b.getGreen())/255,
         (s*a.getBlue()+t*b.getBlue())/255,alpha*(s*a.getAlpha()+t*b.getAlpha())/255);
   }
}
