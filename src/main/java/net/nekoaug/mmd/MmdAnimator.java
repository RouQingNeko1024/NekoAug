package net.nekoaug.mmd;

import net.nekoaug.mmd.core.animation.AnimationController;
import net.nekoaug.mmd.core.animation.VmdAnimation;
import net.nekoaug.mmd.core.model.PmxBone;
import net.nekoaug.mmd.core.model.PmxModel;

/**
 * Drives one action animation at a time and cross-fades between actions.
 *
 * <p>Switching snapshots the pose that is currently on screen, plays the new animation from frame
 * zero and blends the snapshot back out over {@link #BLEND_TIME} seconds. That avoids the visible
 * pop that a hard switch produces, at the cost of the outgoing pose being frozen for that fraction
 * of a second.
 */
public final class MmdAnimator {
   private static final float BLEND_TIME = 0.22F;

   private final PmxModel model;
   private final AnimationController controller;

   private String action = "";
   private boolean hasAnimation;
   private float blend = 1.0F;
   private float[] snapshotRotation;
   private float[] snapshotTranslation;
   private boolean hasSnapshot;
   private int switchCount;
   private float clipLength;
   private boolean loopAction = true;

   public MmdAnimator(PmxModel model) {
      this.model = model;
      this.controller = new AnimationController(model);
   }

   public AnimationController getController() {
      return this.controller;
   }

   public String getAction() {
      return this.action;
   }

   public int getSwitchCount() {
      return this.switchCount;
   }

   public boolean hasAnimation() {
      return this.hasAnimation;
   }

   public boolean isBlending() {
      return this.blend < 1.0F;
   }

   /** Switches to an action, cross-fading from whatever is on screen right now. */
   public void setAction(String action, VmdAnimation animation) {
      this.setAction(action, animation, true);
   }

   public void setAction(String action, VmdAnimation animation, boolean loop) {
      if (animation == null) {
         return;
      }

      if (action != null && action.equals(this.action) && this.hasAnimation) {
         return;
      }

      this.captureSnapshot();
      this.controller.clearAnimations();
      this.controller.addAnimation(animation);
      this.clipLength = clipLength(animation);
      this.controller.setFrame(0.0F);
      this.controller.play();
      this.action = action == null ? "" : action;
      this.loopAction = loop;
      this.hasAnimation = true;
      this.blend = 0.0F;
      this.switchCount++;
   }

   /**
    * Advances the current animation and blends the previous pose out.
    *
    * @param deltaTime seconds since the previous frame
    * @param speedScale playback speed multiplier for the current action
    * @param loop whether the action repeats
    */
   public void update(float deltaTime, float speedScale, boolean loop) {
      if (!this.hasAnimation) {
         return;
      }

      this.controller.setSpeed(speedScale);
      this.controller.update(deltaTime);
      this.controller.applyAnimation();

      if (this.blend < 1.0F) {
         this.blend = Math.min(1.0F, this.blend + deltaTime / BLEND_TIME);
         this.blendPose(this.blend);

         if (this.blend >= 1.0F) {
            this.hasSnapshot = false;
         }
      }

      if (this.loopAction && loop && this.clipLength > 0.05F) {
         float frame = this.controller.getFrame();

         if (frame > this.clipLength) {
            this.controller.setFrame(frame % this.clipLength);
         }
      }
   }

   /** Replays the current clip from frame zero, used for repeated attack swings. */
   public void restart() {
      if (!this.hasAnimation) {
         return;
      }

      this.controller.setFrame(0.0F);
      this.controller.play();
      this.blend = 1.0F;
      this.hasSnapshot = false;
   }

   public boolean isLooping() {
      return this.loopAction;
   }

   public boolean isFinished() {
      return !this.loopAction && this.clipLength > 0.0F && this.controller.getFrame() >= this.clipLength;
   }

   /** Wraps long action clips so the walk cycle keeps repeating even for long sessions. */
   public void wrapFrame(float length) {
      if (!this.hasAnimation || length <= 0.0F) {
         return;
      }

      float frame = this.controller.getFrame();

      if (frame > length) {
         this.controller.setFrame(frame % length);
      }
   }

   private static float clipLength(VmdAnimation animation) {
      float max = 0.0F;

      for (int i = 0; i < animation.boneKeyframes.size(); i++) {
         max = Math.max(max, animation.boneKeyframes.get(i).frame);
      }

      for (int i = 0; i < animation.morphKeyframes.size(); i++) {
         max = Math.max(max, animation.morphKeyframes.get(i).frame);
      }

      return max;
   }

   public float getClipLength() {
      return this.clipLength;
   }

   private void captureSnapshot() {
      if (this.model == null || this.model.bones == null) {
         return;
      }

      int count = this.model.bones.size();
      this.snapshotRotation = new float[count * 4];
      this.snapshotTranslation = new float[count * 3];

      for (int i = 0; i < count; i++) {
         PmxBone bone = this.model.bones.get(i);

         if (bone.rotation != null && bone.rotation.length >= 4) {
            System.arraycopy(bone.rotation, 0, this.snapshotRotation, i * 4, 4);
         } else {
            this.snapshotRotation[i * 4 + 3] = 1.0F;
         }

         if (bone.translation != null && bone.translation.length >= 3) {
            System.arraycopy(bone.translation, 0, this.snapshotTranslation, i * 3, 3);
         }
      }

      this.hasSnapshot = true;
   }

   private void blendPose(float weight) {
      if (!this.hasSnapshot || this.snapshotRotation == null || this.snapshotTranslation == null) {
         return;
      }

      int count = this.model.bones.size();

      for (int i = 0; i < count; i++) {
         PmxBone bone = this.model.bones.get(i);

         if (bone.rotation != null && bone.rotation.length >= 4) {
            blendQuaternion(bone.rotation, this.snapshotRotation, i * 4, weight);
         }

         if (bone.translation != null && bone.translation.length >= 3) {
            bone.translation[0] = lerp(this.snapshotTranslation[i * 3], bone.translation[0], weight);
            bone.translation[1] = lerp(this.snapshotTranslation[i * 3 + 1], bone.translation[1], weight);
            bone.translation[2] = lerp(this.snapshotTranslation[i * 3 + 2], bone.translation[2], weight);
         }
      }
   }

   /** Normalised lerp: cheap and visually indistinguishable from slerp for short blends. */
   private static void blendQuaternion(float[] live, float[] snapshot, int offset, float weight) {
      float x0 = snapshot[offset];
      float y0 = snapshot[offset + 1];
      float z0 = snapshot[offset + 2];
      float w0 = snapshot[offset + 3];
      float x1 = live[0];
      float y1 = live[1];
      float z1 = live[2];
      float w1 = live[3];

      if (x0 * x1 + y0 * y1 + z0 * z1 + w0 * w1 < 0.0F) {
         x0 = -x0;
         y0 = -y0;
         z0 = -z0;
         w0 = -w0;
      }

      float x = lerp(x0, x1, weight);
      float y = lerp(y0, y1, weight);
      float z = lerp(z0, z1, weight);
      float w = lerp(w0, w1, weight);
      float length = (float)Math.sqrt(x * x + y * y + z * z + w * w);

      if (length < 1.0E-5F) {
         live[0] = 0.0F;
         live[1] = 0.0F;
         live[2] = 0.0F;
         live[3] = 1.0F;
         return;
      }

      live[0] = x / length;
      live[1] = y / length;
      live[2] = z / length;
      live[3] = w / length;
   }

   private static float lerp(float a, float b, float t) {
      return a + (b - a) * t;
   }
}
