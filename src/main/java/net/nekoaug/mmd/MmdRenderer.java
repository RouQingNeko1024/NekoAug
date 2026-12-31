package net.nekoaug.mmd;

import java.io.File;
import java.nio.FloatBuffer;
import net.nekoaug.mmd.core.animation.BoneAnimator;
import net.nekoaug.mmd.core.model.PmxMaterial;
import net.nekoaug.mmd.core.model.PmxModel;
import net.nekoaug.mmd.core.model.PmxVertex;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Render-thread scratch mesh. The shadow pass consumes it before the next player. */
public final class MmdRenderer {
   private static java.lang.ref.WeakReference<PmxModel> topology = new java.lang.ref.WeakReference<>(null);
   private static boolean validIndices;
   private static FloatBuffer mesh;
   private static java.nio.IntBuffer elements;
   private static final FloatBuffer light = org.lwjgl.BufferUtils.createFloatBuffer(4);
   private static final int STRIDE = 8;
   private static final float[] TMP_TRANSFORM = new float[3];
   private static final float[] TMP_POS = new float[3];
   private static final float[] TMP_NORMAL = new float[3];
   private static int drawLog = 0;

   private MmdRenderer() {
   }

   private static FloatBuffer fb(float a, float b, float c, float d) {
      FloatBuffer floatbuffer = light;
      floatbuffer.clear();
      floatbuffer.put(a).put(b).put(c).put(d).flip();
      return floatbuffer;
   }

   public static void draw(PmxModel model, BoneAnimator animator, File baseDir, float bodyYaw, float scale) {
      draw(model, animator, baseDir, bodyYaw, scale, null);
   }

   public static void draw(PmxModel model, BoneAnimator animator, File baseDir, float bodyYaw, float scale,
         float[] morphOffsets) {
      if (model == null || animator == null) {
         return;
      }

      int size = model.vertices.size() * STRIDE;
      if (size == 0 || model.indices.isEmpty()) return;
      if (mesh == null || mesh.capacity() < size) mesh = org.lwjgl.BufferUtils.createFloatBuffer(size);
      mesh.clear();
      for (int i = 0; i < model.vertices.size(); i++) {
         PmxVertex v = model.vertices.get(i);
         if (v.position == null || v.uv == null) {
            mesh.position(mesh.position() + STRIDE);
            continue;
         }
         deformPosition(animator, v, morphOffsets, i, TMP_POS);
         deformNormal(animator, v, TMP_NORMAL);
         mesh.put(v.uv[0]).put(v.uv[1]).put(TMP_NORMAL).put(TMP_POS);
      }
      mesh.flip();
      // PMX topology is immutable after loading. Only positions and normals animate.
      if (topology.get() != model) {
         if (elements == null || elements.capacity() < model.indices.size()) {
            elements = org.lwjgl.BufferUtils.createIntBuffer(model.indices.size());
         }
         validIndices = true;
         elements.clear();
         for (int index : model.indices) {
            if (index >= 0 && index < model.vertices.size()) {
               PmxVertex v = model.vertices.get(index);
               if (v.position == null || v.uv == null) index = -1;
            } else index = -1;
            if (index < 0) validIndices = false;
            elements.put(index);
         }
         elements.flip();
         topology = new java.lang.ref.WeakReference<>(model);
      }
      drawPrepared(model, baseDir, bodyYaw, scale);
   }

   static void drawPrepared(PmxModel model, File baseDir, float bodyYaw, float scale) {
      if (model.vertices.isEmpty() || model.indices.isEmpty()) return;
      // Keep the original immediate-mode path for shader packs and externally bound VBOs.
      elements.clear();
      boolean indexed = validIndices && !net.optifine.config.Config.isShaderPackLoaded()
            && org.lwjgl.opengl.GLContext.getCapabilities().OpenGL15
            && GL11.glGetInteger(org.lwjgl.opengl.GL15.GL_ARRAY_BUFFER_BINDING) == 0
            && GL11.glGetInteger(org.lwjgl.opengl.GL15.GL_ELEMENT_ARRAY_BUFFER_BINDING) == 0;
      GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
      if (indexed) GL11.glPushClientAttrib(GL11.GL_CLIENT_VERTEX_ARRAY_BIT);
      try {
         if (indexed) {
            GL13.glClientActiveTexture(GL13.GL_TEXTURE1);
            GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            GL13.glClientActiveTexture(GL13.GL_TEXTURE0);
            mesh.position(0);
            GL11.glInterleavedArrays(GL11.GL_T2F_N3F_V3F, 0, mesh);
         }
         drawMaterials(model, baseDir, indexed);
      } finally {
         if (indexed) GL11.glPopClientAttrib();
         GL11.glPopAttrib();
      }
      MmdTextureCache.flushDiagnostics();
      if (drawLog++ < 2) {
         System.out.println("[MMD] indexed=" + indexed + " materials=" + model.materials.size() + " scale=" + scale
               + " yaw=" + bodyYaw + " glError=" + GL11.glGetError());
      }
   }

