package org.client.scrcpy;

import android.text.TextUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses scrcpy-style command line arguments (same syntax as the official
 * desktop scrcpy client, see scrcpy(1)) typed into the client UI and maps them
 * onto the options supported by this fork's server.
 *
 * <p>Supported (applied to the connection):</p>
 * <pre>
 *   -m, --max-size &lt;value&gt;
 *   -b, --video-bit-rate &lt;value&gt;   (legacy alias: --bit-rate)
 *   --max-fps &lt;value&gt;
 *   --video-codec &lt;h264|h265&gt;
 *   --video-encoder &lt;name&gt;
 *   --no-audio
 *   --force-adb-forward / --tunnel-forward
 *   -n, --no-control
 *   -h, --help
 *   -v, --version
 * </pre>
 *
 * <p>Every other official scrcpy option is <b>recognized</b> (so a valid
 * scrcpy command line never fails to parse) but <b>ignored</b>, because the
 * server bundled in this fork does not implement it. Unknown options produce
 * a parse error so typos are reported instead of silently dropped.</p>
 */
public final class ScrcpyCliParser {

    /** Result of parsing a scrcpy command line. */
    public static final class Result {
        /** Fatal parse error (unknown option, missing/invalid value). */
        public String error;
        /** {@code -h} / {@code --help} was requested. */
        public boolean help;
        /** {@code -v} / {@code --version} was requested. */
        public boolean version;

        /** Overrides (kept as raw values; -1 / null = not specified). */
        public int maxSize = -1;
        public int bitRate = -1;
        public int frameRate = -1;
        public String videoCodec;
        public String videoEncoder;
        public Boolean noAudio;
        public Boolean noControl;

        /** Human readable descriptions of applied/ignored options. */
        public final List<String> applied = new ArrayList<>();
        public final List<String> ignored = new ArrayList<>();

        public boolean hasSizeOverride() {
            return maxSize > 0;
        }
    }

    private static final int ARITY_FLAG = 0;      // boolean option, no value
    private static final int ARITY_REQUIRED = 1;  // value required
    private static final int ARITY_OPTIONAL = 2;  // value only via --opt=value

    private static final class Spec {
        final String name;
        final int arity;
        final boolean mapped;

        Spec(String name, int arity, boolean mapped) {
            this.name = name;
            this.arity = arity;
            this.mapped = mapped;
        }
    }

    private static final Map<String, Spec> LONG = new HashMap<>();
    private static final Map<Character, Spec> SHORT = new HashMap<>();

    private ScrcpyCliParser() {
    }

    private static void mapped(String name, int arity) {
        LONG.put(name, new Spec(name, arity, true));
    }

    private static void ignored(String name, int arity) {
        LONG.put(name, new Spec(name, arity, false));
    }

