package net.nekoaug.modules.modes.speed;

import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventTimer;
import net.nekoaug.modules.movement.Speed;

public class TimeManipulationSpeedMode extends SpeedMode {
   public TimeManipulationSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      if (!ClientManagers.moduleManager.timeManipulation.isToggled()) {
         String str = "Please activate module Timemanipulation";
         this.speed.sendChatMessage2(str);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onTimer(EventTimer event) {
      event.setTimerSpeed(Math.max(0.1F, (float)ClientManagers.moduleManager.speed.timeManipulationTimer.getValue()));
      event.setExtraTicks((int)ClientManagers.moduleManager.speed.timeManipulationTPTicks.getValue());
   }

}
