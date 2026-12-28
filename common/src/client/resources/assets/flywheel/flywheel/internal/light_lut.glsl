const uint _FLW_BLOCKS_PER_SECTION = 18u * 18u * 18u;
const uint _FLW_LIGHT_SIZE_BYTES = _FLW_BLOCKS_PER_SECTION;
const uint _FLW_SOLID_SIZE_BYTES = ((_FLW_BLOCKS_PER_SECTION + 31u) / 32u) * 4u;
const uint _FLW_LIGHT_START_BYTES = _FLW_SOLID_SIZE_BYTES;
const uint _FLW_LIGHT_SECTION_SIZE_BYTES = _FLW_SOLID_SIZE_BYTES + _FLW_LIGHT_SIZE_BYTES;

const uint _FLW_SOLID_START_INTS = 0u;
const uint _FLW_LIGHT_START_INTS = _FLW_SOLID_SIZE_BYTES / 4u;
const uint _FLW_LIGHT_SECTION_SIZE_INTS = _FLW_LIGHT_SECTION_SIZE_BYTES / 4u;

const uint _FLW_COMPLETELY_SOLID = 0x7FFFFFFu;
const float _FLW_EPSILON = 1e-5;

const uint _FLW_LOWER_10_BITS = 0x3FFu;
const uint _FLW_UPPER_10_BITS = 0xFFF00000u;

const float _FLW_LIGHT_NORMALIZER = 1. / 16.;

uint _flw_indexLut(uint index);

uint _flw_indexLight(uint index);

bool _flw_nextLut(uint base, int coord, out uint next) {
    int start = int(_flw_indexLut(base));
    uint size = _flw_indexLut(base + 1u);

    int i = coord - start;

    if (i < 0 || i >= int(size)) {
        return true;
    }

    next = _flw_indexLut(base + 2u + uint(i));

    return false;
}

bool _flw_chunkCoordToSectionIndex(ivec3 sectionPos, out uint index) {
    uint first;
    if (_flw_nextLut(0u, sectionPos.y, first) || first == 0u) {
        return true;
    }

    uint second;
    if (_flw_nextLut(first, sectionPos.x, second) || second == 0u) {
        return true;
    }

    uint sectionIndex;
    if (_flw_nextLut(second, sectionPos.z, sectionIndex) || sectionIndex == 0u) {
        return true;
    }

    index = sectionIndex - 1u;

    return false;
}

uvec2 _flw_lightAt(uint sectionOffset, uvec3 blockInSectionPos) {
    uint byteOffset = blockInSectionPos.x + blockInSectionPos.z * 18u + blockInSectionPos.y * 18u * 18u;

    uint uintOffset = byteOffset >> 2u;
    uint bitOffset = (byteOffset & 3u) << 3;

    uint raw = _flw_indexLight(sectionOffset + _FLW_LIGHT_START_INTS + uintOffset);
    uint block = (raw >> bitOffset) & 0xFu;
    uint sky = (raw >> (bitOffset + 4u)) & 0xFu;

    return uvec2(block, sky);
}

bool _flw_isSolid(uint sectionOffset, uvec3 blockInSectionPos) {
    uint bitOffset = blockInSectionPos.x + blockInSectionPos.z * 18u + blockInSectionPos.y * 18u * 18u;

    uint uintOffset = bitOffset >> 5u;
    uint bitInWordOffset = bitOffset & 31u;

    uint word = _flw_indexLight(sectionOffset + _FLW_SOLID_START_INTS + uintOffset);

    return (word & (1u << bitInWordOffset)) != 0u;
}

bool flw_lightFetch(ivec3 blockPos, out vec2 lightCoord) {
    uint lightSectionIndex;
    if (_flw_chunkCoordToSectionIndex(blockPos >> 4, lightSectionIndex)) {
        return false;
    }
    uint sectionOffset = lightSectionIndex * _FLW_LIGHT_SECTION_SIZE_INTS;

    uvec3 blockInSectionPos = uvec3((blockPos & 0xF) + 1);

    lightCoord = vec2(_flw_lightAt(sectionOffset, blockInSectionPos)) * _FLW_LIGHT_NORMALIZER;
    return true;
}


