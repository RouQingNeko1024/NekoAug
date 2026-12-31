package net.nekoaug.mmd.core.model;

import java.util.ArrayList;
import java.util.List;

public class PmxModel {
    public float version;
    public int textEncoding;
    public int additionalUvCount;
    public int vertexIndexSize;
    public int textureIndexSize;
    public int materialIndexSize;
    public int boneIndexSize;
    public int morphIndexSize;
    public int rigidBodyIndexSize;

    public String name;
    public String nameEn;
    public String comment;
    public String commentEn;

    public List<PmxVertex> vertices;
    public List<Integer> indices;
    public List<String> textures;
    public List<PmxMaterial> materials;
    public List<PmxBone> bones;
    public List<PmxMorph> morphs;
    public List<DisplayFrame> displayFrames;
    public List<PmxRigidBody> rigidBodies;
    public List<PmxJoint> joints;
    public List<PmxSoftBody> softBodies;

    public PmxModel() {
        vertices = new ArrayList<>();
        indices = new ArrayList<>();
        textures = new ArrayList<>();
        materials = new ArrayList<>();
        bones = new ArrayList<>();
        morphs = new ArrayList<>();
        displayFrames = new ArrayList<>();
        rigidBodies = new ArrayList<>();
        joints = new ArrayList<>();
        softBodies = new ArrayList<>();
    }

    public static class DisplayFrame {
        public String name;
        public String nameEn;
        public boolean isSpecial;
        public List<DisplayElement> elements;

        public DisplayFrame() {
            elements = new ArrayList<>();
        }
    }

    public static class DisplayElement {
        public int type;
        public int index;
    }
}