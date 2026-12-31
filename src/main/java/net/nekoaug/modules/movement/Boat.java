package net.nekoaug.modules.movement;

import java.awt.Color;
import java.util.List;
import net.nekoaug.events.EventTimer;
import net.nekoaug.events.EventUpdate;
import net.nekoaug.events.listeners.TimerListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

/**
 * Boat: 自动登上附近的船。
 *
 * PolarLongJump 子选项开启后：
 *  - 检测附近可乘坐的船，把 timer 打到 0.1（相当于"慢动作"拉长判定窗口）；
 *  - 自动朝船移动，靠近后由 interactWithEntity 上船；
 *  - 如果玩家已经贴到船边但还没坐上去（服务器还没确认挂载），直接把船打掉，
 *    并按船朝向给玩家 BoatSpeed（bps）水平速度，形成"出船跳跃"。
 */
public class Boat extends Module implements UpdateListener, TimerListener {
   public final BooleanValue polarLongJump;
   public final DoubleValue boatSpeed;
   public final DoubleValue searchRange;
   public final DoubleValue mountRange;
   public final DoubleValue timerSpeed;
   public final BooleanValue breakBoat;
   public final BooleanValue chatMessage;
   private EntityBoat target;
   private EntityBoat lastBoat;
   private int jumpCooldown;
   private long lastBoatId = -1L;
   private boolean debugSpawned;

   public Boat() {
      super("Boat", "Boot", new Color(120, 190, 255), Categorys.MOVEMENT);
      this.polarLongJump = new BooleanValue(this, "PolarLongJump", false);
      SettingVisibilityCondition polarVisible = () -> this.polarLongJump.getValue();
      this.boatSpeed = new DoubleValue(this, "BoatSpeed", 1.2, 0.1, 5.0, 2).visibleWhen(polarVisible);
      this.searchRange = new DoubleValue(this, "SearchRange", 8.0, 2.0, 16.0, 1).visibleWhen(polarVisible);
      this.mountRange = new DoubleValue(this, "MountRange", 1.8, 0.6, 4.0, 1).visibleWhen(polarVisible);
      this.timerSpeed = new DoubleValue(this, "TimerSpeed", 0.1, 0.05, 1.0, 2).visibleWhen(polarVisible);
      this.breakBoat = (BooleanValue)((BooleanValue)new BooleanValue(this, "BreakBoat", true)).withVisibility(polarVisible);
      this.chatMessage = new BooleanValue(this, "ChatMessage", false);
   }

   @Override
   public void onClientInit() {
      if (Boolean.getBoolean("nekoaug.debug.boats")) {
         this.polarLongJump.setValue(true);
         this.chatMessage.setValue(true);
         this.setToggled(true);
      }
   }

   private void spawnDebugBoats() {
      if (mc.thePlayer == null || mc.theWorld == null) {
         return;
      }

      for (int i = 0; i < 2; i++) {
         EntityBoat boat = new EntityBoat(mc.theWorld,
               mc.thePlayer.posX + (double)(i + 1) * 2.5,
               mc.thePlayer.posY,
               mc.thePlayer.posZ + (double)i);
         boat.rotationYaw = mc.thePlayer.rotationYaw;
         mc.theWorld.spawnEntityInWorld(boat);
         System.out.println("[Boat] debug boat spawned at " + boat.posX + "," + boat.posY + "," + boat.posZ);
      }
   }

