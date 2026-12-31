package net.nekoaug.settings.property.codec;

import net.nekoaug.settings.property.serializer.ArrayPropertySerializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.List;

public final class FloatArrayJsonCodec implements ArrayPropertySerializer {
   @Override
   public void writeElement(JsonArray array, Object obj) {
      this.writeFloatElement(array, (Float)obj);
   }

   @Override
   public void readElement(List list, JsonElement elem) {
      list.add(elem.getAsFloat());
   }

   public void writeFloatElement(JsonArray array, Float f) {
      array.add(f == null ? com.google.gson.JsonNull.INSTANCE : new com.google.gson.JsonPrimitive(f));
   }
}
