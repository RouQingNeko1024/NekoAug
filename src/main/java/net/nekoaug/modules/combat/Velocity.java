package net.nekoaug.modules.combat;

import java.awt.Color;
import java.util.function.BiFunction;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.EventPacket;
import net.nekoaug.utils.LicenseTimestampStore;
import net.nekoaug.ClientManagers;
import net.nekoaug.settings.MultiModeSetting;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.settings.options.VelocityLagTimingOption;
import net.nekoaug.modules.modes.velocity.PushGroundVelocityMode;
import net.nekoaug.modules.modes.velocity.KarhuVelocityMode;
import net.nekoaug.modules.modes.velocity.FenceVelocityMode;
import net.nekoaug.modules.modes.velocity.PushVelocityMode;
import net.nekoaug.modules.modes.velocity.PolarBlockVelocityMode;
import net.nekoaug.modules.modes.velocity.ReverseVelocityMode;
import net.nekoaug.modules.modes.velocity.SpoofVelocityMode;
import net.nekoaug.modules.modes.velocity.HypixelTestVelocityMode;
import net.nekoaug.modules.modes.velocity.BasicVelocityMode;
import net.nekoaug.modules.modes.velocity.MinemenVelocityMode;
import net.nekoaug.modules.modes.velocity.DelayedVelocityMode;
import net.nekoaug.modules.modes.velocity.PhaseVelocityMode;
import net.nekoaug.modules.modes.velocity.VulcanVelocityMode;
import net.nekoaug.modules.modes.velocity.TickVelocityMode;
import net.nekoaug.modules.modes.velocity.SimpleVelocityMode;
import net.nekoaug.modules.modes.velocity.SideStrafeVelocityMode;
import net.nekoaug.modules.modes.velocity.SmoothReverseVelocityMode;
import net.nekoaug.modules.modes.velocity.JumpVelocityMode;
import net.nekoaug.modules.modes.velocity.GlitchVelocityMode;
import net.nekoaug.modules.modes.velocity.CancelVelocityMode;
import net.nekoaug.modules.modes.velocity.AttackReduceVelocityMode;
import net.nekoaug.modules.modes.velocity.HypixelVelocityMode;
import net.nekoaug.modules.modes.velocity.HypixelBoostVelocityMode;
import net.nekoaug.modules.modes.velocity.MatrixSimpleVelocityMode;
import net.nekoaug.modules.modes.velocity.MatrixReverseVelocityMode;
import net.nekoaug.modules.modes.velocity.MatrixReduceVelocityMode;
import net.nekoaug.modules.modes.velocity.GrimVelocityMode;
import net.nekoaug.modules.modes.velocity.GrimDamageVelocityMode;
import net.nekoaug.modules.modes.velocity.GrimC07VelocityMode;
import net.nekoaug.modules.modes.velocity.AACZeroVelocityMode;
import net.nekoaug.modules.modes.velocity.AACPushVelocityMode;
import net.nekoaug.modules.modes.velocity.AAC5ReduceVelocityMode;
import net.nekoaug.modules.modes.velocity.AAC520VelocityMode;
import net.nekoaug.modules.modes.velocity.AAC520CombatVelocityMode;
import net.nekoaug.modules.modes.velocity.AAC4ReduceVelocityMode;
import net.nekoaug.modules.modes.velocity.IntavePolarFlagVelocityMode;
import net.nekoaug.modules.modes.velocity.LegitVelocityMode;
import net.nekoaug.modules.modes.velocity.IntaveVelocityMode;
import net.nekoaug.modules.modes.velocity.WaterVelocityMode;
import net.nekoaug.modules.modes.velocity.LadderVelocityMode;
import net.nekoaug.modules.modes.velocity.OldMinemenVelocityMode;
import net.nekoaug.modules.modes.velocity.Grim117VelocityMode;
import net.nekoaug.modules.modes.velocity.BoundingBoxVelocityMode;
import net.nekoaug.modules.modes.velocity.Intave13VelocityMode;
import net.nekoaug.modules.modes.velocity.SafeWalkVelocityMode;
import net.nekoaug.modules.modes.velocity.CustomMotionVelocityMode;
import net.nekoaug.events.listeners.PacketDelayListener;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.options.VelocityCancelPacketOption;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S29PacketSoundEffect;

