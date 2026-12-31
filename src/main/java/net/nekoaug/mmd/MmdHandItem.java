package net.nekoaug.mmd;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.nekoaug.mmd.core.animation.BoneAnimator;
import net.nekoaug.mmd.core.model.PmxBone;
import net.nekoaug.mmd.core.model.PmxModel;

/**
 * Renders the item the player is holding in the model's hand bone.
 *
 * <p>The bone's posed matrix is pushed onto the current stack (which already carries the model
 * translation / rotation / scale), so the item follows the hand exactly like a MMD accessory. The
 * item is drawn with the third-person transform because MMD hands point along -Z with the palm
 * facing the body.
 */
public final class MmdHandItem {
   private static final String[] RIGHT_HAND = new String[]{"右手首", "右手首2", "右腕", "右手"};
   private static final String[] LEFT_HAND = new String[]{"左手首", "左手首2", "左腕", "左手"};

   private final FloatBuffer matrixBuffer = net.minecraft.client.renderer.GLAllocation.createDirectFloatBuffer(16);
   private int rightHandIndex = -1;
   private int leftHandIndex = -1;
   private boolean resolved;
   private int logCount;
   private static final int VARIANT_COUNT = 6;
   private static volatile int variant = Integer.getInteger("nekoaug.mmd.itemvariant", 5).intValue();

   private int resolve(PmxModel model, String[] candidates) {
      for (int c = 0; c < candidates.length; c++) {
         for (int i = 0; i < model.bones.size(); i++) {
            if (candidates[c].equals(model.bones.get(i).name)) {
               return i;
            }
         }
      }

      return -1;
   }

   private void resolveBones(PmxModel model) {
      if (this.resolved) {
         return;
      }

      this.rightHandIndex = this.resolve(model, RIGHT_HAND);
      this.leftHandIndex = this.resolve(model, LEFT_HAND);
      this.resolved = true;
      System.out.println("[MMD] hand bones: right=" + this.rightHandIndex + " left=" + this.leftHandIndex);
   }

   /** Draws the held item; the caller must already have the model matrix stack active. */
   public void render(EntityPlayer player, PmxModel model, BoneAnimator animator, float scale) {
      ItemStack stack = player.getHeldItem();

      if (stack == null || animator == null) {
         return;
      }

      this.resolveBones(model);
      int hand = this.rightHandIndex;

      if (hand < 0) {
         hand = this.leftHandIndex;
      }

      if (hand < 0) {
         return;
      }

      float[] matrix = animator.getGlobalMatrix(hand);

      if (matrix == null) {
         return;
      }

      try {
         this.matrixBuffer.clear();
         this.matrixBuffer.put(matrix);
         this.matrixBuffer.flip();
         GlStateManager.pushMatrix();
         org.lwjgl.opengl.GL11.glMultMatrix(this.matrixBuffer);

         // MMD hand bone points down -Z; rotate so the item's handle sits in the palm and scale it
         // from model units (1 unit ~= 0.086 * scale blocks) back to roughly one block long.
         float itemScale = 1.0F / Math.max(0.01F, 0.086F * Math.abs(scale)) * 0.52F;

         // The bone matrix maps model space to the palm; the item then only needs to be scaled
         // back to block units and pushed slightly down the bone axis so the grip sits in the hand.
         GlStateManager.scale(itemScale, itemScale, itemScale);
         GlStateManager.translate(0.0F, 0.18F, 0.0F);
         applyOrientation();

         Minecraft minecraft = Minecraft.getMinecraft();
         if (!net.nekoaug.ClientManagers.moduleManager.cs2ka.render(player, stack, true, 0, player.isBlocking())) {
            minecraft.getRenderItem().renderItem(stack, ItemCameraTransforms.TransformType.THIRD_PERSON);
         }

         if (this.logCount < 4) {
            this.logCount++;
            System.out.println("[MMD] held item rendered: " + stack.getItem().getUnlocalizedName()
                  + " hand=" + hand + " itemScale=" + itemScale);
         }

         GlStateManager.popMatrix();
      } catch (Throwable throwable) {
         if (this.logCount < 8) {
            this.logCount++;
            System.out.println("[MMD] held item failed: " + throwable);
         }
      }
   }

   /** Six candidate grips, cycled at runtime by -Dnekoaug.mmd.itemtune for visual tuning. */
   private static void applyOrientation() {
      int index = variant;

      if (index < 0) {
         index = 0;
      }

      switch (index % VARIANT_COUNT) {
         case 0:
            break;
         case 1:
            GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            break;
         case 2:
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            break;
         case 3:
            GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
            break;
         case 4:
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            break;
         case 5:
            GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            break;
         default:
            break;
      }
   }

   public static void setVariant(int value) {
      variant = value;
   }

   public static int getVariant() {
      return variant;
   }

   public void reset() {
      this.resolved = false;
      this.rightHandIndex = -1;
      this.leftHandIndex = -1;
   }
}
