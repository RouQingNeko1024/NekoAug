package net.nekoaug.modules.render;

import net.minecraft.util.MovingObjectPosition;
import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.utils.render.ShaderRenderPass;
import net.nekoaug.settings.BlurShadowSettings;
import net.nekoaug.events.EventBlockOverlay;
import net.nekoaug.settings.ColorSetting;
import net.nekoaug.modules.render.helper.BlockOverlayFacingSwitchMap;
import net.nekoaug.events.listeners.BlockOverlayListener;
import net.nekoaug.render.RenderUtil;
import net.nekoaug.utils.render.ColorUtil;
import net.nekoaug.utils.render.BlurShadowManager;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.optifine.config.Config;
import net.optifine.shaders.Shaders;
import org.lwjgl.opengl.GL11;

public class BlockOverlay extends Module implements BlockOverlayListener {
   private final DoubleValue moveMs, appearMs, pulseSpeed;
   private final BooleanValue progress, pulse, faceAccent;
   private final ColorSetting accent, progressColor, outlineColor;
   private final BooleanValue animations, move, fadeIn, growIn, outline, ownOutline;
   private final DoubleValue growMs, startSize, pulseDepth, outlineOpacity;
   private AxisAlignedBB previous, destination;
   private java.lang.ref.WeakReference<Object> world;
   private long started, appeared, last;
   public final ColorSetting color2;
   public final BooleanValue blackLine;
   public final BooleanValue blockFill;
   public final DoubleValue lineWidth;
   public final BooleanValue inAdventureMode;
   public final BooleanValue onlyBlockFace;
   public final DoubleValue blockExpand;
   public final BlurShadowSettings blurShadowSettings;

