package net.nekoaug.mmd;

import java.util.Arrays;

import net.nekoaug.mmd.core.animation.AnimationController;
import net.nekoaug.mmd.core.model.PmxMorph;
import net.nekoaug.mmd.core.model.PmxModel;

/**
 * Applies PMX vertex morphs (expressions) on top of the skinned shape.
 *
 * VMD morph tracks are already interpolated by {@link AnimationController}; this turns the current
 * weights into one spare position offset per vertex, which the renderer adds before skinning so
 * expressions such as blinks or mouth shapes actually move vertices.
 */
public final class MmdMorphApplier {
   private static final float EPSILON = 0.001F;
   private static final int VERTEX_MORPH = 1;

   private final PmxModel model;
   private final float[] offsets;
   private int lastMorphCount;

   public MmdMorphApplier(PmxModel model) {
      this.model = model;
      this.offsets = new float[model.vertices.size() * 3];
   }

   public float[] update(AnimationController controller) {
      Arrays.fill(this.offsets, 0.0F);
      this.lastMorphCount = 0;

      if (controller == null) {
         return this.offsets;
      }

      float[] weights = controller.getMorphWeights();
      int limit = Math.min(this.model.morphs.size(), weights.length);

      for (int i = 0; i < limit; i++) {
         float weight = weights[i];
         if (weight <= EPSILON) {
            continue;
         }

         PmxMorph morph = this.model.morphs.get(i);
         if (morph == null || morph.type != VERTEX_MORPH || morph.offsets == null) {
            continue;
         }

         this.lastMorphCount++;
         this.applyVertexMorph(morph, weight);
      }

      return this.offsets;
   }

   private void applyVertexMorph(PmxMorph morph, float weight) {
      for (int i = 0; i < morph.offsets.size(); i++) {
         PmxMorph.MorphOffset offset = morph.offsets.get(i);
         if (offset == null || offset.indices == null || offset.data == null || offset.data.length < 3) {
            continue;
         }

         boolean packed = offset.data.length >= offset.indices.length * 3;

         for (int k = 0; k < offset.indices.length; k++) {
            int vertexIndex = offset.indices[k];
            if (vertexIndex < 0 || vertexIndex * 3 + 2 >= this.offsets.length) {
               continue;
            }

            int base = packed ? k * 3 : 0;
            this.offsets[vertexIndex * 3] += offset.data[base] * weight;
            this.offsets[vertexIndex * 3 + 1] += offset.data[base + 1] * weight;
            this.offsets[vertexIndex * 3 + 2] += offset.data[base + 2] * weight;
         }
      }
   }

   public int getActiveMorphCount() {
      return this.lastMorphCount;
   }
}
