package net.nekoaug.modules.render;

import java.awt.Color;
import net.minecraft.util.MathHelper;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.*;
import static net.minecraft.client.renderer.GlStateManager.*;
import static org.lwjgl.opengl.GL11.glTranslated;

/** First-person transforms adapted from EDNeko / Air Client Animations (CCBlueX). */
public final class Animations extends Module {
   private final StringValue mode=new StringValue(this,"Mode","NewPushdown",new String[]{"OneSeven", "Old", "OldPushdown", "NewPushdown", "Helium", "Argon", "Cesium", "Sulfur", "Spin", "ModelSpin", "Astolfo", "Ethereal", "Exhibition", "Interia", "Leaked", "Moon", "OldExhibition", "1.7", "Punch", "Push", "Sigma", "Slide", "Small", "Smooth", "Spinning", "Stella", "Styles", "Swaing", "Swank", "Swang", "Swing", "Swong", "XinXin"});
   public final BooleanValue oddSwing = new BooleanValue(this,"OddSwing",false);
   public final DoubleValue swingSpeed = new DoubleValue(this,"SwingSpeed",15, 0, 20, 0);
   public final BooleanValue cancelEquip = (BooleanValue)new BooleanValue(this,"CancelEquip",false).withVisibility(() -> "Spin".equals(mode.getSelectedValue()));
   public final DoubleValue scale = (DoubleValue)new DoubleValue(this,"Scale",0, -5, 5, 2).withVisibility(() -> "Spin".equals(mode.getSelectedValue()));
   public final DoubleValue spinSpeed = (DoubleValue)new DoubleValue(this,"SpinSpeed",72, 1, 360, 0).withVisibility(() -> "ModelSpin".equals(mode.getSelectedValue()));
   public final BooleanValue autoCenter = (BooleanValue)new BooleanValue(this,"AutoCenter",true).withVisibility(() -> "ModelSpin".equals(mode.getSelectedValue()));
   public final DoubleValue modelCenterX = (DoubleValue)new DoubleValue(this,"CenterX",0, -2, 2, 2).withVisibility(() -> "ModelSpin".equals(mode.getSelectedValue()));
   public final DoubleValue modelCenterY = (DoubleValue)new DoubleValue(this,"CenterY",-0.4, -2, 2, 2).withVisibility(() -> "ModelSpin".equals(mode.getSelectedValue()));
   public final DoubleValue modelCenterZ = (DoubleValue)new DoubleValue(this,"CenterZ",0, -2, 2, 2).withVisibility(() -> "ModelSpin".equals(mode.getSelectedValue()));
   public final BooleanValue rotation = (BooleanValue)new BooleanValue(this,"Rotation",false).withVisibility(() -> "XinXin".equals(mode.getSelectedValue()));
   public final DoubleValue rotationSpeed = (DoubleValue)new DoubleValue(this,"RotationSpeed",2, 1, 10, 0).withVisibility(() -> "XinXin".equals(mode.getSelectedValue()) && rotation.getValue());
   public final DoubleValue xinxinScale = (DoubleValue)new DoubleValue(this,"XinXin-Scale",1.0, 0.1, 2.0, 2).withVisibility(() -> "XinXin".equals(mode.getSelectedValue()));
   public final DoubleValue handItemScale = new DoubleValue(this,"ItemScale",0, -5, 5, 2);
   public final DoubleValue handX = new DoubleValue(this,"X",0, -5, 5, 2);
   public final DoubleValue handY = new DoubleValue(this,"Y",0, -5, 5, 2);
   public final DoubleValue handPosX = new DoubleValue(this,"PositionRotationX",0, -50, 50, 2);
   public final DoubleValue handPosY = new DoubleValue(this,"PositionRotationY",0, -50, 50, 2);
   public final DoubleValue handPosZ = new DoubleValue(this,"PositionRotationZ",0, -50, 50, 2);

