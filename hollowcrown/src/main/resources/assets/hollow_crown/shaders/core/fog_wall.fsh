#version 150

// The fog wall's sheets. One cloud picture read at two sizes and speeds (red: large lobes, green: fine wisps);
// the vertex alpha is not transparency but "how solid": where it falls, the thin parts of the cloud wear away
// first, so edges come out torn instead of evenly faded.

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogTime;
uniform vec2 Drift;
uniform float Opacity;
uniform float Glow;
uniform float Cut;

in vec2 uv;
in vec4 vColor;

out vec4 fragColor;

void main() {
    vec2 p = uv + Drift;
    float big = texture(Sampler0, p + vec2(FogTime * 0.0050, -FogTime * 0.0034)).r;
    vec2 warp = vec2(big - 0.5) * 0.12;
    float fine = texture(Sampler0, p * 2.7 + warp + vec2(-FogTime * 0.0090, -FogTime * 0.0130)).g;
    float d = clamp(big * 0.68 + fine * 0.32, 0.0, 1.0);
    float soft = 0.24;
    float a = smoothstep(0.0, soft, d + vColor.a * (1.0 + soft) - 1.0) * Opacity;
    if (a < Cut) {
        discard;
    }
    vec3 c = vColor.rgb * (0.80 + 0.32 * d);
    float pulse = texture(Sampler0, p * 0.31 + vec2(FogTime * 0.011, FogTime * 0.002)).b;
    c += vec3(0.30, 0.50, 0.85) * Glow * smoothstep(0.60, 0.95, pulse) * (1.0 - d);
    fragColor = vec4(c, a) * ColorModulator;
}
