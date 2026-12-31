package net.nekoaug.mmd.core.io;

import java.io.*;
import java.nio.charset.StandardCharsets;

import net.nekoaug.mmd.core.animation.VmdAnimation;

public class VmdParser {

    private DataInputStream in;

    public VmdAnimation parse(File file) throws IOException {
        return parse(new FileInputStream(file));
    }

    public VmdAnimation parse(InputStream inputStream) throws IOException {
        in = new DataInputStream(new BufferedInputStream(inputStream));
        VmdAnimation anim = new VmdAnimation();

        byte[] magic = new byte[30];
        in.readFully(magic);
        String header = new String(magic, "Shift_JIS").trim();
        if (!header.startsWith("Vocaloid Motion Data")) {
            throw new IOException("Invalid VMD file header: " + header);
        }

        anim.name = readShiftJisString(20);
        if (anim.name.isEmpty()) {
            anim.name = "Unnamed";
        }

        int boneKeyframeCount = readIntLE();
        for (int i = 0; i < boneKeyframeCount; i++) {
            VmdAnimation.BoneKeyframe kf = new VmdAnimation.BoneKeyframe();
            kf.boneName = readShiftJisString(15);
            kf.frame = readIntLE();
            kf.translation = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            kf.rotation = new float[]{readFloatLE(), readFloatLE(), readFloatLE(), readFloatLE()};
            kf.interpolation = new float[64];
            for (int j = 0; j < 64; j++) {
                kf.interpolation[j] = (in.readUnsignedByte() & 0xFF) / 127.0f;
            }
            anim.boneKeyframes.add(kf);
        }

        int morphKeyframeCount = readIntLE();
        for (int i = 0; i < morphKeyframeCount; i++) {
            VmdAnimation.MorphKeyframe kf = new VmdAnimation.MorphKeyframe();
            kf.morphName = readShiftJisString(15);
            kf.frame = readIntLE();
            kf.weight = readFloatLE();
            anim.morphKeyframes.add(kf);
        }

        int cameraKeyframeCount = readIntLE();
        for (int i = 0; i < cameraKeyframeCount; i++) {
            VmdAnimation.CameraKeyframe kf = new VmdAnimation.CameraKeyframe();
            kf.frame = readIntLE();
            kf.distance = readFloatLE();
            kf.position = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            kf.rotation = new float[]{readFloatLE(), readFloatLE(), readFloatLE()};
            kf.interpolation = new float[24];
            for (int j = 0; j < 24; j++) {
                kf.interpolation[j] = (in.readUnsignedByte() & 0xFF) / 127.0f;
            }
            kf.fov = readIntLE();
            kf.isPerspective = in.readUnsignedByte() == 0;
            anim.cameraKeyframes.add(kf);
        }

        in.close();
        return anim;
    }

    private int readIntLE() throws IOException {
        return Integer.reverseBytes(in.readInt());
    }

    private float readFloatLE() throws IOException {
        return Float.intBitsToFloat(Integer.reverseBytes(in.readInt()));
    }

    private String readShiftJisString(int maxLength) throws IOException {
        byte[] bytes = new byte[maxLength];
        in.readFully(bytes);
        int length = 0;
        while (length < bytes.length && bytes[length] != 0) {
            length++;
        }
        if (length == 0) {
            return "";
        }
        return decodeName(bytes, length);
    }

    /**
     * VMD stores bone and morph names in fixed-width byte fields. Files exported by Japanese tools
     * use Shift_JIS, while many motions shared by the Chinese MMD community are UTF-8; decoding
     * everything as Shift_JIS turns those names into mojibake and no bone matches at all, so the
     * encoding is detected from the bytes themselves.
     */
    private static String decodeName(byte[] bytes, int length) {
        String utf8 = decodeStrict(bytes, length, "UTF-8");
        if (utf8 != null) {
            return utf8;
        }

        String shiftJis = decodeStrict(bytes, length, "Shift_JIS");
        if (shiftJis != null) {
            return shiftJis;
        }

        return new String(bytes, 0, length, StandardCharsets.ISO_8859_1);
    }

    private static String decodeStrict(byte[] bytes, int length, String charset) {
        try {
            java.nio.charset.CharsetDecoder decoder = java.nio.charset.Charset.forName(charset).newDecoder()
                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT);
            return decoder.decode(java.nio.ByteBuffer.wrap(bytes, 0, length)).toString();
        } catch (Throwable throwable) {
            return null;
        }
    }
}