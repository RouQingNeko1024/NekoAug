package net.nekoaug.modules.modes.criticals;

import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.modules.combat.Criticals;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;

public abstract class SkidCriticalsModeBase extends CriticalsMode implements AttackEntityListener {
   protected final DoubleValue timerValue;
   protected final DoubleValue delay;
   protected final DoubleValue hurtTime;
   protected final TimeHelper msTimer = new TimeHelper();
   protected int attacks;
   protected int blinktick;
   protected int jump;
   protected int airtick;
   protected boolean dotimercri;

   protected SkidCriticalsModeBase(Criticals criticals, SettingGroup group, String name) {
      super(criticals, group, name);
      this.timerValue = new DoubleValue(this.parentModule, name + "TimerValue", 0.75, 0.1, 1.0, 2, this.modeSetting).named("TimerValue").visibleWhen(() -> this.isSelected());
      this.delay = new DoubleValue(this.parentModule, name + "Delay", 0.0, 0.0, 500.0, 0, this.modeSetting).named("Delay").visibleWhen(() -> this.isSelected());
      this.hurtTime = new DoubleValue(this.parentModule, name + "HurtTime", 10.0, 0.0, 10.0, 0, this.modeSetting).named("HurtTime").visibleWhen(() -> this.isSelected());
   }

   @Override
   public void onEnable() {
      this.attacks = 0;
      this.blinktick = 0;
      this.jump = 0;
      this.airtick = 0;
      this.dotimercri = false;
      this.msTimer.reset();
   }

   @Override
   public void onDisable() {
      this.dotimercri = false;
      if (mc.getTimer() != null) {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (!(event.getTarget() instanceof EntityLivingBase)) {
         return;
      }
      if (mc.thePlayer == null) {
         return;
      }
      EntityLivingBase entity = (EntityLivingBase)event.getTarget();
      if (mc.thePlayer.isPotionActive(Potion.jump)) {
         return;
      }
      if (!mc.thePlayer.onGround
         || mc.thePlayer.isOnLadder()
         || mc.thePlayer.isInWeb
         || mc.thePlayer.isInWater()
         || mc.thePlayer.isInLava()
         || mc.thePlayer.ridingEntity != null
         || entity.hurtTime > (int)this.hurtTime.getValue()
         || ClientManagers.moduleManager.fly.isToggled()
         || !this.msTimer.reached2((long)this.delay.getValue())) {
         return;
      }
      this.onCritAttack(entity);
      this.msTimer.reset();
   }

   protected abstract void onCritAttack(EntityLivingBase entity);
}