uint _flw_fetchSolid3x3x3(uint sectionOffset, ivec3 blockInSectionPos) {
    uint ret = 0u;

    #define _FLW_FETCH_SOLID(x, y, z, i) { \
        bool flag = _flw_isSolid(sectionOffset, uvec3(blockInSectionPos + ivec3(x, y, z))); \
        ret |= uint(flag) << i; \
    }

    _FLW_FETCH_SOLID(-1, -1, -1, 0)
    _FLW_FETCH_SOLID(0, -1, -1, 1)
    _FLW_FETCH_SOLID(1, -1, -1, 2)

    _FLW_FETCH_SOLID(-1, -1, 0, 3)
    _FLW_FETCH_SOLID(0, -1, 0, 4)
    _FLW_FETCH_SOLID(1, -1, 0, 5)

    _FLW_FETCH_SOLID(-1, -1, 1, 6)
    _FLW_FETCH_SOLID(0, -1, 1, 7)
    _FLW_FETCH_SOLID(1, -1, 1, 8)

    _FLW_FETCH_SOLID(-1, 0, -1, 9)
    _FLW_FETCH_SOLID(0, 0, -1, 10)
    _FLW_FETCH_SOLID(1, 0, -1, 11)

    _FLW_FETCH_SOLID(-1, 0, 0, 12)
    _FLW_FETCH_SOLID(0, 0, 0, 13)
    _FLW_FETCH_SOLID(1, 0, 0, 14)

    _FLW_FETCH_SOLID(-1, 0, 1, 15)
    _FLW_FETCH_SOLID(0, 0, 1, 16)
    _FLW_FETCH_SOLID(1, 0, 1, 17)

    _FLW_FETCH_SOLID(-1, 1, -1, 18)
    _FLW_FETCH_SOLID(0, 1, -1, 19)
    _FLW_FETCH_SOLID(1, 1, -1, 20)

    _FLW_FETCH_SOLID(-1, 1, 0, 21)
    _FLW_FETCH_SOLID(0, 1, 0, 22)
    _FLW_FETCH_SOLID(1, 1, 0, 23)

    _FLW_FETCH_SOLID(-1, 1, 1, 24)
    _FLW_FETCH_SOLID(0, 1, 1, 25)
    _FLW_FETCH_SOLID(1, 1, 1, 26)

    return ret;
}

uint[27] _flw_fetchLight3x3x3(uint sectionOffset, ivec3 blockInSectionPos, uint solidMask) {
    uint[27] lights;

    #define _FLW_FETCH_LIGHT(_x, _y, _z, i) { \
        uvec2 light = _flw_lightAt(sectionOffset, uvec3(blockInSectionPos + ivec3(_x, _y, _z))); \
        lights[i] = (light.x) | ((light.y) << 10) | (uint((solidMask & (1u << i)) == 0u) << 20); \
    }

    _FLW_FETCH_LIGHT(-1, -1, -1, 0)
    _FLW_FETCH_LIGHT(0, -1, -1, 1)
    _FLW_FETCH_LIGHT(1, -1, -1, 2)

    _FLW_FETCH_LIGHT(-1, -1, 0, 3)
    _FLW_FETCH_LIGHT(0, -1, 0, 4)
    _FLW_FETCH_LIGHT(1, -1, 0, 5)

    _FLW_FETCH_LIGHT(-1, -1, 1, 6)
    _FLW_FETCH_LIGHT(0, -1, 1, 7)
    _FLW_FETCH_LIGHT(1, -1, 1, 8)

    _FLW_FETCH_LIGHT(-1, 0, -1, 9)
    _FLW_FETCH_LIGHT(0, 0, -1, 10)
    _FLW_FETCH_LIGHT(1, 0, -1, 11)

    _FLW_FETCH_LIGHT(-1, 0, 0, 12)
    _FLW_FETCH_LIGHT(0, 0, 0, 13)
    _FLW_FETCH_LIGHT(1, 0, 0, 14)

    _FLW_FETCH_LIGHT(-1, 0, 1, 15)
    _FLW_FETCH_LIGHT(0, 0, 1, 16)
    _FLW_FETCH_LIGHT(1, 0, 1, 17)

    _FLW_FETCH_LIGHT(-1, 1, -1, 18)
    _FLW_FETCH_LIGHT(0, 1, -1, 19)
    _FLW_FETCH_LIGHT(1, 1, -1, 20)

    _FLW_FETCH_LIGHT(-1, 1, 0, 21)
    _FLW_FETCH_LIGHT(0, 1, 0, 22)
    _FLW_FETCH_LIGHT(1, 1, 0, 23)

    _FLW_FETCH_LIGHT(-1, 1, 1, 24)
    _FLW_FETCH_LIGHT(0, 1, 1, 25)
    _FLW_FETCH_LIGHT(1, 1, 1, 26)

    return lights;
}

