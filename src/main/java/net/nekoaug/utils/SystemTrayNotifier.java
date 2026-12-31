package net.nekoaug.utils;

import net.nekoaug.NekoAug;
import net.nekoaug.ui.UiIconResources;
import java.awt.AWTException;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class SystemTrayNotifier {
   private static TrayIcon trayIcon;

   public static void displayNotification(String str, String str2) {
      if (trayIcon == null) {
         return;
      }

      try {
         trayIcon.displayMessage(str, str2, MessageType.INFO);
      } catch (Throwable throwable) {
      }
   }

   /**
    * System tray support is optional: a missing icon or an unavailable tray must
    * never abort client startup, so every failure path is swallowed silently.
    */
   public static void init() {
      try {
         BufferedImage image = loadTrayImage();

         if (image == null) {
            return;
         }

         trayIcon = new TrayIcon(image, "nekoaug Message");

         if (!SystemTray.isSupported()) {
            trayIcon = null;
            return;
         }

         trayIcon.setImageAutoSize(true);
         trayIcon.setToolTip("Message from " + NekoAug.getInstance().getName() + " hack client");
         SystemTray.getSystemTray().add(trayIcon);
      } catch (AWTException awtException) {
         trayIcon = null;
      } catch (Throwable throwable) {
         trayIcon = null;
      }
   }

   private static BufferedImage loadTrayImage() {
      String[] candidates = {
            "assets/nekoaug/pictures/logoWindows.png",
            "assets/nekoaug/pictures/nekoaug.png",
            "assets/nekoaug/pictures/nekoaugLogo.png"
      };

      for (String candidate : candidates) {
         try {
            InputStream stream = UiIconResources.class.getClassLoader().getResourceAsStream(candidate);

            if (stream == null) {
               continue;
            }

            try {
               BufferedImage image = ImageIO.read(stream);

               if (image != null) {
                  return image;
               }
            } finally {
               stream.close();
            }
         } catch (Throwable throwable) {
            // try the next candidate
         }
      }

      return null;
   }
}
