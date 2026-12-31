package net.nekoaug.cosmetics.model;

@FunctionalInterface
public interface GeoCustomInstructionListener {
   void executeInstruction(CustomInstructionKeyframeEvent event);
}
