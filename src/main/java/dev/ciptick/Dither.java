package dev.ciptick;

public final class Dither {
    public static final float MARKER = -1000000.0F;

    private static final String HELPERS = """
            float ciptickBayer2(vec2 a) {
                a = floor(a);
                return fract(a.x / 2.0 + a.y * a.y * 0.75);
            }
            void ciptickDither(float fogStart, float dist) {
                if (fogStart > -500000.0) return;
                int code = int(-1000000.0 - fogStart + 0.5);
                float radius = float(code % 64);
                float visibility = float(code / 512) / 10.0;
                vec2 cell = floor(gl_FragCoord.xy / float(code / 64 % 8 + 1));
                float pattern = ciptickBayer2(cell * 0.5) * 0.25 + ciptickBayer2(cell);
                if (pattern >= mix(visibility, 1.0, clamp((dist / radius - 0.375) / 0.625, 0.0, 1.0))) discard;
            }

            """;

    private Dither() {
    }

    public static boolean active() {
        return Config.INSTANCE.dithering && Cheats.isNoclipping(Cheats.body);
    }

    public static float fogStart() {
        return MARKER - (Config.INSTANCE.ditherDistance
                + 64 * (Config.INSTANCE.ditherPixelSize - 1) + 512 * (Config.INSTANCE.ditherVisibility / 10));
    }

    public static String patch(String namespace, String path, String source) {
        String call;
        if (namespace.equals("minecraft") && path.equals("shaders/core/terrain.fsh")) {
            call = "ciptickDither(FogEnvironmentalStart, sphericalVertexDistance);";
        } else if (namespace.equals("sodium") && path.equals("shaders/blocks/block_layer_opaque.fsh")) {
            call = "ciptickDither(u_EnvironmentFog.x, v_FragDistance.y);";
        } else {
            return source;
        }
        int main = source.indexOf("void main()");
        int output = source.lastIndexOf("#ifdef OIT_ALPHA_ONLY");
        if (main < 0 || output < main) return source;
        return source.substring(0, main) + HELPERS + source.substring(main, output)
                + call + "\n\n    " + source.substring(output);
    }
}
