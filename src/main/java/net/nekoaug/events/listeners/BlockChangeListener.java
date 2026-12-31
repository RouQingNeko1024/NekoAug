package net.nekoaug.events.listeners;

import net.nekoaug.events.EventBlockChange;
import net.nekoaug.events.EventManager;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;

public interface BlockChangeListener {
   static void onBlockChange(int n, int n2, int n3, IBlockState state, BlockPos pos) {
      EventManager.getEventBus().post(55, new EventBlockChange(n, n2, n3, state, pos));
   }

   void onBlockChange(EventBlockChange event);
}
