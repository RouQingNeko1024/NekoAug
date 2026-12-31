package net.nekoaug.mmd.core.model;

public class PmxBone {
    public String name;
    public String nameEn;
    public float[] position;
    public int parentIndex;
    public int transformLevel;
    public int flags;
    public float[] offsetPosition;
    public int linkIndex;
    public int linkAppendIndex;
    public float[] linkAppendRatio;
    public float[] axisVector;
    public float[] localXVector;
    public float[] localZVector;
    public int externalKey;
    public int[] ikLink;
    public int ikTargetIndex;
    public int ikLoopCount;
    public float ikLimitAngle;
    public float[] ikLinkLimits;
    public float[] initialLocalMatrix;
    public float[] currentLocalMatrix;
    public float[] globalMatrix;
    public float[] rotation;
    public float[] translation;
}