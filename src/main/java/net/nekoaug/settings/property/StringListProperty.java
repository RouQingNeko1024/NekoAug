package net.nekoaug.settings.property;

import net.nekoaug.settings.property.codec.JsonListPropertyCodec;
import net.nekoaug.utils.UnaryFunction;
import com.google.gson.JsonObject;
import java.util.List;
import net.nekoaug.modules.FeatureBase;

public class StringListProperty extends AbstractConfigProperty {

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      super.serialize(configSerializerProvider, json, unaryFunction);
      configSerializerProvider.getStringListCodec().writeList(this.getName(), (List)this.getValue(), json);
      return json;
   }

   public StringListProperty(FeatureBase featureBase2, String str, List list, List list2) {
       super(featureBase2, str, list, list2);
   }

   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      this.applyValue(configSerializerProvider.getStringListCodec().readList(this.getName(), flag ? (List)this.getDefaultValue() : (List)this.getValue(), json));
   }

   public StringListProperty(FeatureBase featureBase2, String str, List list) {
       super(featureBase2, str, list);
   }
}
