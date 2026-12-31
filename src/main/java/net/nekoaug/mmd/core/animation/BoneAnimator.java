package net.nekoaug.mmd.core.animation;

import net.nekoaug.mmd.core.model.PmxBone;
import net.nekoaug.mmd.core.model.PmxModel;

public class BoneAnimator {

    private final PmxModel model;
    private final float[][] localMatrices;
    private final float[][] globalMatrices;
    private final float[][] inverseBindMatrices;
    private final float[][] skinMatrices;
    private boolean initialized;
    private final float[][] inputRotations;
    private final int[] firstChild, nextSibling;
    private final boolean[] resolvedBones;
    private static final float[] REST = {0, 0, 0, 1};

    public BoneAnimator(PmxModel model) {
        this.model = model;
        int boneCount = model.bones.size();
        this.localMatrices = new float[boneCount][16];
        this.globalMatrices = new float[boneCount][16];
        this.inverseBindMatrices = new float[boneCount][16];
        this.skinMatrices = new float[boneCount][16];
        this.initialized = false;
        inputRotations = new float[boneCount][];
        resolvedBones = new boolean[boneCount];
        firstChild = new int[boneCount];
        nextSibling = new int[boneCount];
        java.util.Arrays.fill(firstChild, -1);
        for (int i = 0; i < boneCount; i++) {
            int parent = model.bones.get(i).parentIndex;
            if (parent >= 0 && parent < boneCount && parent != i) {
                nextSibling[i] = firstChild[parent];
                firstChild[parent] = i;
            }
        }

        for (int i = 0; i < boneCount; i++) {
            identityMatrix(localMatrices[i]);
            identityMatrix(globalMatrices[i]);
            identityMatrix(inverseBindMatrices[i]);
            identityMatrix(skinMatrices[i]);
        }
    }

    private void initInverseBindMatrices() {
        if (initialized) return;

        for (int i = 0; i < model.bones.size(); i++) {
            identityMatrix(localMatrices[i]);
            PmxBone bone = model.bones.get(i);
            translateMatrix(localMatrices[i], offsetX(i, bone), offsetY(i, bone), offsetZ(i, bone));
        }

        boolean[] done = new boolean[model.bones.size()];

        for (int i = 0; i < model.bones.size(); i++) {
            resolveGlobal(i, localMatrices, globalMatrices, done, 0);
        }

        for (int i = 0; i < model.bones.size(); i++) {
            invertMatrix(inverseBindMatrices[i], globalMatrices[i]);
        }

        initialized = true;
    }

    private int head=-1, neck=-1;
    private boolean lookBonesResolved;

    private int findLookBone(String... names) {
        for (String name : names) for (int i=0;i<model.bones.size();i++) {
            PmxBone b=model.bones.get(i);
            if (name.equalsIgnoreCase(b.name) || name.equalsIgnoreCase(b.nameEn)) return i;
        }
        return -1;
    }

    private void turn(int index, float[] delta) {
        PmxBone b=model.bones.get(index);
        b.rotation=multiplyQuaternion(delta,b.rotation==null?REST:b.rotation);
        updateLocalMatrix(index);
    }

    private void look(float yaw,float pitch) {
        if (!lookBonesResolved) {
            lookBonesResolved=true;
            head=findLookBone("頭","头","head","J_Bip_C_Head","mixamorig:Head");
            neck=findLookBone("首","颈","脖子","neck","J_Bip_C_Neck","mixamorig:Neck");
            if (head>=0 && neck>=0) {
                int parent=model.bones.get(head).parentIndex;
                for(int n=0;n<64 && parent>=0 && parent<model.bones.size() && parent!=neck;n++) parent=model.bones.get(parent).parentIndex;
                if(parent!=neck) neck=-1;
            }
        }
        if(head<0 && neck<0) return;
        double y=Math.toRadians(-yaw)*.5, x=Math.toRadians(-pitch)*.5;
        float[] q={(float)(Math.cos(y)*Math.sin(x)),(float)(Math.sin(y)*Math.cos(x)),
                   (float)(-Math.sin(y)*Math.sin(x)),(float)(Math.cos(y)*Math.cos(x))};
        if(head<0 || neck<0) { turn(Math.max(head,neck),q); return; }
        // Split one rotation about the same axis so combined yaw + pitch retains the target direction.
        double half=Math.acos(Math.min(1,q[3]));
        if(half<1e-6) return;
        float k=(float)(Math.sin(half*.32)/Math.sin(half));
        turn(neck,new float[]{q[0]*k,q[1]*k,q[2]*k,(float)Math.cos(half*.32)});
        k=(float)(Math.sin(half*.68)/Math.sin(half));
        turn(head,new float[]{q[0]*k,q[1]*k,q[2]*k,(float)Math.cos(half*.68)});
    }