    static {
        // ---- options implemented by this client/server ----
        mapped("max-size", ARITY_REQUIRED);
        mapped("video-bit-rate", ARITY_REQUIRED);
        mapped("bit-rate", ARITY_REQUIRED);          // legacy scrcpy name
        mapped("max-fps", ARITY_REQUIRED);
        mapped("video-codec", ARITY_REQUIRED);
        mapped("video-encoder", ARITY_REQUIRED);
        mapped("no-audio", ARITY_FLAG);
        mapped("force-adb-forward", ARITY_FLAG);
        mapped("tunnel-forward", ARITY_FLAG);        // legacy scrcpy name
        mapped("no-control", ARITY_FLAG);
        mapped("help", ARITY_FLAG);
        mapped("version", ARITY_FLAG);

        // ---- official scrcpy options recognized but not supported here ----
        ignored("always-on-top", ARITY_FLAG);
        ignored("angle", ARITY_REQUIRED);
        ignored("audio-bit-rate", ARITY_REQUIRED);
        ignored("audio-buffer", ARITY_REQUIRED);
        ignored("audio-codec", ARITY_REQUIRED);
        ignored("audio-codec-options", ARITY_REQUIRED);
        ignored("audio-dup", ARITY_FLAG);
        ignored("audio-encoder", ARITY_REQUIRED);
        ignored("audio-source", ARITY_REQUIRED);
        ignored("audio-output-buffer", ARITY_REQUIRED);
        ignored("background-color", ARITY_REQUIRED);
        ignored("camera-ar", ARITY_REQUIRED);
        ignored("camera-facing", ARITY_REQUIRED);
        ignored("camera-fps", ARITY_REQUIRED);
        ignored("camera-high-speed", ARITY_FLAG);
        ignored("camera-id", ARITY_REQUIRED);
        ignored("camera-size", ARITY_REQUIRED);
        ignored("camera-torch", ARITY_FLAG);
        ignored("camera-zoom", ARITY_REQUIRED);
        ignored("capture-orientation", ARITY_REQUIRED);
        ignored("crop", ARITY_REQUIRED);
        ignored("select-usb", ARITY_FLAG);
        ignored("disable-screensaver", ARITY_FLAG);
        ignored("display-id", ARITY_REQUIRED);
        ignored("display-ime-policy", ARITY_REQUIRED);
        ignored("display-orientation", ARITY_REQUIRED);
        ignored("select-tcpip", ARITY_FLAG);
        ignored("fullscreen", ARITY_FLAG);
        ignored("gamepad", ARITY_REQUIRED);
        ignored("hwdec", ARITY_REQUIRED);
        ignored("ignore-video-encoder-constraints", ARITY_FLAG);
        ignored("keep-active", ARITY_FLAG);
        ignored("keyboard", ARITY_REQUIRED);
        ignored("kill-adb-on-close", ARITY_FLAG);
        ignored("legacy-paste", ARITY_FLAG);
        ignored("list-apps", ARITY_FLAG);
        ignored("list-camera-sizes", ARITY_FLAG);
        ignored("list-cameras", ARITY_FLAG);
        ignored("list-encoders", ARITY_FLAG);
        ignored("list-displays", ARITY_FLAG);
        ignored("min-size-alignment", ARITY_REQUIRED);
        ignored("mouse", ARITY_REQUIRED);
        ignored("mouse-bind", ARITY_REQUIRED);
        ignored("no-playback", ARITY_FLAG);
        ignored("new-display", ARITY_OPTIONAL);
        ignored("no-audio-playback", ARITY_FLAG);
        ignored("no-cleanup", ARITY_FLAG);
        ignored("no-clipboard-autosync", ARITY_FLAG);
        ignored("no-downsize-on-error", ARITY_FLAG);
        ignored("no-key-repeat", ARITY_FLAG);
        ignored("no-mipmaps", ARITY_FLAG);
        ignored("no-mouse-hover", ARITY_FLAG);
        ignored("no-power-on", ARITY_FLAG);
        ignored("no-terminal-title", ARITY_FLAG);
        ignored("no-vd-destroy-content", ARITY_FLAG);
        ignored("no-vd-system-decorations", ARITY_FLAG);
        ignored("no-video", ARITY_FLAG);
        ignored("no-video-playback", ARITY_FLAG);
        ignored("no-window", ARITY_FLAG);
        ignored("no-window-aspect-ratio-lock", ARITY_FLAG);
        ignored("orientation", ARITY_REQUIRED);
        ignored("otg", ARITY_FLAG);
        ignored("port", ARITY_REQUIRED);
        ignored("pause-on-exit", ARITY_OPTIONAL);
        ignored("power-off-on-close", ARITY_FLAG);
        ignored("prefer-text", ARITY_FLAG);
        ignored("print-fps", ARITY_FLAG);
        ignored("push-target", ARITY_REQUIRED);
        ignored("record", ARITY_REQUIRED);
        ignored("raw-key-events", ARITY_FLAG);
        ignored("record-format", ARITY_REQUIRED);
        ignored("record-orientation", ARITY_REQUIRED);
        ignored("render-driver", ARITY_REQUIRED);
        ignored("render-fit", ARITY_REQUIRED);
        ignored("require-audio", ARITY_FLAG);
        ignored("serial", ARITY_REQUIRED);
        ignored("turn-screen-off", ARITY_FLAG);
        ignored("screen-off-timeout", ARITY_REQUIRED);
        ignored("shortcut-mod", ARITY_REQUIRED);
        ignored("start-app", ARITY_REQUIRED);
        ignored("show-touches", ARITY_FLAG);
        ignored("tcpip", ARITY_OPTIONAL);
        ignored("time-limit", ARITY_REQUIRED);
        ignored("tunnel-host", ARITY_REQUIRED);
        ignored("tunnel-port", ARITY_REQUIRED);
        ignored("verbosity", ARITY_REQUIRED);
        ignored("v4l2-sink", ARITY_REQUIRED);
        ignored("v4l2-buffer", ARITY_REQUIRED);
        ignored("video-buffer", ARITY_REQUIRED);
        ignored("video-codec-options", ARITY_REQUIRED);
        ignored("video-source", ARITY_REQUIRED);
        ignored("stay-awake", ARITY_FLAG);
        ignored("window-borderless", ARITY_FLAG);
        ignored("window-title", ARITY_REQUIRED);
        ignored("window-x", ARITY_REQUIRED);
        ignored("window-y", ARITY_REQUIRED);
        ignored("window-width", ARITY_REQUIRED);
        ignored("window-height", ARITY_REQUIRED);
        ignored("flex-display", ARITY_FLAG);

        // ---- short options ----
        SHORT.put('m', LONG.get("max-size"));
        SHORT.put('b', LONG.get("video-bit-rate"));
        SHORT.put('n', LONG.get("no-control"));
        SHORT.put('h', LONG.get("help"));
        SHORT.put('v', LONG.get("version"));
        SHORT.put('d', LONG.get("select-usb"));
        SHORT.put('e', LONG.get("select-tcpip"));
        SHORT.put('f', LONG.get("fullscreen"));
        SHORT.put('p', LONG.get("port"));
        SHORT.put('r', LONG.get("record"));
        SHORT.put('s', LONG.get("serial"));
        SHORT.put('S', LONG.get("turn-screen-off"));
        SHORT.put('t', LONG.get("show-touches"));
        SHORT.put('w', LONG.get("stay-awake"));
        SHORT.put('x', LONG.get("flex-display"));
        SHORT.put('V', LONG.get("verbosity"));
        SHORT.put('N', LONG.get("no-playback"));
        // short-only shortcuts (no long form)
        SHORT.put('G', new Spec("G", ARITY_FLAG, false));
        SHORT.put('K', new Spec("K", ARITY_FLAG, false));
        SHORT.put('M', new Spec("M", ARITY_FLAG, false));
    }

