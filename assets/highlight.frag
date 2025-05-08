#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_texture;
uniform vec2 u_texelSize;
uniform vec4 u_hoverColor;
uniform int u_highlight;
uniform int u_pulse; // NEW!

uniform float u_time;
uniform float u_thicknessBase;
uniform float u_pulseStrength;
uniform float u_pulseSpeed;

varying vec2 v_texCoords;

void main() {
    vec4 color = texture2D(u_texture, v_texCoords);

    if (u_highlight == 1) {
        float alpha = color.a;
        if (alpha < 0.1) {
            float outline = 0.0;

            float thickness = u_thicknessBase;

            // Only pulse if explicitly requested
            if (u_pulse == 1) {
                thickness += u_pulseStrength * abs(sin(u_time * u_pulseSpeed));
            }

            for (float x = -thickness; x <= thickness; x++) {
                for (float y = -thickness; y <= thickness; y++) {
                    vec2 offset = vec2(x, y) * u_texelSize;
                    if (texture2D(u_texture, v_texCoords + offset).a > 0.1) {
                        outline = 1.0;
                    }
                }
            }

            if (outline > 0.0) {
                gl_FragColor = u_hoverColor;
                return;
            }
        }
    }

    gl_FragColor = color;
}
