package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.TextInputSetting;
import net.nekoaug.events.listeners.LoadWorldListener;
import net.nekoaug.events.EventLoadWorld;
import net.nekoaug.NekoAug;
import net.nekoaug.settings.SettingChangeListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.StringValue;

public class CustomName extends Module implements LoadWorldListener {
   public final StringValue modes;
   public final StringValue nameFormatting;
   public final TextInputSetting customName;
   public final String pcUserName;
   public String displayName2;

   public CustomName() {
       super("CustomName", "KundenspezifischerName", new Color(63, 21, 21), Categorys.RENDER);
      this.modes = (StringValue)new StringValue(this, "Modes", "nekoaugName", new String[]{"nekoaugName", "IngameName", "PCName", "Custom"}).withChangeListener(() -> this.refreshCustomName());
      this.nameFormatting = (StringValue)new StringValue(
         this, "Name-Formatting", "Xanax", new String[]{"Xanax", "Xanax2", "Centaurus", "Centaurus2", "Skid", "Simple"}
      ).withChangeListener(() -> this.refreshCustomName());
      this.customName = (TextInputSetting)new TextInputSetting(this, "Custom name", "Example Name").withVisibility(() -> this.isCustomNameVisible());
      this.pcUserName = System.getProperty("user.name");
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)17);
   }

   public void refreshCustomName() {
      switch (this.modes.getSelectedValue()) {
         case "nekoaugName":
            this.displayName2 = NekoAug.getInstance().getUsername();
            break;
         case "IngameName":
            this.displayName2 = mc.getSession().getUsername();
            break;
         case "PCName":
            this.displayName2 = this.pcUserName;
            break;
         case "Custom":
            this.displayName2 = this.customName.getValue();
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.refreshCustomName();
   }

   private boolean isCustomNameVisible() {
      return this.modes.getSelectedValue().equals("Custom");
   }

}
