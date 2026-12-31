#version 120

uniform sampler2D texture;
uniform vec2 texelSize;
uniform vec2 direction;
uniform float radius;

varying vec2 uv;

void main() {
    float sampleStep = radius > 8.0 ? 2.0 : 1.0;
    vec3 color = vec3(0.0);
    float totalAlpha = 0.0;
    float totalWeight = 0.0;
    float samples = 0.0;

    for (float i = -radius; i <= radius; i += sampleStep) {
        vec4 smpl = texture2D(texture, uv + direction * i * texelSize);
        color += smpl.rgb * smpl.a;
        totalAlpha += smpl.a;
        totalWeight += smpl.a;
        samples += 1.0;
    }

    if (samples > 0.0) {
        totalAlpha /= samples;
    }

    if (totalWeight > 0.01) {
        color /= totalWeight;
    }

    gl_FragColor = vec4(color, totalAlpha);
}
