package net.nekoaug.modules.render;

import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;

import net.nekoaug.events.listeners.RenderListener;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.*;
import static org.lwjgl.opengl.GL11.*;

/** Landing effects adapted from Air Client / EDNeko JumpCircle. */
public final class JumpCircle extends Module implements RenderListener {
   private final StringValue colorMode=new StringValue(this,"Color","Theme",new String[]{"Custom","Theme"});
   // EDNeko ThemeManager / ClientThemesUtils, default MoonPurple, not the GUI toggle color.
   private static final String[] THEMES={"MoonPurple","Azure","Mint","Magic","Fire","MochaRose","Aurora","Vaporwave","Reef","Aqua","Stripe","Sunset"};
   private static final int[] FROM={0x4e54c8,0x005aff,0x55ff8c,0xffb4ff,0xff2d1e,0xf5c2e7,0x0a0f28,0x140028,0x00d2ff,0x50ffff,0x1fa2ff,0xff6432};
   private static final int[] TO={0x8f94fb,0x00b4ff,0x55ffff,0xb58bc2,0xff7b0f,0xf38ba8,0x50ffb4,0xff64c8,0x3a7bd5,0x50beff,0xa6ffcb,0xffb464};
   private final StringValue theme=new StringValue(this,"ThemePreset","MoonPurple",THEMES.clone());
   private final DoubleValue fade=new DoubleValue(this,"ThemeFadeSpeed",7,1,10,0);
   private final BooleanValue upDown=new BooleanValue(this,"UpDown",false);
   static String[] themeNames(){return THEMES.clone();}
   Color themeColor(int index){return themeColor((double)index);}
   Color themeColor(double index){return gradient(theme.getSelectedValue(),fade.getValue(),upDown.getValue(),index);}
   static Color gradient(String preset,double speed,boolean reverse,double index){
      int i=0;
      while(i<THEMES.length-1 && !THEMES[i].equals(preset)) i++;
      double time=System.currentTimeMillis()*.004*(speed/5)*(reverse?1:-1);
      double f=(Math.sin(time+index*.55)+1)*.5;
      int result=0;
      for(int shift=0;shift<=16;shift+=8) result|=(int)(((FROM[i]>>shift)&255)*f+((TO[i]>>shift)&255)*(1-f))<<shift;
      return new Color(result);
   }
   private final DoubleValue start=new DoubleValue(this,"CircleRadiusMin",.15,0,3,2);
   private final DoubleValue end=new DoubleValue(this,"CircleRadiusMax",.8,0,3,2);
   private final ColorSetting inner=new ColorSetting(this,"InnerColor",new Color(0,0,0,50));
   private final ColorSetting outer=new ColorSetting(this,"OuterColor",new Color(0,111,255,255));
   private final DoubleValue hue=new DoubleValue(this,"HueOffsetAnim",63,-360,360,0);
   private final DoubleValue life=new DoubleValue(this,"LifeTime",20,1,50,0);
   private final BooleanValue black=new BooleanValue(this,"BlackHole",false);
   private final BooleanValue textured=new BooleanValue(this,"UseTexture",true);
   private final StringValue type=new StringValue(this,"Texture","Supernatural",new String[]{"Supernatural","Aurora","Leeches","Circle"});
   private final BooleanValue light=new BooleanValue(this,"Deepest Light",true);
   private final ArrayList<Ring> rings=new ArrayList<>();
   private final ResourceLocation[] frames=new ResourceLocation[302];
   private java.lang.ref.WeakReference<EntityPlayer> owner=new java.lang.ref.WeakReference<>(null);
   private int jump=-1;
   private static final class Ring {
      double x,y,z; int tick;
   }
   public JumpCircle() {
      super("JumpCircle","JumpCircle",new Color(95,149,245),Categorys.RENDER);
      inner.withVisibility(this::custom); outer.withVisibility(this::custom);
      type.withVisibility(textured::getValue); light.withVisibility(textured::getValue);
      for(int i=0;i<302;i++) {
         String path=i<100?"animated/animation1/circleframe_"+(i+1)+".jpeg":i<300?"animated/animation2/circleframe_"+(i-99)+".png":"default/circle"+(i-299)+".png";
         frames[i]=new ResourceLocation("nekoaug","textures/jumpcircle/"+path);
      }
   }
   private boolean custom(){return "Custom".equals(colorMode.getSelectedValue());}
   public void updateEventSubscriptions(){toggleEventSubscription((byte)32);}
   public void onEnable(){onDisable();}
   public void onDisable(){rings.clear();jump=-1;owner.clear();}
   private void checkOwner(EntityPlayer p){
      if(owner.get()!=p){onDisable();owner=new java.lang.ref.WeakReference<>(p);}
   }
   public void onJump(){
      if(isToggled() && mc.thePlayer!=null){checkOwner(mc.thePlayer);jump=mc.thePlayer.ticksExisted;}
   }
   public void onRender(float partial){
      EntityPlayer p=mc.thePlayer;
      if(p==null || mc.theWorld==null){onDisable();return;}
      checkOwner(p);
      if(jump>=0 && p.ticksExisted>jump && p.onGround){
         Ring r=new Ring();r.tick=p.ticksExisted;jump=-1;
         r.x=p.lastTickPosX+(p.posX-p.lastTickPosX)*(partial+2);
         r.y=p.lastTickPosY+(p.posY-p.lastTickPosY)*partial+.005;
         r.z=p.lastTickPosZ+(p.posZ-p.lastTickPosZ)*(partial+2);
         if(mc.theWorld.getBlockState(new BlockPos(r.x,r.y,r.z)).getBlock()==Blocks.snow)r.y+=.125;
         rings.add(r);
      }
      if(rings.isEmpty())return;
      RenderManager camera=mc.getRenderManager();
      int previous=glGetInteger(GL_TEXTURE_BINDING_2D);
      glPushAttrib(GL_ENABLE_BIT|GL_COLOR_BUFFER_BIT|GL_CURRENT_BIT|GL_DEPTH_BUFFER_BIT|GL_LIGHTING_BIT);
      glPushMatrix();
      try {
         glTranslated(-camera.viewerPosX,-camera.viewerPosY,-camera.viewerPosZ);
         glDisable(GL_LIGHTING);glDisable(GL_ALPHA_TEST);glDisable(GL_CULL_FACE);glDepthMask(false);
         glEnable(GL_BLEND);glShadeModel(GL_SMOOTH);
         if(textured.getValue()){glEnable(GL_TEXTURE_2D);glBlendFunc(GL_SRC_ALPHA,GL_ONE);}
         else {glDisable(GL_TEXTURE_2D);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);}
         for(int i=rings.size()-1;i>=0;i--){
            Ring r=rings.get(i);double t=(p.ticksExisted-r.tick+partial)/life.getValue();
            if(t<0 || t>=1){rings.remove(i);continue;}
            if(black.getValue())t=1-t;
            double radius=start.getValue()+(end.getValue()-start.getValue())*t;
            Color a=custom()?inner.getColor(0):themeColor(0);
            Color b=custom()?outer.getColor(0):a;
            glPushMatrix();
            try {
               glTranslated(r.x,r.y,r.z);
               if(textured.getValue())drawImage(i,t,radius,a,b);else drawFan(t,radius,a,b);
            } finally {glPopMatrix();}
         }
      } finally {GlStateManager.bindTexture(previous);glPopMatrix();glPopAttrib();}
   }
   private void tint(Color color,double alpha,double t){
      int rgb=color.getRGB();
      if(custom() && hue.getValue()!=0){
         float[] h=Color.RGBtoHSB(color.getRed(),color.getGreen(),color.getBlue(),null);
         rgb=Color.HSBtoRGB(h[0]+(float)(t*hue.getValue()/360),h[1],h[2]);
      }
      glColor4f((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,(float)(alpha*color.getAlpha()/255));
   }
   private void drawFan(double t,double radius,Color a,Color b){
      glBegin(GL_TRIANGLE_FAN);tint(a,1-t,t);glVertex3d(0,0,0);tint(b,1-t,t);
      for(int i=0;i<=96;i++){double theta=i*Math.PI/48;glVertex3d(Math.cos(theta)*radius,0,Math.sin(theta)*radius);}
      glEnd();
   }
   private static double bounce(double x){
      if(x<1/2.75)return 7.5625*x*x;
      if(x<2/2.75){x-=1.5/2.75;return 7.5625*x*x+.75;}
      if(x<2.5/2.75){x-=2.25/2.75;return 7.5625*x*x+.9375;}
      x-=2.625/2.75;return 7.5625*x*x+.984375;
   }
   private static void quad(double width,double y){
      double h=width*.5;
      glTexCoord2f(0,0);glVertex3d(-h,y,-h);glTexCoord2f(0,1);glVertex3d(-h,y,h);
      glTexCoord2f(1,1);glVertex3d(h,y,h);glTexCoord2f(1,0);glVertex3d(h,y,-h);
   }
   private void drawImage(int index,double t,double radius,Color a,Color b){
      double wave=2*Math.min(t,1-t),q=wave*wave;
      double width=radius*(t<.5?1+Math.pow(2,-10*q)*Math.sin((10*q-.75)*Math.PI*2/3):bounce(wave));
      double alpha=Math.sqrt(wave*(2-wave));
      if(t>.5)alpha*=alpha<.5?Math.pow(2,20*alpha-10)/2:1-Math.pow(2,-20*alpha+10)/2;
      double elastic=Math.sin((20*wave-11.125)*Math.PI*2/4.5)*Math.pow(2,-Math.abs(20*wave-10))/2;
      glRotated((wave<.5?-elastic:1+elastic)*90/(1+wave),0,1,0);
      int frame=301;double strength=.075;
      switch(type.getSelectedValue()){
         case "Circle":frame=300;strength=.1;break;
         case "Aurora":frame=(int)((System.currentTimeMillis()+index*30)%1500/15);break;
         case "Leeches":frame=100+(int)(((1.6-t)%1)*200);strength=.2;break;
      }
      mc.getTextureManager().bindTexture(frames[frame]);
      glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
      glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
      glBegin(GL_QUADS);tint(a,alpha,t);quad(width,0);
      if(light.getValue() && alpha*strength*255>=1){
         tint(b,alpha*strength*.42,t);
         for(int j=1;j<40;j++){
            double u=Math.max(0,(j-1.5)/40),w=2*Math.min(u,1-u);
            quad(width*(1+Math.sqrt(w*(2-w))/7),width*(j-1)/140);
         }
      }
      glEnd();
   }
}
