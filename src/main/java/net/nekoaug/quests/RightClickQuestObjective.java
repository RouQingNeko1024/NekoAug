package net.nekoaug.quests;



import net.nekoaug.events.EventClick;
import net.nekoaug.events.EventManager;
import net.nekoaug.events.listeners.ClickListener;
public class RightClickQuestObjective extends QuestObjective implements ClickListener {

   public RightClickQuestObjective(int n) {
       super((double)n);
   }

   @Override
   public void onActivate() {
      EventManager.getEventBus().subscribe(7, this, 10000);
   }

   @Override
   public String getUnitLabel() {
      return "times";
   }

   @Override
   public void onDeactivate() {
      EventManager.getEventBus().unsubscribe(7, this);
   }

   public void onClick(EventClick event) {
      if (event.getRightClicks() + (event.isIgnoreVanillaClicks() ? 0 : mc.gameSettings.keyBindUseItem.getPressTime()) > 0 && !event.isBlockAllClicks() && !event.isCancelled()) {
         this.addProgress(1.0);
      }
   }

   @Override
   public String getActionVerb() {
      return "Rightclick";
   }

}
