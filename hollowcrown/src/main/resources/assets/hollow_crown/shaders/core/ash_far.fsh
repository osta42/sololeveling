#version 150

// The Greywaste's ash by distance, laid over the finished picture of a shader pack that does not heed the game's own fog.

uniform sampler2D Sampler1; // the depth of the finished picture
uniform mat4 Inv; // from the screen back to places about the camera
uniform vec2 Reach; // where the ash begins to hide things, and where it hides all
uniform vec2 Much; // at the most: over land, over the sky

in vec2 spot;
in vec4 vColor;

out vec4 fragColor;

void main() {
    float z = texelFetch(Sampler1, ivec2(gl_FragCoord.xy), 0).r, a = Much.y;
    if (z < 1.0) {
        vec4 there = Inv * vec4(spot, z * 2.0 - 1.0, 1.0);
        a = Much.x * clamp((length(there.xyz / there.w) - Reach.x) / (Reach.y - Reach.x), 0.0, 1.0);
    }
    // a grain finer than one step of colour, against bands
    a += (fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715)))) - 0.5) / 128.0 * step(0.004, a);
    fragColor = vec4(vColor.rgb, clamp(a, 0.0, 1.0));
}
