package net.nekoaug.modules.movement.helper;

import net.nekoaug.modules.modes.fastladder.MotionModifierFastLadderMode;
import net.nekoaug.modules.modes.motion.MotionModifierEngine;
import net.nekoaug.modules.Module;
import net.nekoaug.modules.movement.FastLadder;

public class FastLadderMotionModifier extends MotionModifierEngine {
   public final FastLadder fastLadder;
   public final MotionModifierFastLadderMode motionModifierFastLadderMode;

   public FastLadderMotionModifier(MotionModifierFastLadderMode mode, Module module, FastLadder fastLadder2) {
       super(module);
       this.motionModifierFastLadderMode = mode;
       this.fastLadder = fastLadder2;
   }

   @Override
   public boolean isOnLadder() {
      return this.fastLadder.isOnClimbable();
   }
}
