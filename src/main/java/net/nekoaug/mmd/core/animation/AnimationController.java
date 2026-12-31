package net.nekoaug.mmd.core.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.nekoaug.mmd.core.model.PmxBone;
import net.nekoaug.mmd.core.model.PmxMorph;
import net.nekoaug.mmd.core.model.PmxModel;

public class AnimationController {

    private final PmxModel model;
    private final List<VmdAnimation> animations;
    private final Map<String, Integer> boneNameToIndex;
    private final Map<String, Integer> morphNameToIndex;
    private final float[] currentMorphWeights;
    private float currentFrame;
    private float animationSpeed;
    private boolean playing;
    private boolean needSort;

    private Map<String, List<VmdAnimation.BoneKeyframe>> boneKeyframeMap;
    private Map<String, List<VmdAnimation.MorphKeyframe>> morphKeyframeMap;

    private boolean debugLogged;

    public AnimationController(PmxModel model) {
        this.model = model;
        this.animations = new ArrayList<>();
        this.boneNameToIndex = new HashMap<>();
        this.morphNameToIndex = new HashMap<>();
        this.currentMorphWeights = new float[model.morphs.size()];
        this.currentFrame = 0;
        this.animationSpeed = 1.0f;
        this.playing = false;
        this.needSort = false;
        this.boneKeyframeMap = new HashMap<>();
        this.morphKeyframeMap = new HashMap<>();
        this.debugLogged = false;

        for (int i = 0; i < model.bones.size(); i++) {
            boneNameToIndex.put(model.bones.get(i).name, i);
        }
        for (int i = 0; i < model.morphs.size(); i++) {
            morphNameToIndex.put(model.morphs.get(i).name, i);
        }
    }

    public void addAnimation(VmdAnimation anim) {
        animations.add(anim);
        needSort = true;
    }

    public void removeAnimation(VmdAnimation anim) {
        animations.remove(anim);
        needSort = true;
    }

    public void clearAnimations() {
        animations.clear();
        boneKeyframeMap.clear();
        morphKeyframeMap.clear();
        needSort = false;
    }

    public void setFrame(float frame) {
        this.currentFrame = frame;
    }

    public float getFrame() {
        return currentFrame;
    }

    public void setSpeed(float speed) {
        this.animationSpeed = speed;
    }

    public void play() {
        this.playing = true;
    }

    public void pause() {
        this.playing = false;
    }

    public void stop() {
        this.playing = false;
        this.currentFrame = 0;
    }

    public void update(float deltaTime) {
        if (!playing || animations.isEmpty()) {
            return;
        }
        currentFrame += deltaTime * 30.0f * animationSpeed;
    }

    private void buildKeyframeMaps() {
        boneKeyframeMap.clear();
        morphKeyframeMap.clear();

        for (VmdAnimation anim : animations) {
            for (VmdAnimation.BoneKeyframe kf : anim.boneKeyframes) {
                List<VmdAnimation.BoneKeyframe> list = boneKeyframeMap.get(kf.boneName);
                if (list == null) {
                    list = new ArrayList<>();
                    boneKeyframeMap.put(kf.boneName, list);
                }
                list.add(kf);
            }
            for (VmdAnimation.MorphKeyframe kf : anim.morphKeyframes) {
                List<VmdAnimation.MorphKeyframe> list = morphKeyframeMap.get(kf.morphName);
                if (list == null) {
                    list = new ArrayList<>();
                    morphKeyframeMap.put(kf.morphName, list);
                }
                list.add(kf);
            }
        }

        Comparator<VmdAnimation.BoneKeyframe> boneCmp = new Comparator<VmdAnimation.BoneKeyframe>() {
            @Override
            public int compare(VmdAnimation.BoneKeyframe a, VmdAnimation.BoneKeyframe b) {
                return Integer.compare(a.frame, b.frame);
            }
        };
        for (List<VmdAnimation.BoneKeyframe> list : boneKeyframeMap.values()) {
            Collections.sort(list, boneCmp);
        }

        Comparator<VmdAnimation.MorphKeyframe> morphCmp = new Comparator<VmdAnimation.MorphKeyframe>() {
            @Override
            public int compare(VmdAnimation.MorphKeyframe a, VmdAnimation.MorphKeyframe b) {
                return Integer.compare(a.frame, b.frame);
            }
        };
        for (List<VmdAnimation.MorphKeyframe> list : morphKeyframeMap.values()) {
            Collections.sort(list, morphCmp);
        }

        needSort = false;
    }

