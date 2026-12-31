package net.nekoaug.modules.combat.helper;


import net.nekoaug.modules.combat.KBDisplacementHotkeyGroup;
public class DisplacementTargetBinding {
   public final KBDisplacementHotkeyGroup kbDisplacementHotkeyGroup;
   public final float degreeOffset;

   public DisplacementTargetBinding(KBDisplacementHotkeyGroup group, float f) {
      this.kbDisplacementHotkeyGroup = group;
      this.degreeOffset = f;
   }
}
