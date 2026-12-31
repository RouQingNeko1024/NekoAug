package net.nekoaug.utils.audio;

import net.nekoaug.utils.ClientHoliday;
import net.nekoaug.utils.HolidayDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

public class ClientSounds {
   public static final ResourceLocation NekoAug_TEXTURE = new ResourceLocation("nekoaug", "sounds/buttonClick.ogg");
   public static final ResourceLocation NekoAug_TEXTURE2 = new ResourceLocation("nekoaug", "sounds/loginSuccessful.ogg");
   public static final ResourceLocation NekoAug_TEXTURE3 = new ResourceLocation("nekoaug", "sounds/welcome_to_nekoaug.ogg");
   public static final ResourceLocation GUI_TEXTURE = new ResourceLocation("gui.button.press");
   public static final ResourceLocation NekoAug_TEXTURE4;
   public static final ResourceLocation NekoAug_TEXTURE5;
   public static final ResourceLocation NekoAug_TEXTURE6 = new ResourceLocation("nekoaug", "sounds/loginFailed.ogg");
   public static final ResourceLocation NekoAug_TEXTURE7 = new ResourceLocation("nekoaug", "sounds/alarm.ogg");
   public static final ResourceLocation NekoAug_TEXTURE8 = new ResourceLocation("nekoaug", "sounds/epsound.ogg");
   public static final ResourceLocation NekoAug_TEXTURE9 = new ResourceLocation("nekoaug", "sounds/levelup.ogg");
   public static final ResourceLocation NekoAug_TEXTURE10 = new ResourceLocation("nekoaug", "sounds/mlg/hitmarker.ogg");
   public static final ResourceLocation NekoAug_TEXTURE11;
   public static final ResourceLocation NekoAug_TEXTURE12 = new ResourceLocation("nekoaug", "sounds/knockknock.ogg");
   public static final ResourceLocation NekoAug_TEXTURE13;
   public static final ResourceLocation NekoAug_TEXTURE14 = new ResourceLocation("nekoaug", "sounds/jumpscare.ogg");

   static {
      NekoAug_TEXTURE4 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
         ? new ResourceLocation("nekoaug", "sounds/halloweenToggleSound.ogg")
         : new ResourceLocation("nekoaug", "sounds/toggleSound.ogg");
      NekoAug_TEXTURE11 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
         ? new ResourceLocation("nekoaug", "sounds/halloweenToggleSound.ogg")
         : new ResourceLocation("nekoaug", "sounds/toggleSound2.ogg");
      NekoAug_TEXTURE5 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
         ? new ResourceLocation("nekoaug", "sounds/halloweenToggleSound.ogg")
         : new ResourceLocation("nekoaug", "sounds/enable.ogg");
      NekoAug_TEXTURE13 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
         ? new ResourceLocation("nekoaug", "sounds/halloweenToggleSound.ogg")
         : new ResourceLocation("nekoaug", "sounds/disable.ogg");
   }

   public static void playSound(ResourceLocation location) {
      if (Minecraft.getMinecraft() != null && Minecraft.getMinecraft().getSoundHandler() != null) {
         Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(location));
      }
   }
}
