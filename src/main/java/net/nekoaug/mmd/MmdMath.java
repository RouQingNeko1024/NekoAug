package net.nekoaug.mmd;

public final class MmdMath {
   private MmdMath() {
   }

   public static float[] identity() {
      float[] fs = new float[16];
      fs[0] = 1.0F;
      fs[5] = 1.0F;
      fs[10] = 1.0F;
      fs[15] = 1.0F;
      return fs;
   }

   public static float[] translation(float x, float y, float z) {
      float[] fs = identity();
      fs[12] = x;
      fs[13] = y;
      fs[14] = z;
      return fs;
   }

   public static float[] multiply(float[] a, float[] b) {
      float[] fs = new float[16];

      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 4; j++) {
            float f = 0.0F;

            for (int k = 0; k < 4; k++) {
               f += a[i * 4 + k] * b[k * 4 + j];
            }

            fs[i * 4 + j] = f;
         }
      }

      return fs;
   }

   public static float[] fromQuaternion(float x, float y, float z, float w) {
      float[] fs = identity();
      float f = x * x;
      float f2 = y * y;
      float f3 = z * z;
      float f4 = x * y;
      float f5 = x * z;
      float f6 = y * z;
      float f7 = x * w;
      float f8 = y * w;
      float f9 = z * w;
      fs[0] = 1.0F - 2.0F * (f2 + f3);
      fs[1] = 2.0F * (f4 - f9);
      fs[2] = 2.0F * (f5 + f8);
      fs[4] = 2.0F * (f4 + f9);
      fs[5] = 1.0F - 2.0F * (f + f3);
      fs[6] = 2.0F * (f6 - f7);
      fs[8] = 2.0F * (f5 - f8);
      fs[9] = 2.0F * (f6 + f7);
      fs[10] = 1.0F - 2.0F * (f + f2);
      return fs;
   }

   public static float[] scaleUniform(float s) {
      float[] fs = identity();
      fs[0] = s;
      fs[5] = s;
      fs[10] = s;
      return fs;
   }

   public static void transformPoint(float[] m, float[] in, float[] out) {
      float x = in[0];
      float y = in[1];
      float z = in[2];
      out[0] = m[0] * x + m[4] * y + m[8] * z + m[12];
      out[1] = m[1] * x + m[5] * y + m[9] * z + m[13];
      out[2] = m[2] * x + m[6] * y + m[10] * z + m[14];
   }

   public static void transformVector(float[] m, float[] in, float[] out) {
      float x = in[0];
      float y = in[1];
      float z = in[2];
      out[0] = m[0] * x + m[4] * y + m[8] * z;
      out[1] = m[1] * x + m[5] * y + m[9] * z;
      out[2] = m[2] * x + m[6] * y + m[10] * z;
      float f = (float)Math.sqrt(out[0] * out[0] + out[1] * out[1] + out[2] * out[2]);
      if (f > 1.0E-6F) {
         out[0] /= f;
         out[1] /= f;
         out[2] /= f;
      }
   }

   public static float[] slerp(float[] a, float[] b, float t) {
      float f = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3];
      if (f < 0.0F) {
         f = -f;
         b = new float[]{-b[0], -b[1], -b[2], -b[3]};
      }

      if (f > 0.9995F) {
         float[] fs = new float[]{a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1]), a[2] + t * (b[2] - a[2]), a[3] + t * (b[3] - a[3])};
         return normalize(fs);
      }

      double d0 = Math.acos(f);
      double d1 = Math.sin(d0);
      double d2 = Math.sin((1.0F - t) * d0) / d1;
      double d3 = Math.sin(t * d0) / d1;
      return new float[]{
         (float)(a[0] * d2 + b[0] * d3),
         (float)(a[1] * d2 + b[1] * d3),
         (float)(a[2] * d2 + b[2] * d3),
         (float)(a[3] * d2 + b[3] * d3)
      };
   }

   public static float[] normalize(float[] q) {
      float f = (float)Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3]);
      if (f < 1.0E-6F) {
         return new float[]{0.0F, 0.0F, 0.0F, 1.0F};
      }

      return new float[]{q[0] / f, q[1] / f, q[2] / f, q[3] / f};
   }

   public static float[] eulerQuaternion(float xDeg, float yDeg, float zDeg) {
      double d0 = Math.toRadians(xDeg) * 0.5;
      double d1 = Math.toRadians(yDeg) * 0.5;
      double d2 = Math.toRadians(zDeg) * 0.5;
      double d3 = Math.sin(d0) * Math.cos(d1) * Math.cos(d2) - Math.cos(d0) * Math.sin(d1) * Math.sin(d2);
      double d4 = Math.cos(d0) * Math.sin(d1) * Math.cos(d2) + Math.sin(d0) * Math.cos(d1) * Math.sin(d2);
      double d5 = Math.cos(d0) * Math.cos(d1) * Math.sin(d2) - Math.sin(d0) * Math.sin(d1) * Math.cos(d2);
      double d6 = Math.cos(d0) * Math.cos(d1) * Math.cos(d2) + Math.sin(d0) * Math.sin(d1) * Math.sin(d2);
      return new float[]{(float)d3, (float)d4, (float)d5, (float)d6};
   }
}