    public void resetBonesToRestPose() {
        for (PmxBone bone : model.bones) {
            if (bone.rotation == null || bone.rotation.length < 4) {
                bone.rotation = new float[]{0, 0, 0, 1};
            } else {
                bone.rotation[0] = 0; bone.rotation[1] = 0;
                bone.rotation[2] = 0; bone.rotation[3] = 1;
            }
            if (bone.translation == null || bone.translation.length < 3) {
                bone.translation = new float[]{0, 0, 0};
            } else {
                bone.translation[0] = 0; bone.translation[1] = 0;
                bone.translation[2] = 0;
            }
        }
    }

    public void applyAnimation() {
        if (needSort) {
            buildKeyframeMaps();
        }

        if (!boneKeyframeMap.isEmpty() || !morphKeyframeMap.isEmpty()) {
            resetBonesToRestPose();
        }
        for (int i = 0; i < currentMorphWeights.length; i++) {
            currentMorphWeights[i] = 0;
        }

        int matchedBones = 0;
        int unmatchedBones = 0;
        for (Map.Entry<String, List<VmdAnimation.BoneKeyframe>> entry : boneKeyframeMap.entrySet()) {
            String boneName = entry.getKey();
            List<VmdAnimation.BoneKeyframe> keyframes = entry.getValue();

            Integer boneIndex = boneNameToIndex.get(boneName);
            if (boneIndex == null || boneIndex >= model.bones.size()) {
                unmatchedBones++;
                if (!debugLogged && unmatchedBones <= 3) {
                    System.out.println("[OpenMMD] Unmatched VMD bone: '" + boneName + "'");
                }
                continue;
            }

            matchedBones++;
            PmxBone bone = model.bones.get(boneIndex);
            interpolateBone(bone, keyframes, currentFrame);
        }

        if (!debugLogged && !boneKeyframeMap.isEmpty()) {
            debugLogged = true;
            System.out.println("[OpenMMD] Animation apply: matched=" + matchedBones + " unmatched=" + unmatchedBones + " frame=" + currentFrame + " modelBones=" + model.bones.size());
            if (matchedBones == 0 && !model.bones.isEmpty()) {
                System.out.println("[OpenMMD] Model bone samples: '" + model.bones.get(0).name + "'");
                if (model.bones.size() > 1) System.out.println("[OpenMMD] Model bone samples: '" + model.bones.get(1).name + "'");
            }
        }

        for (Map.Entry<String, List<VmdAnimation.MorphKeyframe>> entry : morphKeyframeMap.entrySet()) {
            String morphName = entry.getKey();
            List<VmdAnimation.MorphKeyframe> keyframes = entry.getValue();

            Integer morphIndex = morphNameToIndex.get(morphName);
            if (morphIndex == null || morphIndex >= currentMorphWeights.length) {
                continue;
            }

            currentMorphWeights[morphIndex] = interpolateMorph(keyframes, currentFrame);
        }
    }

