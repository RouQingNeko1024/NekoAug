package net.nekoaug.mmd;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Maps the player's current state to one of the default action animations.
 *
 * <p>Priority order matters: death and sleep override everything, movement class comes before the
 * idle fallback, and ladder climbing distinguishes up / down / hanging so the arms follow.
 */
public final class MmdActionState {
   public static final String IDLE = "idle";
   public static final String WALK = "walk";
   public static final String SPRINT = "sprint";
   public static final String SNEAK = "sneak";
   public static final String SWIM = "swim";
   public static final String CRAWL = "crawl";
   public static final String CLIMB = "onClimbable";
   public static final String CLIMB_UP = "onClimbableUp";
   public static final String CLIMB_DOWN = "onClimbableDown";
   public static final String RIDE = "ride";
   public static final String HORSE = "onHorse";
   public static final String SLEEP = "sleep";
   public static final String DIE = "die";
   public static final String SWING_RIGHT = "swingRight";
   public static final String SWING_LEFT = "swingLeft";
   public static final String BLOCK = "itemActive_minecraft.shield_Right_using";

   private MmdActionState() {
   }

   public static String resolve(EntityPlayer player) {
      return resolve(player, -1.0D);
   }

   /**
    * @param measuredSpeed horizontal world speed in blocks per second, or a negative value to
    *                      fall back to {@code motionX/motionZ}
    */
   public static String resolve(EntityPlayer player, double measuredSpeed) {
      if (player == null) {
         return IDLE;
      }

      if (player.isDead || !player.isEntityAlive()) {
         return DIE;
      }

      if (player.isPlayerSleeping()) {
         return SLEEP;
      }

      if (player.isRiding()) {
         return player.ridingEntity instanceof EntityHorse ? HORSE : RIDE;
      }

      if (player.isOnLadder()) {
         if (player.motionY > 0.05D) {
            return CLIMB_UP;
         }

         return player.motionY < -0.05D ? CLIMB_DOWN : CLIMB;
      }

      if (player.isInWater()) {
         return player.isSneaking() ? CRAWL : SWIM;
      }

      if (player.isBlocking()) {
         return BLOCK;
      }

      String action = itemAction(player);

      if (action != null) {
         return action;
      }

      if (player.isSneaking()) {
         return SNEAK;
      }

      double speed = measuredSpeed >= 0.0D ? measuredSpeed
            : Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ) * 20.0D;

      // 位置差分受插值/重复渲染影响会出现瞬时毛刺；limbSwingAmount 由原版每 tick 平滑计算，用它做兜底。
      float swing = player.limbSwingAmount;
      if (swing < 0.0F) {
         swing = 0.0F;
      }
      if (swing > 0.8F) {
         swing = 0.8F;
      }

      boolean moving = speed > 0.55D || (swing > 0.08F && speed > 0.2D);

      if (!moving) {
         return IDLE;
      }

      if (player.isSprinting() && (speed > 2.2D || swing > 0.35F)) {
         return SPRINT;
      }

      return WALK;
   }

   /** Playback speed for a locomotion action, so faster movement drives the cycle faster. */
   public static float speedFor(String action, double measuredSpeed) {
      if (SPRINT.equals(action)) {
         return clamp((float)(measuredSpeed / 5.6D), 0.8F, 1.6F);
      }

      if (WALK.equals(action)) {
         return clamp((float)(measuredSpeed / 3.2D), 0.55F, 1.5F);
      }

      return 1.0F;
   }

   /**
    * Attack and item-use animations. A swing is short and non-looping, so it wins over the
    * locomotion state while it lasts; using an item (bow, shield) keeps its own clip.
    */
   private static String itemAction(EntityPlayer player) {
      if (player.isUsingItem()) {
         String use = usingAnimation(player);

         if (use != null) {
            return use;
         }
      }

      if (player.isSwingInProgress || player.swingProgress > 0.0F) {
         return player.getHeldItem() == null ? SWING_RIGHT : SWING_RIGHT;
      }

      return null;
   }

   /** Maps the item being used to a bundled itemActive clip when one exists. */
   private static String usingAnimation(EntityPlayer player) {
      net.minecraft.item.ItemStack stack = player.getHeldItem();

      if (stack == null || stack.getItem() == null) {
         return null;
      }

      String name = stack.getItem().getUnlocalizedName();

      if (name == null) {
         return null;
      }

      if (name.contains("bow")) {
         return "itemActive_minecraft.bow_Left_using";
      }

      if (name.contains("shield")) {
         return "itemActive_minecraft.shield_Right_using";
      }

      return null;
   }

   /** Swing and item-use clips are one-shot: they must not loop back to their first frame. */
   public static boolean isOneShot(String action) {
      return action != null
            && (action.startsWith("swing") || action.endsWith("_swinging"));
   }
   private static float clamp(float value, float min, float max) {
      return value < min ? min : (value > max ? max : value);
   }
}
