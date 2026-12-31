package net.nekoaug.utils;

import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.util.ResourceLocation;

public final class TexProbe {
   private TexProbe() {
   }

   public static void runIfRequested() {
      String string = System.getProperty("nekoaug.texprobe");
      if (string == null || string.trim().isEmpty()) {
         return;
      }

      try {
         Minecraft minecraft = Minecraft.getMinecraft();
         if (minecraft == null || minecraft.getTextureManager() == null) {
            System.out.println("[TexProbe] texture manager unavailable");
            return;
         }

         ResourceLocation resourcelocation = string.contains(":") ? new ResourceLocation(string) : new ResourceLocation(string);
         ITextureObject itextureobject = new SimpleTexture(resourcelocation, false);
         boolean flag = minecraft.getTextureManager().loadTexture(resourcelocation, itextureobject);
         InputStream inputstream = TexProbe.class.getResourceAsStream("/assets/" + resourcelocation.getResourceDomain() + "/" + resourcelocation.getResourcePath());
         String string2 = "missing";
         if (inputstream != null) {
            try {
               java.awt.image.BufferedImage bufferedimage = ImageIO.read(inputstream);
               string2 = bufferedimage == null ? "undecodable" : (bufferedimage.getWidth() + "x" + bufferedimage.getHeight());
            } finally {
               inputstream.close();
            }
         }

         System.out.println("[TexProbe] " + resourcelocation + " loaded=" + flag + " textureClass=" + itextureobject.getClass().getSimpleName() + " classpathImage=" + string2);
      } catch (Throwable throwable) {
         System.out.println("[TexProbe] failed: " + throwable);
         throwable.printStackTrace();
      }
   }
}
