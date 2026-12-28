layout(local_size_x = 64) in;

const uint SRC_OFFSET_MASK = 0xFFFFFF;

struct Copy {
    uint sizeAndSrcOffset;
    uint dstOffset;
};

layout(std430, binding = 0) restrict readonly buffer Copies {
    Copy copies[];
};

layout(std430, binding = 1) restrict readonly buffer Src {
    uint src[];
};

layout(std430, binding = 2) restrict writeonly buffer Dst {
    uint dst[];
};

void main() {
    uint copy = gl_WorkGroupID.x;

    uint i = gl_LocalInvocationID.x;

    uint sizeAndSrcOffset = copies[copy].sizeAndSrcOffset;
    uint dstOffset = copies[copy].dstOffset;
    uint srcOffset = sizeAndSrcOffset & SRC_OFFSET_MASK;
    uint size = sizeAndSrcOffset >> 24;

    uint toCopy = src[srcOffset + i];

    if (i >= size) {
        return;
    }

    dst[dstOffset + i] = toCopy;
}
