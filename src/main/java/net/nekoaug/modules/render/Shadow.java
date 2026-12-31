package net.nekoaug.modules.render;

import net.nekoaug.utils.render.ShaderRenderPass;
import com.google.gson.JsonObject;
import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.utils.shader.ResourceShaderProgram;
import net.nekoaug.events.EventRenderEntity;
import net.nekoaug.render.RenderPassTask;
import net.nekoaug.render.HandItemEffects;
import net.nekoaug.ClientManagers;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.settings.ColorSetting;
import net.nekoaug.utils.render.ResizableFramebuffer;
import net.nekoaug.settings.options.ShadowItemOption;
import net.nekoaug.render.StencilUtil;
import net.nekoaug.utils.combat.TargetFilterPresets;
import net.nekoaug.utils.render.BlurShadowManager;
import net.nekoaug.events.listeners.RenderEntityListener;
import net.nekoaug.settings.property.ConfigSerializerProvider;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.utils.UnaryFunction;
import net.nekoaug.render.FramebufferStack;
import net.nekoaug.settings.options.EspRenderModeOption;
import net.nekoaug.settings.TargetSelectionSettings;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.EntityLivingBase;
import net.nekoaug.mmd.MmdManager;
import net.optifine.config.Config;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class Shadow extends Module implements TickListener, RenderEntityListener {
   public final StringValue shadowMode;
   public final BooleanValue customColor;
   public final ColorSetting shadowColor;
   public final DoubleValue sigma;
   public final BooleanValue shadowEntities;
   public final BooleanValue mmdSupport, mmdOcclusion;
   private Framebuffer mmdArmMask;
   private boolean armMaskValid;
   public final BooleanValue handItemCustom;
   public final StringValue handShadowMode;
   public final BooleanValue handCustomColor;
   public final ColorSetting handShadowColor;
   public final DoubleValue handSigma;
   public final BooleanValue handShadowEnabled;
   public final BooleanValue handTrail;
   public final DoubleValue trailLength;
   public final BooleanValue handFire;
   public final DoubleValue fireScale;
   private final TargetSelectionSettings entities;
   private final MultiOptionSetting itemsToShadow;
   public static final int SHADOW_DOWNSAMPLE = 2;
   private final Framebuffer horizontalPassFramebuffer;
   private final Framebuffer verticalPassFramebuffer;
   public final Framebuffer shadowMaskFramebuffer;
   private ResourceShaderProgram shadowShader;
   private String shadowShaderPath;
   public final Framebuffer handShadowMaskFramebuffer;
   public static final int TRAIL_BUCKETS = 4;
   private final Framebuffer[] handTrailMaskFramebuffers;
   private final boolean[] handTrailSubmittedBuckets = new boolean[TRAIL_BUCKETS];
   private boolean clearHandTrailPending = true;
   private ResourceShaderProgram handShadowShader;
   private String handShadowShaderPath;
   private ResourceShaderProgram handFinish;
   private final BooleanValue[] layers = new BooleanValue[4];
   private final DoubleValue[] speeds = new DoubleValue[4], strengths = new DoubleValue[4];
   private final BooleanValue trailFinish, trailFade;
   private final DoubleValue baseOpacity, trailSigma;
   public final BooleanValue flameSway;
   public final DoubleValue swaySpeed, flameWidth;
   private final ColorSetting finishStart, finishEnd;
   private final DoubleValue trailOpacity;
   public final DoubleValue flameOpacity;
   public final StringValue flameStyle;
   private boolean handShadowSubmitted;
   private boolean clearHandShadowPending = true;
   private boolean shadowSubmitted;
   private static boolean firstPersonHandRendering;

   public Shadow() {
      super("Shadow", "Schatten", new Color(170, 181, 182, 255), Categorys.RENDER);
      this.shadowMode = new StringValue(this, "ShadowMode", "Gaussian", new String[]{"Gaussian", "Box"});
      this.customColor = new BooleanValue(this, "CustomColor", true);
      ColorSetting colorSetting = new ColorSetting(this, "Color", new Color(0, 0, 0, 1));
      BooleanValue customColor2 = this.customColor;
      this.customColor.getClass();
      BooleanValue booleanValue = customColor2;
      this.shadowColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue.getValue());
      this.sigma = new DoubleValue(this, "Sigma", 5.0, 0.0, 30.0, 1);
      this.shadowEntities = new BooleanValue(this, "ShadowEntities", false);
      this.mmdOcclusion = new BooleanValue(this,"MMDOcclusion",true);
      this.mmdSupport = new BooleanValue(this, "MMDSupport", true);
      final BooleanValue handItemCustomSetting = new BooleanValue(this, "HandItemCustom", false);
      this.handItemCustom = handItemCustomSetting;
      this.handShadowMode = (StringValue)new StringValue(this, "HandShadowMode", "Gaussian", new String[]{"Gaussian", "Box"}).withVisibility(handItemCustomSetting::getValue);
      final BooleanValue handCustomColorSetting = (BooleanValue)new BooleanValue(this, "HandCustomColor", true).withVisibility(handItemCustomSetting::getValue);
      this.handCustomColor = handCustomColorSetting;
      this.handShadowColor = (ColorSetting)new ColorSetting(this, "HandShadowColor", new Color(0, 0, 0, 255)).withVisibility(() -> handItemCustomSetting.getValue() && handCustomColorSetting.getValue());
      this.handSigma = new DoubleValue(this, "HandSigma", 5.0, 0.0, 30.0, 1).visibleWhen(() -> handItemCustomSetting.getValue() || hasFinish());
      this.handShadowEnabled = (BooleanValue)new BooleanValue(this, "HandShadow", true).withVisibility(handItemCustomSetting::getValue);
      final BooleanValue handTrailSetting = new BooleanValue(this, "HandTrail", false);
      this.handTrail = handTrailSetting;
      this.trailLength = (DoubleValue)new DoubleValue(this, "TrailLength", 4.0, 1.0, 4.0, 0).withVisibility(handTrailSetting::getValue);
      final BooleanValue handFireSetting = new BooleanValue(this, "HandFire", false);
      this.handFire = handFireSetting;
      this.fireScale = (DoubleValue)new DoubleValue(this, "FireScale", 1.0, 0.2, 3.0, 2).withVisibility(handFireSetting::getValue);
      this.flameStyle = (StringValue)new StringValue(this, "FlameStyle", "Ember", new String[]{"Ember", "Soul", "Orchid"}).withVisibility(handFireSetting::getValue);
      this.flameOpacity = new DoubleValue(this, "FlameOpacity", 48, 0, 100, 0).visibleWhen(handFireSetting::getValue);
      this.trailOpacity = new DoubleValue(this, "TrailOpacity", 55, 0, 100, 0).visibleWhen(handTrailSetting::getValue);
      flameSway = (BooleanValue)new BooleanValue(this, "FlameSway", true).withVisibility(handFireSetting::getValue);
      swaySpeed = new DoubleValue(this, "FlameSpeed", 1, 0, 4, 2).visibleWhen(() -> handFire.getValue() && flameSway.getValue());
      flameWidth = new DoubleValue(this, "FlameWidth", 1, 0.1, 3, 2).visibleWhen(handFireSetting::getValue);
      trailFade = (BooleanValue)new BooleanValue(this, "TrailFade", true).withVisibility(handTrailSetting::getValue);
      trailSigma = new DoubleValue(this, "TrailSigma", 5, 0, 30, 1).visibleWhen(handTrailSetting::getValue);
      baseOpacity = new DoubleValue(this, "HandShadowOpacity", 100, 0, 100, 0).visibleWhen(() -> handItemCustom.getValue() && handShadowEnabled.getValue());
      String[] names = {"Aurora", "Inferno", "Prism", "Pulse"};
      for (int i = 0; i < names.length; i++) {
         BooleanValue layer = new BooleanValue(this, "Hand" + names[i], false);
         layers[i] = layer;
         speeds[i] = new DoubleValue(this, names[i] + "Speed", 1, 0, 4, 2).visibleWhen(layer::getValue);
         strengths[i] = new DoubleValue(this, names[i] + "Opacity", 82, 0, 100, 0).visibleWhen(layer::getValue);
      }
      this.finishStart = (ColorSetting)new ColorSetting(this, "FinishStart", new Color(61, 244, 221)).withVisibility(() -> layers[0].getValue() || layers[3].getValue());
      this.finishEnd = (ColorSetting)new ColorSetting(this, "FinishEnd", new Color(166, 102, 255)).withVisibility(() -> layers[0].getValue() || layers[3].getValue());
      trailFinish = (BooleanValue)new BooleanValue(this, "ApplyFinishToTrail", false).withVisibility(() -> handTrail.getValue() && hasFinish());
      TargetSelectionSettings targetSelectionSettings2 = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilterWithSelf()).withTargetsDisplayName("Entities");
      customColor2 = this.shadowEntities;
      this.shadowEntities.getClass();
      BooleanValue booleanValue2 = customColor2;
      this.entities = targetSelectionSettings2.withVisibility(() -> booleanValue2.getValue());
      this.itemsToShadow = new MultiOptionSetting(this, "ItemsToShadow", ShadowItemOption.values());
      this.horizontalPassFramebuffer = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, false, SHADOW_DOWNSAMPLE);
      this.verticalPassFramebuffer = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, false, SHADOW_DOWNSAMPLE);
      this.shadowMaskFramebuffer = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, true, SHADOW_DOWNSAMPLE);
      this.handShadowMaskFramebuffer = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, true, SHADOW_DOWNSAMPLE);
      this.handTrailMaskFramebuffers = new Framebuffer[TRAIL_BUCKETS];

      for (int i = 0; i < TRAIL_BUCKETS; i++) {
         this.handTrailMaskFramebuffers[i] = new ResizableFramebuffer(mc.displayWidth, mc.displayHeight, true, SHADOW_DOWNSAMPLE);
      }

      this.applyFramebufferFilters();
      this.ensureShaders();
   }

   private void applyFramebufferFilters() {
      ((ResizableFramebuffer)this.horizontalPassFramebuffer).setFilterPersistent(9729);
      ((ResizableFramebuffer)this.verticalPassFramebuffer).setFilterPersistent(9729);
      ((ResizableFramebuffer)this.shadowMaskFramebuffer).setFilterPersistent(9729);
      ((ResizableFramebuffer)this.handShadowMaskFramebuffer).setFilterPersistent(9729);

      for (int i = 0; i < TRAIL_BUCKETS; i++) {
         ((ResizableFramebuffer)this.handTrailMaskFramebuffers[i]).setFilterPersistent(9729);
      }
   }

   private void ensureShaders() {
      String shadowPath = this.getFragmentShaderPath();
      if (this.shadowShader == null || !shadowPath.equals(this.shadowShaderPath)) {
         if (this.shadowShader != null) {
            this.shadowShader.delete();
         }

         this.shadowShader = new ResourceShaderProgram("vertex.vert", shadowPath);
         this.shadowShaderPath = shadowPath;
      }

      String handPath = this.getHandFragmentShaderPath();
      if (this.handShadowShader == null || !handPath.equals(this.handShadowShaderPath)) {
         if (this.handShadowShader != null) {
            this.handShadowShader.delete();
         }

         this.handShadowShader = new ResourceShaderProgram("vertex.vert", handPath);
         this.handShadowShaderPath = handPath;
      }
   }

   private String getFragmentShaderPath() {
      if (this.shadowMode.getSelectedValue().equals("Box")) {
         String str;
         if (this.customColor.getValue()) {
            str = "boxShadow2.glsl";
         } else {
            short s = 15295;
            str = "boxShadow.glsl";
         }

         return str;
      } else {
         return this.customColor.getValue() ? "alphaBlur2.glsl" : "alphaBlur.glsl";
      }
   }

   private String getHandFragmentShaderPath() {
      if (this.handShadowMode.getSelectedValue().equals("Box")) {
         return this.handCustomColor.getValue() ? "boxShadow2.glsl" : "boxShadow.glsl";
      } else {
         return this.handCustomColor.getValue() ? "alphaBlur2.glsl" : "alphaBlur.glsl";
      }
   }

   private String getShadowMode() {
      return this.shadowMode.getSelectedValue();
   }

   private String getHandShadowMode() {
      return this.handShadowMode.getSelectedValue();
   }

   public static void setFirstPersonHandRendering(boolean flag) {
      firstPersonHandRendering = flag;
   }

   public static boolean isFirstPersonHandRendering() {
      return firstPersonHandRendering;
   }

   @Override
   public void onEnable() {
      this.ensureShaders();
      BlurShadowManager.shouldWarnIncompatibleSettings = true;
   }

   @Override
   public void onDisable() {
      this.handShadowSubmitted = false;
      this.shadowSubmitted = false;
      armMaskValid=false;
      this.clearHandShadowPending = true;
      for (int i = 0; i < TRAIL_BUCKETS; i++) {
         this.handTrailSubmittedBuckets[i] = false;
      }

      this.clearHandTrailPending = true;
      HandItemEffects.reset();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)31);
   }

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      JsonObject json2 = super.serialize(configSerializerProvider, json, unaryFunction);
      if (mc.isCallingFromMinecraftThread()) {
         this.ensureShaders();
      }

      return json2;
   }

   @Override
   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      super.deserialize(configSerializerProvider, json, flag, unaryFunction);
      if (mc.isCallingFromMinecraftThread()) {
         this.ensureShaders();
      }
   }

   @Override
   public void onTick2() {
      this.ensureShaders();
   }

   // Reset once per frame, not per entity: all visible models share the mask.
   public void beginFrame() {
      armMaskValid = false;
      clearHandShadowPending = clearHandTrailPending = true;
      handShadowSubmitted = shadowSubmitted = false;
      java.util.Arrays.fill(handTrailSubmittedBuckets, false);
      clearMainPending = true;
   }

   private boolean clearMainPending = true;

   public void markShadowSubmitted() {
      this.shadowSubmitted = true;
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      if (this.shadowEntities.getValue() && (!ClientManagers.moduleManager.esp.isToggled() || !EspRenderModeOption.VANILLA.isSelected())) {
         EntityLivingBase entity = event.getEntity();
         if (this.entities.getTargetFilter().matches(entity)) {
            BlurShadowManager.enableShadowOnce();
            BlurShadowManager.disableNormalPass();
            EntityLivingBase entity2 = event.getEntity();
            RendererLivingEntity renderer = event.getRenderer();
            boolean flag = !entity.isRenderNameTag();
            RenderPassTask renderPassTask = shaderRenderPass -> {
               event.renderEntityModel(entity2, renderer, entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)mc.getTimer().renderPartialTicks, entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)mc.getTimer().renderPartialTicks, entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)mc.getTimer().renderPartialTicks, true);
               BlurShadowManager.disableNormalPass();
            };
            BlurShadowManager.submitRenderTask(flag, renderPassTask);
         }
      }
   }

   public void onMmdEntityRendered(EntityLivingBase entity, double x, double y, double z, float bodyYaw, float partialTicks) {
      if (entity instanceof net.minecraft.entity.player.EntityPlayer && !BlurShadowManager.isInRenderPass()
            && !BlurShadowManager.isGuiLayerEnabled() && BlurShadowManager.isShadersCompatible()) {
         captureMmdArms(() -> MmdManager.INSTANCE.drawPose((net.minecraft.entity.player.EntityPlayer)entity, x,y,z,bodyYaw,true));
      }
      if (!this.isToggled() || !this.mmdSupport.getValue() || !this.shadowEntities.getValue()
            || !(entity instanceof net.minecraft.entity.player.EntityPlayer)
            || (ClientManagers.moduleManager.esp.isToggled() && EspRenderModeOption.VANILLA.isSelected())
            || !this.entities.getTargetFilter().matches(entity) || BlurShadowManager.isInRenderPass()
            || BlurShadowManager.isGuiLayerEnabled() || !BlurShadowManager.isShadersCompatible()
            || net.optifine.shaders.Shaders.isShadowPass || !Display.isActive()) return;

      // Draw now: queueing would allow another player to overwrite the prepared mesh.
      this.bindShadowMaskFramebuffer();
      try {
         this.markShadowSubmitted();
         MmdManager.INSTANCE.drawPose((net.minecraft.entity.player.EntityPlayer)entity, x, y, z, bodyYaw, true);
      } finally {
         this.unbindShadowMaskFramebuffer();
      }
   }

   public void captureMmdArms(Runnable draw) {
      if(!isToggled() || !mmdOcclusion.getValue() || !Display.isActive() || net.optifine.shaders.Shaders.isShadowPass) return;
      FramebufferStack.pushFramebuffer();
      GL11.glPushAttrib(GL11.GL_VIEWPORT_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT);
      try {
         if(mmdArmMask==null) mmdArmMask=new ResizableFramebuffer(mc.displayWidth,mc.displayHeight,true,1);
         if (!armMaskValid) {
            GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
            try {
               GL11.glDisable(GL11.GL_SCISSOR_TEST);
               GL11.glColorMask(true, true, true, true);
               GL11.glDepthMask(true);
               mmdArmMask.framebufferClear();
            } finally { GL11.glPopAttrib(); }
         }
         mmdArmMask.bindFramebuffer(true);
         draw.run();armMaskValid=true;
      } finally {
         FramebufferStack.popFramebuffer();GL11.glPopAttrib();
      }
   }

   public void beginHandShadowPass() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
      }

      if (this.clearHandShadowPending) {
         this.handShadowMaskFramebuffer.framebufferClear();
         this.clearHandShadowPending = false;
      }

      this.handShadowMaskFramebuffer.bindFramebuffer(true);
      this.handShadowSubmitted = true;
   }

   public void endHandShadowPass() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.popFramebuffer();
      } else {
         mc.getFramebuffer().bindFramebuffer(true);
      }
   }

   public void beginHandTrailShadowPass(int bucket) {
      int i = bucket < 0 ? 0 : (bucket >= TRAIL_BUCKETS ? TRAIL_BUCKETS - 1 : bucket);
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
      }

      if (this.clearHandTrailPending) {
         for (int j = 0; j < TRAIL_BUCKETS; j++) {
            this.handTrailMaskFramebuffers[j].framebufferClear();
         }

         this.clearHandTrailPending = false;
      }

      this.handTrailMaskFramebuffers[i].bindFramebuffer(true);
      this.handTrailSubmittedBuckets[i] = true;
   }

   public void endHandTrailShadowPass() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.popFramebuffer();
      } else {
         mc.getFramebuffer().bindFramebuffer(true);
      }
   }

   private void renderToShadowMask(Runnable runnable, boolean flag) {
      if (Display.isActive()) {
         this.bindShadowMaskFramebuffer();
         runnable.run();
         this.unbindShadowMaskFramebuffer();
         if (flag) {
            runnable.run();
         }
      }
   }

   public void bindShadowMaskFramebuffer() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
      }

      if (clearMainPending) {
         this.shadowMaskFramebuffer.framebufferClear();
         clearMainPending = false;
      }
      this.shadowMaskFramebuffer.bindFramebuffer(true);
   }

   public void unbindShadowMaskFramebuffer() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.popFramebuffer();
      } else {
         mc.getFramebuffer().bindFramebuffer(true);
      }
   }

   public void renderShadowOverlay(ScaledResolution sr) {
      if (Display.isActive()) {
         boolean handMaskValid = this.handShadowSubmitted;
         boolean mainSubmitted = this.shadowSubmitted;
         this.shadowSubmitted = false;
         if (mainSubmitted) {
            this.renderShadowOverlayPass(this.shadowMaskFramebuffer, this.horizontalPassFramebuffer, this.verticalPassFramebuffer, this.shadowShader, sr, this.shadowColor, this.sigma.getValue(), this.getShadowMode(), this.customColor.getValue(), true, null, 1.0F);
         }

         float maxAge = (float)(Math.min(4.0, this.trailLength.getValue()) * 50.0);

         for (int i = TRAIL_BUCKETS - 1; i >= 0; i--) {
            if (this.handTrailSubmittedBuckets[i]) {
               this.handTrailSubmittedBuckets[i] = false;
               float ageMid = (i + 0.5F) / (float)TRAIL_BUCKETS * maxAge;
               float fade = (float)trailOpacity.getValue() * 0.01F * (trailFade.getValue() ? 1.0f - ageMid / maxAge : 1.0f);
               this.renderShadowOverlayPass(this.handTrailMaskFramebuffers[i], this.horizontalPassFramebuffer, this.verticalPassFramebuffer, this.handShadowShader, sr, this.handShadowColor, this.trailSigma.getValue(), this.getHandShadowMode(), this.handCustomColor.getValue(), false, handMaskValid ? this.handShadowMaskFramebuffer : null, fade);
            }
         }

         if (this.handShadowSubmitted) {
            this.handShadowSubmitted = false;
            if (drawBaseHand() || hasFinish()) {
               this.renderShadowOverlayPass(this.handShadowMaskFramebuffer, this.horizontalPassFramebuffer, this.verticalPassFramebuffer, this.handShadowShader, sr, this.handShadowColor, this.handSigma.getValue(), this.getHandShadowMode(), this.handCustomColor.getValue(), false, null, 1.0F);
            } else {
               this.handShadowMaskFramebuffer.framebufferClear();
            }
         }
      }
   }

   private void renderShadowOverlayPass(Framebuffer maskFramebuffer, Framebuffer horizontalFramebuffer, Framebuffer verticalFramebuffer, ResourceShaderProgram shader, ScaledResolution sr, ColorSetting colorSetting, double sigmaValue, String modeName, boolean customColorValue, boolean main, Framebuffer stencilFramebuffer, float alpha) {
      if (main) {
         this.renderToShadowMask(() -> Gui.drawRect(-2001, -2001, -2000, -2000, Color.red.getRGB()), false);
      } else if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
         maskFramebuffer.bindFramebuffer(true);
         Gui.drawRect(-2001, -2001, -2000, -2000, Color.red.getRGB());
         FramebufferStack.popFramebuffer();
      } else {
         maskFramebuffer.bindFramebuffer(true);
         Gui.drawRect(-2001, -2001, -2000, -2000, Color.red.getRGB());
         mc.getFramebuffer().bindFramebuffer(true);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.pushMatrix();
      GlStateManager.enableAlpha();
      GlStateManager.alphaFunc(516, 0.0F);
      GlStateManager.blendFunc(770, 771);
      GlStateManager.enableDepth();
      GlStateManager.enableTexture2D();
      GlStateManager.disableLighting();
      double scaledWidthDouble = sr.getScaledWidth_double();
      double scaledHeightDouble = sr.getScaledHeight_double();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      shader.bind();
      float texelScale = (float)maskFramebuffer.framebufferWidth / (float)Math.max(1, mc.displayWidth);
      this.uploadShaderUniforms(shader, colorSetting, Math.max(0.35, sigmaValue * (double)texelScale), modeName, customColorValue, maskFramebuffer.framebufferTextureWidth, maskFramebuffer.framebufferTextureHeight);
      int n = (int)scaledWidthDouble;
      int n2 = (int)scaledHeightDouble;
      int n3 = n;
      this.renderBlurPass(shader, (byte)0, maskFramebuffer.framebufferTexture, horizontalFramebuffer, n3, n2);
      n = (int)scaledWidthDouble;
      int n4 = (int)scaledHeightDouble;
      int n5 = n;
      this.renderBlurPass(shader, (byte)1, horizontalFramebuffer.framebufferTexture, verticalFramebuffer, n5, n4);
      shader.unbind();
      mc.getFramebuffer().bindFramebuffer(true);
      Framebuffer stencilMask = stencilFramebuffer != null ? stencilFramebuffer : maskFramebuffer;
      StencilUtil.initStencilToWrite();
      StencilUtil.beginStencilWrite();
      this.drawFullscreenTexture(stencilMask.framebufferTexture, scaledWidthDouble, scaledHeightDouble);
      if(armMaskValid && mmdOcclusion.getValue()) {
         GL11.glPushAttrib(GL11.GL_DEPTH_BUFFER_BIT);
         try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            this.drawFullscreenTexture(mmdArmMask.framebufferTexture,scaledWidthDouble,scaledHeightDouble);
         } finally { GL11.glPopAttrib(); }
      }
      StencilUtil.readStencilBuffer(0);
      GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
      boolean hand = maskFramebuffer == handShadowMaskFramebuffer;
      if (!hand || drawBaseHand()) {
         if (hand) GlStateManager.color(1f, 1f, 1f, (float)baseOpacity.getValue() * 0.01f);
         this.drawFullscreenTexture(verticalFramebuffer.framebufferTexture, scaledWidthDouble, scaledHeightDouble);
      }
      if (!main && (hand || trailFinish.getValue()) && hasFinish()) {
         this.bindFinish(alpha, maskFramebuffer);
         try {
            this.drawFullscreenTexture(verticalFramebuffer.framebufferTexture, scaledWidthDouble, scaledHeightDouble);
         } finally {
            this.handFinish.unbind();
         }
      }
      StencilUtil.uninitStencilBuffer();
      GlStateManager.bindTexture(0);
      GlStateManager.alphaFunc(516, 0.2F);
      GlStateManager.disableAlpha();
      GlStateManager.popMatrix();
      GlStateManager.disableBlend();
      maskFramebuffer.framebufferClear();
      mc.getFramebuffer().bindFramebuffer(true);
      GlStateManager.resetColor();
   }

   public void renderBlurPass(int n, int n2, Framebuffer framebuffer, int n3, int n4) {
      this.renderBlurPass(this.shadowShader, n, n2, framebuffer, n3, n4);
   }

   private void renderBlurPass(ResourceShaderProgram shader, int n, int n2, Framebuffer framebuffer, int n3, int n4) {
      framebuffer.framebufferClear();
      framebuffer.bindFramebuffer(true);
      String str = "direction";
      GL20.glUniform2f(shader.getUniformLocation(str), (float)(1 - n), (float)n);
      GL11.glBindTexture(3553, n2);
      float f = (float)n3;
      float f3 = (float)n4;
      shader.drawFullscreenQuad(f, f3);
   }

   public void uploadShaderUniforms() {
      this.uploadShaderUniforms(this.shadowShader, this.shadowColor, this.sigma.getValue(), this.getShadowMode(), this.customColor.getValue(), this.shadowMaskFramebuffer.framebufferTextureWidth, this.shadowMaskFramebuffer.framebufferTextureHeight);
   }

   private void uploadShaderUniforms(ResourceShaderProgram shader, ColorSetting colorSetting, double sigmaValue, String modeName, boolean customColorValue, int textureWidth, int textureHeight) {
      String str = "texelSize";
      GL20.glUniform2f(shader.getUniformLocation(str), 1.0F / (float)Math.max(1, textureWidth), 1.0F / (float)Math.max(1, textureHeight));
      String str2 = "texture";
      GL20.glUniform1i(shader.getUniformLocation(str2), 0);
      float value = (float)sigmaValue;
      if (modeName.equals("Box")) {
         String str3 = "radius";
         GL20.glUniform1f(shader.getUniformLocation(str3), value);
         if (customColorValue) {
            colorSetting.getColorInt((byte)0);
            String str4 = "startColor";
            GL20.glUniform3f(shader.getUniformLocation(str4), colorSetting.getRedFloat(), colorSetting.getGreenFloat(), colorSetting.getBlueFloat());
         }
      } else if (modeName.equals("Gaussian")) {
         String str5 = "sigma";
         GL20.glUniform1f(shader.getUniformLocation(str5), value);
         if (customColorValue) {
            colorSetting.getColorInt((byte)0);
            String str6 = "startColor";
            GL20.glUniform3f(shader.getUniformLocation(str6), colorSetting.getRedFloat(), colorSetting.getGreenFloat(), colorSetting.getBlueFloat());
         }
      }
   }

   public boolean hasFinish() {
      for (BooleanValue layer : layers) if (layer.getValue()) return true;
      return false;
   }

   public boolean drawBaseHand() {
      return handItemCustom.getValue() ? handShadowEnabled.getValue() : ShadowItemOption.ITEMS_IN_HAND.isSelected();
   }

   private void bindFinish(float alpha, Framebuffer mask) {
      if (handFinish == null) handFinish = new ResourceShaderProgram("vertex.vert", "handFinish.glsl");
      handFinish.bind();
      GL20.glUniform1i(handFinish.getUniformLocation("image"), 0);
      GL20.glUniform2f(handFinish.getUniformLocation("pixel"), 1f / mask.framebufferWidth, 1f / mask.framebufferHeight);
      double time = System.nanoTime() * 1e-9;
      for (int i = 0; i < layers.length; i++) {
         float phase = (float)((time * speeds[i].getValue()) % (Math.PI * 2));
         float intensity = layers[i].getValue() ? alpha * (float)strengths[i].getValue() * 0.01f : 0f;
         GL20.glUniform2f(handFinish.getUniformLocation("layer" + i), phase, intensity);
      }
      finishStart.getColorInt(0); finishEnd.getColorInt(0);
      GL20.glUniform3f(handFinish.getUniformLocation("lo"), finishStart.getRedFloat(), finishStart.getGreenFloat(), finishStart.getBlueFloat());
      GL20.glUniform3f(handFinish.getUniformLocation("hi"), finishEnd.getRedFloat(), finishEnd.getGreenFloat(), finishEnd.getBlueFloat());
   }

   private void drawFullscreenTexture(int n, double d, double d2) {
      GlStateManager.enableBlend();
      GL11.glBindTexture(3553, n);
      net.nekoaug.utils.render.FullscreenQuadVbo.draw((float)d, (float)d2);
   }

}
