package net.nekoaug.modules.misc;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.airplus.via.NekoProtocol;
import net.nekoaug.settings.SettingChangeListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.DoubleValue;

public class ProtocolVersion extends Module {
   public final DoubleValue protocolVersionVal;

   public ProtocolVersion() {
       super("ProtocolVersion", "ProtokollVersion", true, Color.RED, Categorys.MISC);
      this.protocolVersionVal = (DoubleValue)new DoubleValue(this, "ProtocolVersionVal", 47.0, 0.0, 0.0, 0).visibleWhen(() -> false).withChangeListener(() -> this.applySelectedProtocolVersion());
      this.setToggled(true);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   private void applySelectedProtocolVersion() {
      // Import the old numeric setting once; never overwrite an explicit auto or named selection.
      if (net.airplus.via.ViaSettings.hasSavedChoice()) return;

      for (com.viaversion.viaversion.api.protocol.version.ProtocolVersion protocolVersion : com.viaversion.viaversion.api.protocol.version.ProtocolVersion.getReversedProtocols()) {
         if ((double)protocolVersion.getVersion() == this.protocolVersionVal.getValue()) {
            NekoProtocol.select(protocolVersion);
            return;
         }
      }
   }

}