    /**
     * Parse a scrcpy command line. Never throws; problems are reported in
     * {@link Result#error}, {@link Result#help} or {@link Result#ignored}.
     */
    public static Result parse(String cli) {
        Result result = new Result();
        if (cli == null) {
            return result;
        }
        String trimmed = cli.trim();
        if (trimmed.isEmpty()) {
            return result;
        }

        List<String> tokens = tokenize(trimmed);
        int i = 0;
        outer:
        while (i < tokens.size()) {
            String token = tokens.get(i);

            if (token.equals("--")) {
                if (i + 1 < tokens.size()) {
                    result.error = "Unexpected argument: " + tokens.get(i + 1);
                }
                break;
            }
            if (token.length() < 2 || token.charAt(0) != '-') {
                result.error = "Unexpected argument: " + token
                        + " (only scrcpy options are supported, e.g. -m 800 --no-audio)";
                break;
            }

            if (token.startsWith("--")) {
                String name = token;
                String inline = null;
                int eq = token.indexOf('=');
                if (eq >= 0) {
                    name = token.substring(0, eq);
                    inline = token.substring(eq + 1);
                }
                Spec spec = LONG.get(name.substring(2));
                if (spec == null) {
                    result.error = "Unknown option: " + name;
                    break;
                }
                String value = null;
                if (spec.arity == ARITY_FLAG) {
                    if (inline != null) {
                        result.error = name + " does not take a value";
                        break;
                    }
                } else if (inline != null) {
                    value = inline;
                } else if (spec.arity == ARITY_REQUIRED) {
                    if (i + 1 >= tokens.size()) {
                        result.error = "Missing value for " + name;
                        break;
                    }
                    value = tokens.get(++i);
                }
                if (apply(spec, value, result)) {
                    break;
                }
            } else {
                // short option(s): -m800, -b8M, -n, or clusters like -nf
                String body = token.substring(1);
                int ci = 0;
                while (ci < body.length()) {
                    char c = body.charAt(ci);
                    Spec spec = SHORT.get(c);
                    if (spec == null) {
                        result.error = "Unknown option: -" + c;
                        break outer;
                    }
                    String value = null;
                    if (spec.arity == ARITY_FLAG) {
                        ci++;
                    } else {
                        String rest = body.substring(ci + 1);
                        if (!rest.isEmpty()) {
                            value = rest;
                            ci = body.length();
                        } else if (spec.arity == ARITY_REQUIRED) {
                            if (i + 1 >= tokens.size()) {
                                result.error = "Missing value for -" + c;
                                break outer;
                            }
                            value = tokens.get(++i);
                            ci++;
                        } else {
                            ci++;
                        }
                    }
                    if (apply(spec, value, result)) {
                        break outer;
                    }
                }
            }
            i++;
        }
        return result;
    }

