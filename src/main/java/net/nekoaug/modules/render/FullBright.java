package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.NightVisionListener;
import net.nekoaug.events.EventNightVision;
import net.nekoaug.settings.SettingChangeListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.minecraft.client.settings.GameSettings;

public class FullBright extends Module implements NightVisionListener {
   public final StringValue mode;
   public final BooleanValue other;
   private float savedGamma;

   public FullBright() {
       super("FullBright", "VolleHelligkeit", new Color(188, 213, 25), Categorys.RENDER);
      this.mode = (StringValue)new StringValue(this, "Mode", "NightVision", new String[]{"NightVision", "Gamma"}).withChangeListener(() -> this.onModeChanged());
      this.other = (BooleanValue)new BooleanValue(this, "Other", true).withVisibility(() -> this.isOtherNightVisionVisible());
      this.savedGamma = 1.0F;
   }

   @Override
   public void onEnable() {
      this.savedGamma = mc.gameSettings.gammaSetting;
      if (this.mode.getSelectedValue().equals("Gamma")) {
         mc.gameSettings.gammaSetting = 10.0F;
      }
   }

   @Override
   public void onDisable() {
      ((GameSettings)null).gammaSetting = Math.min(this.savedGamma, 1.0F);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)22);
   }

   @Override
   public void onNightVision(EventNightVision event) {
      if (!this.mode.getSelectedValue().equals("Gamma")) {
         event.setEnabled(true);
      }
   }

   @Override
   public void onNightVision2(EventNightVision event) {
      if (!this.other.getValue()) {
         event.setEnabled(true);
      }
   }

   private boolean isOtherNightVisionVisible() {
      return this.mode.getSelectedValue().equals("NightVision");
   }

   private void onModeChanged() {
      if (this.isToggled()) {
         if (this.mode.getSelectedValue().equals("Gamma")) {
            mc.gameSettings.gammaSetting = 10.0F;
         } else if (mc.gameSettings.gammaSetting > 1.0F) {
            mc.gameSettings.gammaSetting = Math.min(this.savedGamma, 1.0F);
         }
      } else if (mc.gameSettings.gammaSetting > 1.0F) {
         mc.gameSettings.gammaSetting = Math.min(this.savedGamma, 1.0F);
      }
   }

}
