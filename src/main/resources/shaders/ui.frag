#version 330 core

in vec4 vColor;
in vec2 vTexCoord;

out vec4 FragColor;

uniform sampler2D uTexture;
uniform bool uUseTexture;

void main() {
    if (uUseTexture) {
        vec4 texColor = texture(uTexture, vTexCoord);

        if (texColor.a < 0.1) {
            discard;
        }

        FragColor = texColor * vColor;
    } else {
        FragColor = vColor;
    }
}