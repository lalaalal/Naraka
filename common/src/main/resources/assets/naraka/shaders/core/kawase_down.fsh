#version 330

uniform sampler2D InSampler;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec2 halfPixel = 0.5 / vec2(textureSize(InSampler, 0));

    vec4 sum = texture(InSampler, texCoord) * 4.0;
    sum += texture(InSampler, texCoord - halfPixel);
    sum += texture(InSampler, texCoord + halfPixel);
    sum += texture(InSampler, texCoord + vec2(halfPixel.x, -halfPixel.y));
    sum += texture(InSampler, texCoord - vec2(halfPixel.x, -halfPixel.y));

    fragColor = sum / 8.0;
}