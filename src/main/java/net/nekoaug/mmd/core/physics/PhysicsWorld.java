package net.nekoaug.mmd.core.physics;

import java.util.ArrayList;
import java.util.List;

import net.nekoaug.mmd.core.model.PmxBone;
import net.nekoaug.mmd.core.model.PmxJoint;
import net.nekoaug.mmd.core.model.PmxModel;
import net.nekoaug.mmd.core.model.PmxRigidBody;

public class PhysicsWorld {

    private final List<RigidBodyState> rigidBodyStates;
    private final PmxModel model;
    private final float[] gravity;
    private boolean enabled;

    public PhysicsWorld(PmxModel model) {
        this.model = model;
        this.rigidBodyStates = new ArrayList<>();
        this.gravity = new float[]{0, -9.8f, 0};
        this.enabled = true;

        for (PmxRigidBody rb : model.rigidBodies) {
            RigidBodyState state = new RigidBodyState();
            state.rigidBody = rb;
            state.position = new float[]{
                    rb.shapePosition[0], rb.shapePosition[1], rb.shapePosition[2]};
            state.rotation = new float[]{
                    rb.shapeRotation[0], rb.shapeRotation[1], rb.shapeRotation[2]};
            state.velocity = new float[3];
            state.angularVelocity = new float[3];
            rigidBodyStates.add(state);
        }
    }

    public void step(float deltaTime) {
        if (!enabled) {
            return;
        }

        float dt = Math.min(deltaTime, 0.033f);
        int subSteps = 2;
        float subDt = dt / subSteps;

        for (int s = 0; s < subSteps; s++) {
            applyGravity(subDt);
            applyJointConstraints(subDt);
            integratePositions(subDt);
            resolveCollisions();
        }

        updateBoneTransforms();
    }

    private void applyGravity(float dt) {
        for (RigidBodyState state : rigidBodyStates) {
            if (state.rigidBody.type == 0) {
                continue;
            }
            float mass = state.rigidBody.mass;
            if (mass <= 0) {
                continue;
            }

            state.velocity[0] += gravity[0] * dt;
            state.velocity[1] += gravity[1] * dt;
            state.velocity[2] += gravity[2] * dt;

            state.velocity[0] *= 1.0f - state.rigidBody.linearDamping * dt;
            state.velocity[1] *= 1.0f - state.rigidBody.linearDamping * dt;
            state.velocity[2] *= 1.0f - state.rigidBody.linearDamping * dt;
        }
    }