   private static void drawMaterials(PmxModel model, File baseDir, boolean indexed) {
      GL11.glEnable(GL11.GL_DEPTH_TEST);
      GL11.glDepthMask(true);
      GL11.glEnable(GL11.GL_ALPHA_TEST);
      GL11.glAlphaFunc(GL11.GL_GREATER, 0.05F);
      GL11.glEnable(GL11.GL_LIGHTING);
      GL11.glEnable(GL11.GL_LIGHT0);
      GL11.glLight(GL11.GL_LIGHT0, GL11.GL_POSITION, fb(0.4F, 0.9F, 0.6F, 0.0F));
      GL11.glLight(GL11.GL_LIGHT0, GL11.GL_DIFFUSE, fb(1.0F, 1.0F, 1.0F, 1.0F));
      GL11.glLight(GL11.GL_LIGHT0, GL11.GL_AMBIENT, fb(0.5F, 0.5F, 0.5F, 1.0F));
      GL11.glEnable(GL11.GL_COLOR_MATERIAL);
      GL11.glColorMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_AMBIENT_AND_DIFFUSE);
      GL11.glEnable(GL11.GL_NORMALIZE);
      GL11.glShadeModel(GL11.GL_SMOOTH);
      GL11.glDisable(GL11.GL_BLEND);

      int indexOffset = 0;
      int totalIndices = model.indices.size();

      for (int m = 0; m < model.materials.size(); m++) {
         PmxMaterial material = model.materials.get(m);
         int count = material.vertexCount;
         if (count <= 0) {
            count = totalIndices - indexOffset;
         }

         if (count <= 0 || indexOffset >= totalIndices) {
            break;
         }

         count = Math.min(count, totalIndices - indexOffset);
         float f = material.diffuse != null && material.diffuse.length > 3 ? material.diffuse[3] : 1.0F;
         if (f < 1.0F) {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
         } else {
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDepthMask(true);
         }

         if (material.drawMode == 2 || material.drawMode == 3) {
            GL11.glDisable(GL11.GL_CULL_FACE);
         } else {
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glCullFace(GL11.GL_BACK);
         }

         int textureId = 0;
         if (material.textureIndex >= 0 && material.textureIndex < model.textures.size()) {
            textureId = MmdTextureCache.glId(baseDir, model.textures.get(material.textureIndex));
         }

         GL13.glActiveTexture(GL13.GL_TEXTURE0);
         if (textureId > 0) {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
         } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
         }

