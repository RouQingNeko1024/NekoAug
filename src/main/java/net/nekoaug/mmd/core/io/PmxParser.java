package net.nekoaug.mmd.core.io;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import net.nekoaug.mmd.core.model.*;

public class PmxParser {

    private DataInputStream in;
    private PmxModel model;
    private Charset charset;
    private long bytesRead;
    private String currentSection;

    public PmxModel parse(File file) throws IOException {
        return parse(new FileInputStream(file));
    }

    public PmxModel parse(InputStream inputStream) throws IOException {
        in = new DataInputStream(new BufferedInputStream(inputStream));
        model = new PmxModel();
        bytesRead = 0;

        try {
            currentSection = "Header"; parseHeader();
            currentSection = "ModelInfo"; parseModelInfo();
            currentSection = "Vertices"; parseVertices();
            currentSection = "Indices"; parseIndices();
            currentSection = "Textures"; parseTextures();
            currentSection = "Materials"; parseMaterials();
            currentSection = "Bones"; parseBones();
            currentSection = "Morphs"; parseMorphs();
            currentSection = "DisplayFrames"; parseDisplayFrames();
            currentSection = "RigidBodies"; parseRigidBodies();
            currentSection = "Joints"; parseJoints();
            currentSection = "SoftBodies"; parseSoftBodies();
        } catch (IOException e) {
            throw new IOException("PMX parse error in [" + currentSection + "] at byte " + bytesRead + ": " + e.getMessage(), e);
        }

        in.close();
        return model;
    }

    private int readIntLE() throws IOException {
        int v = Integer.reverseBytes(in.readInt());
        bytesRead += 4;
        return v;
    }

    private float readFloatLE() throws IOException {
        float v = Float.intBitsToFloat(Integer.reverseBytes(in.readInt()));
        bytesRead += 4;
        return v;
    }

    private int readUnsignedShortLE() throws IOException {
        int v = Short.toUnsignedInt(Short.reverseBytes(in.readShort()));
        bytesRead += 2;
        return v;
    }

    private int readUByte() throws IOException {
        int v = in.readUnsignedByte();
        bytesRead += 1;
        return v;
    }

    private int readByteSigned() throws IOException {
        int v = in.readByte();
        bytesRead += 1;
        return v;
    }

    private void readFully(byte[] b) throws IOException {
        in.readFully(b);
        bytesRead += b.length;
    }

    private void parseHeader() throws IOException {
        byte[] magic = new byte[4];
        readFully(magic);
        if (magic[0] != 0x50 || magic[1] != 0x4D || magic[2] != 0x58 || magic[3] != 0x20) {
            throw new IOException("Invalid PMX magic: " + String.format("%02X %02X %02X %02X", magic[0], magic[1], magic[2], magic[3]));
        }

        model.version = readFloatLE();

        int dataCount = readUByte();
        if (dataCount < 8) {
            throw new IOException("Invalid PMX header data count: " + dataCount);
        }

        model.textEncoding = readUByte();
        charset = model.textEncoding == 0 ? StandardCharsets.UTF_16LE : StandardCharsets.UTF_8;

        model.additionalUvCount = readUByte();
        model.vertexIndexSize = readUByte();
        model.textureIndexSize = readUByte();
        model.materialIndexSize = readUByte();
        model.boneIndexSize = readUByte();
        model.morphIndexSize = readUByte();
        model.rigidBodyIndexSize = readUByte();

        for (int i = 8; i < dataCount; i++) {
            readByteSigned();
        }
    }

    private void parseModelInfo() throws IOException {
        model.name = readString();
        model.nameEn = readString();
        model.comment = readString();
        model.commentEn = readString();
    }

