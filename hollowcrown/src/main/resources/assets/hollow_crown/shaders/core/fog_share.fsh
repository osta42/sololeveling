#version 150

// For shader packs that drop what is half see-through (Bliss: beyond 100 blocks nothing between 2 and 7 tenths is left;
// Iris: nothing under 1 tenth). The painted sheets are shared out over up to five pictures, each 1 to 2 tenths thick:
// drawn one after the other they add up to the sheet as it was painted. Share 6 is the wholly solid part.

uniform sampler2D Sampler0;
uniform float Share;

out vec4 fragColor;

void main() {
    vec4 c = texelFetch(Sampler0, ivec2(gl_FragCoord.xy), 0);
    float a = c.a;
    if (Share > 5.5) {
        fragColor = vec4(c.rgb, a >= 0.9 ? 1.0 : 0.0);
        return;
    }
    a = min(a, 0.662);
    float n = a <= 0.1 ? 0.0 : a <= 0.195 ? 1.0 : a <= 0.352 ? 2.0 : a <= 0.478 ? 3.0 : a <= 0.58 ? 4.0 : 5.0;
    // (the colour stays where the picture is empty: smoothing between its points would else draw dark lines)
    fragColor = vec4(c.rgb, Share > n + 0.5 ? 0.0 : clamp(1.0 - pow(1.0 - a, 1.0 / n), 0.106, 0.196));
}
