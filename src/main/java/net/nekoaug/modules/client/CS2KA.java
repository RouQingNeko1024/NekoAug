package net.nekoaug.modules.client;

import java.awt.Color;
import java.io.*;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ResourceLocation;
import net.nekoaug.ClientManagers;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.modules.render.Shadow;
import net.nekoaug.settings.*;
import org.lwjgl.opengl.GL11;
import net.nekoaug.events.listeners.TickListener;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class CS2KA extends Module implements TickListener {
   private static final String[] KNIVES = {"bayonet", "bowie", "butterfly", "canis", "cord", "css", "falchion", "flip", "gut", "karambit", "kukri", "m9", "navaja", "outdoor", "push", "skeleton", "stiletto", "tactical", "talon", "ursus"};
   private static final String[][] FINISHES = {
      "Default Autotronic BlackLaminate BlackPearl BlueSteel BorealForest BrightWater CaseHardened CrimsonWeb DamascusSteel DopplerP1 DopplerP2 DopplerP3 DopplerP4 Emerald Fade ForestDDPAT Freehand GammaDopplerP1 GammaDopplerP2 GammaDopplerP3 GammaDopplerP4 Lore MarbleFade Night Ruby RustCoat SafariMesh Sapphire Scorched Slaughter Stained TigerTooth Ultraviolet UrbanMasked".split(" "),
      "Default BlackPearl BlueSteel BorealForest CaseHardened CrimsonWeb DamascusSteel DopplerP1 DopplerP2 DopplerP3 DopplerP4 Fade ForestDDPAT MarbleFade NightStripe Ruby RustCoat SafariMesh Sapphire Scorched Slaughter Stained TigerTooth Ultraviolet UrbanMasked".split(" "),
      "Default BlueSteel BorealForest CaseHardened CrimsonWeb Fade ForestDDPAT NightStripe SafariMesh Scorched Slaughter Stained UrbanMasked".split(" "),
   };
   private static final int[] GROUPS = {0,0,0,1,1,2,0,0,0,0,2,0,1,1,0,1,1,0,1,1};
   private final StringValue knife = new StringValue(this,"Knife","karambit",KNIVES);
   private final StringValue[] skins = new StringValue[KNIVES.length];
   private final KeybindSetting inspectKey = new KeybindSetting(this,"InspectKey");
   private final BooleanValue mmd = new BooleanValue(this,"MMD",true);
   private final BooleanValue motion = new BooleanValue(this,"AttackAnimation",true);
   private final BooleanValue audio = new BooleanValue(this,"SwingSound",true);
   private final DoubleValue volume = new DoubleValue(this,"Volume",0.65,0,1,2);
   private final DoubleValue size = new DoubleValue(this,"KnifeScale",1,0.1,4,2);
   private final StringValue editView=new StringValue(this,"EditView","FirstPerson",new String[]{"FirstPerson","ThirdPerson"});
   private final Transform first=new Transform("FirstPerson"), third=new Transform("ThirdPerson");
   private final class Transform {
      final String view;
      final DoubleValue x,y,z,rx,ry,rz,sx,sy,sz,zoom;
      Transform(String view) {
         this.view=view;
         x=value("OffsetX",0,-1,1); y=value("OffsetY",0,-1,1); z=value("OffsetZ",0,-1,1);
         rx=value("RotateX",0,-180,180); ry=value("RotateY",0,-180,180); rz=value("RotateZ",0,-180,180);
         zoom=value("Size",1,.1,3);
         sx=value("ScaleX",1,.1,3); sy=value("ScaleY",1,.1,3); sz=value("ScaleZ",1,.1,3);
      }
      DoubleValue value(String label,double initial,double min,double max) {
         DoubleValue v=new DoubleValue(CS2KA.this,view+label,initial,min,max,max==180?1:3);
         v.withDisplayName(label);
         return v.visibleWhen(() -> view.equals(editView.getSelectedValue()));
      }
      void apply(double baseSize) {
         GL11.glRotated(rx.getValue(),1,0,0); GL11.glRotated(ry.getValue(),0,1,0); GL11.glRotated(rz.getValue(),0,0,1);
         double k=baseSize*zoom.getValue();
         GL11.glScaled(k*sx.getValue(),k*sy.getValue(),k*sz.getValue());
      }
   }
   private final DoubleValue duration = new DoubleValue(this,"SwingMillis",420,180,1200,0);
   private final BooleanValue sync=new BooleanValue(this,"SyncCPS",false);
   private final BooleanValue draw=new BooleanValue(this,"DrawAnimation",true);
   private final KeybindSetting heavyKey=new KeybindSetting(this,"HeavyAttackKey");
   private long lastSwing;
   private double interval;
   private boolean heavy,hit,back,pendingDraw=true,heavyDown;
   private int slot=-1;
   private int list,track=1;
   private String loaded;
   private ResourceLocation texture;
   private long lastFrame, pendingSwing;
   private double guard;
   private KnifeMotion rig;
   private net.nekoaug.mmd.KnifeHull hull;
   private String appliedSkin;
   private boolean down, pendingInspect;
   private int modelIndex;

   public CS2KA() {
      super("CS2KA","CS2KA",new Color(65,219,187),Categorys.CLIENT);
      inspectKey.setKeyCode(Keyboard.KEY_V);
      for(int i=0;i<KNIVES.length;i++) {
         final String name=KNIVES[i];
         skins[i]=new StringValue(this,"Skin_"+name,"Default",FINISHES[GROUPS[i]].clone());
         skins[i].withDisplayName("Skin").withVisibility(() -> name.equals(knife.getSelectedValue()));
      }
   }
   public void onEnable() { onDisable(); }
   public void updateEventSubscriptions() { toggleEventSubscription((byte)40); }
   private void cancel() {
      pendingDraw=true; slot=-1; lastSwing=0; interval=0; pendingInspect=false; pendingSwing=0; guard=0; lastFrame=0;
      if(rig!=null) rig.reset();
   }
   public void onDisable() { cancel(); down=heavyDown=false; }
   public void onTick2() {
      int key=inspectKey.getKeyCode();
      boolean pressed=key>=10000 ? key-10000<Mouse.getButtonCount() && Mouse.isButtonDown(key-10000)
            : key>0 && key<Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(key);
      int h=heavyKey.getKeyCode();
       boolean strong=h>=10000?h-10000<Mouse.getButtonCount() && Mouse.isButtonDown(h-10000):h>0 && h<Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(h);
       if(mc.thePlayer==null || !active(mc.thePlayer.getHeldItem())) cancel();
       else if(mc.currentScreen!=null) pendingInspect=false;
       else if(strong && !heavyDown) queue(true);
      else if(pressed && !down && !mc.thePlayer.isUsingItem() && !mc.thePlayer.isSwingInProgress) pendingInspect=true;
      down=pressed; heavyDown=strong;
   }
   private boolean active(ItemStack stack) { return isToggled() && stack!=null && stack.getItem() instanceof ItemSword; }
   public void swing(ItemStack stack,boolean vanillaReady) {
       if(!active(stack) || (!vanillaReady && !sync.getValue())) return;
       queue(false);
    }
    private void queue(boolean strong) {
       long now=System.nanoTime();
       double delta=(now-lastSwing)*1e-6;
       if(lastSwing!=0 && delta<15) return;
       interval=lastSwing==0 || delta>1000?0:delta;
       lastSwing=now; heavy=strong;
       net.minecraft.entity.Entity target=mc.objectMouseOver==null?null:mc.objectMouseOver.entityHit;
       hit=target!=null; back=false;
       if(hit) {
          net.minecraft.util.Vec3 look=target.getLookVec();
          back=look!=null && look.xCoord*(mc.thePlayer.posX-target.posX)+look.zCoord*(mc.thePlayer.posZ-target.posZ)<-.25;
       }
      pendingInspect=false;
      if(rig!=null && rig.inspecting() && !motion.getValue()) rig.interrupt(now);
      track ^= 1;
      pendingSwing=motion.getValue()?System.nanoTime():0;
      if(audio.getValue()) mc.getSoundHandler().playSound(PositionedSoundRecord.createWithVolume(
         new ResourceLocation("nekoaug","knife_slash"+(track+1)),(float)volume.getValue()));
   }

   private boolean load() {
      String name=knife.getSelectedValue();
      if(name.equals(loaded)) return list!=0;
      modelIndex=java.util.Arrays.asList(KNIVES).indexOf(name);
      if(modelIndex<0) return false;
      if(list!=0) GL11.glDeleteLists(list,rig.parts);
      list=0; pendingDraw=true; loaded=name; appliedSkin=null; guard=0;
      try(DataInputStream in=new DataInputStream(new BufferedInputStream(CS2KA.class.getResourceAsStream("/assets/nekoaug/cs2/"+name+".bin")))) {
         in.readFully(new byte[2240]); // legacy mesh header
         int vertices=in.readInt(), count=in.readInt();
         if(vertices<1 || vertices>100000 || count<3 || count>600000 || count%3!=0) throw new IOException("mesh size");
         float[] v=new float[vertices*8]; int[] offsets=new int[count];
         for(int i=0;i<v.length;i++) v[i]=in.readFloat();
         for(int i=0;i<count;i++) {
            int index=in.readInt(); if(index<0 || index>=vertices) throw new IOException("mesh index");
            offsets[i]=index*8;
         }
         try(DataInputStream data=new DataInputStream(new BufferedInputStream(CS2KA.class.getResourceAsStream("/assets/nekoaug/cs2/"+name+".motion")))) {
            try(DataInputStream clips=new DataInputStream(new BufferedInputStream(CS2KA.class.getResourceAsStream("/assets/nekoaug/cs2/"+name+".clips")))) {
                rig=new KnifeMotion(data,count/3,clips);
             }
         }
         hull=new net.nekoaug.mmd.KnifeHull(name,rig.parts);
         list=GL11.glGenLists(rig.parts);
         if(list==0) return false;
         for(int part=0;part<rig.parts;part++) {
            GL11.glNewList(list+part,GL11.GL_COMPILE); GL11.glBegin(GL11.GL_TRIANGLES);
            for(int j=0;j<count;j++) {
               if(rig.groups[j/3]!=part) continue;
               int i=offsets[j];
               GL11.glNormal3f(v[i+5],v[i+6],v[i+7]); GL11.glTexCoord2f(v[i+3],v[i+4]); GL11.glVertex3f(v[i],v[i+1],v[i+2]);
            }
            GL11.glEnd(); GL11.glEndList();
         }
         return true;
      } catch(IOException | RuntimeException | LinkageError e) {
         list=0; System.err.println("[CS2KA] " + name + ": " + e); return false;
      }
   }

   private void animate(boolean bone, boolean blocking, float equip) {
      long now=System.nanoTime();
      double dt=Math.min(0.1,Math.max(0,(now-lastFrame)*1e-9)); lastFrame=now;
      guard+=((blocking?1:0)-guard)*(1-Math.exp(-24*dt));
       int selected=mc.thePlayer.inventory.currentItem;
       if((pendingDraw || selected!=slot) && active(mc.thePlayer.getHeldItem())) {
          pendingDraw=false; slot=selected;
          if(draw.getValue()) rig.begin(rig.choose("draw","draw2"),0,now,true);
       }
      if(blocking || mc.currentScreen!=null) {
          pendingInspect=false;
          if(rig.inspecting() || (blocking && rig.drawing())) rig.interrupt(now);
       }
       if(pendingSwing!=0) {
          if(now-pendingSwing<1000000000L) {
             String name;
             if(back) name=heavy?"heavy_backstab":track==0?"light_backstab":"light_backstab2";
             else if(heavy) name=hit?rig.choose("heavy_hit1"):rig.choose("heavy_miss1","heavy_miss2","heavy_miss1_noflip");
             else name=hit?"light_hit"+(track+1):rig.choose("light_miss"+(track+1),"light_miss3","light_miss4","light_miss5");
             if(name.equals("idle1")) name="heavy_miss1";
             double ms=sync.getValue() && interval>0?Math.max(32,interval):duration.getValue()*(heavy?1.5:1);
             rig.play(name,ms,now);
          }
          pendingSwing=0;
       } else if(pendingInspect) {
          if(rig.inspecting()) rig.interrupt(now);
          else rig.play(rig.drawing()?rig.choose("lookat01_draw","lookat02_draw","lookat01"):
             rig.choose("lookat01","lookat02","lookat03","lookat01_transfix","lookat02_transfix"),0,now);
          pendingInspect=false;
       }
      double weight=rig.sample(now);
      rig.apply(bone,equip,guard*(1-weight));
   }

   public boolean renderThirdPerson(EntityPlayer player, ItemStack stack) {
      return renderHeld(player,stack,true,0,player.isBlocking());
   }

   public boolean render(EntityPlayer player, ItemStack stack, boolean bone, float equip, boolean blocking) {
      if(bone && !mmd.getValue()) return false;
      return renderHeld(player,stack,bone,equip,blocking);
   }

   private boolean renderHeld(EntityPlayer player, ItemStack stack, boolean bone, float equip, boolean blocking) {
      if(player!=mc.thePlayer || !active(stack) || !load()) return false;
      GL11.glPushMatrix();
      try {
         String finish=skins[modelIndex].getSelectedValue();
         if(!finish.equals(appliedSkin)) {
            appliedSkin=finish;
            String key="Default".equals(finish)?loaded:"finishes/"+loaded+"_"+finish.toLowerCase(java.util.Locale.ROOT);
            texture=new ResourceLocation("nekoaug","cs2/"+key+".png");
         }
         Transform transform=bone?third:first;
         GL11.glTranslated(transform.x.getValue(),transform.y.getValue(),transform.z.getValue());
         animate(bone,blocking,equip);
         transform.apply(size.getValue()*(bone?2.2:1.12));
         mc.getTextureManager().bindTexture(texture);
         GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_CURRENT_BIT);
         try {
            GL11.glDisable(GL11.GL_CULL_FACE); GL11.glEnable(GL11.GL_NORMALIZE); GL11.glColor4f(1,1,1,1);
            Shadow shadow=ClientManagers.moduleManager.shadow;
            if(!bone && shadow.isToggled() && (shadow.drawBaseHand() || shadow.hasFinish())) {
               shadow.beginHandShadowPass();
               try { rig.draw(list); } finally { shadow.endHandShadowPass(); }
            }
             rig.draw(list);
             if(!bone && !player.isInvisible() && mmd.getValue()) net.nekoaug.mmd.MmdManager.INSTANCE.drawKnifeArms(rig.pose,rig.parts,hull);
          } finally { GL11.glPopAttrib(); }
      } finally { GL11.glPopMatrix(); }
      return true;
   }
}
