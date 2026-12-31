package net.nekoaug.modules.legit;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.utils.LicenseTimestampStore;
import net.nekoaug.utils.ActionRateAccumulator;
import net.nekoaug.ClientManagers;
import net.nekoaug.settings.RangeSetting;
import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.events.listeners.LoadWorldListener;
import net.nekoaug.events.EventLoadWorld;
import net.nekoaug.settings.options.RangeBuildSlotOption;
import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.StringValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class Range extends Module implements LoadWorldListener, TickListener, AttackEntityListener {
   private final SettingGroup combat;
   private final StringValue rangeMode;
   private final DoubleValue rangeInternal;
   private final RangeSetting baseRange;
   private final DoubleValue chanceOfExtendedRange;
   private final BooleanValue onlyWhileSprinting;
   public final BooleanValue throughWalls;
   private final SettingGroup interaction;
   public final DoubleValue buildRange;
   public final MultiOptionSetting slotsToApplyBuildRange;
   private double currentRange;
   private boolean useExtendedRange;
   private EntityLivingBase lastAttackedTarget;
   private final TimeHelper timeHelper;
   private final ActionRateAccumulator actionRateAccumulator;

   public Range() {
       super("Range", "Distanz", new Color(65, 140, 35), Categorys.LEGIT);
      this.combat = new SettingGroup(this, "Combat", true);
      this.rangeMode = new StringValue(this, "RangeMode", "Default", new String[]{"Default", "Dual"}, this.combat);
      DoubleValue stringValue2 = new DoubleValue(this, "RangeInternal", 3.0, 3.0, 4.5, 2, this.combat).named("Range");
      SettingVisibilityCondition condition = () -> {
         return this.rangeMode.getSelectedValue().equals("Default");
      };
      this.rangeInternal = stringValue2.visibleWhen(condition);
      this.baseRange = new RangeSetting(this, "BaseRange", "ExtendedRange", 3.0, 3.7, 3.0, 6.0, 2, this.combat).visibleWhen(() -> this.isBaseRangeVisible());
      this.chanceOfExtendedRange = new DoubleValue(this, "Chance of Extended Range", 50.0, 0.0, 100.0, 0, this.combat).visibleWhen(() -> this.isChanceOfExtendedRangeVisible());
      this.onlyWhileSprinting = new BooleanValue(this, "OnlyWhileSprinting", false, this.combat);
      this.throughWalls = new BooleanValue(this, "ThroughWalls", false, this.combat);
      this.interaction = new SettingGroup(this, "Interaction", true);
      this.buildRange = new DoubleValue(this, "BuildRange", 4.5, 4.5, 6.0, 2, this.interaction);
      this.slotsToApplyBuildRange = (MultiOptionSetting)(new MultiOptionSetting(this, "SlotsToApplyBuildRange", RangeBuildSlotOption.values(), this.interaction)).markVisualOnly();
      this.currentRange = 3.0;
      this.useExtendedRange = false;
      this.lastAttackedTarget = null;
      this.timeHelper = new TimeHelper();
      this.actionRateAccumulator = new ActionRateAccumulator(100, 0.0);
   }

   @Override
   public void onEnable() {
      this.currentRange = 3.0;
      this.useExtendedRange = false;
   }

   @Override
   public void onDisable() {
      this.lastAttackedTarget = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)1);
      this.toggleEventSubscription((byte)17);
   }

   @Override
   public void onTick2() {
      this.setSuffix("" + this.currentRange);
      if (this.rangeMode.getSelectedValue().equals("Default")) {
         this.currentRange = this.rangeInternal.getValue();
      } else {
         if (this.timeHelper.reached2(3000L)) {
            this.lastAttackedTarget = null;
         }

         if (this.lastAttackedTarget != null) {
            double d;
            if (this.useExtendedRange) {
               d = this.baseRange.getMaxValue();
            } else {
               d = this.baseRange.getMinValue();
            }

            this.currentRange = d;
            if (this.lastAttackedTarget.hurtTime == 9) {
               int n = MathHelper.clamp_int((int)this.chanceOfExtendedRange.getValue(), 0, 100);
               this.useExtendedRange = this.actionRateAccumulator.shouldTrigger(n);
            }
         }
      }
   }

   public boolean isCombatRangeActive() {
      return ClientManagers.moduleManager.range.isToggled() && this.isLicenseValid() && (!ClientManagers.moduleManager.range.onlyWhileSprinting.getValue() || mc.thePlayer.isSprinting());
   }

   public double getCurrentRange() {
      return this.currentRange;
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (event.getTarget() instanceof EntityLivingBase) {
         this.lastAttackedTarget = (EntityLivingBase)event.getTarget();
         this.timeHelper.reset();
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.lastAttackedTarget = null;
   }

   public double getBuildRange(double d) {
      return this.isToggled() && RangeBuildSlotOption.isCurrentSlotAllowed() ? Math.max(this.buildRange.getValue(), 4.5) : d;
   }

   private boolean isChanceOfExtendedRangeVisible() {
      return this.rangeMode.getSelectedValue().equals("Dual");
   }

   private boolean isBaseRangeVisible() {
      return this.rangeMode.getSelectedValue().equals("Dual");
   }

   private boolean isLicenseValid() {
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
