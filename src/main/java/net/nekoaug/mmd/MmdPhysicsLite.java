package net.nekoaug.mmd;

import net.nekoaug.mmd.core.model.PmxBone;
import net.nekoaug.mmd.core.model.PmxModel;
import net.nekoaug.mmd.core.model.PmxRigidBody;

/**
 * Secondary motion (hair / skirt / sleeves) for physics-driven PMX bones.
 *
 * <p>The model is a damped spring per body that is dragged by everything the character does:
 * <ul>
 *   <li>the animated bone translation (the pose itself),</li>
 *   <li>the player's world movement, converted into model space, so cloth trails behind walking,
 *       falling and jumping,</li>
 *   <li>body rotation, expressed as the tangential velocity {@code omega x r} of each body, so
 *       cloth swings when the player turns.</li>
 * </ul>
 *
 * <p>Offsets are applied as a difference against the animated pose (never accumulated), and the
 * spring target is the physically expected lag rather than a constant droop, which is what makes
 * the motion settle instead of creeping downwards.
 */
public final class MmdPhysicsLite {
   private static final float MAX_OFFSET = 2.2F;
   private static final float MAX_SPEED = 40.0F;
   private static final float GRAVITY = -7.0F;
   private static final float TRAIL = 0.016F;
   private static final float POSITION_INERTIA = 0.35F;
   private static final float VELOCITY_SMOOTHING = 9.0F;

   private final PmxModel model;
   private final int[] boneIndices;
   private final float[] stiffness;
   private final float[] damping;
   private final boolean[] hanging;
   private final float[] phase;
   private final float[][] target;
   private final float[][] offset;
   private final float[][] velocity;
   private final float[][] applied;
   private final boolean[] hasApplied;
   private final float[] prevPosition;
   private final float[] curPosition;

   private final float[] externalVelocity = new float[3];
   private final float[] smoothedVelocity = new float[3];
   private final float[] smoothedYawRate = new float[1];

   private float bodyYaw;
   private float previousYaw;
   private boolean hasYaw;
   private boolean primed;
   private int steps;

   public MmdPhysicsLite(PmxModel model) {
      this.model = model;
      int count = 0;

      for (int i = 0; i < model.rigidBodies.size(); i++) {
         PmxRigidBody body = model.rigidBodies.get(i);
         if (body.type != 0 && body.boneIndex >= 0 && body.boneIndex < model.bones.size()) {
            count++;
         }
      }

      this.boneIndices = new int[count];
      this.stiffness = new float[count];
      this.damping = new float[count];
      this.hanging = new boolean[count];
      this.phase = new float[count];
      this.target = new float[count][3];
      this.offset = new float[count][3];
      this.velocity = new float[count][3];
      this.applied = new float[count][3];
      this.hasApplied = new boolean[count];
      this.prevPosition = new float[model.bones.size() * 3];
      this.curPosition = new float[model.bones.size() * 3];

      int k = 0;

      for (int i = 0; i < model.rigidBodies.size(); i++) {
         PmxRigidBody body = model.rigidBodies.get(i);
         if (body.type == 0 || body.boneIndex < 0 || body.boneIndex >= model.bones.size()) {
            continue;
         }

         PmxBone bone = model.bones.get(body.boneIndex);
         float mass = Math.max(0.05F, Math.min(body.mass, 30.0F));
         boolean hangs = isHanging(bone);

         this.boneIndices[k] = body.boneIndex;
         this.hanging[k] = hangs;
         this.phase[k] = (float)(body.boneIndex * 0.7D % 6.283185307179586D);

         // Hanging parts swing further and slower; clothing on the torso stays tighter.
         float base = hangs ? 42.0F : 78.0F;
         this.stiffness[k] = Math.max(14.0F, Math.min(120.0F, base / (0.6F + mass * 0.4F)));

         // Damping ratio around 0.3: visible swing that still settles within a few frames.
         float ratio = hangs ? 0.30F : 0.42F;
         this.damping[k] = 2.0F * ratio * (float)Math.sqrt(this.stiffness[k] * (0.6F + mass * 0.4F));
         k++;
      }

      System.out.println("[MMD] physics bodies=" + count + " hanging=" + countHanging(this.hanging));
   }

