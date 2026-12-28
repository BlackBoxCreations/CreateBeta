void flw_materialFragment() {
    float closestEdge = min(flw_vertexTexCoord.s, min(flw_vertexTexCoord.t, min(1. - flw_vertexTexCoord.s, 1. - flw_vertexTexCoord.t)));

    if (flw_defaultLineWidth * fwidth(closestEdge) < closestEdge) {
        discard;
    }

    flw_fragColor = flw_vertexColor;
}
