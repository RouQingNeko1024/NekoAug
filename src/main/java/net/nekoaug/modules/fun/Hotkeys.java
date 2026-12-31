package net.nekoaug.modules.fun;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventKey;
import net.nekoaug.settings.Setting;
import net.nekoaug.settings.KeybindSetting;
import net.nekoaug.settings.TextInputSetting;
import net.nekoaug.settings.DynamicSettingList;
import net.nekoaug.events.listeners.KeyListener;
import net.nekoaug.settings.SettingGroup;

public class Hotkeys extends Module implements KeyListener {
   private final DynamicSettingList hotkeys;

   public Hotkeys() {
       super("Hotkeys", "HeißeSchlüssel", new Color(150, 255, 211), Categorys.FUN);
      this.hotkeys = new DynamicSettingList(this, "Hotkeys", n -> this.createHotkeyEntry(n), 0, 50);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)14);
   }

   @Override
   public void onKey2(EventKey event) {

      for (SettingGroup doubleValue : (Iterable<SettingGroup>)(this.hotkeys.getEntries())) {
         KeybindSetting keybindSetting = null;
         TextInputSetting textInputSetting = null;

         for (Setting setting : (Iterable<Setting>)(doubleValue.getChildren())) {
            if (setting instanceof KeybindSetting) {
               keybindSetting = (KeybindSetting)setting;
            } else if (setting instanceof TextInputSetting) {
               textInputSetting = (TextInputSetting)setting;
            }
         }

         if (keybindSetting != null && textInputSetting != null && event.getKeyCode() == keybindSetting.getKeyCode() && mc.thePlayer != null) {
            mc.thePlayer.sendChatMessage(textInputSetting.getValue());
         }
      }
   }

   private SettingGroup createHotkeyEntry(int n) {
      SettingGroup doubleValue = new SettingGroup(this, "Hotkey_" + n, true);
      new KeybindSetting(this, "Key_" + n, doubleValue);
      new TextInputSetting(this, "Text_" + n, "", doubleValue);
      return doubleValue;
   }

}