#define _flw_index3x3x3(x, y, z) ((x) + (z) * 3u + (y) * 9u)
#define _flw_validCountToAo(validCount) (1. - (4. - (validCount)) * 0.2)

vec3 _flw_lightForDirection(uint[27] lights, vec3 interpolant, uint c00, uint c01, uint c10, uint c11, uint oppositeMask) {
    uint[8] summed;

    #define _FLW_SUM_CORNER(_x, _y, _z, i) { \
        const uint corner = _flw_index3x3x3(_x, _y, _z); \
        summed[i] = lights[c00 + corner] + lights[c01 + corner] + lights[c10 + corner] + lights[c11 + corner]; \
    }

    _FLW_SUM_CORNER(0u, 0u, 0u, 0)
    _FLW_SUM_CORNER(1u, 0u, 0u, 1)
    _FLW_SUM_CORNER(0u, 0u, 1u, 2)
    _FLW_SUM_CORNER(1u, 0u, 1u, 3)
    _FLW_SUM_CORNER(0u, 1u, 0u, 4)
    _FLW_SUM_CORNER(1u, 1u, 0u, 5)
    _FLW_SUM_CORNER(0u, 1u, 1u, 6)
    _FLW_SUM_CORNER(1u, 1u, 1u, 7)

    vec3[8] adjusted;

    #ifdef _FLW_INNER_FACE_CORRECTION
    #define _FLW_CORNER_INDEX(i) ((summed[i] & _FLW_UPPER_10_BITS) == 0u ? i ^ oppositeMask : i)
    #else
    #define _FLW_CORNER_INDEX(i) i
    #endif

    const float[5] normalizers = float[](0., 1., 1. / 2., 1. / 3., 1. / 4.);

    #define _FLW_ADJUST_CORNER(i) { \
        uint corner = summed[_FLW_CORNER_INDEX(i)]; \
        uint validCount = corner >> 20u; \
        adjusted[i].xy = vec2(corner & _FLW_LOWER_10_BITS, (corner >> 10u) & _FLW_LOWER_10_BITS) * normalizers[validCount]; \
        adjusted[i].z = float(validCount); \
    }

    _FLW_ADJUST_CORNER(0)
    _FLW_ADJUST_CORNER(1)
    _FLW_ADJUST_CORNER(2)
    _FLW_ADJUST_CORNER(3)
    _FLW_ADJUST_CORNER(4)
    _FLW_ADJUST_CORNER(5)
    _FLW_ADJUST_CORNER(6)
    _FLW_ADJUST_CORNER(7)

    vec3 light00 = mix(adjusted[0], adjusted[1], interpolant.x);
    vec3 light01 = mix(adjusted[2], adjusted[3], interpolant.x);
    vec3 light10 = mix(adjusted[4], adjusted[5], interpolant.x);
    vec3 light11 = mix(adjusted[6], adjusted[7], interpolant.x);

    vec3 light0 = mix(light00, light01, interpolant.z);
    vec3 light1 = mix(light10, light11, interpolant.z);

    vec3 light = mix(light0, light1, interpolant.y);

    light.xy *= _FLW_LIGHT_NORMALIZER;
    light.z = _flw_validCountToAo(light.z);

    return light;
}

