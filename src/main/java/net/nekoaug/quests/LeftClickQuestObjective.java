package net.nekoaug.quests;



import net.nekoaug.events.EventLeftClick;
import net.nekoaug.events.EventManager;
import net.nekoaug.events.listeners.LeftClickListener;
public class LeftClickQuestObjective extends QuestObjective implements LeftClickListener {

   @Override
   public void onLeftClick(EventLeftClick event) {
      this.addProgress(1.0);
   }

   @Override
   public String getActionVerb() {
      return "Leftclick";
   }

   @Override
   public String getUnitLabel() {
      return "times";
   }

   public LeftClickQuestObjective(int n) {
       super((double)n);
   }

   @Override
   public void onDeactivate() {
      EventManager.getEventBus().unsubscribe(53, this);
   }

   @Override
   public void onActivate() {
      EventManager.getEventBus().subscribe(53, this);
   }
}