    /** Apply a recognized option. Returns true when parsing must stop (fatal). */
    private static boolean apply(Spec spec, String value, Result result) {
        if (!spec.mapped) {
            String display = (LONG.containsKey(spec.name) ? "--" : "-") + spec.name
                    + (value != null && !value.isEmpty() ? "=" + value : "");
            if (!result.ignored.contains(display)) {
                result.ignored.add(display);
            }
            return false;
        }
        switch (spec.name) {
            case "max-size": {
                int v = parseInt(value, "--max-size", result);
                if (v < 0) return true;
                if (v <= 0) {
                    result.error = "Invalid value for --max-size: " + value;
                    return true;
                }
                result.maxSize = v;
                result.applied.add("--max-size " + v);
                break;
            }
            case "video-bit-rate":
            case "bit-rate": {
                int v = parseBitRate(value, result);
                if (v < 0) return true;
                result.bitRate = v;
                result.applied.add("--video-bit-rate " + v);
                break;
            }
            case "max-fps": {
                int v = parseInt(value, "--max-fps", result);
                if (v < 0) return true;
                if (v <= 0) {
                    result.error = "Invalid value for --max-fps: " + value;
                    return true;
                }
                result.frameRate = v;
                result.applied.add("--max-fps " + v);
                break;
            }
            case "video-codec": {
                String codec = value == null ? "" : value.trim().toLowerCase();
                if ("h264".equals(codec) || "avc".equals(codec)) {
                    result.videoCodec = Options.CODEC_H264;
                    result.applied.add("--video-codec h264");
                } else if ("h265".equals(codec) || "hevc".equals(codec)) {
                    result.videoCodec = Options.CODEC_H265;
                    result.applied.add("--video-codec h265");
                } else {
                    String display = "--video-codec=" + value + " (only h264/h265 are supported)";
                    if (!result.ignored.contains(display)) {
                        result.ignored.add(display);
                    }
                }
                break;
            }
            case "video-encoder": {
                if (TextUtils.isEmpty(value)) {
                    result.error = "Missing value for --video-encoder";
                    return true;
                }
                result.videoEncoder = value;
                result.applied.add("--video-encoder " + value);
                break;
            }
            case "no-audio": {
                result.noAudio = Boolean.TRUE;
                result.applied.add("--no-audio");
                break;
            }
            case "force-adb-forward":
            case "tunnel-forward": {
                result.applied.add("--force-adb-forward (always used by this client)");
                break;
            }
            case "no-control": {
                result.noControl = Boolean.TRUE;
                result.applied.add("--no-control");
                break;
            }
            case "help": {
                result.help = true;
                break;
            }
            case "version": {
                result.version = true;
                break;
            }
            default:
                break;
        }
        return false;
    }

