package net.nekoaug.modules.modes.anticheat.intave14.inventory;

import net.nekoaug.modules.ModuleMode;
import net.nekoaug.NekoAug;
import net.nekoaug.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.network.Packet;

public class Intave14InventoryWalkingCheck extends ModuleMode {
   private int walkingClickViolations = 0;

   @Override
   public void onClientPacket(Packet packet) {
      NekoAug.getInstance().getClass();
   }

   public Intave14InventoryWalkingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onTick() {
   }
}
