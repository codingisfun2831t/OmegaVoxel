#version 330 core

layout (location = 0) in vec3 aPos;
layout (location = 1) in vec4 aColor;
layout (location = 2) in vec2 aTexCoord;

uniform mat4 uProjView;
uniform vec3 uChunkOffset;
uniform vec3 uCameraPos; // Pass your camera's world (x, y, z) position here

out vec4 vColor;
out vec2 vTexCoord;
out float vFogDist;

void main() {
    vec3 worldPos = aPos + uChunkOffset;
    gl_Position = uProjView * vec4(worldPos, 1.0);

    vColor = aColor;
    vTexCoord = aTexCoord;
    vFogDist = distance(worldPos, uCameraPos); // Radial distance from camera
}