   public BlockOverlay() {
       super("BlockOverlay", "Blocküberlag", new Color(26, 124, 173), Categorys.RENDER);
      this.color2 = new ColorSetting(this, "Color", new Color(21, 121, 230, 65));
      outline = new BooleanValue(this, "Outline", true);
      this.blackLine = (BooleanValue)new BooleanValue(this, "BlackLine", false).withVisibility(outline::getValue);
      ownOutline = (BooleanValue)new BooleanValue(this, "CustomOutline", false).withVisibility(() -> outline.getValue() && !blackLine.getValue());
      outlineColor = (ColorSetting)new ColorSetting(this, "OutlineColor", new Color(100, 205, 255)).withVisibility(() -> outline.getValue() && !blackLine.getValue() && ownOutline.getValue());
      outlineOpacity = new DoubleValue(this, "OutlineOpacity", 100, 0, 100, 0).visibleWhen(outline::getValue);
      this.blockFill = new BooleanValue(this, "BlockFill", true);
      this.lineWidth = new DoubleValue(this, "LineWidth", 5.0, 0.0, 10.0, 2).visibleWhen(outline::getValue);
      this.inAdventureMode = new BooleanValue(this, "InAdventureMode", true);
      this.onlyBlockFace = new BooleanValue(this, "OnlyBlockFace", false);
      this.blockExpand = new DoubleValue(this, "BlockExpand", 2.0, 0.8, 20.0, 2);
      animations = new BooleanValue(this, "Animations", true);
      move = (BooleanValue)new BooleanValue(this, "SmoothMove", true).withVisibility(animations::getValue);
      moveMs = new DoubleValue(this, "MoveMs", 115, 0, 500, 0).visibleWhen(() -> animations.getValue() && move.getValue());
      fadeIn = (BooleanValue)new BooleanValue(this, "FadeIn", true).withVisibility(animations::getValue);
      appearMs = new DoubleValue(this, "AppearMs", 145, 0, 500, 0).visibleWhen(() -> animations.getValue() && fadeIn.getValue());
      growIn = (BooleanValue)new BooleanValue(this, "GrowIn", true).withVisibility(animations::getValue);
      growMs = new DoubleValue(this, "GrowMs", 145, 0, 500, 0).visibleWhen(() -> animations.getValue() && growIn.getValue());
      startSize = new DoubleValue(this, "StartSize", 84, 0, 100, 0).visibleWhen(() -> animations.getValue() && growIn.getValue());
      pulse = (BooleanValue)new BooleanValue(this, "Pulse", false).withVisibility(animations::getValue);
      pulseSpeed = new DoubleValue(this, "PulseSpeed", 1, 0.1, 4, 1).visibleWhen(() -> animations.getValue() && pulse.getValue());
      pulseDepth = new DoubleValue(this, "PulseDepth", 44, 0, 100, 0).visibleWhen(() -> animations.getValue() && pulse.getValue());
      progress = new BooleanValue(this, "BreakProgress", true);
      progressColor = (ColorSetting)new ColorSetting(this, "ProgressColor", new Color(255, 188, 80, 110)).withVisibility(progress::getValue);
      faceAccent = new BooleanValue(this, "FaceAccent", true);
      accent = (ColorSetting)new ColorSetting(this, "Accent", new Color(84, 240, 200, 86)).withVisibility(faceAccent::getValue);
      this.blurShadowSettings = (new BlurShadowSettings(this)).disableBothByDefault();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      previous = destination = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)4);
   }

   @Override
   public void onBlockOverlay(EventBlockOverlay event) {
      if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.color(0.0F, 0.0F, 0.0F, 0.4F);
         GL11.glLineWidth(2.0F);
         GlStateManager.disableTexture2D();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }

         GlStateManager.depthMask(false);
         float f = 0.002F;
         BlockPos blockPos = mc.objectMouseOver.getBlockPos();
         Block block = mc.theWorld.getBlockState(blockPos).getBlock();
         if (block.getMaterial() != Material.air && mc.theWorld.getWorldBorder().contains(blockPos)) {
            block.setBlockBoundsBasedOnState(mc.theWorld, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            long now = System.nanoTime();
            double pad = blockExpand.getValue() / 1000.0;
            AxisAlignedBB goal = block.getSelectedBoundingBox(mc.theWorld, blockPos).expand(pad, pad, pad);
            EnumFacing face = mc.objectMouseOver.sideHit;
            if (onlyBlockFace.getValue() && face != null) goal = getFaceBoundingBox(goal, face);
            AxisAlignedBB bounds = animate(goal, now);
            double appear = animations.getValue() && fadeIn.getValue() ? ease(now - appeared, appearMs.getValue()) : 1;
            double intensity = animations.getValue() && pulse.getValue()
                  ? 1 - pulseDepth.getValue() * 0.005 * (1 - Math.cos(now * 1e-9 * pulseSpeed.getValue() * 3.0)) : 1;
            float opacity = (float)(appear * intensity);
            int tint = fade(color2.getColorInt(0), opacity);
            AxisAlignedBB box = bounds.offset(-mc.getRenderManager().getRenderPosX(), -mc.getRenderManager().getRenderPosY(), -mc.getRenderManager().getRenderPosZ());
            float damage = progress.getValue() && mc.playerController.isHittingBlock && blockPos.equals(mc.playerController.currentBlock)
                  ? Math.max(0, Math.min(1, mc.playerController.getCurBlockDamageMP())) : 0;
            AxisAlignedBB mining = damage > 0 ? grow(box, damage) : null;
            AxisAlignedBB highlight = faceAccent.getValue() && face != null ? getFaceBoundingBox(box, face) : null;
            int faceTint = highlight == null ? 0 : fade(accent.getColorInt(0), opacity);
            int miningTint = mining == null ? 0 : fade(progressColor.getColorInt(0), opacity);
            BlurShadowManager.enableOneShotPass(blurShadowSettings.isBlurActive(), blurShadowSettings.isShadowActive());
            BlurShadowManager.submitRenderTask(false, pass -> {
               renderOverlayPass(box, tint, pass, opacity);
               drawAccent(highlight, faceTint, pass);
               drawAccent(mining, miningTint, pass);
            });
            event.cancel();
         }

         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         if (Config.isShaderPackLoaded()) {
            Shaders.enableTexture2D();
         }

         GlStateManager.disableBlend();
      }
   }

   private void drawAccent(AxisAlignedBB bounds, int tint, ShaderRenderPass pass) {
      if (bounds == null || (tint >>> 24) == 0) return;
      RenderUtil.setGlColor(blurShadowSettings.resolvePassColor(pass, ColorUtil.resolvePassColor(pass, tint)));
      RenderUtil.drawFilledBox(bounds);
      GlStateManager.color(1, 1, 1, 1);
   }

   static double ease(long nanos, double ms) {
      if (ms <= 0) return 1;
      double t = Math.max(0, Math.min(1, nanos / (ms * 1e6)));
      return t * t * (3 - 2 * t);
   }

   private static int fade(int color, double alpha) {
      return (color & 0xffffff) | ((int)((color >>> 24) * alpha) << 24);
   }

   static AxisAlignedBB grow(AxisAlignedBB b, double amount) {
      double k = (amount - 1) * 0.5;
      return b.expand((b.maxX-b.minX)*k, (b.maxY-b.minY)*k, (b.maxZ-b.minZ)*k);
   }

   private AxisAlignedBB interpolate(long now) {
      if (!animations.getValue() || !move.getValue()) return previous = destination;
      double t = ease(now - started, moveMs.getValue());
      AxisAlignedBB a = previous, b = destination;
      if (t >= 1 || a == b) return b;
      return new AxisAlignedBB(a.minX+(b.minX-a.minX)*t, a.minY+(b.minY-a.minY)*t, a.minZ+(b.minZ-a.minZ)*t,
            a.maxX+(b.maxX-a.maxX)*t, a.maxY+(b.maxY-a.maxY)*t, a.maxZ+(b.maxZ-a.maxZ)*t);
   }

   private AxisAlignedBB animate(AxisAlignedBB goal, long now) {
      AxisAlignedBB d = destination;
      if (d == null || world.get() != mc.theWorld || now-last > 220000000L
            || Math.abs(d.minX-goal.minX)+Math.abs(d.minY-goal.minY)+Math.abs(d.minZ-goal.minZ) > 5) {
         previous = destination = goal;
         world = new java.lang.ref.WeakReference<Object>(mc.theWorld);
         started = appeared = now;
      } else if (d.minX != goal.minX || d.minY != goal.minY || d.minZ != goal.minZ
            || d.maxX != goal.maxX || d.maxY != goal.maxY || d.maxZ != goal.maxZ) {
         previous = interpolate(now);
         destination = goal;
         started = now;
      }
      last = now;
      AxisAlignedBB box = interpolate(now);
      if (!animations.getValue() || !growIn.getValue()) return box;
      double size = startSize.getValue() * 0.01;
      return grow(box, size + (1 - size) * ease(now - appeared, growMs.getValue()));
   }

   public static AxisAlignedBB getFaceBoundingBox(AxisAlignedBB box, EnumFacing facing) {
      switch (BlockOverlayFacingSwitchMap.ORDINAL_MAP[facing.ordinal()]) {
         case 1:
            return new AxisAlignedBB(box.minX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ);
         case 2:
            return new AxisAlignedBB(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ);
         case 3:
            return new AxisAlignedBB(box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
         case 4:
            return new AxisAlignedBB(box.minX, box.minY, box.minZ, box.minX, box.maxY, box.maxZ);
         case 5:
            return new AxisAlignedBB(box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ);
         case 6:
            return new AxisAlignedBB(box.minX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ);
         default:
            return null;
      }
   }

   public void renderBoundingBoxOverlay(AxisAlignedBB box, int n) {
      renderBoundingBoxOverlay(box, n, 1f);
   }

   private void renderBoundingBoxOverlay(AxisAlignedBB box, int n, float alpha) {
      if (this.blockFill.getValue()) {
         RenderUtil.setGlColor(n);
         RenderUtil.drawFilledBox(box);
      }

      if (outline.getValue() && this.lineWidth.getValue() > 0.0) {
         alpha *= (float)outlineOpacity.getValue() / 100f;
         if (this.blackLine.getValue()) {
            GlStateManager.color(0.0F, 0.0F, 0.0F, alpha);
         } else {
            RenderUtil.setGlColorWithAlpha(ownOutline.getValue() ? outlineColor.getColorInt(0) : n, alpha);
         }

         GL11.glLineWidth((float)this.lineWidth.getValue() / 2.0F);
         GL11.glEnable(2848);
         RenderGlobal.drawSelectionBoundingBox(box);
         GL11.glDisable(2848);
         GL11.glLineWidth(1.0F);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void renderOverlayPass(AxisAlignedBB box, int n, ShaderRenderPass shaderRenderPass, float alpha) {
      this.renderBoundingBoxOverlay(box, this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n)), alpha);
   }

}
