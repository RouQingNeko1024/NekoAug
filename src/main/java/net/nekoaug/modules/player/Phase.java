package net.nekoaug.modules.player;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.world.WorldSettings;
import java.awt.Color;
import java.util.List;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.BlockBreakListener;
import net.nekoaug.events.listeners.BlockPlaceListener;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventPacket;
import net.nekoaug.settings.StringValue;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.events.listeners.MoveListener;
import net.nekoaug.modules.modes.phase.PhaseMode;
import net.nekoaug.modules.modes.phase.VanillaPhaseMode;
import net.nekoaug.modules.modes.phase.DefaultPhaseMode;
import net.nekoaug.modules.modes.phase.FastFallPhaseMode;
import net.nekoaug.modules.modes.phase.ClipPhaseMode;
import net.nekoaug.modules.modes.phase.SkipPhaseMode;
import net.nekoaug.modules.modes.phase.AutomaticPhaseMode;
import net.nekoaug.modules.modes.phase.OldMatrixPhaseMode;
import net.nekoaug.modules.modes.phase.OldMatrixBlinkPhaseMode;
import net.nekoaug.modules.modes.phase.AACv4PhaseMode;
import net.nekoaug.modules.modes.phase.AAC350PhaseMode;
import net.nekoaug.modules.modes.phase.SpartanPhaseMode;
import java.util.HashMap;
import net.nekoaug.events.EventBlockPlace;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.events.listeners.NoClipListener;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.BlockPlaceStage;
import net.nekoaug.events.EventBlockBreak;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;

public class Phase extends Module implements NoClipListener, MoveInputListener, MoveEntityListener, TickListener, BlockBreakListener, BlockPlaceListener, UpdateListener, MoveListener, PacketListener {
   public final StringValue phaseMode;
   private final HashMap<String, PhaseMode> phaseModes;
   private final SettingGroup horizontal;
   private final BooleanValue customizeHorizontalMovespeedInBlocks;
   private final BooleanValue useSneakMotionInBlocks;
   private final DoubleValue movespeedInBlocks;
   private final SettingGroup vertical;
   private final BooleanValue fallIfNoBlockIsUnderPlayer;
   private final BooleanValue upAndDown;
   private final DoubleValue upwardsSteps;
   private final DoubleValue upwardsTickDelay;
   private final DoubleValue downwardsSteps;
   private final DoubleValue downwardsTickDelay;
   private final BooleanValue clipDownByBreaking;
   private final DoubleValue packetCount;
   private int verticalStepTicks;
   private float cachedYaw;
   private boolean insideBlock;
   private boolean clippedByBreaking;

