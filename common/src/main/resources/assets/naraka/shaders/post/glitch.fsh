#version 330
#extension GL_ARB_separate_shader_objects: require

uniform sampler2D InSampler;

layout (std140) uniform GlitchConfig {
    float intensity;
    float maxGlitchChance;
    vec2 minGridSize;
    vec2 maxGridSize;
};

layout (location = 0) in vec2 texCoord;

layout (location = 0) out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(234.34, 435.345));
    p += dot(p, p + 34.23);
    return fract(p.x * p.y);
}

void main() {
    if (intensity <= 0.0001) {
        fragColor = texture(InSampler, texCoord);
        return;
    }

    vec2 gridSize = mix(minGridSize, maxGridSize, intensity);

    float triggerChance = mix(0.08, maxGlitchChance, intensity);
    float patternSteps = 48.0;
    float stepSeed = floor(intensity * patternSteps);

    float maxShiftX = mix(0.02, 0.24, intensity);
    float minShiftRatio = 0.65;

    // 상하 이동 설정 (화면 전체가 크게 흔들리지 않도록 미세 범위 유지)
    float maxShiftY = 0.015 * intensity;
    float verticalJumpChance = 0.25;

    vec2 centered = texCoord - 0.5;

    // 행(Y) 기준으로 가로 블록 덩어리 이동 오프셋 계산
    float rowIndex = floor(centered.y * gridSize.y);
    float rowRand = hash21(vec2(rowIndex, stepSeed + 3.17));
    float rowSlide = (rowRand * 2.0 - 1.0) * maxShiftX * 0.6 * intensity;

    // 블록 이동이 반영된 좌표 기준으로 셀 계산
    vec2 movedCentered = vec2(centered.x + rowSlide, centered.y);
    vec2 cell = floor(movedCentered * gridSize);

    float randChance = hash21(cell + stepSeed);
    float randShift = hash21(cell + stepSeed + 13.37);

    float actived = step(1.0 - triggerChance, randChance);
    float shiftRatio = minShiftRatio + (1.0 - minShiftRatio) * randShift;
    float shiftX = (randShift * 2.0 - 1.0) * maxShiftX * actived * shiftRatio;

    // 활성화된 블록 중 일부만 상하 미세 이동 적용
    float shiftY = 0.0;
    if (actived > 0.5) {
        float randY = hash21(cell + stepSeed + 29.7);
        float verticalThreshold = 1.0 - verticalJumpChance;
        shiftY = (randY * 2.0 - 1.0) * maxShiftY * step(verticalThreshold, randY);
    }

    float glitchedX = fract(centered.x + rowSlide + shiftX + 0.5);
    float glitchedY = clamp(centered.y + shiftY + 0.5, 0.0, 1.0);
    vec2 glitchedUV = vec2(glitchedX, glitchedY);

    fragColor = vec4(texture(InSampler, glitchedUV).rgb, 1.0);
}