    private static int parseInt(String value, String option, Result result) {
        if (TextUtils.isEmpty(value)) {
            result.error = "Missing value for " + option;
            return -1;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            result.error = "Invalid value for " + option + ": " + value;
            return -1;
        }
    }

    /** Parse bit rates like official scrcpy: plain bits, "2000K" or "8M". */
    private static int parseBitRate(String value, Result result) {
        if (TextUtils.isEmpty(value)) {
            result.error = "Missing value for --video-bit-rate";
            return -1;
        }
        String s = value.trim();
        long multiplier = 1;
        char last = Character.toLowerCase(s.charAt(s.length() - 1));
        if (last == 'k') {
            multiplier = 1000L;
            s = s.substring(0, s.length() - 1);
        } else if (last == 'm') {
            multiplier = 1000000L;
            s = s.substring(0, s.length() - 1);
        }
        try {
            long bits = Long.parseLong(s) * multiplier;
            if (bits <= 0 || bits > Integer.MAX_VALUE) {
                result.error = "Invalid value for --video-bit-rate: " + value;
                return -1;
            }
            return (int) bits;
        } catch (NumberFormatException e) {
            result.error = "Invalid value for --video-bit-rate: " + value;
            return -1;
        }
    }

    /** Whitespace tokenizer with single/double quote support. */
    private static List<String> tokenize(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean single = false;
        boolean dbl = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\'' && !dbl) {
                single = !single;
                continue;
            }
            if (c == '"' && !single) {
                dbl = !dbl;
                continue;
            }
            if (Character.isWhitespace(c) && !single && !dbl) {
                if (current.length() > 0) {
                    out.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            out.add(current.toString());
        }
        return out;
    }

    private static String helpTextCache;

    /** Help text listing every supported scrcpy argument. */
    public static String helpText() {
        if (helpTextCache == null) {
            helpTextCache =
                    "scrcpy CLI arguments supported by this client\n"
                            + "==============================================\n\n"
                            + "Video\n"
                            + "  -m, --max-size <value>        Limit width/height, e.g. 800\n"
                            + "  -b, --video-bit-rate <value>  Bitrate: 8M, 2000K or 8000000\n"
                            + "  --max-fps <value>             Limit framerate, e.g. 30\n"
                            + "  --video-codec <name>          h264 or h265 (hevc)\n"
                            + "  --video-encoder <name>        MediaCodec encoder name\n\n"
                            + "Audio\n"
                            + "  --no-audio                    Disable audio forwarding\n\n"
                            + "Connection / control\n"
                            + "  --force-adb-forward           Always use adb forward (default)\n"
                            + "  -n, --no-control              Read-only mirror (no touch control)\n"
                            + "  -h, --help                    Show this help\n"
                            + "  -v, --version                 Show version\n\n"
                            + "All other official scrcpy options (--record, --window-title,\n"
                            + "--serial, --crop, --camera-*, ...) are accepted but ignored,\n"
                            + "because the server bundled in this fork does not implement them.\n\n"
                            + "Example:\n"
                            + "  -m 1280 -b 4M --max-fps 30 --video-codec h265 --no-audio\n";
        }
        return helpTextCache;
    }
}
