package io.sensible.studio.workflow.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.osgi.service.component.annotations.Component;

import com.adobe.granite.workflow.model.WorkflowModel;
import com.adobe.granite.workflow.model.WorkflowModelSerializer;

/**
 * A model as JSON and back: its title, steps, lines and variables. For taking a model from one
 * installation to another, or keeping it beside the code that needs it. What comes back is not stored:
 * {@code WorkflowSession.deployModel} makes it run.
 */
@Component(service = WorkflowModelSerializer.class, property = {WorkflowModelSerializer.TYPE + "=json",
        WorkflowModelSerializer.MIME_TYPE + "=application/json"})
public class JsonModelSerializer implements WorkflowModelSerializer {

    @Override
    public String getType() {
        return "json";
    }

    @Override
    public String getMimeType() {
        return "application/json";
    }

    @Override
    public String serialize(WorkflowModel model) {
        if (model instanceof RuntimeModel) {
            return Json.write(((RuntimeModel) model).toJson());
        }
        throw new IllegalArgumentException("Not a model of this engine");
    }

    @Override
    @SuppressWarnings("unchecked")
    public WorkflowModel deserialize(String modelDefinition) {
        Object parsed = new Reader(modelDefinition).value();
        if (!(parsed instanceof Map)) {
            throw new IllegalArgumentException("A model is a JSON object");
        }
        Map<String, Object> j = (Map<String, Object>) parsed;
        String id = String.valueOf(j.get("id"));
        if (!id.startsWith(ModelStore.RUNTIME + "/")) {
            throw new IllegalArgumentException("Not a model id: " + id);
        }
        RuntimeModel m = new RuntimeModel(id);
        m.title = (String) j.get("title");
        m.description = (String) j.get("description");
        if (j.get("version") != null) {
            m.version = String.valueOf(j.get("version"));
        }
        for (Map<String, Object> n : list(j.get("nodes"))) {
            RuntimeModel.Node node = new RuntimeModel.Node(String.valueOf(n.get("id")), String.valueOf(n.get("type")), (String) n.get("title"),
                    (String) n.get("description"), new Meta(map(n.get("metaData"))));
            m.nodes.put(node.id, node);
        }
        for (Map<String, Object> t : list(j.get("transitions"))) {
            RuntimeModel.Node from = m.nodes.get(String.valueOf(t.get("from")));
            RuntimeModel.Node to = m.nodes.get(String.valueOf(t.get("to")));
            if (from == null || to == null) {
                throw new IllegalArgumentException("A transition names a step that is not there: " + t.get("from") + " -> " + t.get("to"));
            }
            m.connect(from, to, (String) t.get("rule"), map(t.get("metaData")));
        }
        for (Map<String, Object> v : list(j.get("variables"))) {
            RuntimeModel.Variable var = new RuntimeModel.Variable(String.valueOf(v.get("name")), String.valueOf(v.get("type")));
            var.subType = (String) v.get("subType");
            var.description = (String) v.get("description");
            var.defaultValue = v.get("defaultValue");
            for (Map.Entry<String, Object> e : map(v.get("additionalProperties")).entrySet()) {
                var.additional.put(e.getKey(), String.valueOf(e.getValue()));
            }
            m.variables.put(var.name, var);
        }
        m.built = true;
        return m;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Object o) {
        return o instanceof List ? (List<Map<String, Object>>) o : new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : new LinkedHashMap<>();
    }

    /** JSON, read: objects as maps, arrays as lists, whole numbers as Long. */
    static final class Reader {
        private final String s;
        private int i;

        Reader(String s) {
            this.s = s == null ? "" : s;
        }

        Object value() {
            skip();
            if (i >= s.length()) {
                throw new IllegalArgumentException("The JSON ends too soon");
            }
            char c = s.charAt(i);
            if (c == '{') {
                i++;
                Map<String, Object> out = new LinkedHashMap<>();
                skip();
                if (peek('}')) {
                    return out;
                }
                do {
                    skip();
                    String key = string();
                    skip();
                    expect(':');
                    out.put(key, value());
                    skip();
                } while (peek(','));
                expect('}');
                return out;
            }
            if (c == '[') {
                i++;
                List<Object> out = new ArrayList<>();
                skip();
                if (peek(']')) {
                    return out;
                }
                do {
                    out.add(value());
                    skip();
                } while (peek(','));
                expect(']');
                return out;
            }
            if (c == '"') {
                return string();
            }
            if (s.startsWith("true", i)) {
                i += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", i)) {
                i += 5;
                return Boolean.FALSE;
            }
            if (s.startsWith("null", i)) {
                i += 4;
                return null;
            }
            int from = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            if (from == i) {
                throw new IllegalArgumentException("Not JSON at " + i);
            }
            String n = s.substring(from, i);
            return n.contains(".") || n.contains("e") || n.contains("E") ? (Object) Double.valueOf(n) : (Object) Long.valueOf(n);
        }

        private String string() {
            expect('"');
            StringBuilder out = new StringBuilder();
            while (i < s.length() && s.charAt(i) != '"') {
                char c = s.charAt(i++);
                if (c == '\\' && i < s.length()) {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n':
                            out.append('\n');
                            break;
                        case 't':
                            out.append('\t');
                            break;
                        case 'r':
                            out.append('\r');
                            break;
                        case 'b':
                            out.append('\b');
                            break;
                        case 'f':
                            out.append('\f');
                            break;
                        case 'u':
                            out.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                            break;
                        default:
                            out.append(e);
                    }
                } else {
                    out.append(c);
                }
            }
            expect('"');
            return out.toString();
        }

        private void skip() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }

        private boolean peek(char c) {
            if (i < s.length() && s.charAt(i) == c) {
                i++;
                return true;
            }
            return false;
        }

        private void expect(char c) {
            if (!peek(c)) {
                throw new IllegalArgumentException("Expected " + c + " at " + i);
            }
        }
    }
}
