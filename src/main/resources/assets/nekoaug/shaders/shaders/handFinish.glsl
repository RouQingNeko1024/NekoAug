#version 120
varying vec2 uv;
uniform sampler2D image;
uniform vec3 lo, hi;
uniform vec2 pixel, layer0, layer1, layer2, layer3;
void main() {
    float a = texture2D(image,uv).a;
    vec2 p = uv / pixel;
    float t = layer0.x;
    float band = 0.5 + 0.5*sin(dot(p,vec2(0.022,0.033))+2.0*t+1.4*sin(0.039*p.x-t));
    float fire = a;
    if (layer1.y > 0.0) {
        t = layer1.x;
        float f = 0.5 + 0.3*sin(p.x*0.21+t*5.0)+0.2*sin(p.x*0.47-t*8.0);
        vec2 d = vec2(1.8*sin(p.y*0.12+t*3.0),2.0+11.0*f);
        fire = max(a, texture2D(image, clamp(uv-d*pixel,pixel,1.0-pixel)).a*(0.25+0.52*f));
    }
    float beat = 0.5+0.5*sin(layer3.x*3.0);
    vec4 w = vec4(layer0.y,layer1.y,layer2.y,layer3.y)*smoothstep(vec4(0.0),vec4(0.51),vec4(a,fire,a,a*(0.5+0.5*beat)));
    float total = dot(w,vec4(1.0));
    if(total < 0.003) discard;
    vec3 tint = w.x*mix(lo,hi,band) + w.y*mix(vec3(1.0,0.14,0.04),vec3(1.0,0.86,0.38),smoothstep(0.0,0.6,fire))
        + w.z*(0.63+0.37*cos(vec3(0.0,2.094,4.189)+layer2.x*2.0+(p.x+p.y)*0.033)) + w.w*mix(lo,hi,beat);
    gl_FragColor = vec4(mix(tint/total,vec3(1.0),0.22*smoothstep(0.28,0.5,a)),1.0-(1.0-w.x)*(1.0-w.y)*(1.0-w.z)*(1.0-w.w));
}
