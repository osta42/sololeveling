#version 150

// The fog wall's sheets (shape, numbers and the opening's timing: client/FogSheets.java). One small cloud picture
// (red: billows, green: wisps, blue: wide patches) is read a few times, stretched upwards and streaming slowly up, so
// a sheet looks like hanging folds of storm. Every multiplier of c.x is a multiple of 1/96: the ring closes on itself.

uniform sampler2D Sampler0;
uniform float FogTime;
uniform float Tile;
uniform vec3 Light;
uniform vec4 Haze;     // colour of the far air, and how much of it is taken on
uniform float Glow;    // the blue breath, stronger at night
uniform float Cut;
uniform vec2 Grain;    // the unseen wall in the depth under Bliss: how wide a grain its edge has (0: none), and the frame
uniform vec4 Wake;     // the opening: where along the ring, how strongly the fog answers, how far the ripple is, how thin the middle
uniform float Wear;    // the opening's end: what is left wears away
uniform float Flat;    // 1 for the mist on the ground and the lid
uniform vec4 Shape;    // top height, where it begins to be torn, density, opacity
uniform vec4 Motion;   // grain, drift, rise, phase
uniform vec3 Extra;    // deep flashes, ash, close detail
uniform vec3 Foot;
uniform vec3 Body;
uniform vec3 Crest;
uniform float Gap;     // the opening: half the width of the gap in this sheet

in vec2 place;         // blocks along the ring, blocks up (or out, for flat sheets)
in vec4 vColor;        // red: distance, 0 here to 1 where it is gone; green: edge weight

out vec4 fragColor;

const vec3 BLUE = vec3(0.30, 0.52, 1.0);

float hash(float n) {
    return fract(sin(n * 12.9898) * 43758.5453);
}

// far blue flashes, each its own place and hour; the same in every sheet, so they light the wall through
float flashes(vec2 c) {
    float sum = 0.0, first = floor(c.x - 0.5);
    for (int i = 0; i < 2; i++) {
        float cell = first + float(i), id = mod(cell, 96.0);
        float period = 7.0 + 9.0 * hash(id + 3.1), t = FogTime / period + hash(id) * 9.0;
        float turn = floor(t), s = fract(t) * period;
        float on = step(0.35, hash(id * 1.7 + mod(turn, 613.0)));
        float beat = exp(-s * 4.0) * 0.8 + step(0.45, s) * exp(-(s - 0.45) * 2.6);
        vec2 at = vec2(cell + 0.5 + 0.35 * (hash(id + turn) - 0.5), 0.16 + 0.55 * hash(id * 2.3 + turn));
        vec2 off = (c - at) * vec2(1.0, 0.8);
        sum += on * beat * exp(-dot(off, off) * 24.0);
    }
    return sum;
}