bool flw_light(vec3 worldPos, vec3 normal, out FlwLightAo light) {
    ivec3 blockPos = ivec3(floor(worldPos)) + flw_renderOrigin;

    uint lightSectionIndex;
    if (_flw_chunkCoordToSectionIndex(blockPos >> 4, lightSectionIndex)) {
        return false;
    }
    uint sectionOffset = lightSectionIndex * _FLW_LIGHT_SECTION_SIZE_INTS;

    ivec3 blockInSectionPos = (blockPos & 0xF) + 1;

    #if _FLW_LIGHT_SMOOTHNESS == 1

    uvec3 lowestCorner = blockInSectionPos + ivec3(floor(fract(worldPos) - 0.5));

    vec3 interpolant = fract(worldPos - 0.5);

    vec2 light000 = vec2(_flw_lightAt(sectionOffset, lowestCorner));
    vec2 light100 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(1, 0, 0)));
    vec2 light001 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(0, 0, 1)));
    vec2 light101 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(1, 0, 1)));
    vec2 light010 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(0, 1, 0)));
    vec2 light110 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(1, 1, 0)));
    vec2 light011 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(0, 1, 1)));
    vec2 light111 = vec2(_flw_lightAt(sectionOffset, lowestCorner + uvec3(1, 1, 1)));

    vec2 light00 = mix(light000, light001, interpolant.z);
    vec2 light01 = mix(light010, light011, interpolant.z);
    vec2 light10 = mix(light100, light101, interpolant.z);
    vec2 light11 = mix(light110, light111, interpolant.z);

    vec2 light0 = mix(light00, light01, interpolant.y);
    vec2 light1 = mix(light10, light11, interpolant.y);

    light.light = mix(light0, light1, interpolant.x) * _FLW_LIGHT_NORMALIZER;
    light.ao = 1.;

    #elif _FLW_LIGHT_SMOOTHNESS == 2

    uint solid = _flw_fetchSolid3x3x3(sectionOffset, blockInSectionPos);

    if (solid == _FLW_COMPLETELY_SOLID) {
        light.light = vec2(0.);
        light.ao = _flw_validCountToAo(0.);
        return true;
    }

    uint[27] lights = _flw_fetchLight3x3x3(sectionOffset, blockInSectionPos, solid);

    vec3 interpolant = fract(worldPos);

    vec3 lightX;
    if (normal.x > _FLW_EPSILON) {
        lightX = _flw_lightForDirection(lights, interpolant, _flw_index3x3x3(1u, 0u, 0u), _flw_index3x3x3(1u, 0u, 1u), _flw_index3x3x3(1u, 1u, 0u), _flw_index3x3x3(1u, 1u, 1u), 1u);
    } else if (normal.x < -_FLW_EPSILON) {
        lightX = _flw_lightForDirection(lights, interpolant, _flw_index3x3x3(0u, 0u, 0u), _flw_index3x3x3(0u, 0u, 1u), _flw_index3x3x3(0u, 1u, 0u), _flw_index3x3x3(0u, 1u, 1u), 1u);
    } else {
        lightX = vec3(0.);
    }

    vec3 lightZ;
    if (normal.z > _FLW_EPSILON) {
        lightZ = _flw_lightForDirection(lights, interpolant, _flw_index3x3x3(0u, 0u, 1u), _flw_index3x3x3(0u, 1u, 1u), _flw_index3x3x3(1u, 0u, 1u), _flw_index3x3x3(1u, 1u, 1u), 2u);
    } else if (normal.z < -_FLW_EPSILON) {
        lightZ = _flw_lightForDirection(lights, interpolant, _flw_index3x3x3(0u, 0u, 0u), _flw_index3x3x3(0u, 1u, 0u), _flw_index3x3x3(1u, 0u, 0u), _flw_index3x3x3(1u, 1u, 0u), 2u);
    } else {
        lightZ = vec3(0.);
    }

    vec3 lightY;
    if (normal.y > _FLW_EPSILON) {
        lightY = _flw_lightForDirection(lights, interpolant, _flw_index3x3x3(0u, 1u, 0u), _flw_index3x3x3(0u, 1u, 1u), _flw_index3x3x3(1u, 1u, 0u), _flw_index3x3x3(1u, 1u, 1u), 4u);
    } else if (normal.y < -_FLW_EPSILON) {
        lightY = _flw_lightForDirection(lights, interpolant, _flw_index3x3x3(0u, 0u, 0u), _flw_index3x3x3(0u, 0u, 1u), _flw_index3x3x3(1u, 0u, 0u), _flw_index3x3x3(1u, 0u, 1u), 4u);
    } else {
        lightY = vec3(0.);
    }

    vec3 n2 = normal * normal;
    vec3 lightAo = lightX * n2.x + lightY * n2.y + lightZ * n2.z;

    light.light = lightAo.xy;
    light.ao = lightAo.z;

    #else

    light.light = vec2(_flw_lightAt(sectionOffset, blockInSectionPos)) * _FLW_LIGHT_NORMALIZER;
    light.ao = 1.;

    #endif

    return true;
}

