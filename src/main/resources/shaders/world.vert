#version 330 core

in vec3 aPosition;
in vec4 aColor;
in vec2 aTexCoord;

uniform mat4 uProjView;
uniform mat4 uModel;
uniform vec3 uCameraPos;

out vec4 vColor;
out vec2 vTexCoord;
out float vFogDist;

void main() {
    vec4 worldPos = uModel * vec4(aPosition, 1.0);

    gl_Position = uProjView * worldPos;

    vColor = aColor;
    vTexCoord = aTexCoord;
    vFogDist = distance(worldPos.xyz, uCameraPos);
}