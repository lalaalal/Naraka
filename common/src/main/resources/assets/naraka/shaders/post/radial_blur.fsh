#version 330
#extension GL_ARB_separate_shader_objects: require

uniform sampler2D InSampler;

layout(std140) uniform RadialBlurConfig {
    float intensity;
    float zoom;
    int blurSamples; // default 12
};

layout (location = 0) in vec2 texCoord;

layout (location = 0) out vec4 fragColor;

void main() {
    vec2 center = vec2(0.5);
    vec2 delta = texCoord - center;
    float dist = length(delta);

    // 중심 기준 줌 스케일 적용
    float safeZoom = max(zoom, 0.001);
    vec2 zoomedCoord = center + delta / safeZoom;

    // 중앙은 선명도를 유지하고 바깥쪽 방사 블러 비중을 높임
    float edgeMask = smoothstep(0.10, 0.85, dist);
    float blurStrength = max(intensity, 0.0) * (0.02 + 0.08 * edgeMask);
    vec2 blurDir = (zoomedCoord - center) * blurStrength;

    vec3 accum = vec3(0.0);
    float weightSum = 0.0;

    for (int i = 0; i < blurSamples; i++) {
        float t = float(i) / float(blurSamples - 1);
        float weight = 1.0 - 0.45 * t;
        vec2 sampleUV = clamp(zoomedCoord - blurDir * t, vec2(0.001), vec2(0.999));
        accum += texture(InSampler, sampleUV).rgb * weight;
        weightSum += weight;
    }

    vec3 color = accum / max(weightSum, 0.0001);
    fragColor = vec4(color, 1.0);
}