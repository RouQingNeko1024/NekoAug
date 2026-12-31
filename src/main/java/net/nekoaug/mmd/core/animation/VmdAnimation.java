package net.nekoaug.mmd.core.animation;

import java.util.ArrayList;
import java.util.List;

public class VmdAnimation {
    public String name;
    public List<BoneKeyframe> boneKeyframes;
    public List<MorphKeyframe> morphKeyframes;
    public List<CameraKeyframe> cameraKeyframes;

    public VmdAnimation() {
        boneKeyframes = new ArrayList<>();
        morphKeyframes = new ArrayList<>();
        cameraKeyframes = new ArrayList<>();
    }

    public static class BoneKeyframe {
        public String boneName;
        public int frame;
        public float[] translation;
        public float[] rotation;
        public float[] interpolation;
    }

    public static class MorphKeyframe {
        public String morphName;
        public int frame;
        public float weight;
    }

    public static class CameraKeyframe {
        public int frame;
        public float distance;
        public float[] position;
        public float[] rotation;
        public float[] interpolation;
        public int fov;
        public boolean isPerspective;
    }
}