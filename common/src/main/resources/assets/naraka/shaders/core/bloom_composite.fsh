#version 330

uniform sampler2D MaskSampler;
uniform sampler2D BloomSampler;

uniform float intensity;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 core = texture(MaskSampler, texCoord);
    vec3 bloom = texture(BloomSampler, texCoord).rgb;

    bloom = pow(max(bloom, vec3(0.0)), vec3(1.5)) * intensity;

    vec3 glow = (core.rgb * core.a) + bloom;

    float luminance = dot(glow, vec3(0.2126, 0.7152, 0.0722));
    glow = mix(glow, vec3(luminance), clamp(luminance * 0.35, 0.0, 0.65));

    fragColor = vec4(glow, 1.0);
}