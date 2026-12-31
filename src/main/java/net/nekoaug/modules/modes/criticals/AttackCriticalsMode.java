package net.nekoaug.modules.modes.criticals;

import java.util.function.BiFunction;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.SettingGroup;

public class AttackCriticalsMode extends SkidCriticalsModeBase {
   public AttackCriticalsMode(Criticals criticals, SettingGroup group) {
      super(criticals, group, "Attack");
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AttackCriticalsMode((Criticals)obj, (SettingGroup)obj2);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)1);
   }

   @Override
   protected void onCritAttack(EntityLivingBase entity) {
      this.attacks++;
      if (this.attacks > 6) {
         double x = mc.thePlayer.posX;
         double y = mc.thePlayer.posY;
         double z = mc.thePlayer.posZ;
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.013256, z, false));
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.009856, z, false));
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
         this.attacks = 0;
      }
   }
}