void main() {
    float far = vColor.r, t = FogTime, x = place.x, y = place.y, phase = Motion.w;
    vec2 c = place / Tile;
    float slide = Motion.y * t / Tile + phase, rise = Motion.z * t / Tile;
    float a, d, high = 0.0;
    vec3 colour;

    if (Flat > 0.5) {
        vec2 p = c * Motion.x + vec2(slide, phase);
        vec2 warp = (texture(Sampler0, p * 0.5 + rise * 0.2).rg - 0.5) * 0.16;
        float big = texture(Sampler0, p + warp).r, fine = texture(Sampler0, p * 3.0 + warp * 2.0 - vec2(slide, 0.0)).g;
        d = big * 0.65 + fine * 0.35;
        a = smoothstep(0.0, 0.34, d + vColor.g * 1.34 - 1.0);
        colour = Body * (0.62 + 0.75 * d);
    } else {
        // the wide folds first: they shape the light, the hollows and the skyline
        vec2 f = vec2(c.x * 1.5 + slide * 0.4 + 0.05 * sin(c.y * 3.0 + phase * 9.0), c.y * 0.16 + phase - rise * 0.10);
        float fold = texture(Sampler0, f).b, beside = texture(Sampler0, f + vec2(0.045, 0.012)).b;
        float relief = clamp((fold - beside) * 3.2, -1.0, 1.0);
        float skyline = texture(Sampler0, vec2(c.x * 0.5 + phase * 1.7 + t * 0.0004, phase)).b * 0.55
                      + texture(Sampler0, vec2(c.x * 1.75 - t * 0.0011, phase * 3.0 + t * 0.0016)).r * 0.45;
        float top = Shape.x * (0.62 + 0.60 * skyline) * mix(1.0, 0.80, far);
        high = clamp(y / top, 0.0, 1.3);

        // billows, wisps and drawn-out streaks, torn harder the higher they are
        float churn = mix(0.05, 0.26, high * high);
        vec2 warp = (texture(Sampler0, vec2(c.x * 1.25 + slide * 0.7, c.y * 0.8 - rise * 0.6)).rg - 0.5) * churn;
        float big = texture(Sampler0, vec2(c.x * 2.0, c.y * 1.6) * Motion.x + warp + vec2(slide, phase - rise)).r;
        float fine = texture(Sampler0, vec2(c.x * 5.0, c.y * 4.4) + warp * 2.5 + vec2(slide * 1.6, phase * 2.0 - rise * 2.1)).g;
        float streak = texture(Sampler0, vec2(c.x * 7.0 + warp.x * 2.0, c.y * 0.55 - rise * 1.6 + phase)).g;
        float drawn = 0.26 * (1.0 - 0.8 * smoothstep(0.3, 0.9, high));
        d = clamp((big * 0.64 + fine * 0.36) * (1.0 - drawn) + streak * drawn, 0.0, 1.0);

        // close by, one more size of wisp
        d = clamp(d + 0.26 * (texture(Sampler0, vec2(c.x * 14.0, c.y * 9.0) + warp * 5.0 + vec2(slide * 2.0, -rise * 3.4)).g - 0.5) * Extra.z, 0.0, 1.0);

        float foot = 1.0 - smoothstep(0.0, 46.0, y);
        float solid = (1.0 - smoothstep(Shape.y * top, top, y)) * mix(Shape.z - 0.22 * (1.0 - fold), 1.0, foot);

        // the opening: a ripple runs out from the hunter, then this sheet parts, then its remains wear away
        float along = x - Wake.x, dist = length(vec2(along, (y - 14.0) * 0.8));
        float ring = (dist + (d - 0.5) * 48.0 - Wake.z) / 17.0, ripple = Wake.y * exp(-ring * ring), bloom = Wake.y * exp(-dist * dist / 1500.0);
        solid -= ripple * 0.30 + bloom * 0.18 + Wear;

        a = smoothstep(0.0, 0.30, d + solid * 1.30 - 1.0);
        colour = mix(Foot, Body, smoothstep(-6.0, 105.0, y));
        colour = mix(colour, Crest, smoothstep(0.45, 1.05, high) * (0.45 + 0.55 * d));
        colour *= (0.38 + 1.15 * d) * (1.0 + 0.42 * relief) * (0.82 + 0.30 * fold);

        // ash carried up through it
        float fleck = texture(Sampler0, vec2(c.x * 45.0 + slide * 3.0, c.y * 26.0 - rise * 7.0) + warp * 6.0).g;
        colour *= 1.0 - Extra.y * 0.17 * smoothstep(0.50, 0.90, fleck) * smoothstep(0.35, 0.75, streak) * (1.0 - smoothstep(0.2, 0.7, far));

        // blue: a slow breath in the hollows, and lightning with no sound far inside
        float breath = texture(Sampler0, vec2(c.x * 0.75 - t * 0.0016, c.y * 0.35 - rise * 0.5 + phase)).b;
        float blue = Glow * smoothstep(0.45, 0.95, breath) * (0.25 + 1.1 * d * d) * (0.75 + 0.25 * sin(t * 0.5 + c.x * 6.2831853));
        blue += Extra.x * flashes(c) * (0.18 + 0.75 * d) * (0.35 + 0.65 * smoothstep(0.0, 0.25, Glow));
        blue += ripple * 0.62 * d * d + bloom * (0.05 + 0.42 * d * d);
        colour = colour * Light + BLUE * blue;
    }
    if (Flat > 0.5) {
        colour *= Light;
    }

    // the gap: a tall torn slit that widens like a curtain, its lips faintly lit
    float side = abs(x - Wake.x);
    if (Gap > 0.0) {
        float wide = Gap * mix(1.12, 0.80, smoothstep(0.0, 1.0, high)) + 5.0 * sin(y * 0.045 + t * 0.6 + phase * 9.0) * min(1.0, Gap / 12.0);
        float soft = 5.0 + min(Gap * 0.35, 38.0), torn = (d - 0.5) * (10.0 + min(Gap, 70.0) * 0.9);
        float shut = smoothstep(wide - soft, wide + soft, side + torn);
        colour += BLUE * 0.30 * shut * (1.0 - shut) * (1.0 - smoothstep(60.0, 200.0, Gap)) * (1.0 - Flat);
        a *= shut;
    }
    a *= 1.0 - Wake.w * exp(-side * side / 9000.0);

    // far off it takes on the colour of the air and then is not there at all: no end to be seen
    colour = mix(colour, Haze.rgb, Haze.a * smoothstep(0.05, 0.85, far));
    // (five sheets lie over each other: each must thin out much faster than the whole is meant to)
    a *= Shape.w * (1.0 - pow(smoothstep(0.22, 1.0, far), 0.45));
    if (Grain.x > 0.0) {
        // the other sheets lie over this one: together they hide more than it does. The grain is new in each frame, and the
        // pack's own smoothing over time makes a soft edge of it
        float grain = fract(52.9829189 * fract(dot(gl_FragCoord.xy + 5.588238 * Grain.y, vec2(0.06711056, 0.00583715))));
        if (1.0 - pow(1.0 - clamp(a, 0.0, 1.0), 3.0) < Cut + (grain - 0.5) * Grain.x) {
            discard;
        }
        a = 1.0;
    } else if (a < Cut) {
        discard;
    }
    fragColor = vec4(colour, a);
}
