package net.nekoaug.modules.modes.velocity;

import java.util.function.BiFunction;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.StringValue;

public class PhaseVelocityMode extends VelocityMode implements PacketListener {
   public final DoubleValue phaseHeight;
   public final BooleanValue onlyGround;
   public final StringValue phaseMode;

   public PhaseVelocityMode(Velocity velocity, SettingGroup group) {
      super(velocity, group, "Phase");
      this.phaseHeight = new DoubleValue(this.parentModule, "PhaseHeight", 0.5, 0.0, 1.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
      this.onlyGround = (BooleanValue)new BooleanValue(this.parentModule, "PhaseOnlyGround", true, this.modeSetting).withVisibility(() -> this.isSelected());
      this.phaseMode = (StringValue)new StringValue(this.parentModule, "PhaseMode", "Normal", new String[]{"Normal", "Packet"}, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new PhaseVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacket(EventPacket event) {
      if (!this.canApplyVelocity()) {
         return;
      }
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity p = (S12PacketEntityVelocity)packet;
         if (p.getEntityID() != mc.thePlayer.getEntityId()) {
            return;
         }
         if (!mc.thePlayer.onGround && this.onlyGround.getValue()) {
            return;
         }
         if (this.phaseMode.getSelectedValue().equalsIgnoreCase("Packet")) {
            if (p.getMotionX() < 500 && p.getMotionY() < 500) {
               return;
            }
            mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - this.phaseHeight.getValue(), mc.thePlayer.posZ, false));
         } else {
            mc.thePlayer.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY - this.phaseHeight.getValue(), mc.thePlayer.posZ);
         }
         event.cancel();
         p.setMotionX(0);
         p.setMotionY(0);
         p.setMotionZ(0);
      }
   }
}