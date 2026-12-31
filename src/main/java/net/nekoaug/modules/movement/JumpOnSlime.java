package net.nekoaug.modules.movement;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.settings.BooleanValue;
import net.minecraft.block.BlockSlime;
import net.minecraft.util.BlockPos;

public class JumpOnSlime extends Module implements MoveInputListener {
   private final BooleanValue inInv;

   public JumpOnSlime() {
       super("JumpOnSlime", "SpringeAufSchleim", new Color(35, 52, 45), Categorys.MOVEMENT);
      this.inInv = new BooleanValue(this, "InInv", false);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)21);
   }

   public void onMoveInput3(EventMoveInput event) {
      if ((mc.currentScreen == null || this.inInv.getValue())
         && mc.thePlayer.onGround
         && mc.theWorld.getBlockState(new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.5, mc.thePlayer.posZ)).getBlock() instanceof BlockSlime) {
         event.setJump(true);
      }
   }

}
