package net.nekoaug.settings.property;


import net.nekoaug.settings.property.codec.JsonListPropertyCodec;
import net.nekoaug.settings.property.codec.JsonPropertyCodec;
import net.nekoaug.settings.property.serializer.ArrayPropertySerializer;
import net.nekoaug.settings.property.serializer.SetPropertySerializer;
public interface ConfigSerializerProvider {
   JsonPropertyCodec getJsonObjectCodec();

   JsonPropertyCodec getFloatCodec();

   JsonPropertyCodec getDoubleCodec();

   JsonPropertyCodec getIntegerCodec();

   SetPropertySerializer getStringSetCodec();

   JsonListPropertyCodec getStringListCodec();

   ArrayPropertySerializer getBooleanArrayCodec();

   JsonListPropertyCodec getBooleanListCodec();

   SetPropertySerializer getDoubleSetCodec();

   JsonListPropertyCodec getFloatListCodec();

   SetPropertySerializer getIntegerSetCodec();

   ArrayPropertySerializer getStringArrayCodec();

   JsonListPropertyCodec getDoubleListCodec();

   SetPropertySerializer getFloatSetCodec();

   SetPropertySerializer getBooleanSetCodec();

   JsonPropertyCodec getLongCodec();

   ArrayPropertySerializer getFloatArrayCodec();

   JsonPropertyCodec getJsonArrayCodec();

   JsonPropertyCodec getStringCodec();

   ArrayPropertySerializer getDoubleArrayCodec();

   ArrayPropertySerializer getIntegerArrayCodec();

   JsonPropertyCodec getBooleanCodec();

   JsonListPropertyCodec getIntegerListCodec();
}