public class Velocity extends Module implements MoveInputListener, PacketListener, TickListener, PacketDelayListener {
   public final MultiModeSetting mode;
   public final BooleanValue onlyGroundVelocity;
   public final BooleanValue onlyCombatVelocity;
   public final BooleanValue notWhileSPressed;
   public final BooleanValue notWhileLongJump;
   public final BooleanValue ignoreFire;
   public final BooleanValue cancelDamageSoundsFromOtherPlayers;
   private final SettingGroup lag;
   private final DoubleValue lagDuration;
   private final DoubleValue lagDurationExplosion;
   private final MultiOptionSetting lagTimings;
   private final SettingGroup packetCancelingGroup;
   private final MultiOptionSetting packetToCancel;
   private final TimeHelper velocityLagTimer;
   private final TimeHelper explosionLagTimer;
   public int attackSlowdownCount;
   public boolean movingBackward;

   public Velocity() {
       super("Velocity", "Rückstoß", new Color(83, 102, 109, 255), Categorys.COMBAT);
      BiFunction[] biFunctions = new BiFunction[]{
         BasicVelocityMode.factory(),
         LegitVelocityMode.factory(),
         PushGroundVelocityMode.factory(),
         PushVelocityMode.factory(),
         IntavePolarFlagVelocityMode.factory(),
         IntaveVelocityMode.factory(),
         Intave13VelocityMode.factory(),
         WaterVelocityMode.factory(),
         LadderVelocityMode.factory(),
         ReverseVelocityMode.factory(),
         SpoofVelocityMode.factory(),
         SafeWalkVelocityMode.factory(),
         OldMinemenVelocityMode.factory(),
         KarhuVelocityMode.factory(),
         CustomMotionVelocityMode.factory(),
         BoundingBoxVelocityMode.factory(),
         Grim117VelocityMode.factory(),
         HypixelTestVelocityMode.factory(),
         PolarBlockVelocityMode.factory(),
         FenceVelocityMode.factory(),
         AAC4ReduceVelocityMode.factory(),
         AAC520CombatVelocityMode.factory(),
         AAC520VelocityMode.factory(),
         AAC5ReduceVelocityMode.factory(),
         AACPushVelocityMode.factory(),
         AACZeroVelocityMode.factory(),
         GrimC07VelocityMode.factory(),
         GrimDamageVelocityMode.factory(),
         GrimVelocityMode.factory(),
         MatrixReduceVelocityMode.factory(),
         MatrixReverseVelocityMode.factory(),
         MatrixSimpleVelocityMode.factory(),
         HypixelBoostVelocityMode.factory(),
         HypixelVelocityMode.factory(),
         AttackReduceVelocityMode.factory(),
         CancelVelocityMode.factory(),
         GlitchVelocityMode.factory(),
         JumpVelocityMode.factory(),
         SmoothReverseVelocityMode.factory(),
         SideStrafeVelocityMode.factory(),
         SimpleVelocityMode.factory(),
         TickVelocityMode.factory(),
         VulcanVelocityMode.factory(),
         PhaseVelocityMode.factory(),
         MinemenVelocityMode.factory(),
         DelayedVelocityMode.factory()
      };
      this.mode = new MultiModeSetting(this, "Mode", biFunctions);
      this.onlyGroundVelocity = new BooleanValue(this, "OnlyGround", false);
      this.onlyCombatVelocity = new BooleanValue(this, "OnlyCombat", false);
      this.notWhileSPressed = (BooleanValue)(new BooleanValue(this, "NotWhileSPressed", false)).markVisualOnly();
      this.notWhileLongJump = (BooleanValue)(new BooleanValue(this, "NotWhileLongJump", false)).markVisualOnly();
      this.ignoreFire = new BooleanValue(this, "IgnoreFire", true);
      this.cancelDamageSoundsFromOtherPlayers = (BooleanValue)(new BooleanValue(this, "CancelDamageSoundsFromOtherPlayers", false)).markVisualOnly();
      this.lag = new SettingGroup(this, "Lag");
      this.lagDuration = new DoubleValue(this, "LagDuration", 0.0, 0.0, 400.0, 0, this.lag);
      this.lagDurationExplosion = new DoubleValue(this, "LagDurationExplosion", 0.0, 0.0, 400.0, 0, this.lag);
      this.lagTimings = new MultiOptionSetting(this, "LagTimings", VelocityLagTimingOption.values(), this.lag);
      this.packetCancelingGroup = (SettingGroup)new SettingGroup(this, "PacketCancelingGroup", true).withDisplayName("PacketCanceling");
      this.packetToCancel = new MultiOptionSetting(this, "PacketToCancel", VelocityCancelPacketOption.values(), this.packetCancelingGroup).named("PacketsToCancel");
      this.velocityLagTimer = new TimeHelper();
      this.explosionLagTimer = new TimeHelper();
      this.attackSlowdownCount = 0;
      this.movingBackward = false;

      for (VelocityCancelPacketOption option : VelocityCancelPacketOption.values()) {
         SettingGroup doubleValue3 = new SettingGroup(this, option.getName(), this.packetCancelingGroup).visibleWhen(option::isSelected);
         VelocityCancelPacketOption.setCancelTypeSetting(option, (StringValue)new StringValue(
            this, option.getName() + "CancelType", "None", new String[]{"None", "OnlyOnGround", "OnlyInAir", "Always"}, doubleValue3
         ).withDisplayName("CancelType"));
         VelocityCancelPacketOption.setPacketCountSetting(option, new DoubleValue(this, option.getName() + "PacketCount", 6.0, 1.0, 10.0, 0, doubleValue3).named("PacketCount").visibleWhen(() -> isPacketCountVisible(option)));
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)26);
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)25);
   }

   private boolean canProcessVelocity(EntityPlayerSP player) {
      return player == null
         ? false
         : (!this.notWhileSPressed.getValue() || !this.movingBackward)
            && (!player.isBurning() || !this.ignoreFire.getValue())
            && (!ClientManagers.moduleManager.longJump.isToggled() || !this.notWhileLongJump.getValue());
   }

   @Override
   public void onTick2() {
      this.attackSlowdownCount = 0;
   }

   @Override
   public void onPacketDelay2(EventPacketDelay event) {
      EntityPlayerSP thePlayer = mc.thePlayer;
      if (this.canProcessVelocity(thePlayer)) {
         Packet packet = event.getPacket();
         if (this.lagDuration.getValue() > 0.0 && packet instanceof S12PacketEntityVelocity && ((S12PacketEntityVelocity)packet).getEntityID() == thePlayer.getEntityId()) {
            this.velocityLagTimer.reset();
         }

         if (this.lagDurationExplosion.getValue() > 0.0 && packet instanceof S27PacketExplosion) {
            this.explosionLagTimer.reset();
         }

         if (thePlayer.onGround && VelocityLagTimingOption.isOptionSelected(VelocityLagTimingOption.ON_GROUND) || !thePlayer.onGround && VelocityLagTimingOption.isOptionSelected(VelocityLagTimingOption.IN_AIR)) {
            TimeHelper velocityLagTimer2 = this.velocityLagTimer;
            event.setDelayed(!velocityLagTimer2.reached(this.lagDuration.getValue()) && thePlayer.ticksExisted > 20);
            velocityLagTimer2 = this.explosionLagTimer;
            event.setDelayed(!velocityLagTimer2.reached(this.lagDurationExplosion.getValue()) && thePlayer.ticksExisted > 20);
         }
      }
   }

   @Override
   public void onPacket(EventPacket event) {
      if (this.canProcessVelocity(mc.thePlayer)) {
         Packet packet = event.getPacket();
         if (mc.thePlayer != null && mc.thePlayer.ticksExisted > 20) {
            this.handlePacketCanceling(event);
         }

         if (packet instanceof S29PacketSoundEffect && this.cancelDamageSoundsFromOtherPlayers.getValue()) {
            S29PacketSoundEffect packet2 = (S29PacketSoundEffect)packet;
            if (packet2.getSoundName().equalsIgnoreCase("game.player.hurt") || packet2.getSoundName().equalsIgnoreCase("game.player.die")) {
               event.cancel();
            }
         }
      }
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      this.movingBackward = event.getMoveForward() < 0.0F;
   }

   public void handlePacketCanceling(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof S12PacketEntityVelocity) {
         S12PacketEntityVelocity packet2 = (S12PacketEntityVelocity)packet;
         if (packet2.getEntityID() == mc.thePlayer.getEntityId() && packet2.getMotionX() != 0 && packet2.getMotionZ() != 0) {
            for (VelocityCancelPacketOption option : VelocityCancelPacketOption.values()) {
               if (this.shouldCancelPacketOption(option)) {
                  VelocityCancelPacketOption.setRemainingCancelCount(option, (int)VelocityCancelPacketOption.getPacketCountSetting(option).getValue());
               }
            }

            return;
         }
      } else if (packet instanceof S08PacketPlayerPosLook) {
         for (VelocityCancelPacketOption option2 : VelocityCancelPacketOption.values()) {
            VelocityCancelPacketOption.setRemainingCancelCount(option2, (byte)0);
         }

         return;
      }

      for (VelocityCancelPacketOption option3 : VelocityCancelPacketOption.values()) {
         if (packet.getClass().equals(VelocityCancelPacketOption.getPacketClass(option3))) {
            if (this.shouldCancelPacketOption(option3) && VelocityCancelPacketOption.getRemainingCancelCount(option3) > 0) {
               event.cancel();
               VelocityCancelPacketOption.decrementRemainingCancelCount(option3);
            }

            return;
         }
      }
   }

   private boolean shouldCancelPacketOption(VelocityCancelPacketOption option) {
      return this.isLicenseTimestampValid()
         && option.isSelected()
         && (
            VelocityCancelPacketOption.getCancelTypeSetting(option).getSelectedValue().equals("Always")
               || VelocityCancelPacketOption.getCancelTypeSetting(option).getSelectedValue().equals("OnlyInAir") && !mc.thePlayer.onGround
               || VelocityCancelPacketOption.getCancelTypeSetting(option).getSelectedValue().equals("OnlyOnGround") && mc.thePlayer.onGround
         );
   }

   private static boolean isPacketCountVisible(VelocityCancelPacketOption option) {
      return !VelocityCancelPacketOption.getCancelTypeSetting(option).getSelectedValue().equals("None");
   }

   private boolean isLicenseTimestampValid() {
      byte[] timestampBytes = LicenseTimestampStore.timestampBytes;
      boolean flag = false;
      if (timestampBytes != null) {
         long l = 0L;

         for (int i = 0; i < 8; i++) {
            l <<= 8;
            l |= (long)(timestampBytes[i] & 255);
         }

         long l2 = System.currentTimeMillis() - l;
         String str = "518400000";
         long l3 = 0L;
         int n = 0;
         int length = str.length();

         while (n < length) {
            int n2 = Character.digit(str.charAt(n++), 10);
            l3 *= 10L;
            l3 -= (long)n2;
         }

         l3 = -l3;
         flag = l2 <= l3;
      }

      return flag;
   }

}
