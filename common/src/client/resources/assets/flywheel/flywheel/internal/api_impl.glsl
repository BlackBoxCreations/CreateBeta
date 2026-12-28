struct FlwLightAo {
    vec2 light;
    float ao;
};

bool flw_light(vec3 worldPos, vec3 normal, out FlwLightAo light);

bool flw_lightFetch(ivec3 blockPos, out vec2 light);
