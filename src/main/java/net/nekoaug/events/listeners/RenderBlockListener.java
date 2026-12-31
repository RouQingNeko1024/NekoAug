package net.nekoaug.events.listeners;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventRenderBlock;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockPos;
import net.optifine.BlockPosM;

public interface RenderBlockListener {
   void onRenderBlock(EventRenderBlock event);

   static void onRenderBlock(BlockPosM blockPosM, IBlockState state, EventRenderBlock event) {
      EventRenderBlock.setMutablePos(event, blockPosM);
      EventRenderBlock.setBlockState(event, state);
      EventRenderBlock.setCachedBlockPos(event, (BlockPos)null);
      EventManager.getEventBus().post(30, event);
   }
}
