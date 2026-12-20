#version 330 core

in vec4 vColor;
in vec2 vTexCoord;
in float vFogDist;

uniform sampler2D uTexture;
uniform vec3 uFogColor;
uniform float uFogStart;
uniform float uFogEnd;

out vec4 FragColor;

void main() {
    vec4 texColor = texture(uTexture, vTexCoord);

    if (texColor.a < 0.1) {
        discard;
    }

    vec4 baseColor = texColor * vColor;

    // Linear fog factor matching classic OpenGL GL_LINEAR fog
    float fogFactor = clamp((vFogDist - uFogStart) / (uFogEnd - uFogStart), 0.0, 1.0);

    if (fogFactor >= 1.0) discard;

    vec3 finalRgb = mix(baseColor.rgb, uFogColor, fogFactor);
    FragColor = vec4(finalRgb, baseColor.a);
}