   public Animations() { super("Animations","Animations",new Color(39,164,220),Categorys.RENDER); }
   public void updateEventSubscriptions() {}
   public void onEnable() { lastTime=0; angle=0; }
   public void onDisable() {}
   private long lastTime;
   private float angle;
   private float turn(double degreesPerSecond) {
      long now=System.nanoTime();
      if(lastTime!=0) angle=(float)((angle+Math.min(.1,(now-lastTime)*1e-9)*degreesPerSecond)%360);
      lastTime=now;
      return angle;
   }
   public void position() {
      translate(handX.getValue(),handY.getValue(),handItemScale.getValue());
      rotate((float)handPosX.getValue(),1,0,0);
      rotate((float)handPosY.getValue(),0,1,0);
      rotate((float)handPosZ.getValue(),0,0,1);
   }
   private void doBlockTransformations() {
        translate(-0.5f, 0.2f, 0f);
        rotate(30f, 0f, 1f, 0f);
        rotate(-80f, 1f, 0f, 0f);
        rotate(60f, 0f, 1f, 0f);
   }
   private void transformFirstPersonItem(float equipProgress,float swingProgress) {
        translate(0.56f, -0.52f, -0.71999997f);
        translate(0f, equipProgress * -0.6f, 0f);
        rotate(45f, 0f, 1f, 0f);
        float f = MathHelper.sin(swingProgress * swingProgress * 3.1415927f);
        float f1 = MathHelper.sin(MathHelper.sqrt_float(Math.max(0f,swingProgress)) * 3.1415927f);
        rotate(f * -20f, 0f, 1f, 0f);
        rotate(f1 * -20f, 0f, 0f, 1f);
        rotate(f1 * -80f, 1f, 0f, 0f);
        scale(0.4f, 0.4f, 0.4f);
   }
   public void block(float f1,float f) {
      switch(mode.getSelectedValue()) {
      case "OneSeven": {
        transformFirstPersonItem(f, f1);
        doBlockTransformations();
        translate(-0.5f, 0.2f, 0f);
        break;
      }
      case "Old": {
        transformFirstPersonItem(f, f1);
        doBlockTransformations();
        break;
      }
      case "OldPushdown": {
        translate(0.56, -0.52, -0.5);
        translate(0.0, -f * 0.3, 0.0);
        rotate(45.5f, 0f, 1f, 0f);
        float var3 = MathHelper.sin(0f);
        float var4 = MathHelper.sin(0f);
        rotate((var3 * -20f), 0f, 1f, 0f);
        rotate((var4 * -20f), 0f, 0f, 1f);
        rotate((var4 * -80f), 1f, 0f, 0f);
        scale(0.32, 0.32, 0.32);
        float var15 = MathHelper.sin((MathHelper.sqrt_float(f1) * 3.1415927f));
        rotate((-var15 * 125 / 1.75f), 3.95f, 0.35f, 8f);
        rotate(-var15 * 35, 0f, (var15 / 100f), -10f);
        translate(-1.0, 0.6, -0.0);
        rotate(30f, 0f, 1f, 0f);
        rotate(-80f, 1f, 0f, 0f);
        rotate(60f, 0f, 1f, 0f);
        glTranslated(1.05, 0.35, 0.4);
        break;
      }
      case "NewPushdown": {
        double x = handPosX.getValue() - 0.08;
        double y = handPosY.getValue() + 0.12;
        double z = handPosZ.getValue();
        translate(x, y, z);
        float var9 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        translate(0.0, 0.0, 0.0);
        transformFirstPersonItem(f / 1.4f, 0.0f);
        rotate(-var9 * 65.0f / 2.0f, var9 / 2.0f, 1.0f, 4.0f);
        rotate(-var9 * 60.0f, 1.0f, var9 / 3.0f, -0.0f);
        doBlockTransformations();
        scale(1.0, 1.0, 1.0);
        break;
      }
      case "Helium": {
        transformFirstPersonItem(f, 0.0f);
        float c0 = MathHelper.sin(f1 * f * 3.1415927f);
        float c1 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        rotate(-c1 * 55.0f, 30.0f, c0 / 5.0f, 0.0f);
        doBlockTransformations();
        break;
      }
      case "Argon": {
        transformFirstPersonItem(f / 2.5f, f1);
        float c2 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        float c3 = MathHelper.cos(MathHelper.sqrt_float(f) * 3.1415927f);
        rotate(c3 * 50.0f / 10.0f, -c2, -0.0f, 100.0f);
        rotate(c2 * 50.0f, 200.0f, -c2 / 2.0f, -0.0f);
        translate(0.0, 0.3, 0.0);
        doBlockTransformations();
        break;
      }
      case "Cesium": {
        float c4 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        rotate(-c4 * 10.0f / 20.0f, c4 / 2.0f, 0.0f, 4.0f);
        rotate(-c4 * 30.0f, 0.0f, c4 / 3.0f, 0.0f);
        rotate(-c4 * 10.0f, 1.0f, c4 / 10.0f, 0.0f);
        translate(0.0, 0.2, 0.0);
        doBlockTransformations();
        break;
      }
      case "Sulfur": {
        float c5 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        float c6 = MathHelper.cos(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        rotate(-c5 * 30.0f, c5 / 10.0f, c6 / 10.0f, 0.0f);
        translate(c5 / 1.5, 0.2, 0.0);
        doBlockTransformations();
        break;
      }
      case "Spin": {
        glTranslated(handPosX.getValue(),handPosY.getValue(),handPosZ.getValue());
        rotate(turn(360/.85),0,0,-.1f);
        transformFirstPersonItem(cancelEquip.getValue()?0:f/1.5f,0);
        doBlockTransformations();
        double factor=scale.getValue()+1;
        scale(factor,factor,factor);
        break;
      }
      case "ModelSpin": {
        double x=autoCenter.getValue()?0:modelCenterX.getValue();
        double y=autoCenter.getValue()?-.4:modelCenterY.getValue();
        double z=autoCenter.getValue()?0:modelCenterZ.getValue();
        glTranslated(x,y,z);
        rotate(turn(spinSpeed.getValue()),0,1,0);
        glTranslated(-x,-y,-z);
        transformFirstPersonItem(f,f1);
        doBlockTransformations();
        break;
      }
      case "Astolfo": {
        float var7 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(0.0f, 0.0f);
        translate(-0.08f, 0.12f, 0.0f);
        rotate(-var7 * 58.0f / 2.0f, var7 / 2.0f, 1.0f, 0.5f);
        rotate(-var7 * 43.0f, 1.0f, var7 / 3.0f, -0.0f);
        doBlockTransformations();
        break;
      }
      case "Ethereal": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(-0.05f, 0.2f, 0.2f);
        rotate(-var9 * 70.0f / 2.0f, -8.0f, -0.0f, 9.0f);
        rotate(-var9 * 70.0f, 1.0f, -0.4f, -0.0f);
        break;
      }
      case "Exhibition": {
        float var151 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        glTranslated(-0.03, (var151 * 0.062f), 0.0);
        glTranslated(0.025, 0.09615, 0.0);
        transformFirstPersonItem(f / 3f, 0.0f);
        rotate(-var151 * 9f, -var151 / 20f, -var151 / 20f, 1f);
        rotate(-var151 * 55f, 1.2f, var151 / 4f, 0.36f);
        if (mc.thePlayer.isSneaking()) {
            translate(-0.05, -0.05, 0.0);
        }
        doBlockTransformations();
        break;
      }
      case "Interia": {
        transformFirstPersonItem(0.05f, f1);
        translate(-0.5f, 0.5f, 0.0f);
        rotate(30.0f, 0.0f, 1.0f, 0.0f);
        rotate(-80.0f, 1.0f, 0.0f, 0.0f);
        rotate(60.0f, 0.0f, 1.0f, 0.0f);
        break;
      }
      case "Leaked": {
        float curve = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(0.0f, 0.0f);
        translate(0.08f, 0.02f, 0.0f);
        doBlockTransformations();
        rotate(-curve * 41f, 1.1f, 0.8f, -0.3f);
        break;
      }
      case "Moon": {
        float var8 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(0.0f, 0.0f);
        translate(-0.08f, 0.12f, 0.0f);
        rotate(-var8 * 65.0f / 2.0f, var8 / 2.0f, 1.0f, 4.0f);
        rotate(-var8 * 60.0f, 1.0f, var8 / 3.0f, -0.0f);
        doBlockTransformations();
        break;
      }
      case "OldExhibition": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        glTranslated(-0.04, 0.13, 0.0);
        transformFirstPersonItem(f / 2.5f, 0.0f);
        rotate(-var9 * 40.0f / 2.0f, var9 / 2.0f, 1.0f, 4.0f);
        rotate(-var9 * 30.0f, 1.0f, var9 / 3.0f, -0.0f);
        doBlockTransformations();
        break;
      }
      case "1.7": {
        transformFirstPersonItem(f, f1);
        doBlockTransformations();
        break;
      }
      case "Punch": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(0.1f, 0.2f, 0.3f);
        rotate(-var9 * 30.0f, -5.0f, 0.0f, 9.0f);
        rotate(-var9 * 10.0f, 1.0f, -0.4f, -0.5f);
        break;
      }
      case "Push": {
        float swingProgress = f1;
        float var9 = MathHelper.sin(swingProgress * swingProgress * 3.1415927f);
        float var151 = MathHelper.sin(MathHelper.sqrt_float(Math.max(0f,swingProgress)) * 3.1415927f);
        translate(0.56f, -0.52f, -0.71999997f);
        translate(0.0f, swingProgress * -0.6f, 0.0f);
        rotate(45.0f, 0.0f, 1.0f, 0.0f);
        rotate(var9 * -20.0f, 0.0f, 1.0f, 0.0f);
        rotate(var151 * -20.0f, 0.0f, 0.0f, 1.0f);
        scale(0.4f, 0.4f, 0.4f);
        doBlockTransformations();
        break;
      }
      case "Sigma": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f * 0.5f, 0f);
        rotate(-var9 * 55 / 2.0f, -8.0f, -0.0f, 9.0f);
        rotate(-var9 * 45f, 1.0f, var9 / 2, -0.0f);
        doBlockTransformations();
        glTranslated(1.2, 0.3, 0.5);
        break;
      }
      case "Slide": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(-0.4f, 0.3f, 0.0f);
        rotate(-var9 * 35.0f, -8.0f, -0.0f, 9.0f);
        rotate(-var9 * 70.0f, 1.0f, -0.4f, -0.0f);
        break;
      }
      case "Small": {
        translate(-0.01f, 0.03f, -0.24f);
        transformFirstPersonItem(0.0f, f1);
        doBlockTransformations();
        break;
      }
      case "Smooth": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f / 1.5f, 0.0f);
        doBlockTransformations();
        translate(-0.05f, 0.3f, 0.3f);
        rotate(-var9 * 140.0f, 8.0f, 0.0f, 8.0f);
        rotate(var9 * 90.0f, 8.0f, 0.0f, 8.0f);
        break;
      }
      case "Spinning": {
        glTranslated(-.04,.1,0);
        transformFirstPersonItem(f/2.5f,0);
        rotate(-90,1,0,.2f);
        rotate(turn(300),0,-1,0);
        break;
      }
      case "Stella": {
        transformFirstPersonItem(-0.1f, f1);
        translate(-0.5f, 0.4f, -0.2f);
        rotate(30.0f, 0.0f, 1.0f, 0.0f);
        rotate(-70.0f, 1.0f, 0.0f, 0.0f);
        rotate(40.0f, 0.0f, 1.0f, 0.0f);
        break;
      }
      case "Styles": {
        float var11 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(-0.05f, 0.2f, 0.0f);
        rotate(-var11 * 70.0f / 2.0f, -8.0f, -0.0f, 9.0f);
        rotate(-var11 * 70.0f, 1.0f, -0.4f, -0.0f);
        break;
      }
      case "Swaing": {
        float var154 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f / 2.0f, -0.2f);
        rotate(-var154 / 19.0f, var154 / 20.0f, -0.0f, 9.0f);
        rotate(-var154 * 30.0f, 10.0f, var154 / 50.0f, 0.0f);
        translate(-0.5f, 0.4f, 0.0f);
        rotate(30.0f, 0.0f, 1.0f, 0.0f);
        rotate(-80.0f, 1.0f, 0.0f, 0.0f);
        rotate(60.0f, 0.0f, 1.0f, 0.0f);
        break;
      }
      case "Swank": {
        float var151 = MathHelper.sin(MathHelper.sqrt_float(f1) * 3.1415927f);
        transformFirstPersonItem(f / 2.0f, f1);
        rotate(var151 * 30.0f, -var151, -0.0f, 9.0f);
        rotate(var151 * 40.0f, 1.0f, -var151, -0.0f);
        translate(-0.5f, 0.4f, 0.0f);
        rotate(30.0f, 0.0f, 1.0f, 0.0f);
        rotate(-80.0f, 1.0f, 0.0f, 0.0f);
        rotate(60.0f, 0.0f, 1.0f, 0.0f);
        break;
      }
      case "Swang": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(-0.1f, 0.2f, 0.0f);
        rotate(-var9 * 20.0f, 8.0f, 0.0f, 8.0f);
        rotate(var9 * 10.0f, 8.0f, 0.0f, 8.0f);
        break;
      }
      case "Swing": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(-0.2f, 0.2f, 0.0f);
        rotate(-var9 * 40.0f, 8.0f, 0.0f, 8.0f);
        rotate(var9 * 20.0f, 8.0f, 0.0f, 8.0f);
        break;
      }
      case "Swong": {
        float var9 = MathHelper.sin(f1 * f1 * 3.1415927f);
        transformFirstPersonItem(f, 0.0f);
        doBlockTransformations();
        translate(-0.3f, 0.2f, 0.0f);
        rotate(-var9 * 60.0f, 8.0f, 0.0f, 8.0f);
        rotate(var9 * 30.0f, 8.0f, 0.0f, 8.0f);
        break;
      }
      case "XinXin": {
        if(rotation.getValue()) rotate(turn(rotationSpeed.getValue()*62.5),0,1,0);
        glTranslated(0,.1,0);
        transformFirstPersonItem(f/2,0);
        double factor=xinxinScale.getValue();
        scale(factor,factor,factor);
        doBlockTransformations();
        break;
      }
      default: transformFirstPersonItem(f,f1); doBlockTransformations();
      }
   }
}
