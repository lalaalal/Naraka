#version 330

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float handDepth = texture(DiffuseSampler, texCoord).r;

    if (handDepth >= 1.0)
    discard;

    fragColor = vec4(0.0);
}