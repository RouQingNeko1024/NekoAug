package net.nekoaug.settings.property;

import net.nekoaug.settings.property.serializer.SetPropertySerializer;
import net.nekoaug.utils.UnaryFunction;
import com.google.gson.JsonObject;
import java.util.Set;
import net.nekoaug.modules.FeatureBase;

public class BooleanSetProperty extends AbstractConfigProperty {

   @Override
   public JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction) {
      super.serialize(configSerializerProvider, json, unaryFunction);
      configSerializerProvider.getBooleanSetCodec().writeSet(this.getName(), (Set)this.getValue(), json);
      return json;
   }

   public BooleanSetProperty(FeatureBase featureBase2, String str, Set set, Set set2) {
       super(featureBase2, str, set, set2);
   }

   public BooleanSetProperty(FeatureBase featureBase2, String str, Set set) {
       super(featureBase2, str, set);
   }

   public void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction) {
      this.applyValue(configSerializerProvider.getBooleanSetCodec().readSet(this.getName(), flag ? (Set)this.getDefaultValue() : (Set)this.getValue(), json));
   }
}
