package net.nekoaug.settings.property;

import net.nekoaug.config.NamedConfigComponent;
import net.nekoaug.utils.UnaryFunction;
import com.google.gson.JsonObject;
import net.nekoaug.modules.FeatureBase;

public interface ConfigProperty extends NamedConfigComponent {
   FeatureBase getFeatureBase();

   void deserialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, boolean flag, UnaryFunction unaryFunction);

   JsonObject serialize(ConfigSerializerProvider configSerializerProvider, JsonObject json, UnaryFunction unaryFunction);

   void setFeatureBase(FeatureBase featureBase);
}
