package net.nekoaug.mmd.core.model;

import java.util.ArrayList;
import java.util.List;

public class PmxMorph {
    public String name;
    public String nameEn;
    public int controlPanel;
    public int type;
    public List<MorphOffset> offsets;

    public PmxMorph() {
        offsets = new ArrayList<>();
    }

    public static class MorphOffset {
        public int groupType;
        public int[] indices;
        public float[] data;
    }
}