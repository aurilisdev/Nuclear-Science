#version 150

#moj_import <minecraft:globals.glsl>

in vec3 offset;
in float strength;
out vec4 fragColor;

void main() {
    float r2 = dot(offset, offset);
    float core = exp(-16.0 * r2);
    float haze = exp(-3.5 * r2) * (1.0 - smoothstep(0.64, 1.0, r2));
    vec3 blue = mix(vec3(0.06, 0.34, 1.0), vec3(0.42, 0.90, 1.0), core);
    float shimmer = 1.1 + 0.075 * sin(GameTime * 6.2831853 * 180.0);
    fragColor = vec4(blue, strength * haze * (1.0 + core) * shimmer);
}