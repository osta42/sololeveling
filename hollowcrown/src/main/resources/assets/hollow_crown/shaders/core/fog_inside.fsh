#version 150

// The air within the fog wall. Mode 0: a round sheet about the camera that cuts through one solid noise fixed to the
// world (Cam) and carried by the wind (Drift); it thins out towards land that stands in it, so there is no line where they meet.
// Mode 1: the far shapes, first their depth alone, then their colour once. Mode 2: the flat drawings.

uniform sampler2D Sampler0;
uniform sampler2D Sampler1; // the depth of the finished picture
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 Inv; // from the screen back to places about the camera
uniform float Soft; // 1 when Sampler1 can be read
uniform float Mode;
uniform vec3 Cam;
uniform vec3 Drift;
uniform vec4 Sheet; // radius, opacity, floor, ragged
uniform float Index;
uniform vec3 Dark;
uniform vec3 Light;
uniform vec3 Flare; // flat direction, strength
uniform float Within;
uniform float Night;
uniform float Thick; // more, when nothing else hides the land

in vec3 pos;
in vec2 uv;
in vec4 vColor;

out vec4 fragColor;

float solid(vec3 x) {
    vec3 i = floor(x), f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    vec2 two = textureLod(Sampler0, (i.xy + vec2(37.0, 17.0) * i.z + f.xy + 0.5) / 256.0, 0.0).rg;
    return mix(two.x, two.y, f.z);
}

float grain() {
    return fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
}

// one repeat of every size below fits in 8192 blocks, the length Cam and Drift are wrapped to
float billow(vec3 q) {
    return solid(q * vec3(0.125, 0.0625, 0.125)) * 0.62 + solid(q * vec3(0.25, 0.1875, 0.25) + 19.0) * 0.38;
}

// how far off the land is behind this spot of the screen
float landAt() {
    if (Soft < 0.5) {
        return 1.0e6;
    }
    float z = texelFetch(Sampler1, ivec2(gl_FragCoord.xy), 0).r;
    if (z >= 1.0) {
        return 1.0e6;
    }
    vec4 clip = ProjMat * ModelViewMat * vec4(pos, 1.0), there = Inv * vec4(clip.xy / clip.w, z * 2.0 - 1.0, 1.0);
    return length(there.xyz / there.w);
}

float depthOf(vec3 p) {
    vec4 clip = ProjMat * ModelViewMat * vec4(p, 1.0);
    return clamp(clip.z / clip.w * 0.5 + 0.5, 0.0, 1.0);
}

void main() {
    if (Mode > 1.5) {
        // flat drawings: they too thin out before the land behind them, and fade to nothing without an edge
        gl_FragDepth = gl_FragCoord.z;
        fragColor = texture(Sampler0, uv) * vColor;
        fragColor.a *= smoothstep(0.0, 3.0, landAt() - length(pos));
        return;
    }
    vec3 dir = normalize(pos);
    if (Mode > 0.5) {
        gl_FragDepth = gl_FragCoord.z;
        float d = length(pos * vec3(1.0, 0.62, 1.0));
        float veil = solid((pos + Cam - Drift * 0.5) * 0.125);
        float seen = vColor.a * smoothstep(46.0, 25.0, d) * mix(0.30, 1.12, smoothstep(0.25, 0.72, veil));
        seen *= mix(0.12, 1.0, smoothstep(-1.0, 8.0, uv.y + 5.0 * (veil - 0.5))); // the foot is lost in the mist
        if (seen < 0.02) {
            discard;
        }
        float toFlare = max(dot(normalize(dir.xz + 1e-5), Flare.xy), 0.0) * Flare.z;
        vec3 c = mix(vColor.rgb * 0.7, mix(Dark, Light, 0.22), uv.x * 0.55);
        // a light behind it leaves it black but for one edge
        c = mix(c, Dark * 0.45 + vec3(0.03, 0.06, 0.12) * uv.x, clamp(toFlare, 0.0, 0.8));
        fragColor = vec4(c, clamp(seen * 0.92, 0.0, 1.0));
        return;
    }

    float radius = Sheet.x;
    vec3 p = dir * radius;
    vec3 q = p + Cam - Drift * (1.0 + 0.07 * Index) + Index * vec3(5.0, 11.0, 3.0);
    float big = billow(q);
    float fine = solid(q * vec3(0.5, 0.375, 0.5) + 7.0);
    float d = big * 0.80 + fine * 0.20;
    // lit from above: thinner air over a spot lets light on it
    float over = billow(q + vec3(1.5, 3.5, 1.0));
    float lit = clamp(0.5 + (big - over) * 1.7, 0.0, 1.0);
    float up = smoothstep(-0.55, 0.95, dir.y);
    vec3 c = mix(Dark, Light, clamp(lit * 0.50 + up * 0.42 + (d - 0.5) * 0.35, 0.0, 1.0));

    float toFlare = max(dot(normalize(dir.xz + 1e-5), Flare.xy), 0.0);
    float glow = pow(toFlare, 5.0) * Flare.z * smoothstep(-0.35, 0.10, dir.y) * smoothstep(0.95, 0.15, dir.y);
    float vein = smoothstep(0.60, 0.86, solid(q * 0.0625 + 31.0)) * (0.35 + 0.4 * Night);
    c += vec3(0.20, 0.34, 0.60) * (glow * (0.35 + 0.75 * d) * (radius > 20.0 ? 1.0 : 0.30) + vein * (radius > 15.0 ? 0.34 : 0.10)) * mix(1.0, 0.62, Night);

    float a;
    if (Index < 0.5) {
        a = smoothstep(0.0, 0.85, Within);
        // the darkest hollows lie deepest
        c *= 0.80 + 0.30 * smoothstep(0.3, 0.7, d);
    } else {
        // as the fog lifts the sheets tear before they fade
        float torn = (1.0 - Within) * 0.35;
        a = Sheet.y * mix(Sheet.z * Within, 1.0, smoothstep(0.42 + torn, 0.72 + torn, d)) * smoothstep(0.0, 0.5, Within);
        // mist lies thicker along the ground
        float low = smoothstep(1.2, -3.2, p.y + (fine - 0.5) * 2.5) * smoothstep(3.5, 8.0, radius);
        a = mix(a, 1.0, low * 0.34 * Within) ;
        a = mix(a, 1.0, Thick * smoothstep(4.0, 13.0, radius));
    }
    float speck = grain();
    if (Soft > 0.5) {
        // a sheet stands for the air from half way to the one before it to half way to the next: land within that air is veiled by its share
        a *= smoothstep(radius * 0.70, radius * 1.32, landAt() + (d - 0.5) * radius * 0.5);
        gl_FragDepth = 0.0;
    } else {
        gl_FragDepth = depthOf(p * (1.0 + Sheet.w * (d - 0.5) * 1.3 + Sheet.w * (speck - 0.5) * 0.55));
    }
    fragColor = vec4(c + (speck - 0.5) / 255.0, a);
}