   public Phase() {
       super("Phase", "DurchWändeGehen", new Color(45, 196, 148), Categorys.PLAYER);
      this.phaseMode = new StringValue(this, "Mode", "None", new String[]{"None", "Vanilla", "Default", "FastFall", "Clip", "Skip", "Automatic", "OldMatrix", "OldMatrixBlink", "AACv4", "AAC3.5.0", "Spartan"});
      this.phaseModes = new HashMap();
      this.registerPhaseMode(new VanillaPhaseMode(this, "Vanilla"));
      this.registerPhaseMode(new DefaultPhaseMode(this, "Default"));
      this.registerPhaseMode(new FastFallPhaseMode(this, "FastFall"));
      this.registerPhaseMode(new ClipPhaseMode(this, "Clip"));
      this.registerPhaseMode(new SkipPhaseMode(this, "Skip"));
      this.registerPhaseMode(new AutomaticPhaseMode(this, "Automatic"));
      this.registerPhaseMode(new OldMatrixPhaseMode(this, "OldMatrix"));
      this.registerPhaseMode(new OldMatrixBlinkPhaseMode(this, "OldMatrixBlink"));
      this.registerPhaseMode(new AACv4PhaseMode(this, "AACv4"));
      this.registerPhaseMode(new AAC350PhaseMode(this, "AAC3.5.0"));
      this.registerPhaseMode(new SpartanPhaseMode(this, "Spartan"));
      this.horizontal = new SettingGroup(this, "Horizontal");
      this.customizeHorizontalMovespeedInBlocks = new BooleanValue(this, "Customize horizontal Movespeed in blocks", false, this.horizontal);
      BooleanValue booleanValue = new BooleanValue(this, "Use sneak motion in blocks", false, this.horizontal);
      BooleanValue booleanValue2 = this.customizeHorizontalMovespeedInBlocks;
      this.customizeHorizontalMovespeedInBlocks.getClass();
      BooleanValue booleanValue3 = booleanValue2;
      this.useSneakMotionInBlocks = (BooleanValue)booleanValue.withVisibility(() -> booleanValue3.getValue());
      this.movespeedInBlocks = new DoubleValue(this, "Movespeed in blocks", 0.1, 1.0E-4, 1.0, 4, this.horizontal).visibleWhen(() -> this.isMovespeedInBlocksVisible());
      this.vertical = new SettingGroup(this, "Vertical");
      this.fallIfNoBlockIsUnderPlayer = new BooleanValue(this, "Fall if no block is under player", false, this.vertical);
      this.upAndDown = new BooleanValue(this, "UpAndDown", true, this.vertical);
      DoubleValue stringValue2 = new DoubleValue(this, "UpwardsSteps", 1.0, 0.0, 2.0, 2, this.vertical);
      booleanValue2 = this.upAndDown;
      this.upAndDown.getClass();
      BooleanValue booleanValue4 = booleanValue2;
      this.upwardsSteps = stringValue2.visibleWhen(() -> booleanValue4.getValue());
      DoubleValue stringValue3 = new DoubleValue(this, "UpwardsTickDelay", 5.0, 0.0, 20.0, 0, this.vertical);
      booleanValue2 = this.upAndDown;
      this.upAndDown.getClass();
      BooleanValue booleanValue5 = booleanValue2;
      this.upwardsTickDelay = stringValue3.visibleWhen(() -> booleanValue5.getValue());
      DoubleValue stringValue4 = new DoubleValue(this, "DownwardsSteps", 1.0, 0.0, 2.0, 2, this.vertical);
      booleanValue2 = this.upAndDown;
      this.upAndDown.getClass();
      BooleanValue booleanValue6 = booleanValue2;
      this.downwardsSteps = stringValue4.visibleWhen(() -> booleanValue6.getValue());
      DoubleValue stringValue5 = new DoubleValue(this, "DownwardsTickDelay", 5.0, 0.0, 20.0, 0, this.vertical);
      booleanValue2 = this.upAndDown;
      this.upAndDown.getClass();
      BooleanValue booleanValue7 = booleanValue2;
      this.downwardsTickDelay = stringValue5.visibleWhen(() -> booleanValue7.getValue());
      this.clipDownByBreaking = new BooleanValue(this, "Clip down by breaking", false, this.vertical);
      DoubleValue stringValue6 = new DoubleValue(this, "Packet count", 1.0, 1.0, 10.0, 0, this.vertical);
      booleanValue2 = this.clipDownByBreaking;
      this.clipDownByBreaking.getClass();
      BooleanValue booleanValue8 = booleanValue2;
      this.packetCount = stringValue6.visibleWhen(() -> booleanValue8.getValue());
      this.verticalStepTicks = 0;
      this.cachedYaw = 0.0F;
      this.clippedByBreaking = false;
   }

   private void registerPhaseMode(PhaseMode phaseMode) {
      this.phaseModes.put(phaseMode.getName(), phaseMode);
   }

   public boolean isPhaseMode(String string) {
      return this.phaseMode.getSelectedValue().equals(string);
   }

   private PhaseMode getPhaseMode() {
      return "None".equals(this.phaseMode.getSelectedValue()) ? null : (PhaseMode)this.phaseModes.get(this.phaseMode.getSelectedValue());
   }

   @Override
   public void onEnable() {
      PhaseMode phaseMode = this.getPhaseMode();
      if (phaseMode != null) {
         phaseMode.onEnable();
      }
   }

