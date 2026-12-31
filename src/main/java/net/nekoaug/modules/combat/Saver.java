package net.nekoaug.modules.combat;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.File;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.utils.file.ClientFileUtil;
import net.nekoaug.utils.file.ClientPaths;
import net.nekoaug.events.listeners.TickListener;

public class Saver extends Module implements TickListener {
   private JsonArray recordedRotations;

   public Saver() {
       super("Saver", "Saver", Color.YELLOW, Categorys.COMBAT);
      this.recordedRotations = new JsonArray();
   }

   public void onEnable() {
      this.recordedRotations = new JsonArray();
   }

   public void onDisable() {
      ClientFileUtil.writeJsonArray(ClientPaths.CLIENT_DIR + File.separator + "datatest", System.currentTimeMillis() + ".json", this.recordedRotations);
      this.recordedRotations = null;
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   public void onTick5() {
      if (mc.thePlayer != null) {
         this.recordedRotations.add(this.captureRotationJson());
      }
   }

   private JsonObject captureRotationJson() {
      JsonObject json = new JsonObject();
      json.addProperty("Yaw", mc.thePlayer.rotationYaw);
      json.addProperty("Pitch", mc.thePlayer.rotationPitch);
      return json;
   }

}
