package net.nekoaug.settings.property.codec;

import net.nekoaug.settings.property.serializer.SetPropertySerializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Set;

public final class BooleanSetJsonCodec implements SetPropertySerializer {
   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeBooleanElement(array, (Boolean)obj);
   }

   public void writeBooleanElement(JsonArray array, Boolean bool) {
      array.add(bool == null ? com.google.gson.JsonNull.INSTANCE : new com.google.gson.JsonPrimitive(bool));
   }

   @Override
   public void readElement(Set set, JsonElement elem) {
      set.add(elem.getAsBoolean());
   }
}