   @Override
   public void onDisable() {
      PhaseMode phaseMode = this.getPhaseMode();
      if (phaseMode != null) {
         phaseMode.onDisable();
      }
      mc.getTimer().timerSpeed = 1.0F;
      if (mc.playerController.getCurrentGameType() == WorldSettings.GameType.ADVENTURE) {
         mc.thePlayer.capabilities.allowEdit = false;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)27);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)20);
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)59);
      this.toggleEventSubscription((byte)60);
      this.toggleEventSubscription((byte)43);
      this.toggleEventSubscription((byte)28);
      this.toggleEventSubscription((byte)26);
   }

   @Override
   public void onUpdate2() {
      PhaseMode phaseMode = this.getPhaseMode();
      if (phaseMode != null && mc.thePlayer != null && mc.theWorld != null) {
         phaseMode.onUpdate();
      }
   }

   @Override
   public void onMove(EventMove event) {
      PhaseMode phaseMode = this.getPhaseMode();
      if (phaseMode != null && mc.thePlayer != null && mc.theWorld != null) {
         phaseMode.onMove(event);
      }
   }

   @Override
   public void onMove2(EventMove event) {
   }

   @Override
   public void onPacket(EventPacket event) {
      PhaseMode phaseMode = this.getPhaseMode();
      if (phaseMode != null && mc.thePlayer != null && mc.theWorld != null) {
         phaseMode.onPacket(event);
      }
   }

   @Override
   public void onNoClip2() {
      if (this.getPhaseMode() != null) {
         return;
      }
      this.insideBlock = this.isInsideBlock(mc.thePlayer.getEntityBoundingBox());
      if (this.insideBlock) {
         if (this.fallIfNoBlockIsUnderPlayer.getValue()) {
            if (!this.hasBlockUnderPlayer()) {
               return;
            }
         }

         mc.thePlayer.noClip = true;
         mc.thePlayer.motionY = 0.0;
         mc.thePlayer.onGround = true;
      }
   }

   private boolean hasBlockUnderPlayer() {
      AxisAlignedBB entityBoundingBox = mc.thePlayer.getEntityBoundingBox();
      entityBoundingBox = new AxisAlignedBB(entityBoundingBox.minX, entityBoundingBox.minY - 0.078, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ);

      for (AxisAlignedBB box : (Iterable<AxisAlignedBB>)(mc.theWorld.getCollidingBoundingBoxesCapped(mc.thePlayer, entityBoundingBox))) {
         if (box.maxY <= mc.thePlayer.posY && box.intersectsWith(entityBoundingBox)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onTick() {
      if (this.getPhaseMode() != null) {
         return;
      }
      this.clippedByBreaking = false;
      if (this.clipDownByBreaking.getValue()) {
         mc.thePlayer.capabilities.allowEdit = true;
         if (mc.playerController.isHittingBlock) {
            MovingObjectPosition objectMouseOver = mc.objectMouseOver;
            BlockPos blockPos = objectMouseOver.getBlockPos();
            if (objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
               && Math.abs((double)blockPos.getY() - mc.thePlayer.posY) < 2.0
               && !mc.theWorld.getBlockState2(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ()).getBlock().hasCollisionBox()) {
               EntityPlayerSP thePlayer = mc.thePlayer;
               thePlayer.sendQueue.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK, objectMouseOver.getBlockPos(), objectMouseOver.sideHit));

               for (int i = 0; (double)i < this.packetCount.getValue(); i++) {
                  thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(thePlayer.posX, thePlayer.posY, thePlayer.posZ, true));
               }

               this.clippedByBreaking = true;
               mc.playerController.setCurBlockDamageMP(1.0E-4F);
            }
         }
      }
   }

   private boolean isInsideBlock(AxisAlignedBB box) {

      for (AxisAlignedBB box2 : (Iterable<AxisAlignedBB>)(mc.theWorld.getCollidingBoundingBoxesCapped(mc.thePlayer, mc.thePlayer.getEntityBoundingBox()))) {
         if (box2.intersectsWith(box)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (this.getPhaseMode() != null) {
         return;
      }
      this.verticalStepTicks++;
      if (!this.insideBlock || !this.upAndDown.getValue()) {
         this.verticalStepTicks = 0;
      } else if (event.isJump()) {
         if ((double)this.verticalStepTicks > this.upwardsTickDelay.getValue()) {
            mc.thePlayer.motionY = this.upwardsSteps.getValue();
            this.verticalStepTicks = 0;
         }
      } else if (event.isSneak()) {
         if ((double)this.verticalStepTicks > this.downwardsTickDelay.getValue()) {
            mc.thePlayer.motionY = -this.downwardsSteps.getValue();
            this.verticalStepTicks = 0;
         }
      } else {
         this.verticalStepTicks = 0;
      }

      if (this.insideBlock) {
         if (event.isSneak() && this.upAndDown.getValue()) {
            event.setSneak(false);
         }

         if (this.useSneakMotionInBlocks.getValue()) {
            event.setSneak(true);
         }

         if (event.isJump()) {
            event.setJump(false);
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (this.getPhaseMode() != null) {
         return;
      }
      if (mc.thePlayer.noClip && this.customizeHorizontalMovespeedInBlocks.getValue() && !this.useSneakMotionInBlocks.getValue()) {
         MoveUtil.setMotionWithOffsetAndSprint(this.movespeedInBlocks.getValue(), 0.0, mc.thePlayer.rotationYaw, false);
         event.setX(mc.thePlayer.motionX);
         event.setZ(mc.thePlayer.motionZ);
      }
   }

   @Override
   public void onBlockBreak(EventBlockBreak event) {
      if (this.getPhaseMode() != null) {
         return;
      }
      if (this.clippedByBreaking || mc.playerController.getCurrentGameType() == WorldSettings.GameType.ADVENTURE) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onBlockPlace(EventBlockPlace event) {
      if (this.getPhaseMode() != null) {
         return;
      }
      if (event.getStage() == BlockPlaceStage.PRE && mc.thePlayer.capabilities.allowEdit && mc.playerController.getCurrentGameType() == WorldSettings.GameType.ADVENTURE) {
         IBlockState blockState = mc.theWorld.getBlockState(mc.objectMouseOver.getBlockPos());
         if (blockState.getBlock() != Blocks.trapdoor && (!(blockState.getBlock() instanceof BlockDoor) || blockState.getBlock() == Blocks.iron_door)) {
            event.setCancelled(true);
         }
      }
   }

   private boolean isMovespeedInBlocksVisible() {
      return this.customizeHorizontalMovespeedInBlocks.getValue() && !this.useSneakMotionInBlocks.getValue();
   }

}