    private void applyJointConstraints(float dt) {
        for (PmxJoint joint : model.joints) {
            int indexA = joint.rigidBodyIndexA;
            int indexB = joint.rigidBodyIndexB;
            if (indexA < 0 || indexA >= rigidBodyStates.size()
                    || indexB < 0 || indexB >= rigidBodyStates.size()) {
                continue;
            }

            RigidBodyState stateA = rigidBodyStates.get(indexA);
            RigidBodyState stateB = rigidBodyStates.get(indexB);

            float[] worldPosA = transformPoint(stateA, joint.position);
            float[] worldPosB = transformPoint(stateB, joint.position);

            float dx = worldPosB[0] - worldPosA[0];
            float dy = worldPosB[1] - worldPosA[1];
            float dz = worldPosB[2] - worldPosA[2];

            float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.0001f) {
                continue;
            }

            float invDist = 1.0f / dist;
            float nx = dx * invDist;
            float ny = dy * invDist;
            float nz = dz * invDist;

            float springConstant = joint.springPosition[0];
            float springForce = springConstant * dist;

            float massA = stateA.rigidBody.mass;
            float massB = stateB.rigidBody.mass;
            float totalMass = massA + massB;
            if (totalMass <= 0) {
                totalMass = 1;
            }

            float ratioA = massB / totalMass;
            float ratioB = massA / totalMass;

            if (stateA.rigidBody.type != 0) {
                stateA.velocity[0] += nx * springForce * ratioA * dt;
                stateA.velocity[1] += ny * springForce * ratioA * dt;
                stateA.velocity[2] += nz * springForce * ratioA * dt;
            }
            if (stateB.rigidBody.type != 0) {
                stateB.velocity[0] -= nx * springForce * ratioB * dt;
                stateB.velocity[1] -= ny * springForce * ratioB * dt;
                stateB.velocity[2] -= nz * springForce * ratioB * dt;
            }
        }
    }

    private float[] transformPoint(RigidBodyState state, float[] point) {
        return new float[]{
                state.position[0] + point[0],
                state.position[1] + point[1],
                state.position[2] + point[2]
        };
    }

    private void integratePositions(float dt) {
        for (RigidBodyState state : rigidBodyStates) {
            if (state.rigidBody.type == 0) {
                continue;
            }
            state.position[0] += state.velocity[0] * dt;
            state.position[1] += state.velocity[1] * dt;
            state.position[2] += state.velocity[2] * dt;
        }
    }

    private void resolveCollisions() {
        for (int i = 0; i < rigidBodyStates.size(); i++) {
            RigidBodyState a = rigidBodyStates.get(i);
            if (a.rigidBody.type == 0) {
                continue;
            }
            for (int j = i + 1; j < rigidBodyStates.size(); j++) {
                RigidBodyState b = rigidBodyStates.get(j);
                if (b.rigidBody.type == 0) {
                    continue;
                }
                if ((a.rigidBody.collisionGroupMask & (1 << b.rigidBody.group)) == 0) {
                    continue;
                }
                resolvePairCollision(a, b);
            }
        }
    }

    private void resolvePairCollision(RigidBodyState a, RigidBodyState b) {
        float dx = b.position[0] - a.position[0];
        float dy = b.position[1] - a.position[1];
        float dz = b.position[2] - a.position[2];
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        float radiusA = getRadius(a);
        float radiusB = getRadius(b);
        float minDist = radiusA + radiusB;

        if (dist >= minDist || dist < 0.0001f) {
            return;
        }

        float penetration = minDist - dist;
        float invDist = 1.0f / dist;
        float nx = dx * invDist;
        float ny = dy * invDist;
        float nz = dz * invDist;

        float massA = a.rigidBody.mass;
        float massB = b.rigidBody.mass;
        float totalMass = massA + massB;
        if (totalMass <= 0) {
            totalMass = 1;
        }

        float ratioA = massB / totalMass;
        float ratioB = massA / totalMass;

        a.position[0] -= nx * penetration * ratioA;
        a.position[1] -= ny * penetration * ratioA;
        a.position[2] -= nz * penetration * ratioA;
        b.position[0] += nx * penetration * ratioB;
        b.position[1] += ny * penetration * ratioB;
        b.position[2] += nz * penetration * ratioB;

        float restitution = (a.rigidBody.restitution + b.rigidBody.restitution) * 0.5f;
        float relVel = a.velocity[0] * nx + a.velocity[1] * ny + a.velocity[2] * nz
                - (b.velocity[0] * nx + b.velocity[1] * ny + b.velocity[2] * nz);

        if (relVel > 0) {
            float impulse = relVel * (1 + restitution);
            a.velocity[0] -= nx * impulse * ratioA;
            a.velocity[1] -= ny * impulse * ratioA;
            a.velocity[2] -= nz * impulse * ratioA;
            b.velocity[0] += nx * impulse * ratioB;
            b.velocity[1] += ny * impulse * ratioB;
            b.velocity[2] += nz * impulse * ratioB;
        }
    }

    private float getRadius(RigidBodyState state) {
        float[] size = state.rigidBody.shapeSize;
        switch (state.rigidBody.shape) {
            case 0:
                return size[0];
            case 1:
                return (float) Math.sqrt(size[0] * size[0] + size[1] * size[1] + size[2] * size[2]) * 0.5f;
            case 2:
                return (float) Math.sqrt(size[0] * size[0] + size[1] * size[1]) * 0.5f;
            default:
                return 1.0f;
        }
    }

    private void updateBoneTransforms() {
        for (int i = 0; i < rigidBodyStates.size(); i++) {
            RigidBodyState state = rigidBodyStates.get(i);
            int boneIndex = state.rigidBody.boneIndex;
            if (boneIndex < 0 || boneIndex >= model.bones.size()) {
                continue;
            }

            PmxBone bone = model.bones.get(boneIndex);
            if (state.rigidBody.type == 0) {
                state.position[0] = bone.position[0];
                state.position[1] = bone.position[1];
                state.position[2] = bone.position[2];
            }

            float[] shapePos = state.rigidBody.shapePosition;
            bone.position[0] = state.position[0] - shapePos[0];
            bone.position[1] = state.position[1] - shapePos[1];
            bone.position[2] = state.position[2] - shapePos[2];
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setGravity(float x, float y, float z) {
        this.gravity[0] = x;
        this.gravity[1] = y;
        this.gravity[2] = z;
    }

    private static class RigidBodyState {
        PmxRigidBody rigidBody;
        float[] position;
        float[] rotation;
        float[] velocity;
        float[] angularVelocity;
    }
}