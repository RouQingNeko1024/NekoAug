package net.nekoaug.utils.render;

import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

public final class FullscreenQuadVbo {
   private static int vboId = -1;

   private FullscreenQuadVbo() {
   }

   private static void ensureBuffer() {
      if (vboId == -1) {
         vboId = GL15.glGenBuffers();
         FloatBuffer buffer = BufferUtils.createFloatBuffer(16);
         buffer.put(0.0F).put(0.0F).put(0.0F).put(1.0F);
         buffer.put(0.0F).put(1.0F).put(0.0F).put(0.0F);
         buffer.put(1.0F).put(1.0F).put(1.0F).put(0.0F);
         buffer.put(1.0F).put(0.0F).put(1.0F).put(1.0F);
         buffer.flip();
         GL15.glBindBuffer(34962, vboId);
         GL15.glBufferData(34962, buffer, 35044);
         GL15.glBindBuffer(34962, 0);
      }
   }

   public static void draw(float width, float height) {
      ensureBuffer();
      GL11.glPushMatrix();
      GL11.glScalef(width, height, 1.0F);
      GL15.glBindBuffer(34962, vboId);
      GL11.glEnableClientState(32884);
      GL11.glEnableClientState(32888);
      GL11.glVertexPointer(2, 5126, 16, 0L);
      GL11.glTexCoordPointer(2, 5126, 16, 8L);
      GL11.glDrawArrays(7, 0, 4);
      GL11.glDisableClientState(32888);
      GL11.glDisableClientState(32884);
      GL15.glBindBuffer(34962, 0);
      GL11.glPopMatrix();
   }
}