    private void interpolateBone(PmxBone bone, List<VmdAnimation.BoneKeyframe> keyframes, float frame) {
        if (keyframes.isEmpty()) {
            return;
        }

        VmdAnimation.BoneKeyframe prev = null;
        VmdAnimation.BoneKeyframe next = null;

        for (int i = 0; i < keyframes.size(); i++) {
            VmdAnimation.BoneKeyframe kf = keyframes.get(i);
            if (kf.frame <= frame) {
                prev = kf;
            } else {
                next = kf;
                break;
            }
        }

        if (prev == null) {
            return;
        }

        if (next == null || prev.frame == next.frame) {
            bone.translation = prev.translation.clone();
            bone.rotation = prev.rotation.clone();
            return;
        }

        float t = (frame - prev.frame) / (float) (next.frame - prev.frame);
        t = Math.max(0.0f, Math.min(1.0f, t));

        bone.translation[0] = lerp(prev.translation[0], next.translation[0], t);
        bone.translation[1] = lerp(prev.translation[1], next.translation[1], t);
        bone.translation[2] = lerp(prev.translation[2], next.translation[2], t);

        float[] q = slerp(prev.rotation, next.rotation, t);
        bone.rotation[0] = q[0];
        bone.rotation[1] = q[1];
        bone.rotation[2] = q[2];
        bone.rotation[3] = q[3];
    }

    private float interpolateMorph(List<VmdAnimation.MorphKeyframe> keyframes, float frame) {
        if (keyframes.isEmpty()) {
            return 0;
        }

        VmdAnimation.MorphKeyframe prev = null;
        VmdAnimation.MorphKeyframe next = null;

        for (int i = 0; i < keyframes.size(); i++) {
            VmdAnimation.MorphKeyframe kf = keyframes.get(i);
            if (kf.frame <= frame) {
                prev = kf;
            } else {
                next = kf;
                break;
            }
        }

        if (prev == null) {
            return 0;
        }

        if (next == null || prev.frame == next.frame) {
            return prev.weight;
        }

        float t = (frame - prev.frame) / (float) (next.frame - prev.frame);
        t = Math.max(0.0f, Math.min(1.0f, t));
        return lerp(prev.weight, next.weight, t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float[] slerp(float[] q1, float[] q2, float t) {
        float dot = q1[0] * q2[0] + q1[1] * q2[1] + q1[2] * q2[2] + q1[3] * q2[3];

        float[] q2Adj = new float[]{q2[0], q2[1], q2[2], q2[3]};
        if (dot < 0) {
            dot = -dot;
            q2Adj[0] = -q2Adj[0];
            q2Adj[1] = -q2Adj[1];
            q2Adj[2] = -q2Adj[2];
            q2Adj[3] = -q2Adj[3];
        }

        if (dot > 0.9995f) {
            float[] result = new float[4];
            result[0] = lerp(q1[0], q2Adj[0], t);
            result[1] = lerp(q1[1], q2Adj[1], t);
            result[2] = lerp(q1[2], q2Adj[2], t);
            result[3] = lerp(q1[3], q2Adj[3], t);
            float len = (float) Math.sqrt(result[0] * result[0] + result[1] * result[1] + result[2] * result[2] + result[3] * result[3]);
            if (len > 0.0001f) {
                result[0] /= len;
                result[1] /= len;
                result[2] /= len;
                result[3] /= len;
            }
            return result;
        }

        float theta = (float) Math.acos(Math.max(-1.0f, Math.min(1.0f, dot)));
        float sinTheta = (float) Math.sin(theta);

        if (Math.abs(sinTheta) < 0.0001f) {
            float[] result = new float[4];
            result[0] = lerp(q1[0], q2Adj[0], t);
            result[1] = lerp(q1[1], q2Adj[1], t);
            result[2] = lerp(q1[2], q2Adj[2], t);
            result[3] = lerp(q1[3], q2Adj[3], t);
            return result;
        }

        float w1 = (float) Math.sin((1.0f - t) * theta) / sinTheta;
        float w2 = (float) Math.sin(t * theta) / sinTheta;

        float[] result = new float[4];
        result[0] = w1 * q1[0] + w2 * q2Adj[0];
        result[1] = w1 * q1[1] + w2 * q2Adj[1];
        result[2] = w1 * q1[2] + w2 * q2Adj[2];
        result[3] = w1 * q1[3] + w2 * q2Adj[3];
        return result;
    }

    public float getMorphWeight(int index) {
        if (index < 0 || index >= currentMorphWeights.length) {
            return 0;
        }
        return currentMorphWeights[index];
    }

    public float[] getMorphWeights() {
        return currentMorphWeights;
    }

    public boolean isPlaying() {
        return playing;
    }
}