package net.nekoaug.modules.render;

import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.nekoaug.NekoAug;
import net.nekoaug.events.listeners.RenderListener;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.*;
import static org.lwjgl.opengl.GL11.*;

/** World-space light ribbons. Sample at fixed game-time intervals, not per frame. */
public final class PlayerTrails extends Module implements RenderListener {
   private final StringValue style=new StringValue(this,"Style","Aurora",new String[]{"Aurora","Ribbon","Helix","Comet"});
   private final StringValue mode=new StringValue(this,"Color","JumpCircle",new String[]{"JumpCircle","Theme","Custom"});
   private final StringValue preset=new StringValue(this,"ThemePreset","MoonPurple",JumpCircle.themeNames());
   private final DoubleValue speed=new DoubleValue(this,"ThemeFadeSpeed",7,1,10,0);
   private final BooleanValue reverse=new BooleanValue(this,"UpDown",false);
   private final ColorSetting head=new ColorSetting(this,"HeadColor",new Color(70,233,255));
   private final ColorSetting tail=new ColorSetting(this,"TailColor",new Color(178,69,255));
   private final DoubleValue life=new DoubleValue(this,"LifeTime",16,4,50,0);
   private final DoubleValue width=new DoubleValue(this,"Width",.42,.08,1.3,2);
   private final DoubleValue height=new DoubleValue(this,"Height",.78,.1,1.8,2);
   private final DoubleValue glow=new DoubleValue(this,"Glow",1.25,0,3,2);
   private final DoubleValue opacity=new DoubleValue(this,"Opacity",.85,.05,1,2);
   private final BooleanValue first=new BooleanValue(this,"FirstPerson",false);
   private final ArrayList<Point> path=new ArrayList<>();
   private java.lang.ref.WeakReference<EntityPlayer> owner=new java.lang.ref.WeakReference<>(null);
   private int dimension;
   private double last=-1;

   public PlayerTrails(){
      super("PlayerTrails","PlayerTrails",new Color(114,154,255),Categorys.RENDER);
      preset.withVisibility(this::theme);speed.withVisibility(this::theme);reverse.withVisibility(this::theme);
      head.withVisibility(this::custom);tail.withVisibility(this::custom);
   }
   private boolean theme(){return "Theme".equals(mode.getSelectedValue());}
   private boolean custom(){return "Custom".equals(mode.getSelectedValue());}
   public void updateEventSubscriptions(){toggleEventSubscription((byte)32);}
   public void onEnable(){onDisable();}
   public void onDisable(){path.clear();owner.clear();last=-1;}

