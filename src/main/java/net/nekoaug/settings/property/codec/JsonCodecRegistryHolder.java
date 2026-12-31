package net.nekoaug.settings.property.codec;


import net.nekoaug.settings.property.serializer.GsonConfigSerializerProvider;
public interface JsonCodecRegistryHolder {
   GsonConfigSerializerProvider GSON_SERIALIZER_PROVIDER = new GsonConfigSerializerProvider();
}
