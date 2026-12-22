#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>
#include <minecraft:oit.glsl>

layout(location = 0) in vec3 offset;
layout(location = 1) in float strength;
#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

void main() {
    float r2 = dot(offset, offset);
    float core = exp(-16.0 * r2);
    float haze = exp(-3.5 * r2) * (1.0 - smoothstep(0.64, 1.0, r2));
    vec3 blue = mix(vec3(0.06, 0.34, 1.0), vec3(0.42, 0.90, 1.0), core);
    float shimmer = 1.1 + 0.075 * sin(GameTime * 6.2831853 * 180.0);
    float alpha = strength * haze * (1.0 + core) * shimmer;
#ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, alpha);
#elif defined(OIT_ACCUMULATE)
    fragColor = sampleColorForAccumulation(vec4(blue, alpha));
#else
    fragColor = vec4(blue, alpha);
#endif
}