    public void updateBoneMatrices() { updateBoneMatrices(0,0); }

    public void updateBoneMatrices(float yaw,float pitch) {
        initInverseBindMatrices();

        for (int i = 0; i < model.bones.size(); i++) {
            inputRotations[i] = model.bones.get(i).rotation;
            updateLocalMatrix(i);
        }
        try {
            if ((yaw!=0 || pitch!=0) && Float.isFinite(yaw) && Float.isFinite(pitch)) look(yaw,pitch);
            recomputeGlobals();
            solveIk();
            // Deform bones inherit the solved leg pose, never the bind pose.
            resolveAppendRotations();
            recomputeGlobals();
            for (int i = 0; i < model.bones.size(); i++) {
                multiplyMatrix(skinMatrices[i], globalMatrices[i], inverseBindMatrices[i]);
            }
        } finally {
            // Do not feed IK and inherited rotations back into the next animation frame.
            for (int i = 0; i < model.bones.size(); i++) model.bones.get(i).rotation = inputRotations[i];
        }
    }

    /**
     * Resolves a bone's global matrix parent-first. PMX bone arrays are not guaranteed to be in
     * parent-before-child order, so a plain index loop silently produces wrong matrices.
     */
    private void resolveGlobal(int index, float[][] locals, float[][] globals, boolean[] done, int depth) {
        if (done[index] || depth > 64) {
            return;
        }

        PmxBone bone = model.bones.get(index);
        int parent = bone.parentIndex;

        if (parent >= 0 && parent < model.bones.size() && parent != index) {
            if (!done[parent]) {
                resolveGlobal(parent, locals, globals, done, depth + 1);
            }

            multiplyMatrix(globals[index], globals[parent], locals[index]);
        } else {
            copyMatrix(globals[index], locals[index]);
        }

        done[index] = true;
    }

    /**
     * PMX stores bone positions in model space, so the local matrix offset must be relative to the
     * parent bone; using the absolute position makes every chain accumulate its way out of view.
     */
    private float offsetX(int index, PmxBone bone) {
        int parent = bone.parentIndex;
        if (parent >= 0 && parent < model.bones.size() && parent != index) {
            return bone.position[0] - model.bones.get(parent).position[0];
        }

        return bone.position[0];
    }

    private float offsetY(int index, PmxBone bone) {
        int parent = bone.parentIndex;
        if (parent >= 0 && parent < model.bones.size() && parent != index) {
            return bone.position[1] - model.bones.get(parent).position[1];
        }

        return bone.position[1];
    }

    private float offsetZ(int index, PmxBone bone) {
        int parent = bone.parentIndex;
        if (parent >= 0 && parent < model.bones.size() && parent != index) {
            return bone.position[2] - model.bones.get(parent).position[2];
        }

        return bone.position[2];
    }

    private void updateLocalMatrix(int boneIndex) {
        PmxBone bone = model.bones.get(boneIndex);
        float[] m = localMatrices[boneIndex];
        identityMatrix(m);

        translateMatrix(m, offsetX(boneIndex, bone), offsetY(boneIndex, bone), offsetZ(boneIndex, bone));

        if (bone.translation != null) {
            translateMatrix(m, bone.translation[0], bone.translation[1], bone.translation[2]);
        }

        if (bone.rotation != null && bone.rotation.length >= 4) {
            float len = (float) Math.sqrt(bone.rotation[0] * bone.rotation[0]
                    + bone.rotation[1] * bone.rotation[1]
                    + bone.rotation[2] * bone.rotation[2]
                    + bone.rotation[3] * bone.rotation[3]);
            if (len > 0.0001f) {
                rotateQuaternion(m, bone.rotation[0] / len, bone.rotation[1] / len,
                        bone.rotation[2] / len, bone.rotation[3] / len);
            }
        }

    }

