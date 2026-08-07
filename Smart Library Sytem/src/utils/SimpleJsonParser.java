package utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A tiny recursive-descent JSON parser used so the project has zero external
 * dependencies for persistence. Supports objects, arrays, strings, numbers,
 * booleans and null - everything this system needs to save/load.
 */
public class SimpleJsonParser {

    private final String src;
    private int pos;

    public SimpleJsonParser(String src) {
        this.src = src;
        this.pos = 0;
    }

    public static Object parse(String json) {
        SimpleJsonParser p = new SimpleJsonParser(json);
        p.skipWhitespace();
        return p.parseValue();
    }

    private Object parseValue() {
        skipWhitespace();
        if (pos >= src.length()) return null;
        char c = src.charAt(pos);
        if (c == '{') return parseObject();
        if (c == '[') return parseArray();
        if (c == '"') return parseString();
        if (c == 't' || c == 'f') return parseBoolean();
        if (c == 'n') { pos += 4; return null; } // "null"
        return parseNumber();
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++; // consume '{'
        skipWhitespace();
        if (peek() == '}') { pos++; return map; }
        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            pos++; // consume ':'
            Object value = parseValue(); // recursive descent
            map.put(key, value);
            skipWhitespace();
            char c = src.charAt(pos);
            if (c == ',') { pos++; continue; }
            if (c == '}') { pos++; break; }
        }
        return map;
    }

    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        pos++; // consume '['
        skipWhitespace();
        if (peek() == ']') { pos++; return list; }
        while (true) {
            Object value = parseValue(); // recursive descent
            list.add(value);
            skipWhitespace();
            char c = src.charAt(pos);
            if (c == ',') { pos++; continue; }
            if (c == ']') { pos++; break; }
        }
        return list;
    }

    private String parseString() {
        pos++; // consume opening quote
        StringBuilder sb = new StringBuilder();
        while (src.charAt(pos) != '"') {
            char c = src.charAt(pos);
            if (c == '\\') {
                pos++;
                char next = src.charAt(pos);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case 'n': sb.append('\n'); break;
                    default: sb.append(next);
                }
            } else {
                sb.append(c);
            }
            pos++;
        }
        pos++; // consume closing quote
        return sb.toString();
    }

    private Boolean parseBoolean() {
        if (src.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
        pos += 5; // "false"
        return Boolean.FALSE;
    }

    private Double parseNumber() {
        int start = pos;
        while (pos < src.length() && "-+.0123456789eE".indexOf(src.charAt(pos)) >= 0) pos++;
        return Double.parseDouble(src.substring(start, pos));
    }

    private char peek() { return src.charAt(pos); }

    private void skipWhitespace() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
    }
}
