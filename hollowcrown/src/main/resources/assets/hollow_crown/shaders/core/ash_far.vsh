#version 150

in vec3 Position;
in vec4 Color;

out vec2 spot;
out vec4 vColor;

void main() {
    gl_Position = vec4(Position.xy, 0.0, 1.0);
    spot = Position.xy;
    vColor = Color;
}
