package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import java.util.function.BiFunction;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.StringValue;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;

public class MotionCriticalsMode extends SequenceCriticalsMode implements PacketListener {
   private final StringValue motionMode;

   public MotionCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Motion");
      this.motionMode = (StringValue)new StringValue(this.parentModule, "MotionMode",
         "Jump", new String[]{"RedeSkyLowHop", "Hop", "Jump", "LowJump", "MinemoraTest"}, this.modeSetting)
            .withDisplayName("MotionMode");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MotionCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (!this.shouldCrit() || mc.thePlayer == null) {
         return;
      }
      String selected = this.motionMode.getSelectedValue().toLowerCase();
      if (selected.equals("jump")) {
         mc.thePlayer.motionY = 0.41999998688698;
      } else if (selected.equals("lowjump")) {
         mc.thePlayer.motionY = 0.3425;
      } else if (selected.equals("redeskylowhop")) {
         mc.thePlayer.motionY = 0.35;
      } else if (selected.equals("hop")) {
         mc.thePlayer.motionY = 0.1;
         mc.thePlayer.fallDistance = 0.1F;
         mc.thePlayer.onGround = false;
      } else if (selected.equals("minemoratest")) {
         mc.getTimer().timerSpeed = 0.82F;
         mc.thePlayer.motionY = 0.124514;
      }
   }

   @Override
   public void onPacket2(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof C03PacketPlayer && this.motionMode.getSelectedValue().equalsIgnoreCase("minemoratest")) {
         if (mc.thePlayer == null || !(mc.thePlayer.hurtTime > 0
            || (net.nekoaug.ClientManagers.moduleManager.killAura.isToggled() && net.nekoaug.ClientManagers.moduleManager.killAura.target != null))) {
            mc.getTimer().timerSpeed = 1.0F;
         }
      }
   }
}