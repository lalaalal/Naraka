#version 150

uniform sampler2D DepthSampler;

in vec2 texCoord;

void main() {
    gl_FragDepth = texture(DepthSampler, texCoord).r;
}