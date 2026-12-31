package net.nekoaug.mmd.core.model;

public class PmxJoint {
    public String name;
    public String nameEn;
    public int type;
    public int rigidBodyIndexA;
    public int rigidBodyIndexB;
    public float[] position;
    public float[] rotation;
    public float[] positionLowerLimit;
    public float[] positionUpperLimit;
    public float[] rotationLowerLimit;
    public float[] rotationUpperLimit;
    public float[] springPosition;
    public float[] springRotation;
}