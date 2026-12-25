#version 330 core

in vec4 vColor;
in vec2 vTexCoord;
in float vFogDist;

uniform sampler2D uTexture;
uniform vec3 uFogColor;
uniform float uFogStart;
uniform float uFogEnd;
uniform vec3 colorMultiplier;

out vec4 FragColor;

void main() {
    vec4 texColor = texture(uTexture, vTexCoord);

    if (texColor.a < 0.1) {
        discard;
    }

    vec4 baseColor = texColor * vColor;

    float fogFactor = clamp((vFogDist - uFogStart) / max(uFogEnd - uFogStart, 0.0001), 0.0, 1.0);

    vec3 finalRgb = mix(baseColor.rgb, uFogColor, fogFactor) * colorMultiplier;

    FragColor = vec4(finalRgb, baseColor.a);
}