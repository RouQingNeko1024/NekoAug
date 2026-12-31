package net.nekoaug.modules.misc.helper;

import net.nekoaug.events.EventAIMoveSpeed;
import net.nekoaug.events.EventAttackEntity;
import net.nekoaug.events.EventAttackSlowdown;
import net.nekoaug.events.EventBlockBoundingBox;
import net.nekoaug.events.EventBlockChange;
import net.nekoaug.events.EventBlockOverlay;
import net.nekoaug.events.EventChat;
import net.nekoaug.events.EventChunkLoad;
import net.nekoaug.events.EventClick;
import net.nekoaug.events.EventEntityColor;
import net.nekoaug.events.EventEntityHurt;
import net.nekoaug.events.EventGameLoop;
import net.nekoaug.events.EventInventoryClick;
import net.nekoaug.events.EventInventoryClose;
import net.nekoaug.events.EventItemGlint;
import net.nekoaug.events.EventItemPos;
import net.nekoaug.events.EventKey;
import net.nekoaug.events.EventLadder;
import net.nekoaug.events.EventLeftClick;
import net.nekoaug.events.EventLoadWorld;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMouseMove;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventNightVision;
import net.nekoaug.events.EventOrientCamera;
import net.nekoaug.events.EventPacket;
import net.nekoaug.events.EventPacketDelay;
import net.nekoaug.events.EventPerspective;
import net.nekoaug.events.EventRenderBlock;
import net.nekoaug.events.EventRenderEntity;
import net.nekoaug.events.EventRenderGuiBackground;
import net.nekoaug.events.EventSafeWalk;
import net.nekoaug.events.EventSlowDown;
import net.nekoaug.events.EventSound;
import net.nekoaug.events.EventSprint;
import net.nekoaug.events.EventStep;
import net.nekoaug.events.EventSwim;
import net.nekoaug.events.EventSwing;
import net.nekoaug.events.EventTimer;
import net.nekoaug.events.EventTimerUpdate;
import net.nekoaug.events.EventUpdate;
import net.nekoaug.events.EventWebSlowDown;
import net.nekoaug.events.EventWorldColor;
import net.nekoaug.events.EventWorldTime;
import net.nekoaug.events.EventZoom;
import net.nekoaug.events.listeners.AIMoveSpeedListener;
import net.nekoaug.events.listeners.AttackEntityListener;
import net.nekoaug.events.listeners.AttackSlowdownListener;
import net.nekoaug.events.listeners.BlockBoundingBoxListener;
import net.nekoaug.events.listeners.BlockChangeListener;
import net.nekoaug.events.listeners.BlockOverlayListener;
import net.nekoaug.events.listeners.ChatListener;
import net.nekoaug.events.listeners.ChunkLoadListener;
import net.nekoaug.events.listeners.ClickGuiListener;
import net.nekoaug.events.listeners.ClickListener;
import net.nekoaug.events.listeners.DownloadTerrainListener;
import net.nekoaug.events.listeners.DropItemListener;
import net.nekoaug.events.listeners.EntityColorListener;
import net.nekoaug.events.listeners.EntityHurtListener;
import net.nekoaug.events.listeners.GameLoopListener;
import net.nekoaug.events.listeners.GuiScaleListener;
import net.nekoaug.events.listeners.InventoryClickListener;
import net.nekoaug.events.listeners.InventoryCloseListener;
import net.nekoaug.events.listeners.ItemGlintListener;
import net.nekoaug.events.listeners.ItemPosListener;
import net.nekoaug.events.listeners.KeyListener;
import net.nekoaug.events.listeners.LadderListener;
import net.nekoaug.events.listeners.LeftClickListener;
import net.nekoaug.events.listeners.LoadWorldListener;
import net.nekoaug.events.listeners.MotionListener;
import net.nekoaug.events.listeners.MouseMoveListener;
import net.nekoaug.events.listeners.MoveEntityListener;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.MoveListener;
import net.nekoaug.events.listeners.NightVisionListener;
import net.nekoaug.events.listeners.NoClipListener;
import net.nekoaug.events.listeners.OrientCameraListener;
import net.nekoaug.events.listeners.PacketDelayListener;
import net.nekoaug.events.listeners.PacketListener;
import net.nekoaug.events.listeners.PerspectiveListener;
import net.nekoaug.events.listeners.RayCastListener;
import net.nekoaug.events.listeners.RenderBlockListener;
import net.nekoaug.events.listeners.RenderEntityListener;
import net.nekoaug.events.listeners.RenderGuiBackgroundListener;
import net.nekoaug.events.listeners.RenderListener;
import net.nekoaug.events.listeners.SafeWalkListener;
import net.nekoaug.events.listeners.SilentSlotListener;
import net.nekoaug.events.listeners.SlowDownListener;
import net.nekoaug.events.listeners.SoundListener;
import net.nekoaug.events.listeners.SprintListener;
import net.nekoaug.events.listeners.StepListener;
import net.nekoaug.events.listeners.SwimListener;
import net.nekoaug.events.listeners.SwingListener;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.events.listeners.TimerListener;
import net.nekoaug.events.listeners.TimerUpdateListener;
import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.events.listeners.WebSlowDownListener;
import net.nekoaug.events.listeners.WindowResizeListener;
import net.nekoaug.events.listeners.WorldColorListener;
import net.nekoaug.events.listeners.WorldTimeListener;
import net.nekoaug.events.listeners.ZoomListener;
import net.nekoaug.modules.Module;
import net.nekoaug.modules.misc.Dummy;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.client.gui.ScaledResolution;

