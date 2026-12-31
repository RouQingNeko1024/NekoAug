package net.nekoaug.modules.combat;

import java.awt.Color;
import java.util.function.BiFunction;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.ModeSetting;
import net.nekoaug.modules.modes.criticals.PacketCriticalsMode;
import net.nekoaug.modules.modes.criticals.PacketEditCriticalsMode;
import net.nekoaug.modules.modes.criticals.LagCriticalsMode;
import net.nekoaug.modules.modes.criticals.NoGroundCriticalsMode;
import net.nekoaug.modules.modes.criticals.IntaveLowHopCriticalsMode;
import net.nekoaug.modules.modes.criticals.CustomPacketCriticalsMode;
import net.nekoaug.modules.modes.criticals.JumpCriticalsMode;
import net.nekoaug.modules.modes.criticals.IntaveSemiCriticalsMode;
import net.nekoaug.modules.modes.criticals.Aac431OldHytCriticalsMode;
import net.nekoaug.modules.modes.criticals.Aac504CriticalsMode;
import net.nekoaug.modules.modes.criticals.Aac5PacketCriticalsMode;
import net.nekoaug.modules.modes.criticals.AacPacketCriticalsMode;
import net.nekoaug.modules.modes.criticals.BlocksMcCriticalsMode;
import net.nekoaug.modules.modes.criticals.FakeCollideCriticalsMode;
import net.nekoaug.modules.modes.criticals.HorizonCriticalsMode;
import net.nekoaug.modules.modes.criticals.HoverCriticalsMode;
import net.nekoaug.modules.modes.criticals.MatrixSemiCriticalsMode;
import net.nekoaug.modules.modes.criticals.MatrixSmartCriticalsMode;
import net.nekoaug.modules.modes.criticals.MoreCriticalsMode;
import net.nekoaug.modules.modes.criticals.MotionCriticalsMode;
import net.nekoaug.modules.modes.criticals.NcpLatestCriticalsMode;
import net.nekoaug.modules.modes.criticals.NcpMotionCriticalsMode;
import net.nekoaug.modules.modes.criticals.NcpPacketCriticalsMode;
import net.nekoaug.modules.modes.criticals.OtherNcpPacketCriticalsMode;
import net.nekoaug.modules.modes.criticals.PacketJumpCriticalsMode;
import net.nekoaug.modules.modes.criticals.TakaAcCriticalsMode;
import net.nekoaug.modules.modes.criticals.TpHopCriticalsMode;
import net.nekoaug.modules.modes.criticals.VerusSmartCriticalsMode;
import net.nekoaug.modules.modes.criticals.VulcanCriticalsMode;
import net.nekoaug.modules.modes.criticals.GrimCriticalsMode;
import net.nekoaug.modules.modes.criticals.AttackCriticalsMode;
import net.nekoaug.modules.modes.criticals.RenderCriticalsMode;
import net.nekoaug.modules.modes.criticals.LegitCriticalsMode;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;

public class Criticals extends Module implements TickListener {
   public final ModeSetting mode;
   public final BooleanValue onlyWhileJumpKeyPressed;
   public final BooleanValue onlyWhileKillAuraTarget;
   public final BooleanValue criticalsInAir;
   public final BooleanValue criticalsOnGround;
   public final BooleanValue ignoreOnFire;
   public final BooleanValue onlyWhileSprinting;

   public Criticals() {
       super("Criticals", "KritischeTreffer", Color.RED, Categorys.COMBAT);
      BiFunction[] biFunctions = new BiFunction[]{
         NoGroundCriticalsMode.factory(),
         PacketCriticalsMode.factory(),
         CustomPacketCriticalsMode.factory(),
         PacketEditCriticalsMode.factory(),
         IntaveLowHopCriticalsMode.factory(),
         LagCriticalsMode.factory(),
         JumpCriticalsMode.factory(),
         JumpCriticalsMode.factory(),
         IntaveSemiCriticalsMode.factory(),
         Aac431OldHytCriticalsMode.factory(),
         Aac504CriticalsMode.factory(),
         Aac5PacketCriticalsMode.factory(),
         AacPacketCriticalsMode.factory(),
         BlocksMcCriticalsMode.factory(),
         FakeCollideCriticalsMode.factory(),
         HorizonCriticalsMode.factory(),
         HoverCriticalsMode.factory(),
         MatrixSemiCriticalsMode.factory(),
         MatrixSmartCriticalsMode.factory(),
         MoreCriticalsMode.factory(),
         MotionCriticalsMode.factory(),
         NcpLatestCriticalsMode.factory(),
         NcpMotionCriticalsMode.factory(),
         NcpPacketCriticalsMode.factory(),
         OtherNcpPacketCriticalsMode.factory(),
         PacketJumpCriticalsMode.factory(),
         TakaAcCriticalsMode.factory(),
         TpHopCriticalsMode.factory(),
         VerusSmartCriticalsMode.factory(),
         VulcanCriticalsMode.factory(),
         GrimCriticalsMode.factory(),
         AttackCriticalsMode.factory(),
         RenderCriticalsMode.factory(),
         LegitCriticalsMode.factory()
      };
      this.mode = new ModeSetting(this, "Mode", "NoGround", biFunctions);
      BooleanValue booleanValue = new BooleanValue(this, "OnlyWhileJumpKeyPressed", false);
      SettingVisibilityCondition condition = () -> {
         return this.isClassicMode();
      };
      this.onlyWhileJumpKeyPressed = (BooleanValue)booleanValue.withVisibility(condition);
      this.onlyWhileKillAuraTarget = (BooleanValue)new BooleanValue(this, "onlyWhileKillAuraTarget", false).withVisibility(() -> this.isKillAuraTargetSettingVisible());
      this.criticalsInAir = (BooleanValue)new BooleanValue(this, "CriticalsInAir", true).withVisibility(() -> this.isInAirSettingVisible());
      this.criticalsOnGround = (BooleanValue)new BooleanValue(this, "CriticalsOnGround", true).withVisibility(() -> this.isOnGroundSettingVisible());
      this.ignoreOnFire = (BooleanValue)new BooleanValue(this, "IgnoreOnFire", false).withVisibility(() -> this.isReferenceMode());
      this.onlyWhileSprinting = (BooleanValue)new BooleanValue(this, "OnlyWhileSprinting", true).withVisibility(() -> this.isReferenceMode());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onTick() {
      this.setSuffix(this.mode.getSelectedValue());
   }

   private boolean isClassicMode() {
      return !this.isSkidMode()
         && !"Lag".equals(this.mode.getSelectedValue())
         && !"Jump".equals(this.mode.getSelectedValue())
         && !"IntaveSemi".equals(this.mode.getSelectedValue());
   }

   private boolean isSkidMode() {
      String selected = this.mode.getSelectedValue();
      return "Grim".equals(selected) || "Attack".equals(selected) || "Render".equals(selected) || "Legit".equals(selected);
   }

   private boolean isReferenceMode() {
      String selected = this.mode.getSelectedValue();
      return selected.equals("Jump") || selected.equals("IntaveSemi");
   }

   private boolean isOnGroundSettingVisible() {
      return this.isClassicMode();
   }

   private boolean isInAirSettingVisible() {
      return this.isClassicMode();
   }

   private boolean isKillAuraTargetSettingVisible() {
      return this.isClassicMode();
   }


}