   private static int countHanging(boolean[] values) {
      int n = 0;

      for (int i = 0; i < values.length; i++) {
         if (values[i]) {
            n++;
         }
      }

      return n;
   }

   /** A body counts as hanging when its bone sits noticeably below the bone it is attached to. */
   private boolean isHanging(PmxBone bone) {
      int parent = bone.parentIndex;

      if (parent < 0 || parent >= this.model.bones.size()) {
         return bone.position[1] < 6.0F;
      }

      return bone.position[1] < this.model.bones.get(parent).position[1] - 0.4F;
   }

   public int getBodyCount() {
      return this.boneIndices.length;
   }

   /**
    * Feeds the player's movement in model space (MMD units per second, Y up) so cloth trails
    * behind walking, falling and jumping.
    */
   public void setExternalMotion(float vx, float vy, float vz) {
      this.externalVelocity[0] = vx;
      this.externalVelocity[1] = vy;
      this.externalVelocity[2] = vz;
   }

   /** Feeds the body yaw so turning produces a tangential swing on top of the translation lag. */
   public void setBodyYaw(float yaw) {
      this.bodyYaw = yaw;
   }

   public void step(float deltaTime) {
      if (this.boneIndices.length == 0) {
         return;
      }

      float dt = Math.max(0.001F, Math.min(deltaTime, 0.05F));

      for (int i = 0; i < this.boneIndices.length; i++) {
         if (this.hasApplied[i]) {
            PmxBone bone = this.model.bones.get(this.boneIndices[i]);
            if (bone.translation != null) {
               bone.translation[0] -= this.applied[i][0];
               bone.translation[1] -= this.applied[i][1];
               bone.translation[2] -= this.applied[i][2];
            }

            this.hasApplied[i] = false;
         }
      }

      for (int i = 0; i < this.model.bones.size(); i++) {
         PmxBone bone = this.model.bones.get(i);
         this.curPosition[i * 3] = bone.translation == null ? 0.0F : bone.translation[0];
         this.curPosition[i * 3 + 1] = bone.translation == null ? 0.0F : bone.translation[1];
         this.curPosition[i * 3 + 2] = bone.translation == null ? 0.0F : bone.translation[2];
      }

      if (!this.primed) {
         System.arraycopy(this.curPosition, 0, this.prevPosition, 0, this.curPosition.length);
         this.primed = true;
         this.hasYaw = true;
         return;
      }

      float smoothing = 1.0F - (float)Math.exp(-VELOCITY_SMOOTHING * dt);
      float yawRate = this.hasYaw ? degreesToRadians(wrapDegrees(this.bodyYaw - this.previousYaw)) / dt : 0.0F;
      this.previousYaw = this.bodyYaw;
      this.hasYaw = true;
      this.smoothedYawRate[0] += (yawRate - this.smoothedYawRate[0]) * smoothing;

      for (int axis = 0; axis < 3; axis++) {
         this.smoothedVelocity[axis] += (this.externalVelocity[axis] - this.smoothedVelocity[axis]) * smoothing;
      }

      for (int j = 0; j < this.boneIndices.length; j++) {
         int index = this.boneIndices[j];
         PmxBone bone = this.model.bones.get(index);
         float[] off = this.offset[j];
         float[] vel = this.velocity[j];
         float[] tgt = this.target[j];

         float bodyVelX = (this.curPosition[index * 3] - this.prevPosition[index * 3]) / dt;
         float bodyVelY = (this.curPosition[index * 3 + 1] - this.prevPosition[index * 3 + 1]) / dt;
         float bodyVelZ = (this.curPosition[index * 3 + 2] - this.prevPosition[index * 3 + 2]) / dt;

         float restX = bone.position[0];
         float restZ = bone.position[2];
         float omega = this.smoothedYawRate[0];

         // Velocity of this body caused by the body rotating around its own vertical axis.
         float spinX = omega * restZ;
         float spinZ = -omega * restX;

         float lagX = -(this.smoothedVelocity[0] + spinX) * TRAIL;
         float lagY = -this.smoothedVelocity[1] * TRAIL * 0.6F;
         float lagZ = -(this.smoothedVelocity[2] + spinZ) * TRAIL;

         float idle = 0.018F * (float)Math.sin(this.steps * 0.06F + this.phase[j]);
         lagX += idle;
         lagZ += idle * 0.6F;

         tgt[0] = clamp(lagX, 1.1F);
         tgt[1] = clamp(lagY, 0.8F);
         tgt[2] = clamp(lagZ, 1.1F);

         float gravity = this.hanging[j] ? GRAVITY : GRAVITY * 0.12F;
         float forceX = -this.stiffness[j] * (off[0] - tgt[0]) - this.damping[j] * vel[0] - POSITION_INERTIA * bodyVelX;
         float forceY = -this.stiffness[j] * (off[1] - tgt[1]) - this.damping[j] * vel[1] - POSITION_INERTIA * bodyVelY + gravity;
         float forceZ = -this.stiffness[j] * (off[2] - tgt[2]) - this.damping[j] * vel[2] - POSITION_INERTIA * bodyVelZ;

         vel[0] = clamp(vel[0] + forceX * dt, MAX_SPEED);
         vel[1] = clamp(vel[1] + forceY * dt, MAX_SPEED);
         vel[2] = clamp(vel[2] + forceZ * dt, MAX_SPEED);
         off[0] += vel[0] * dt;
         off[1] += vel[1] * dt;
         off[2] += vel[2] * dt;

         float length = (float)Math.sqrt(off[0] * off[0] + off[1] * off[1] + off[2] * off[2]);

         if (length > MAX_OFFSET) {
            float scale = MAX_OFFSET / length;
            off[0] *= scale;
            off[1] *= scale;
            off[2] *= scale;
            vel[0] *= 0.4F;
            vel[1] *= 0.4F;
            vel[2] *= 0.4F;
         }

         if (bone.translation == null || bone.translation.length < 3) {
            bone.translation = new float[3];
         }

         bone.translation[0] += off[0];
         bone.translation[1] += off[1];
         bone.translation[2] += off[2];
         this.applied[j][0] = off[0];
         this.applied[j][1] = off[1];
         this.applied[j][2] = off[2];
         this.hasApplied[j] = true;
      }

      System.arraycopy(this.curPosition, 0, this.prevPosition, 0, this.curPosition.length);
      this.steps++;
      if (this.steps % 60 == 0) {
         this.log();
      }
   }