    /** Global (model space) matrix of a bone after posing, used to attach held items. */
    private static final float IK_EPSILON = 0.0006F;

   /**
    * MMD clips usually animate the 足IK bones instead of thigh rotations, so without this solver
    * the legs stay in the rest pose no matter what the clip does.
    */
   private static int ikCalls;
   private static int ikRotations;
   private static int ikMaxAngleMicro;
   private static final boolean IK_DEBUG = Boolean.getBoolean("nekoaug.debug.legs");

   /**
    * Applies PMX append (grant) rotations in dependency order. Each pass resolves only bones whose
    * source is already resolved, so chains of append bones work without an explicit sort.
    */
   private void resolveAppendRotations() {
      int boneCount = this.model.bones.size();
      boolean[] resolved = resolvedBones;
      java.util.Arrays.fill(resolved, false);

      for (int pass = 0; pass < boneCount; pass++) {
         boolean progress = false;

         for (int i = 0; i < boneCount; i++) {
            if (resolved[i]) {
               continue;
            }

            PmxBone bone = this.model.bones.get(i);
            int source = bone.linkAppendIndex;

            if ((bone.flags & 0x0100) == 0 || source < 0 || source >= boneCount
                  || bone.linkAppendRatio == null || bone.linkAppendRatio.length == 0) {
               resolved[i] = true;
               progress = true;
               continue;
            }

            if (!resolved[source]) {
               continue;
            }

            float weight = Math.max(0.0F, Math.min(1.0F, bone.linkAppendRatio[0]));

            if (weight > 0.0F) {
               float[] sourceRotation = this.model.bones.get(source).rotation;

               if (sourceRotation != null && sourceRotation.length >= 4) {
                  float[] blended = slerpFromIdentity(sourceRotation, weight);
                  bone.rotation = multiplyQuaternion(blended, bone.rotation == null ? REST : bone.rotation);
                  updateLocalMatrix(i);
               }
            }

            resolved[i] = true;
            progress = true;
         }

         if (!progress) {
            break;
         }
      }
   }

   private static float[] slerpFromIdentity(float[] target, float weight) {
      float[] identity = new float[]{0.0F, 0.0F, 0.0F, 1.0F};
      return slerp(identity, target, weight);
   }

   private static float[] slerp(float[] a, float[] b, float weight) {
      float dot = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3];
      float sign = 1.0F;

      if (dot < 0.0F) {
         dot = -dot;
         sign = -1.0F;
      }

      float w1;
      float w2;

      if (dot > 0.9995F) {
         w1 = 1.0F - weight;
         w2 = weight;
      } else {
         float theta = (float)Math.acos(Math.max(-1.0F, Math.min(1.0F, dot)));
         float sinTheta = (float)Math.sin(theta);
         w1 = (float)Math.sin((1.0F - weight) * theta) / sinTheta;
         w2 = (float)Math.sin(weight * theta) / sinTheta;
      }

      float[] out = new float[]{
         w1 * a[0] + sign * w2 * b[0],
         w1 * a[1] + sign * w2 * b[1],
         w1 * a[2] + sign * w2 * b[2],
         w1 * a[3] + sign * w2 * b[3]
      };
      float length = (float)Math.sqrt(out[0] * out[0] + out[1] * out[1] + out[2] * out[2] + out[3] * out[3]);

      if (length > 1.0E-6F) {
         out[0] /= length;
         out[1] /= length;
         out[2] /= length;
         out[3] /= length;
      }

