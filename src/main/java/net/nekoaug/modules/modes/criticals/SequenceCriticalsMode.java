package net.nekoaug.modules.modes.criticals;

import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.network.play.client.C03PacketPlayer;

public abstract class SequenceCriticalsMode extends CriticalsMode implements AttackEntityListener {
   public SequenceCriticalsMode(Criticals criticals, SettingGroup group, String name) {
      super(criticals, group, name);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   protected void send(double yOffset, boolean ground) {
      this.send(0.0, yOffset, 0.0, ground);
   }

   protected void send(double xOffset, double yOffset, double zOffset, boolean ground) {
      if (mc.thePlayer != null) {
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(
            mc.thePlayer.posX + xOffset, mc.thePlayer.posY + yOffset, mc.thePlayer.posZ + zOffset, ground));
      }
   }

   @Override
   public abstract void onAttackEntity(EventAttackEntity event);
}