public class EventWarmupDummyModule
   extends Dummy
   implements AIMoveSpeedListener,
   AttackEntityListener,
   AttackSlowdownListener,
   BlockBoundingBoxListener,
   BlockOverlayListener,
   BlockChangeListener,
   ChatListener,
   ChunkLoadListener,
   ClickGuiListener,
   ClickListener,
   DownloadTerrainListener,
   DropItemListener,
   EntityColorListener,
   GuiScaleListener,
   EntityHurtListener,
   InventoryClickListener,
   InventoryCloseListener,
   ItemGlintListener,
   ItemPosListener,
   KeyListener,
   LadderListener,
   GameLoopListener,
   LeftClickListener,
   LoadWorldListener,
   MotionListener,
   MouseMoveListener,
   MoveEntityListener,
   MoveInputListener,
   NightVisionListener,
   SlowDownListener,
   WebSlowDownListener,
   OrientCameraListener,
   PacketDelayListener,
   PacketListener,
   PerspectiveListener,
   NoClipListener,
   MoveListener,
   RayCastListener,
   RenderBlockListener,
   RenderEntityListener,
   RenderGuiBackgroundListener,
   RenderListener,
   SafeWalkListener,
   SilentSlotListener,
   SoundListener,
   SprintListener,
   StepListener,
   SwimListener,
   SwingListener,
   TickListener,
   TimerListener,
   TimerUpdateListener,
   UpdateListener,
   WindowResizeListener,
   WorldColorListener,
   WorldTimeListener,
   ZoomListener {
   private boolean warmupActive;
   private final TimeHelper timeHelper;

   public EventWarmupDummyModule() {
       super();
      this.warmupActive = false;
      this.timeHelper = new TimeHelper();
   }

   public void setWarmupActive(boolean flag) {
      this.timeHelper.reset();
      this.updateEventSubscriptions();
      this.warmupActive = flag;
   }

   public void updateEventSubscriptions() {
      ((Module)this).toggleEventSubscription((byte)0);
      ((Module)this).toggleEventSubscription((byte)1);
      ((Module)this).toggleEventSubscription((byte)2);
      ((Module)this).toggleEventSubscription((byte)3);
      ((Module)this).toggleEventSubscription((byte)4);
      ((Module)this).toggleEventSubscription((byte)55);
      ((Module)this).toggleEventSubscription((byte)5);
      ((Module)this).toggleEventSubscription((byte)56);
      ((Module)this).toggleEventSubscription((byte)6);
      ((Module)this).toggleEventSubscription((byte)7);
      ((Module)this).toggleEventSubscription((byte)8);
      ((Module)this).toggleEventSubscription((byte)9);
      ((Module)this).toggleEventSubscription((byte)10);
      ((Module)this).toggleEventSubscription((byte)11);
      ((Module)this).toggleEventSubscription((byte)50);
      ((Module)this).toggleEventSubscription((byte)51);
      ((Module)this).toggleEventSubscription((byte)52);
      ((Module)this).toggleEventSubscription((byte)12);
      ((Module)this).toggleEventSubscription((byte)13);
      ((Module)this).toggleEventSubscription((byte)14);
      ((Module)this).toggleEventSubscription((byte)15);
      ((Module)this).toggleEventSubscription((byte)16);
      ((Module)this).toggleEventSubscription((byte)53);
      ((Module)this).toggleEventSubscription((byte)17);
      ((Module)this).toggleEventSubscription((byte)18);
      ((Module)this).toggleEventSubscription((byte)19);
      ((Module)this).toggleEventSubscription((byte)20);
      ((Module)this).toggleEventSubscription((byte)21);
      ((Module)this).toggleEventSubscription((byte)22);
      ((Module)this).toggleEventSubscription((byte)23);
      ((Module)this).toggleEventSubscription((byte)49);
      ((Module)this).toggleEventSubscription((byte)24);
      ((Module)this).toggleEventSubscription((byte)25);
      ((Module)this).toggleEventSubscription((byte)26);
      ((Module)this).toggleEventSubscription((byte)48);
      ((Module)this).toggleEventSubscription((byte)27);
      ((Module)this).toggleEventSubscription((byte)28);
      ((Module)this).toggleEventSubscription((byte)29);
      ((Module)this).toggleEventSubscription((byte)30);
      ((Module)this).toggleEventSubscription((byte)31);
      ((Module)this).toggleEventSubscription((byte)54);
      ((Module)this).toggleEventSubscription((byte)32);
      ((Module)this).toggleEventSubscription((byte)33);
      ((Module)this).toggleEventSubscription((byte)34);
      ((Module)this).toggleEventSubscription((byte)35);
      ((Module)this).toggleEventSubscription((byte)36);
      ((Module)this).toggleEventSubscription((byte)37);
      ((Module)this).toggleEventSubscription((byte)38);
      ((Module)this).toggleEventSubscription((byte)39);
      ((Module)this).toggleEventSubscription((byte)40);
      ((Module)this).toggleEventSubscription((byte)41);
      ((Module)this).toggleEventSubscription((byte)42);
      ((Module)this).toggleEventSubscription((byte)43);
      ((Module)this).toggleEventSubscription((byte)47);
      ((Module)this).toggleEventSubscription((byte)44);
      ((Module)this).toggleEventSubscription((byte)45);
      ((Module)this).toggleEventSubscription((byte)46);
   }

   public boolean isToggled() {
      return this.warmupActive;
   }

   public void onAIMoveSpeed(EventAIMoveSpeed event) {
   }

   public void onAttackEntity(EventAttackEntity event) {
   }

   public void onAttackEntity() {
      AttackEntityListener.super.onAttackEntity();
   }

   public void onBlockBoundingBox(EventBlockBoundingBox event) {
   }

   public void onBlockOverlay(EventBlockOverlay event) {
   }

   public void onBlockChange(EventBlockChange event) {
   }

   public void onChat(EventChat event) {
   }

   public void onChunkLoad(EventChunkLoad event) {
   }

   public void onClickGui2() {
   }

   public void onClickGui() {
      ClickGuiListener.super.onClickGui();
   }

   public void onClick(EventClick event) {
   }

   public void onClick() {
      ClickListener.super.onClick();
   }

   public void onDownloadTerrain() {
   }

   public void onDropItem2() {
   }

   public void onEntityColor(EventEntityColor event) {
   }

   public void onGuiScale() {
   }

   public void onEntityHurt(EventEntityHurt event) {
   }

   public void onInventoryClick(EventInventoryClick event) {
   }

   @Override
   public boolean onInventoryClose() {
      return false;
   }

   @Override
   public void onInventoryClose(EventInventoryClose event) {
   }

   public void onItemGlint(EventItemGlint event) {
   }

   public void onItemPos(EventItemPos event) {
   }

   public void onKey2(EventKey event) {
   }

   public void onLadder(EventLadder event) {
   }

   public void onGameLoop(EventGameLoop event) {
   }

   public void onLeftClick(EventLeftClick event) {
   }

   public void onLoadWorld(EventLoadWorld event) {
   }

   public void onMotion(EventMotion event) {
   }

   public void onMotion() {
      MotionListener.super.onMotion();
   }

   public void onMouseMove(EventMouseMove event) {
   }

   public void onMouseMove() {
      MouseMoveListener.super.onMouseMove();
   }

   public void onMoveInput3(EventMoveInput event) {
   }

   public void onMoveInput(EventMoveInput event) {
   }

   public void onNightVision(EventNightVision event) {
   }

   public void onNightVision2(EventNightVision event) {
   }

   public void onSlowDown(EventSlowDown event) {
   }

   public void onWebSlowDown(EventWebSlowDown event) {
   }

   public void onOrientCamera(EventOrientCamera event) {
   }

   public void onPerspective(EventPerspective event) {
   }

   public void onNoClip2() {
   }

   public void onMove(EventMove event) {
   }

   public void onMove2(EventMove event) {
   }

   public void onRayCast() {
   }

   public void onRenderBlock(EventRenderBlock event) {
   }

   public void onRenderEntity(EventRenderEntity event) {
   }

   public void onRenderGuiBackground(EventRenderGuiBackground event) {
   }

   public void onSafeWalk(EventSafeWalk event) {
   }

   public void onSafeWalk2(EventSafeWalk event) {
      SafeWalkListener.super.onSafeWalk2(event);
   }

   public void onSilentSlot() {
   }

   public void onSound(EventSound event) {
   }

   public void onStep(EventStep event) {
   }

   public void onStep() {
   }

   public void onSwim(EventSwim event) {
   }

   public void onSwing(EventSwing event) {
   }

   public void onTimer2(EventTimer event) {
   }

   public void onTimer(EventTimer event) {
   }

   public void onTimerUpdate(EventTimerUpdate event) {
   }

   public void onWindowResize2(int n, int n2) {
   }

   public void onWorldTime(EventWorldTime event) {
   }

   public void onZoom(EventZoom event) {
   }

   public void onAttackSlowdown(EventAttackSlowdown event) {
      AttackSlowdownListener.super.onAttackSlowdown(event);
   }

   public void onAttackSlowdown2(EventAttackSlowdown event) {
      AttackSlowdownListener.super.onAttackSlowdown2(event);
   }

   public void onMoveEntity(EventMoveEntity event) {
      MoveEntityListener.super.onMoveEntity(event);
   }

   public void onMoveEntity2(EventMoveEntity event) {
      MoveEntityListener.super.onMoveEntity2(event);
   }

   public void onPacketDelay2(EventPacketDelay event) {
      PacketDelayListener.super.onPacketDelay2(event);
   }

   public void onPacketDelay(EventPacketDelay event) {
      PacketDelayListener.super.onPacketDelay(event);
   }

   public void onPacket2(EventPacket event) {
      PacketListener.super.onPacket2(event);
   }

   public void onPacket5(EventPacket event) {
      PacketListener.super.onPacket5(event);
   }

   public void onPacket3(EventPacket event) {
      PacketListener.super.onPacket3(event);
   }

   public void onPacket(EventPacket event) {
      PacketListener.super.onPacket(event);
   }

   public void onPacket4(EventPacket event) {
      PacketListener.super.onPacket4(event);
   }

   public void onRender(float f) {
      RenderListener.super.onRender(f);
   }

   public void onRender2(float f, ScaledResolution sr) {
      RenderListener.super.onRender2(f, sr);
   }

   public void onRender(float f, ScaledResolution sr) {
      RenderListener.super.onRender(f, sr);
   }

   public void onSprint2(EventSprint event) {
      SprintListener.super.onSprint2(event);
   }

   public void onSprint(EventSprint event) {
      SprintListener.super.onSprint(event);
   }

   public void onSprint3(EventSprint event) {
      SprintListener.super.onSprint3(event);
   }

   public void onTick() {
      TickListener.super.onTick();
   }

   public void onTick2() {
      TickListener.super.onTick2();
      if (this.timeHelper.reached2(10000L)) {
         this.setWarmupActive(false);
      }
   }

   public void onTick5() {
      TickListener.super.onTick5();
   }

   public void onTick3() {
      TickListener.super.onTick3();
   }

   public void onTick4() {
      TickListener.super.onTick4();
   }

   public void onUpdate2() {
      UpdateListener.super.onUpdate2();
   }

   public void onUpdate(EventUpdate event) {
      UpdateListener.super.onUpdate(event);
   }

   public void onUpdate() {
      UpdateListener.super.onUpdate();
   }

   public void onWorldColor(EventWorldColor event) {
      WorldColorListener.super.onWorldColor(event);
   }

   public void onWorldColor2(EventWorldColor event) {
      WorldColorListener.super.onWorldColor2(event);
   }
}