      return out;
   }

   private static float[] multiplyQuaternion(float[] a, float[] b) {
      return new float[]{
         a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
         a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
         a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
         a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2]
      };
   }

   private void solveIk() {
      if (IK_DEBUG && ikCalls % 120 == 0) {
         System.out.println("[MMD-IK] calls=" + ikCalls + " rotations=" + ikRotations
               + " maxAngle=" + (ikMaxAngleMicro / 1000000.0F));
         ikRotations = 0;
         ikMaxAngleMicro = 0;

         for (int probeIndex = 0; probeIndex < this.model.bones.size(); probeIndex++) {
            PmxBone probeBone = this.model.bones.get(probeIndex);

            if ((probeBone.flags & 0x0020) == 0 || probeBone.ikTargetIndex < 0
                  || probeBone.ikTargetIndex >= this.model.bones.size()) {
               continue;
            }

            float[] probeEffector = positionOf(this.globalMatrices[probeBone.ikTargetIndex]);
            float[] probeGoal = positionOf(this.globalMatrices[probeIndex]);
            float probeDx = probeGoal[0] - probeEffector[0];
            float probeDy = probeGoal[1] - probeEffector[1];
            float probeDz = probeGoal[2] - probeEffector[2];
            float probeDistance = (float)Math.sqrt(probeDx * probeDx + probeDy * probeDy + probeDz * probeDz);

            if (probeDistance > 0.15F) {
               System.out.println("[MMD-IK] residual " + probeBone.name + " dist=" + probeDistance
                     + " links=" + probeBone.ikLink.length + " loops=" + probeBone.ikLoopCount
                     + " limitDeg=" + probeBone.ikLimitAngle);
            }
         }
      }
      ikCalls++;
      for (int b = 0; b < this.model.bones.size(); b++) {
         PmxBone ik = this.model.bones.get(b);

         if ((ik.flags & 0x0020) == 0 || ik.ikLink == null || ik.ikLink.length == 0) {
            continue;
         }

         int targetIndex = ik.ikTargetIndex;

         if (targetIndex < 0 || targetIndex >= this.model.bones.size()) {
            continue;
         }

         int loops = Math.max(1, Math.min(ik.ikLoopCount, 400));
         // PMX stores the angular step in radians.
         float stepLimit = ik.ikLimitAngle > 0.0F ? Math.min(ik.ikLimitAngle, (float)Math.PI) : 0.017453292F;
         int linkCount = ik.ikLink.length;
         // A constrained two-link chain has a unique bend direction. Solve its
         // hinge first, then use CCD only to align the hip with the foot goal.
         int firstLink = solveHinge(ik, b, targetIndex) ? 1 : 0;

         for (int iteration = 0; iteration < loops; iteration++) {
            boolean rotated = false;

            for (int l = firstLink; l < linkCount; l++) {
               int linkIndex = ik.ikLink[l];

               if (linkIndex < 0 || linkIndex >= this.model.bones.size() || linkIndex == b) {
                  continue;
               }

               float[] linkPos = positionOf(this.globalMatrices[linkIndex]);
               // MMD semantics: the chain end (ikTargetIndex, e.g. 左足) is the effector and the
               // IK bone itself is the goal it has to reach. Swapping these two made every
               // correction point at a spot the foot was already at, so legs barely moved.
               float[] effector = positionOf(this.globalMatrices[targetIndex]);
               float[] target = positionOf(this.globalMatrices[b]);
               float[] v1 = normalise(effector[0] - linkPos[0], effector[1] - linkPos[1], effector[2] - linkPos[2]);
               float[] v2 = normalise(target[0] - linkPos[0], target[1] - linkPos[1], target[2] - linkPos[2]);

               if (v1 == null || v2 == null) {
                  continue;
               }

               float dot = v1[0] * v2[0] + v1[1] * v2[1] + v1[2] * v2[2];
               dot = Math.max(-1.0F, Math.min(1.0F, dot));

               float angle = (float) Math.acos(dot);

               if (angle < 0.0008F) {
                  continue;
               }

               float[] axis = normalise(
                  v1[1] * v2[2] - v1[2] * v2[1],
                  v1[2] * v2[0] - v1[0] * v2[2],
                  v1[0] * v2[1] - v1[1] * v2[0]);

               if (axis == null) {
                  continue;
               }

               if (angle > stepLimit) {
                  angle = stepLimit;
               }

               rotateBoneWorld(linkIndex, axis, angle);
               ikRotations++;
               int micro = (int)(Math.abs(angle) * 1000000.0F);
               if (micro > ikMaxAngleMicro) { ikMaxAngleMicro = micro; }
               rotated = true;

               if (distance(positionOf(this.globalMatrices[targetIndex]),
                     positionOf(this.globalMatrices[b])) < IK_EPSILON) {
                  break;
               }
            }

            if (!rotated) {
               break;
            }

            if (distance(positionOf(this.globalMatrices[b]), positionOf(this.globalMatrices[targetIndex])) < IK_EPSILON) {
               break;
            }
         }
      }
   }

   private boolean solveHinge(PmxBone ik, int goal, int foot) {
      float[] limits = ik.ikLinkLimits;
      if (ik.ikLink.length != 2 || limits == null || limits.length < 6
            || limits[1] != 0 || limits[2] != 0 || limits[4] != 0 || limits[5] != 0
            || limits[0] >= limits[3] || (limits[0] < 0 && limits[3] > 0)) return false;
      int knee = ik.ikLink[0], hip = ik.ikLink[1];
      if (knee < 0 || hip < 0 || knee >= localMatrices.length || hip >= localMatrices.length
            || model.bones.get(foot).parentIndex != knee || model.bones.get(knee).parentIndex != hip) return false;
      float[] a = localMatrices[knee], b = localMatrices[foot];
      float[] g = globalMatrices[goal], h = globalMatrices[hip];
      double dx = g[12]-h[12], dy = g[13]-h[13], dz = g[14]-h[14];
      double x = a[12]+b[12];
      double c = a[13]*b[13] + a[14]*b[14], s = a[14]*b[13] - a[13]*b[14];
      double radius = Math.hypot(c, s);
      if (radius < 1e-8) return false;
      // |a + Rx(theta)b|^2 includes the rest-pose bend and lateral offset.
      double projected = (dx*dx + dy*dy + dz*dz - x*x - a[13]*a[13] - a[14]*a[14]
            - b[13]*b[13] - b[14]*b[14]) / (2*radius);
      double bend = Math.acos(Math.max(-1, Math.min(1, projected)));
      double angle = Math.atan2(s, c) + (limits[3] <= 0 ? -bend : bend);
      double half = Math.max(limits[0], Math.min(limits[3], angle)) * 0.5;
      model.bones.get(knee).rotation = new float[]{(float)Math.sin(half), 0, 0, (float)Math.cos(half)};
      updateLocalMatrix(knee);
      updateBranch(knee, 0);
      return true;
   }

   /** Applies a model-space rotation to a bone around its own origin, then rebuilds the matrices. */
   private void rotateBoneWorld(int boneIndex, float[] axis, float angle) {
      PmxBone bone = this.model.bones.get(boneIndex);
      int parent = bone.parentIndex;
      float[] parentRotation = new float[16];

      if (parent >= 0 && parent < this.model.bones.size()) {
         copyMatrix(parentRotation, this.globalMatrices[parent]);
         clearTranslation(parentRotation);
      } else {
         identityMatrix(parentRotation);
      }

      float[] deltaWorldRotation = new float[16];
      identityMatrix(deltaWorldRotation);
      float sin = (float)Math.sin(angle * 0.5F);
      rotateQuaternion(deltaWorldRotation, axis[0] * sin, axis[1] * sin, axis[2] * sin, (float)Math.cos(angle * 0.5F));
      float[] parentInverse = new float[16];
      invertMatrix(parentInverse, parentRotation);
      clearTranslation(parentInverse);
      float[] tmp = new float[16];
      multiplyMatrix(tmp, parentInverse, deltaWorldRotation);
      float[] localDelta = new float[16];
      multiplyMatrix(localDelta, tmp, parentRotation);
      float[] newRotation = new float[16];
      multiplyMatrix(newRotation, localDelta, this.localMatrices[boneIndex]);
      clearTranslation(newRotation);
      float[] quaternion = new float[4];
      quaternionFromMatrix(quaternion, newRotation);
      float length = (float) Math.sqrt(quaternion[0] * quaternion[0] + quaternion[1] * quaternion[1]
            + quaternion[2] * quaternion[2] + quaternion[3] * quaternion[3]);

      if (length < 1.0E-5F) {
         return;
      }

      bone.rotation = new float[]{quaternion[0] / length, quaternion[1] / length,
            quaternion[2] / length, quaternion[3] / length};
      updateLocalMatrix(boneIndex);
      updateBranch(boneIndex, 0);
   }

   private void updateBranch(int index, int depth) {
      if (depth > 64) return;
      int parent = model.bones.get(index).parentIndex;
      if (parent >= 0 && parent < globalMatrices.length && parent != index) {
         multiplyMatrix(globalMatrices[index], globalMatrices[parent], localMatrices[index]);
      } else {
         copyMatrix(globalMatrices[index], localMatrices[index]);
      }
      for (int child = firstChild[index]; child != -1; child = nextSibling[child]) {
         updateBranch(child, depth + 1);
      }
   }

   private void recomputeGlobals() {
      boolean[] done = resolvedBones;
      java.util.Arrays.fill(done, false);

      for (int i = 0; i < this.model.bones.size(); i++) {
         resolveGlobal(i, this.localMatrices, this.globalMatrices, done, 0);
      }
   }

   private static void clearTranslation(float[] m) {
      m[12] = 0.0F;
      m[13] = 0.0F;
      m[14] = 0.0F;
   }

   private static float[] positionOf(float[] m) {
      return new float[]{m[12], m[13], m[14]};
   }

   private static float[] normalise(float x, float y, float z) {
      float length = (float) Math.sqrt(x * x + y * y + z * z);

      if (length < 1.0E-6F) {
         return null;
      }

      return new float[]{x / length, y / length, z / length};
   }

   private static float distance(float[] a, float[] b) {
      float dx = a[0] - b[0];
      float dy = a[1] - b[1];
      float dz = a[2] - b[2];
      return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   /** Rotation matrix (column-major 4x4) to quaternion. */
   private static void quaternionFromMatrix(float[] out, float[] m) {
      float trace = m[0] + m[5] + m[10];

      if (trace > 0.0F) {
         float s = (float) Math.sqrt(trace + 1.0F) * 2.0F;
         out[3] = 0.25F * s;
         out[0] = (m[6] - m[9]) / s;
         out[1] = (m[8] - m[2]) / s;
         out[2] = (m[1] - m[4]) / s;
      } else if (m[0] > m[5] && m[0] > m[10]) {
         float s = (float) Math.sqrt(1.0F + m[0] - m[5] - m[10]) * 2.0F;
         out[3] = (m[6] - m[9]) / s;
         out[0] = 0.25F * s;
         out[1] = (m[4] + m[1]) / s;
         out[2] = (m[8] + m[2]) / s;
      } else if (m[5] > m[10]) {
         float s = (float) Math.sqrt(1.0F + m[5] - m[0] - m[10]) * 2.0F;
         out[3] = (m[8] - m[2]) / s;
         out[0] = (m[4] + m[1]) / s;
         out[1] = 0.25F * s;
         out[2] = (m[9] + m[6]) / s;
      } else {
         float s = (float) Math.sqrt(1.0F + m[10] - m[0] - m[5]) * 2.0F;
         out[3] = (m[1] - m[4]) / s;
         out[0] = (m[8] + m[2]) / s;
         out[1] = (m[9] + m[6]) / s;
         out[2] = 0.25F * s;
      }
   }

   public float[] getGlobalMatrix(int boneIndex) {
        if (boneIndex >= 0 && boneIndex < globalMatrices.length) {
            return globalMatrices[boneIndex];
        }
        return null;
    }
    public float[] getSkinMatrix(int boneIndex) {
        if (boneIndex >= 0 && boneIndex < skinMatrices.length) {
            return skinMatrices[boneIndex];
        }
        return null;
    }

    public float[] getBoneMatrix(int boneIndex) {
        if (boneIndex >= 0 && boneIndex < globalMatrices.length) {
            return globalMatrices[boneIndex];
        }
        return null;
    }

    public static void identityMatrix(float[] m) {
        m[0] = 1; m[1] = 0; m[2] = 0; m[3] = 0;
        m[4] = 0; m[5] = 1; m[6] = 0; m[7] = 0;
        m[8] = 0; m[9] = 0; m[10] = 1; m[11] = 0;
        m[12] = 0; m[13] = 0; m[14] = 0; m[15] = 1;
    }

    public static void copyMatrix(float[] dst, float[] src) {
        System.arraycopy(src, 0, dst, 0, 16);
    }

    public static void translateMatrix(float[] m, float x, float y, float z) {
        m[12] += m[0] * x + m[4] * y + m[8] * z;
        m[13] += m[1] * x + m[5] * y + m[9] * z;
        m[14] += m[2] * x + m[6] * y + m[10] * z;
        m[15] += m[3] * x + m[7] * y + m[11] * z;
    }

    public static void rotateQuaternion(float[] m, float x, float y, float z, float w) {
        float xx = x * x, yy = y * y, zz = z * z;
        float xy = x * y, xz = x * z, yz = y * z;
        float wx = w * x, wy = w * y, wz = w * z;

        float[] rot = new float[16];
        rot[0] = 1 - 2 * (yy + zz);
        rot[1] = 2 * (xy + wz);
        rot[2] = 2 * (xz - wy);
        rot[3] = 0;
        rot[4] = 2 * (xy - wz);
        rot[5] = 1 - 2 * (xx + zz);
        rot[6] = 2 * (yz + wx);
        rot[7] = 0;
        rot[8] = 2 * (xz + wy);
        rot[9] = 2 * (yz - wx);
        rot[10] = 1 - 2 * (xx + yy);
        rot[11] = 0;
        rot[12] = 0;
        rot[13] = 0;
        rot[14] = 0;
        rot[15] = 1;

        float[] temp = new float[16];
        multiplyMatrix(temp, m, rot);
        copyMatrix(m, temp);
    }

    /**
     * Multiplies two column-major matrices: result = a * b, matching transformPosition()'s
     * convention where element (row i, column j) lives at [j * 4 + i].
     */
    public static void multiplyMatrix(float[] result, float[] a, float[] b) {
        for (int j = 0; j < 4; j++) {
            for (int i = 0; i < 4; i++) {
                result[j * 4 + i] = a[0 * 4 + i] * b[j * 4 + 0]
                        + a[1 * 4 + i] * b[j * 4 + 1]
                        + a[2 * 4 + i] * b[j * 4 + 2]
                        + a[3 * 4 + i] * b[j * 4 + 3];
            }
        }
    }

    public static void invertMatrix(float[] inv, float[] m) {
        float[] cof = new float[16];

        cof[0]  = m[5]*m[10]*m[15] - m[5]*m[11]*m[14] - m[9]*m[6]*m[15] + m[9]*m[7]*m[14] + m[13]*m[6]*m[11] - m[13]*m[7]*m[10];
        cof[4]  = -m[4]*m[10]*m[15] + m[4]*m[11]*m[14] + m[8]*m[6]*m[15] - m[8]*m[7]*m[14] - m[12]*m[6]*m[11] + m[12]*m[7]*m[10];
        cof[8]  = m[4]*m[9]*m[15] - m[4]*m[11]*m[13] - m[8]*m[5]*m[15] + m[8]*m[7]*m[13] + m[12]*m[5]*m[11] - m[12]*m[7]*m[9];
        cof[12] = -m[4]*m[9]*m[14] + m[4]*m[10]*m[13] + m[8]*m[5]*m[14] - m[8]*m[6]*m[13] - m[12]*m[5]*m[10] + m[12]*m[6]*m[9];

        cof[1]  = -m[1]*m[10]*m[15] + m[1]*m[11]*m[14] + m[9]*m[2]*m[15] - m[9]*m[3]*m[14] - m[13]*m[2]*m[11] + m[13]*m[3]*m[10];
        cof[5]  = m[0]*m[10]*m[15] - m[0]*m[11]*m[14] - m[8]*m[2]*m[15] + m[8]*m[3]*m[14] + m[12]*m[2]*m[11] - m[12]*m[3]*m[10];
        cof[9]  = -m[0]*m[9]*m[15] + m[0]*m[11]*m[13] + m[8]*m[1]*m[15] - m[8]*m[3]*m[13] - m[12]*m[1]*m[11] + m[12]*m[3]*m[9];
        cof[13] = m[0]*m[9]*m[14] - m[0]*m[10]*m[13] - m[8]*m[1]*m[14] + m[8]*m[2]*m[13] + m[12]*m[1]*m[10] - m[12]*m[2]*m[9];

        cof[2]  = m[1]*m[6]*m[15] - m[1]*m[7]*m[14] - m[5]*m[2]*m[15] + m[5]*m[3]*m[14] + m[13]*m[2]*m[7] - m[13]*m[3]*m[6];
        cof[6]  = -m[0]*m[6]*m[15] + m[0]*m[7]*m[14] + m[4]*m[2]*m[15] - m[4]*m[3]*m[14] - m[12]*m[2]*m[7] + m[12]*m[3]*m[6];
        cof[10] = m[0]*m[5]*m[15] - m[0]*m[7]*m[13] - m[4]*m[1]*m[15] + m[4]*m[3]*m[13] + m[12]*m[1]*m[7] - m[12]*m[3]*m[5];
        cof[14] = -m[0]*m[5]*m[14] + m[0]*m[6]*m[13] + m[4]*m[1]*m[14] - m[4]*m[2]*m[13] - m[12]*m[1]*m[6] + m[12]*m[2]*m[5];

        cof[3]  = -m[1]*m[6]*m[11] + m[1]*m[7]*m[10] + m[5]*m[2]*m[11] - m[5]*m[3]*m[10] - m[9]*m[2]*m[7] + m[9]*m[3]*m[6];
        cof[7]  = m[0]*m[6]*m[11] - m[0]*m[7]*m[10] - m[4]*m[2]*m[11] + m[4]*m[3]*m[10] + m[8]*m[2]*m[7] - m[8]*m[3]*m[6];
        cof[11] = -m[0]*m[5]*m[11] + m[0]*m[7]*m[9] + m[4]*m[1]*m[11] - m[4]*m[3]*m[9] - m[8]*m[1]*m[7] + m[8]*m[3]*m[5];
        cof[15] = m[0]*m[5]*m[10] - m[0]*m[6]*m[9] - m[4]*m[1]*m[10] + m[4]*m[2]*m[9] + m[8]*m[1]*m[6] - m[8]*m[2]*m[5];

        float det = m[0]*cof[0] + m[1]*cof[4] + m[2]*cof[8] + m[3]*cof[12];
        if (Math.abs(det) < 1e-10f) {
            identityMatrix(inv);
            return;
        }

        float invDet = 1.0f / det;
        for (int i = 0; i < 16; i++) {
            inv[i] = cof[i] * invDet;
        }
    }

    public static void transformPosition(float[] result, float[] m, float x, float y, float z) {
        result[0] = m[0]*x + m[4]*y + m[8]*z + m[12];
        result[1] = m[1]*x + m[5]*y + m[9]*z + m[13];
        result[2] = m[2]*x + m[6]*y + m[10]*z + m[14];
    }

    public static void transformNormal(float[] result, float[] m, float x, float y, float z) {
        result[0] = m[0]*x + m[4]*y + m[8]*z;
        result[1] = m[1]*x + m[5]*y + m[9]*z;
        result[2] = m[2]*x + m[6]*y + m[10]*z;
        float len = (float) Math.sqrt(result[0]*result[0] + result[1]*result[1] + result[2]*result[2]);
        if (len > 0.0001f) {
            result[0] /= len;
            result[1] /= len;
            result[2] /= len;
        }
    }
}