   @Override
   public void onEnable() {
      this.target = null;
      this.lastBoat = null;
      this.lastBoatId = -1L;
      this.jumpCooldown = 0;
      this.debugSpawned = false;
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.lastBoat = null;
      this.lastBoatId = -1L;
      this.jumpCooldown = 0;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)41);
   }

   @Override
   public void onTimer(EventTimer event) {
      if (this.polarLongJump.getValue() && this.target != null && mc.thePlayer != null && mc.thePlayer.ridingEntity == null) {
         event.setTimerSpeed((float)this.timerSpeed.getValue());
      }
   }

   @Override
   public void onTimer2(EventTimer event) {
   }

   @Override
   public void onUpdate(EventUpdate event) {
      if (mc.thePlayer == null || mc.theWorld == null) {
         return;
      }

      if (this.jumpCooldown > 0) {
         this.jumpCooldown--;
      }

      if (Boolean.getBoolean("nekoaug.debug.boats") && !this.debugSpawned) {
         this.debugSpawned = true;
         try {
            this.spawnDebugBoats();
         } catch (Throwable throwable) {
            System.out.println("[Boat] debug boat spawn failed: " + throwable);
         }
      }

      if (mc.thePlayer.ridingEntity instanceof EntityBoat) {
         this.target = null;
         this.lastBoat = (EntityBoat)mc.thePlayer.ridingEntity;
         return;
      }

      EntityBoat boat = this.findNearestBoat();
      this.target = boat;

      if (boat == null) {
         return;
      }

      double distance = mc.thePlayer.getDistanceToEntity(boat);
      if (this.lastBoatId != boat.getEntityId()) {
         this.lastBoatId = boat.getEntityId();
         if (this.chatMessage.getValue()) {
            this.sendChatMessage2("§bBoat: 目标距离 " + String.format("%.1f", distance) + " 格");
         }
      }

      if (!this.polarLongJump.getValue()) {
         if (distance <= 4.0) {
            mc.playerController.interactWithEntitySendPacket(mc.thePlayer, boat);
         }

         return;
      }

      if (distance > this.mountRange.getValue()) {
         this.moveToward(boat, distance);
         return;
      }

      if (this.breakBoat.getValue() && this.jumpCooldown == 0) {
         this.breakAndBoost(boat);
      } else if (!this.breakBoat.getValue()) {
         mc.playerController.interactWithEntitySendPacket(mc.thePlayer, boat);
      }
   }

   private void moveToward(EntityBoat boat, double distance) {
      double dx = boat.posX - mc.thePlayer.posX;
      double dz = boat.posZ - mc.thePlayer.posZ;
      double length = Math.sqrt(dx * dx + dz * dz);
      if (length < 0.001) {
         return;
      }

      double speed = 0.32;
      mc.thePlayer.motionX = dx / length * speed;
      mc.thePlayer.motionZ = dz / length * speed;
      if (mc.thePlayer.onGround) {
         mc.thePlayer.motionY = 0.42;
      }

      float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
      mc.thePlayer.rotationYaw = yaw;
      mc.thePlayer.rotationPitch = 0.0F;
   }

   private void breakAndBoost(EntityBoat boat) {
      this.jumpCooldown = 20;
      mc.playerController.attackEntity(mc.thePlayer, boat);
      float yaw = boat.rotationYaw;
      double radians = Math.toRadians(yaw);
      double perTick = this.boatSpeed.getValue() / 20.0;
      mc.thePlayer.motionX = -MathHelper.sin((float)radians) * perTick;
      mc.thePlayer.motionZ = MathHelper.cos((float)radians) * perTick;
      mc.thePlayer.motionY = 0.42;
      this.lastBoat = boat;
      if (this.chatMessage.getValue()) {
         this.sendChatMessage2("§bBoat: 打掉船并按朝向 X " + this.boatSpeed.getValue() + " bps 弹射");
      }
   }

   private EntityBoat findNearestBoat() {
      double range = this.polarLongJump.getValue() ? this.searchRange.getValue() : 4.0;
      AxisAlignedBB box = mc.thePlayer.getEntityBoundingBox().expand(range, range / 2.0, range);
      List boats = mc.theWorld.getEntitiesWithinAABB(EntityBoat.class, box);
      EntityBoat best = null;
      double bestDistance = Double.MAX_VALUE;

      for (int i = 0; i < boats.size(); i++) {
         Object object = boats.get(i);
         if (object instanceof EntityBoat) {
            EntityBoat boat = (EntityBoat)object;
            if (!boat.isDead && boat.riddenByEntity == null) {
               double distance = mc.thePlayer.getDistanceToEntity(boat);
               if (distance < bestDistance) {
                  bestDistance = distance;
                  best = boat;
               }
            }
         }
      }

      return best;
   }
}
