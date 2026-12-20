#version 330 core

layout (location = 0) in vec3 aPos;
layout (location = 1) in vec4 aColor;
layout (location = 2) in vec2 aTexCoord;

uniform mat4 uProjView;
uniform vec3 uOffset;
uniform vec4 uColor;

out vec4 vColor;

void main() {
    gl_Position = uProjView * vec4(uOffset + aPos, 1.0);

    vColor = uColor;
}
