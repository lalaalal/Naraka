#version 330

uniform sampler2D InSampler;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec2 halfPixel = 0.5 / vec2(textureSize(InSampler, 0));

    vec4 sum = vec4(0.0);
    sum += texture(InSampler, texCoord + vec2(-halfPixel.x * 2.0, 0.0));
    sum += texture(InSampler, texCoord + vec2(-halfPixel.x, halfPixel.y)) * 2.0;
    sum += texture(InSampler, texCoord + vec2(0.0, halfPixel.y * 2.0));
    sum += texture(InSampler, texCoord + vec2(halfPixel.x, halfPixel.y)) * 2.0;
    sum += texture(InSampler, texCoord + vec2(halfPixel.x * 2.0, 0.0));
    sum += texture(InSampler, texCoord + vec2(halfPixel.x, -halfPixel.y)) * 2.0;
    sum += texture(InSampler, texCoord + vec2(0.0, -halfPixel.y * 2.0));
    sum += texture(InSampler, texCoord + vec2(-halfPixel.x, -halfPixel.y)) * 2.0;

    fragColor = sum / 12.0;
}