         float[] fs = material.diffuse;
         GL11.glColor4f(fs != null ? fs[0] : 1.0F, fs != null ? fs[1] : 1.0F, fs != null ? fs[2] : 1.0F, f);
         float[] fs1 = material.specular;
         if (fs1 != null && fs1.length >= 3) {
            GL11.glMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_SPECULAR, fb(fs1[0], fs1[1], fs1[2], 1.0F));
            GL11.glMaterialf(GL11.GL_FRONT_AND_BACK, GL11.GL_SHININESS, Math.max(1.0F, Math.min(material.specularPower, 128.0F)));
         }

         if (indexed) {
            elements.limit(indexOffset + count);
            elements.position(indexOffset);
            GL11.glDrawElements(GL11.GL_TRIANGLES, elements);
         } else {
            GL11.glBegin(GL11.GL_TRIANGLES);
            for (int j = 0; j < count; j++) {
               int i = elements.get(indexOffset + j) * STRIDE;
               if (i < 0) continue;
               GL11.glTexCoord2f(mesh.get(i), mesh.get(i + 1));
               GL11.glNormal3f(mesh.get(i + 2), mesh.get(i + 3), mesh.get(i + 4));
               GL11.glVertex3f(mesh.get(i + 5), mesh.get(i + 6), mesh.get(i + 7));
            }
            GL11.glEnd();
         }
         indexOffset += count;
      }
   }

   private static void deformPosition(BoneAnimator animator, PmxVertex vertex, float[] morphOffsets,
         int vertexIndex, float[] result) {
      float f = vertex.position[0];
      float f1 = vertex.position[1];
      float f2 = vertex.position[2];

      if (morphOffsets != null && vertexIndex * 3 + 2 < morphOffsets.length) {
         f += morphOffsets[vertexIndex * 3];
         f1 += morphOffsets[vertexIndex * 3 + 1];
         f2 += morphOffsets[vertexIndex * 3 + 2];
      }
      result[0] = 0.0F;
      result[1] = 0.0F;
      result[2] = 0.0F;
      if (vertex.boneIndices == null || vertex.boneIndices.length == 0) {
         result[0] = f;
         result[1] = f1;
         result[2] = f2;
         return;
      }

      float f3 = 0.0F;

      for (int i = 0; i < vertex.boneIndices.length; i++) {
         float f4 = boneWeight(vertex, i);
         if (f4 < 1.0E-4F) {
            continue;
         }

         float[] fs = animator.getSkinMatrix(vertex.boneIndices[i]);
         if (fs == null) {
            continue;
         }

         f3 += f4;
         float[] fs1 = TMP_TRANSFORM;
         BoneAnimator.transformPosition(fs1, fs, f, f1, f2);
         result[0] += fs1[0] * f4;
         result[1] += fs1[1] * f4;
         result[2] += fs1[2] * f4;
      }

      if (f3 < 1.0E-4F) {
         result[0] = f;
         result[1] = f1;
         result[2] = f2;
      } else if (Math.abs(f3 - 1.0F) > 0.001F) {
         result[0] /= f3;
         result[1] /= f3;
         result[2] /= f3;
      }
   }

   private static void deformNormal(BoneAnimator animator, PmxVertex vertex, float[] result) {
      float f = vertex.normal != null ? vertex.normal[0] : 0.0F;
      float f1 = vertex.normal != null ? vertex.normal[1] : 1.0F;
      float f2 = vertex.normal != null ? vertex.normal[2] : 0.0F;
      result[0] = 0.0F;
      result[1] = 0.0F;
      result[2] = 0.0F;
      if (vertex.boneIndices == null || vertex.boneIndices.length == 0) {
         result[0] = f;
         result[1] = f1;
         result[2] = f2;
         return;
      }

      float f3 = 0.0F;

      for (int i = 0; i < vertex.boneIndices.length; i++) {
         float f4 = boneWeight(vertex, i);
         if (f4 < 1.0E-4F) {
            continue;
         }

         float[] fs = animator.getSkinMatrix(vertex.boneIndices[i]);
         if (fs == null) {
            continue;
         }

         f3 += f4;
         float[] fs1 = TMP_TRANSFORM;
         BoneAnimator.transformNormal(fs1, fs, f, f1, f2);
         result[0] += fs1[0] * f4;
         result[1] += fs1[1] * f4;
         result[2] += fs1[2] * f4;
      }

      if (f3 < 1.0E-4F) {
         result[0] = f;
         result[1] = f1;
         result[2] = f2;
      } else {
         result[0] /= f3;
         result[1] /= f3;
         result[2] /= f3;
         float f5 = (float)Math.sqrt(result[0] * result[0] + result[1] * result[1] + result[2] * result[2]);
         if (f5 > 1.0E-6F) {
            result[0] /= f5;
            result[1] /= f5;
            result[2] /= f5;
         } else {
            result[1] = 1.0F;
         }
      }
   }

   private static float boneWeight(PmxVertex vertex, int index) {
      if (vertex.boneWeights == null || vertex.boneWeights.length == 0) {
         return index == 0 ? 1.0F : 0.0F;
      }

      if (index < vertex.boneWeights.length) {
         return vertex.boneWeights[index];
      }

      float f = 0.0F;

      for (int i = 0; i < vertex.boneWeights.length; i++) {
         f += vertex.boneWeights[i];
      }

      return 1.0F - f;
   }
}