    private void parseVertices() throws IOException {
        int vertexCount = readIntLE();
        for (int i = 0; i < vertexCount; i++) {
            PmxVertex v = new PmxVertex();
            v.position = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            v.normal = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            v.uv = new float[]{readFloatLE(), readFloatLE()};

            v.additionalUv = new float[model.additionalUvCount * 4];
            for (int j = 0; j < model.additionalUvCount; j++) {
                v.additionalUv[j * 4] = readFloatLE();
                v.additionalUv[j * 4 + 1] = readFloatLE();
                v.additionalUv[j * 4 + 2] = readFloatLE();
                v.additionalUv[j * 4 + 3] = readFloatLE();
            }

            v.skinningType = readUByte();
            switch (v.skinningType) {
                case 0:
                    v.boneIndices = new int[]{readIndex(model.boneIndexSize)};
                    v.boneWeights = new float[]{1.0f};
                    break;
                case 1:
                    v.boneIndices = new int[]{readIndex(model.boneIndexSize), readIndex(model.boneIndexSize)};
                    v.boneWeights = new float[]{readFloatLE()};
                    break;
                case 2:
                    v.boneIndices = new int[]{
                            readIndex(model.boneIndexSize), readIndex(model.boneIndexSize),
                            readIndex(model.boneIndexSize), readIndex(model.boneIndexSize)};
                    v.boneWeights = new float[]{readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
                    break;
                case 3:
                    v.boneIndices = new int[]{readIndex(model.boneIndexSize), readIndex(model.boneIndexSize)};
                    v.boneWeights = new float[]{readFloatLE()};
                    v.sdefC = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
                    v.sdefR0 = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
                    v.sdefR1 = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
                    break;
                default:
                    throw new IOException("Unknown skinning type: " + v.skinningType + " at vertex " + i);
            }

            v.edgeScale = readFloatLE();
            model.vertices.add(v);
        }
    }

    private void parseIndices() throws IOException {
        int indexCount = readIntLE();
        for (int i = 0; i < indexCount; i++) {
            model.indices.add(readIndex(model.vertexIndexSize));
        }
    }

    private void parseTextures() throws IOException {
        int textureCount = readIntLE();
        for (int i = 0; i < textureCount; i++) {
            model.textures.add(readString());
        }
    }

    private void parseMaterials() throws IOException {
        int materialCount = readIntLE();
        for (int i = 0; i < materialCount; i++) {
            PmxMaterial mat = new PmxMaterial();
            mat.name = readString();
            mat.nameEn = readString();
            mat.diffuse = new float[]{readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
            mat.specular = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            mat.specularPower = readFloatLE();
            mat.ambient = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            mat.drawMode = readUByte();
            mat.edgeColor = new float[]{readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
            mat.edgeSize = readFloatLE();
            mat.textureIndex = readIndex(model.textureIndexSize);
            mat.sphereTextureIndex = readIndex(model.textureIndexSize);
            mat.sphereMode = readUByte();
            int toonFlag = readUByte();
            mat.isToonShared = toonFlag == 0;
            if (toonFlag == 0) {
                mat.toonTextureIndex = new int[]{readUByte()};
            } else {
                mat.toonTextureIndex = new int[]{readIndex(model.textureIndexSize)};
            }
            mat.comment = readString();
            mat.vertexCount = readIntLE();
            model.materials.add(mat);
        }
    }

    private void parseBones() throws IOException {
        int boneCount = readIntLE();
        for (int i = 0; i < boneCount; i++) {
            PmxBone bone = new PmxBone();
            bone.name = readString();
            bone.nameEn = readString();
            bone.position = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            bone.parentIndex = readIndex(model.boneIndexSize);
            bone.transformLevel = readIntLE();
            bone.flags = readUnsignedShortLE();

            if ((bone.flags & 0x0001) != 0) {
                bone.linkIndex = readIndex(model.boneIndexSize);
            } else {
                bone.offsetPosition = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            }

            if ((bone.flags & 0x0100) != 0 || (bone.flags & 0x0200) != 0) {
                bone.linkAppendIndex = readIndex(model.boneIndexSize);
                bone.linkAppendRatio = new float[]{readFloatLE()};
            }

            if ((bone.flags & 0x0400) != 0) {
                bone.axisVector = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            }

            if ((bone.flags & 0x0800) != 0) {
                bone.localXVector = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
                bone.localZVector = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            }

            if ((bone.flags & 0x1000) != 0) {
                bone.externalKey = readIntLE();
            }

            if ((bone.flags & 0x0020) != 0) {
                bone.ikTargetIndex = readIndex(model.boneIndexSize);
                bone.ikLoopCount = readIntLE();
                bone.ikLimitAngle = readFloatLE();

                int ikLinkCount = readIntLE();
                bone.ikLink = new int[ikLinkCount];
                bone.ikLinkLimits = new float[ikLinkCount * 6];
                for (int j = 0; j < ikLinkCount; j++) {
                    bone.ikLink[j] = readIndex(model.boneIndexSize);
                    int hasLimit = readUByte();
                    if (hasLimit == 1) {
                        bone.ikLinkLimits[j * 6] = readFloatLE();
                        bone.ikLinkLimits[j * 6 + 1] = readFloatLE();
                        bone.ikLinkLimits[j * 6 + 2] = readFloatLE();
                        bone.ikLinkLimits[j * 6 + 3] = readFloatLE();
                        bone.ikLinkLimits[j * 6 + 4] = readFloatLE();
                        bone.ikLinkLimits[j * 6 + 5] = readFloatLE();
                    }
                }
            }

            model.bones.add(bone);
        }
    }

    private void parseMorphs() throws IOException {
        int morphCount = readIntLE();
        for (int i = 0; i < morphCount; i++) {
            PmxMorph morph = new PmxMorph();
            morph.name = readString();
            morph.nameEn = readString();
            morph.controlPanel = readUByte();
            morph.type = readUByte();

            int offsetCount = readIntLE();
            for (int j = 0; j < offsetCount; j++) {
                PmxMorph.MorphOffset offset = new PmxMorph.MorphOffset();
                offset.groupType = morph.type;
                switch (morph.type) {
                    case 0: {
                        offset.indices = new int[]{readIndex(model.morphIndexSize)};
                        offset.data = new float[]{readFloatLE()};
                        break;
                    }
                    case 1: {
                        offset.indices = new int[]{readIndex(model.vertexIndexSize)};
                        offset.data = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
                        break;
                    }
                    case 2: {
                        offset.indices = new int[]{readIndex(model.vertexIndexSize)};
                        offset.data = new float[]{readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
                        break;
                    }
                    case 3:
                    case 4:
                    case 5:
                    case 6: {
                        offset.indices = new int[]{readIndex(model.vertexIndexSize)};
                        offset.data = new float[]{readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
                        break;
                    }
                    case 7: {
                        offset.indices = new int[]{readIndex(model.materialIndexSize)};
                        readUByte();
                        offset.data = new float[]{
                                readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
                        break;
                    }
                    case 8: {
                        offset.indices = new int[]{readIndex(model.boneIndexSize)};
                        offset.data = new float[]{
                                readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
                        break;
                    }
                    case 9: {
                        offset.indices = new int[]{readIndex(model.morphIndexSize)};
                        offset.data = new float[]{readFloatLE()};
                        break;
                    }
                    case 10: {
                        offset.indices = new int[]{readIndex(model.rigidBodyIndexSize)};
                        offset.data = new float[]{
                                readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE(), readFloatLE(), readFloatLE(),
                                readFloatLE()};
                        break;
                    }
                    default:
                        throw new IOException("Unknown morph type: " + morph.type + " at morph " + i + " '" + morph.name + "'");
                }
                morph.offsets.add(offset);
            }
            model.morphs.add(morph);
        }
    }

    private void parseDisplayFrames() throws IOException {
        int frameCount = readIntLE();
        for (int i = 0; i < frameCount; i++) {
            PmxModel.DisplayFrame frame = new PmxModel.DisplayFrame();
            frame.name = readString();
            frame.nameEn = readString();
            frame.isSpecial = readUByte() == 1;

            int elementCount = readIntLE();
            for (int j = 0; j < elementCount; j++) {
                PmxModel.DisplayElement element = new PmxModel.DisplayElement();
                element.type = readUByte();
                element.index = element.type == 0 ? readIndex(model.boneIndexSize) : readIndex(model.morphIndexSize);
                frame.elements.add(element);
            }
            model.displayFrames.add(frame);
        }
    }

    private void parseRigidBodies() throws IOException {
        int rigidBodyCount = readIntLE();
        for (int i = 0; i < rigidBodyCount; i++) {
            PmxRigidBody rb = new PmxRigidBody();
            rb.name = readString();
            rb.nameEn = readString();
            rb.boneIndex = readIndex(model.boneIndexSize);
            rb.group = readUByte();
            rb.collisionGroupMask = readUnsignedShortLE();
            rb.shape = readUByte();
            rb.shapeSize = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            rb.shapePosition = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            rb.shapeRotation = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            rb.mass = readFloatLE();
            rb.linearDamping = readFloatLE();
            rb.angularDamping = readFloatLE();
            rb.restitution = readFloatLE();
            rb.friction = readFloatLE();
            rb.type = readUByte();
            model.rigidBodies.add(rb);
        }
    }

    private void parseJoints() throws IOException {
        int jointCount = readIntLE();
        for (int i = 0; i < jointCount; i++) {
            PmxJoint joint = new PmxJoint();
            joint.name = readString();
            joint.nameEn = readString();
            joint.type = readUByte();
            joint.rigidBodyIndexA = readIndex(model.rigidBodyIndexSize);
            joint.rigidBodyIndexB = readIndex(model.rigidBodyIndexSize);
            joint.position = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.rotation = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.positionLowerLimit = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.positionUpperLimit = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.rotationLowerLimit = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.rotationUpperLimit = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.springPosition = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            joint.springRotation = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            model.joints.add(joint);
        }
    }

    private void parseSoftBodies() throws IOException {
        if (model.version < 2.1f) {
            return;
        }
        int softBodyCount = readIntLE();
        for (int i = 0; i < softBodyCount; i++) {
            PmxSoftBody sb = new PmxSoftBody();
            sb.name = readString();
            sb.nameEn = readString();
            sb.shape = readUByte();
            sb.materialIndex = readIndex(model.materialIndexSize);
            sb.group = readUByte();
            sb.collisionGroupMask = readUnsignedShortLE();
            sb.flags = readUByte();
            sb.bendingStiffness = readFloatLE();
            sb.clusterCount = readIntLE();
            sb.totalMass = readFloatLE();
            sb.margin = readFloatLE();

            sb.anchorRigidBodyCount = readIntLE();
            sb.anchorRigidBodies = new int[sb.anchorRigidBodyCount];
            for (int j = 0; j < sb.anchorRigidBodyCount; j++) {
                sb.anchorRigidBodies[j] = readIndex(model.rigidBodyIndexSize);
                readFloatLE();
            }

            sb.pinVertexCount = readIntLE();
            sb.pinVertices = new int[sb.pinVertexCount];
            for (int j = 0; j < sb.pinVertexCount; j++) {
                sb.pinVertices[j] = readIndex(model.vertexIndexSize);
            }

            model.softBodies.add(sb);
        }
    }

    private String readString() throws IOException {
        int length = readIntLE();
        if (length <= 0) {
            return "";
        }
        if (length > 65536) {
            throw new IOException("String length too large: " + length + " (likely parse desync)");
        }
        byte[] bytes = new byte[length];
        readFully(bytes);
        return new String(bytes, charset);
    }

    private int readIndex(int size) throws IOException {
        switch (size) {
            case 1: return readUByte();
            case 2: {
                int v = Short.toUnsignedInt(Short.reverseBytes(in.readShort()));
                bytesRead += 2;
                return v;
            }
            case 4: return readIntLE();
            default: return readIntLE();
        }
    }
}