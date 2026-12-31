package net.nekoaug.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.nekoaug.ClientManagers;
import net.nekoaug.modules.render.Shadow;
import net.nekoaug.utils.render.BlurShadowManager;
import org.lwjgl.opengl.GL11;

public final class HandItemEffects {
   private static final List<TrailFrame> trail = new ArrayList();
   private static final float[] matrixBuffer = new float[16];
   private static final FloatBuffer matrixScratch = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();

   private HandItemEffects() {
   }

   public static void reset() {
      trail.clear();
   }

   public static void render(RenderItem renderItem, ItemStack stack, IBakedModel model) {
      if (stack != null && model != null) {
         Shadow shadow = ClientManagers.moduleManager.shadow;
         if (shadow != null && shadow.isToggled()) {
            long now = System.nanoTime() / 1000000L;
            boolean trailEnabled = shadow.handTrail.getValue();
            if (!trailEnabled) {
               trail.clear();
            } else {
               long maxAge = (long)(shadow.trailLength.getValue() * 50.0);
               if (maxAge < 50L) {
                  maxAge = 50L;
               }

               if (maxAge > 200L) {
                  maxAge = 200L;
               }

               Iterator<TrailFrame> iterator = trail.iterator();

               while (iterator.hasNext()) {
                  TrailFrame frame = iterator.next();
                  if (now - frame.time > maxAge) {
                     iterator.remove();
                  }
               }

               for (TrailFrame frame : trail) {
                  float progress = (float)(now - frame.time) / (float)maxAge;
                  if (progress >= 0.0F && progress < 1.0F) {
                     int bucket = (int)(progress * Shadow.TRAIL_BUCKETS);
                     if (bucket >= Shadow.TRAIL_BUCKETS) {
                        bucket = Shadow.TRAIL_BUCKETS - 1;
                     }

                     GlStateManager.matrixMode(GL11.GL_MODELVIEW);
                     GlStateManager.pushMatrix();
                     GlStateManager.loadIdentity();
                     matrixScratch.clear();
                     matrixScratch.put(frame.matrix);
                     matrixScratch.flip();
                     GL11.glMultMatrix(matrixScratch);
                     BlurShadowManager.enableShadowOnce();
                     BlurShadowManager.disableNormalPass();
                     int b = bucket;
                     BlurShadowManager.submitHandTrailShadowTask(b, true, pass -> renderItem.renderShadowTrailModel(frame.model, frame.stack));
                     GlStateManager.popMatrix();
                  }
               }

               // Bound the number of model replays even on high-refresh displays.
               if (trail.isEmpty() || now - trail.get(trail.size() - 1).time >= Math.max(8L, maxAge / 12L)) {
                  captureMatrix(matrixBuffer);
                  trail.add(new TrailFrame(matrixBuffer.clone(), model, stack, now));
               }
            }

            if (shadow.handFire.getValue()) {
               drawFire(shadow);
            }
         }
      }
   }

   private static void captureMatrix(float[] target) {
      matrixScratch.clear();
      GL11.glGetFloat(2982, matrixScratch);
      matrixScratch.clear();
      matrixScratch.get(target);
   }

   private static void drawFire(Shadow shadow) {
      Minecraft mc = Minecraft.getMinecraft();
      TextureAtlasSprite sprite = mc.getTextureMapBlocks().getAtlasSprite("minecraft:blocks/fire_layer_1");
      if (sprite != null) {
         mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         float scale = (float)shadow.fireScale.getValue();
         float width = 0.36F * scale * (float)shadow.flameWidth.getValue();
         float bottom = -0.4F * scale;
         float top = 0.6F * scale;
         float time = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
         float sway = shadow.flameSway.getValue() ? MathHelper.sin(time * 3.1F * (float)shadow.swaySpeed.getValue()) * 0.06F * scale : 0f;
         float minU = sprite.getMinU();
         float maxU = sprite.getMaxU();
         float minV = sprite.getMinV();
         float maxV = sprite.getMaxV();
         Tessellator tessellator = Tessellator.getInstance();
         WorldRenderer worldRenderer = tessellator.getWorldRenderer();
         String style = shadow.flameStyle.getSelectedValue();
         boolean soul = "Soul".equals(style), violet = "Orchid".equals(style);
         float r = soul ? 0.25f : 1f, g = violet ? 0.36f : 0.86f, b = soul || violet ? 1f : 0.42f;
         float opacity = (float)shadow.flameOpacity.getValue() * 0.01f;
         GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
         try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.01f);
            GL11.glDepthMask(false);
            worldRenderer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            for (int i = 0; i < 4; i++) {
               double ang = Math.PI * 0.25 * (double)i;
               float cx = (float)Math.cos(ang);
               float sz = (float)Math.sin(ang);
               worldRenderer.pos((double)(-width * cx), (double)bottom, (double)(-width * sz)).tex((double)minU, (double)maxV).color(r, g, b, opacity).endVertex();
               worldRenderer.pos((double)(width * cx), (double)bottom, (double)(width * sz)).tex((double)maxU, (double)maxV).color(r, g, b, opacity).endVertex();
               worldRenderer.pos((double)((width + sway) * cx), (double)top, (double)((width + sway) * sz)).tex((double)maxU, (double)minV).color(r, g * 0.52f, b, 0f).endVertex();
               worldRenderer.pos((double)((-width + sway) * cx), (double)top, (double)((-width + sway) * sz)).tex((double)minU, (double)minV).color(r, g * 0.52f, b, 0f).endVertex();
            }
            tessellator.draw();
         } finally {
            GL11.glPopAttrib();
         }
      }
   }

   private static final class TrailFrame {
      private final float[] matrix;
      private final IBakedModel model;
      private final ItemStack stack;
      private final long time;

      private TrailFrame(float[] matrix, IBakedModel model, ItemStack stack, long time) {
         this.matrix = matrix;
         this.model = model;
         this.stack = stack;
         this.time = time;
      }
   }
}