   private void log() {
      float maxOffset = 0.0F;
      float maxTarget = 0.0F;

      for (int i = 0; i < this.offset.length; i++) {
         maxOffset = Math.max(maxOffset, length(this.offset[i]));
         maxTarget = Math.max(maxTarget, length(this.target[i]));
      }

      System.out.println("[MMD] physics step=" + this.steps + " bodies=" + this.offset.length
            + " maxOffset=" + maxOffset + " maxTarget=" + maxTarget
            + " extVel=" + (int)this.smoothedVelocity[0] + "," + (int)this.smoothedVelocity[2]
            + " yawRate=" + (int)(this.smoothedYawRate[0] * 100.0F) / 100.0F);
   }

   private static float length(float[] v) {
      return (float)Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
   }

   private static float clamp(float value, float limit) {
      return value > limit ? limit : (value < -limit ? -limit : value);
   }

   private static float wrapDegrees(float value) {
      float wrapped = value % 360.0F;

      if (wrapped >= 180.0F) {
         wrapped -= 360.0F;
      }

      if (wrapped < -180.0F) {
         wrapped += 360.0F;
      }

      return wrapped;
   }

   private static float degreesToRadians(float degrees) {
      return degrees * 0.017453292F;
   }

   public void reset() {
      this.primed = false;
      this.hasYaw = false;
      this.smoothedVelocity[0] = 0.0F;
      this.smoothedVelocity[1] = 0.0F;
      this.smoothedVelocity[2] = 0.0F;
      this.smoothedYawRate[0] = 0.0F;

      for (int i = 0; i < this.offset.length; i++) {
         this.offset[i][0] = 0.0F;
         this.offset[i][1] = 0.0F;
         this.offset[i][2] = 0.0F;
         this.velocity[i][0] = 0.0F;
         this.velocity[i][1] = 0.0F;
         this.velocity[i][2] = 0.0F;
         this.hasApplied[i] = false;
      }
   }
}