   private static final class Point {
      final double x,y,z,t;
      double nx,nz,fade,w,phase;
      Color color;
      Point(double x,double y,double z,double t){this.x=x;this.y=y;this.z=z;this.t=t;}
      double distance(Point b){double u=x-b.x,v=y-b.y,r=z-b.z;return u*u+v*v+r*r;}
   }
   private static int mix(int a,int b,double u){return (int)(a+(b-a)*u);}
   private Color tint(double age){
      if(custom()){
         Color a=head.getColor(0),b=tail.getColor(0);
         return new Color(mix(a.getRed(),b.getRed(),age),mix(a.getGreen(),b.getGreen(),age),
               mix(a.getBlue(),b.getBlue(),age),mix(a.getAlpha(),b.getAlpha(),age));
      }
      if(theme())return JumpCircle.gradient(preset.getSelectedValue(),speed.getValue(),reverse.getValue(),age*10);
      return NekoAug.getInstance().getModuleManager().jumpCircle.themeColor(age*10);
   }
   private static Point position(EntityPlayer p,double u,double t){
      return new Point(p.lastTickPosX+(p.posX-p.lastTickPosX)*u,p.lastTickPosY+(p.posY-p.lastTickPosY)*u,
            p.lastTickPosZ+(p.posZ-p.lastTickPosZ)*u,t);
   }
   public void onRender(float partial){
      EntityPlayer p=mc.thePlayer;
      if(p==null || mc.theWorld==null || p.isDead){onDisable();return;}
      double now=p.ticksExisted+partial;
      if(owner.get()!=p || dimension!=p.dimension || now<last || now-last>3){
         onDisable();owner=new java.lang.ref.WeakReference<>(p);dimension=p.dimension;
      }
      double duration=life.getValue();
      while(!path.isEmpty() && now-path.get(0).t>=duration)path.remove(0);
      Point tip=position(p,partial,now);
      if(tip.distance(position(p,0,now))>16 || (!path.isEmpty() && tip.distance(path.get(path.size()-1))>16)){
         path.clear();last=now;return;
      }
      // Quarter-tick samples give the same trail length at 30 and 240 FPS.
      for(double t=Math.max(p.ticksExisted,Math.floor(last*4+1)*.25);t<=now;t+=.25){
         Point q=position(p,t-p.ticksExisted,t);
         if(path.isEmpty() || q.distance(path.get(path.size()-1))>.000025)path.add(q);
      }
      last=now;
      if(path.isEmpty() || (mc.gameSettings.thirdPersonView==0 && !first.getValue()))return;
      boolean extra=tip.distance(path.get(path.size()-1))>.000001;
      if(extra)path.add(tip);
      try {if(path.size()>1)draw(now,duration,tip);} finally {if(extra)path.remove(path.size()-1);}
   }
   private void draw(double now,double duration,Point tip){
      int n=path.size();double nx=1,nz=0;
      for(int i=0;i<n;i++){
         Point q=path.get(i),a=path.get(Math.max(0,i-1)),b=path.get(Math.min(n-1,i+1));
         double dx=b.x-a.x,dz=b.z-a.z,len=Math.hypot(dx,dz);
         if(len>.0001){nx=-dz/len;nz=dx/len;}
         double age=Math.min(1,Math.max(0,(now-q.t)/duration));
         q.nx=nx;q.nz=nz;q.phase=q.t*.64+now*.09;
         q.w=width.getValue()*Math.sqrt(1-age);
         q.fade=opacity.getValue()*(1-age)*(1-age)*Math.min(1,i*.5);
         if(mc.gameSettings.thirdPersonView==0)q.fade*=Math.min(1,Math.max(0,(q.distance(tip)-.36)*1.4));
         q.color=tint(age);
      }
      RenderManager cam=mc.getRenderManager();
      glPushAttrib(GL_ENABLE_BIT|GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT|GL_LIGHTING_BIT|GL_CURRENT_BIT);
      glPushMatrix();
      try {
         glTranslated(-cam.viewerPosX,height.getValue()-cam.viewerPosY,-cam.viewerPosZ);
         glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_ALPHA_TEST);glDisable(GL_CULL_FACE);
         glEnable(GL_DEPTH_TEST);glDepthMask(false);glEnable(GL_BLEND);glShadeModel(GL_SMOOTH);
         glBlendFunc(GL_SRC_ALPHA,GL_ONE);
         switch(style.getSelectedValue()){
            case "Helix": strand(1,.13);strand(-1,.13);break;
            case "Comet": strand(0,.17);sparks();break;
            case "Ribbon": strand(0,.56);break;
            default: strand(0,.94);strand(2,.09);strand(-2,.09);break;
         }
      } finally {glPopMatrix();glPopAttrib();}
   }
   private void strand(int lane,double size){
      double power=glow.getValue();
      if(power>0){band(lane,size+.95,.115*power,0);band(lane,size+.34,.28*power,0);}
      band(lane,size,.68,.06);band(lane,size*.16,.83,.54);
   }
   // Two gradient strips meet at a bright spine; the outer vertices are transparent.
   private void band(int lane,double size,double strength,double white){
      for(int side=-1;side<=1;side+=2){
         glBegin(GL_TRIANGLE_STRIP);
         for(Point q:path){
            double x=q.x,z=q.z,y=q.y;
            if(Math.abs(lane)==1){
               double offset=Math.cos(q.phase)*q.w*lane*.74;
               x+=q.nx*offset;z+=q.nz*offset;y+=Math.sin(q.phase)*q.w*lane*.74;
            }else if(lane!=0)y+=q.w*lane*(.31+.09*Math.sin(q.phase*.65));
            color(q,strength,white);glVertex3d(x,y,z);
            double r=q.w*size*side;
            color(q,0,0);glVertex3d(x+q.nx*r*.38,y+r,z+q.nz*r*.38);
         }
         glEnd();
      }
   }
   private static void color(Point q,double strength,double white){
      Color c=q.color;
      glColor4d(white+(1-white)*c.getRed()/255.,white+(1-white)*c.getGreen()/255.,
            white+(1-white)*c.getBlue()/255.,strength*q.fade*c.getAlpha()/255.);
   }
   private void sparks(){
      glBegin(GL_TRIANGLES);
      for(Point q:path){
         double phase=q.t*31.73,r=q.w*(.04+.09*Math.abs(Math.sin(phase))),off=q.w*Math.sin(phase)*.83;
         double x=q.x+q.nx*off,z=q.z+q.nz*off,y=q.y+q.w*Math.cos(phase*2.7);
         for(int k=0;k<2;k++)for(int i=0;i<4;i++){
            color(q,1,.76);glVertex3d(x,y,z);color(q,0,0);
            for(int j=i;j<=i+1;j++){
               double h=Math.cos(j*Math.PI/2)*r;
               glVertex3d(x+(k==0?h:0),y+Math.sin(j*Math.PI/2)*r*1.8,z+(k==1?h:0));
            }
         }
      }
      glEnd();
   }
}
