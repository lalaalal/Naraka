#version 150

uniform sampler2D DepthSampler;

in vec2 texCoord;
in vec4 vertexColor;

void main() {
    gl_FragDepth = texture(DepthSampler, texCoord).r;
}