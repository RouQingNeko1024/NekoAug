package net.nekoaug.mmd.core.model;

import java.util.ArrayList;
import java.util.List;

public class PmxSoftBody {
    public String name;
    public String nameEn;
    public int shape;
    public int materialIndex;
    public int group;
    public int collisionGroupMask;
    public int anchorRigidBodyCount;
    public int[] anchorRigidBodies;
    public int pinVertexCount;
    public int[] pinVertices;
    public int flags;
    public float bendingStiffness;
    public int clusterCount;
    public float totalMass;
    public float margin;
    public List<SoftBodyConfig> configs;

    public PmxSoftBody() {
        configs = new ArrayList<>();
    }

    public static class SoftBodyConfig {
        public float aeroModel;
        public float vcf;
        public float dp;
        public float dg;
        public float lf;
        public float pr;
        public float vc;
        public float df;
        public float mt;
        public float chr;
        public float khr;
        public float shr;
        public float ahr;
        public float[][] clusters;
        public float[][] links;
    }
}