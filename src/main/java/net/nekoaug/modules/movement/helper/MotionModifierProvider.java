package net.nekoaug.modules.movement.helper;

import net.nekoaug.modules.modes.motion.MotionModifierEngine;
import net.nekoaug.modules.misc.Dummy;

public interface MotionModifierProvider {
   Dummy getDummy();

   MotionModifierEngine getMotionModifierEngine();
}
