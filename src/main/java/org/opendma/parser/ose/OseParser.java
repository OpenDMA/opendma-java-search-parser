package org.opendma.parser.ose;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.opendma.parser.ftse.FtseExpression;
import org.opendma.parser.ftse.FtseParseException;
import org.opendma.parser.ftse.FtseParser;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

public final class OseParser {

    private static final JsonFactory JSON_FACTORY = new JsonFactory();

    private static final Object JSON_NULL = new Object();

    private OseParser() {
    }

    public static OseQuery parse(String input) throws OseParseException {
        if (input == null) {
            throw new NullPointerException("input");
        }

        try {
            JsonParser parser = JSON_FACTORY.createParser(input);
            Object value = readJsonValue(parser);
            if (parser.nextToken() != null) {
                throw error(parser, "Unexpected trailing JSON content");
            }
            if (!(value instanceof JsonObjectValue)) {
                throw new OseParseException("OSE query must be a JSON object");
            }
            return parseQuery((JsonObjectValue) value);
        } catch (OseParseException exception) {
            throw exception;
        } catch (IOException exception) {
            throw new OseParseException("Invalid JSON: " + exception.getMessage(), exception);
        }
    }

    private static OseQuery parseQuery(JsonObjectValue object) throws OseParseException {
        requireOnlyMembers(object, "query", "class", "scope", "filter", "fulltext");

        String className = getRequiredString(object, "query", "class");
        validateQualifiedName(className, "query.class");

        OseScope scope = null;
        if (object.contains("scope")) {
            scope = parseScope(getRequiredObject(object, "query", "scope"));
        }

        OseExpression filter = null;
        if (object.contains("filter")) {
            filter = parseFilter(getRequiredObject(object, "query", "filter"));
        }

        FtseExpression fulltext = null;
        if (object.contains("fulltext")) {
            String fulltextExpression = getRequiredString(object, "query", "fulltext");
            try {
                fulltext = FtseParser.parse(fulltextExpression);
            } catch (FtseParseException exception) {
                throw new OseParseException("Invalid fulltext expression: " + exception.getMessage(), exception);
            }
        }

        return new OseQuery(className, scope, filter, fulltext);
    }

    private static OseScope parseScope(JsonObjectValue object) throws OseParseException {
        requireOnlyMembers(object, "scope", "id", "recursive");
        String id = getRequiredString(object, "scope", "id");
        boolean recursive = false;
        if (object.contains("recursive")) {
            recursive = getRequiredBoolean(object, "scope", "recursive");
        }
        return new OseScope(id, recursive);
    }

    private static OseExpression parseFilter(JsonObjectValue object) throws OseParseException {
        String op = getRequiredString(object, "filter", "op");

        if ("and".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "args");
            return new OseAnd(parseExpressionArray(getRequiredArray(object, "filter", "args"), "filter.args", 2));
        }
        if ("or".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "args");
            return new OseOr(parseExpressionArray(getRequiredArray(object, "filter", "args"), "filter.args", 2));
        }
        if ("not".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "arg");
            return new OseNot(parseFilter(getRequiredObject(object, "filter", "arg")));
        }
        if (isValuePredicate(op)) {
            requireOnlyMembers(object, "filter", "op", "property", "value");
            return new OseValuePredicate(op, getRequiredProperty(object, "filter"), getRequiredOseValue(object, "filter", "value"));
        }
        if ("between".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "property", "lower", "upper");
            return new OseBetween(getRequiredProperty(object, "filter"),
                    getRequiredOseValue(object, "filter", "lower"),
                    getRequiredOseValue(object, "filter", "upper"));
        }
        if ("in".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "property", "values");
            return new OseValuesPredicate(op, getRequiredProperty(object, "filter"),
                    parseValueArray(getRequiredArray(object, "filter", "values"), "filter.values"));
        }
        if ("isNull".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "property");
            return new OsePropertyPredicate(op, getRequiredProperty(object, "filter"));
        }
        if ("hasValue".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "property", "value");
            return new OseValuePredicate(op, getRequiredProperty(object, "filter"), getRequiredOseValue(object, "filter", "value"));
        }
        if ("hasAny".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "property", "values");
            return new OseValuesPredicate(op, getRequiredProperty(object, "filter"),
                    parseValueArray(getRequiredArray(object, "filter", "values"), "filter.values"));
        }
        if ("isEmpty".equals(op)) {
            requireOnlyMembers(object, "filter", "op", "property");
            return new OsePropertyPredicate(op, getRequiredProperty(object, "filter"));
        }

        throw new OseParseException("Unknown filter operation: " + op);
    }

    private static boolean isValuePredicate(String op) {
        return "eq".equals(op) || "lt".equals(op) || "le".equals(op)
                || "gt".equals(op) || "ge".equals(op);
    }

    private static List<OseExpression> parseExpressionArray(JsonArrayValue array, String path, int minimumSize)
            throws OseParseException {
        if (array.values.size() < minimumSize) {
            throw new OseParseException(path + " must contain at least " + minimumSize + " filter expressions");
        }

        List<OseExpression> expressions = new ArrayList<OseExpression>(array.values.size());
        for (int i = 0; i < array.values.size(); i++) {
            Object value = array.values.get(i);
            if (!(value instanceof JsonObjectValue)) {
                throw new OseParseException(path + "[" + i + "] must be a filter expression object");
            }
            expressions.add(parseFilter((JsonObjectValue) value));
        }
        return expressions;
    }

    private static List<OseValue> parseValueArray(JsonArrayValue array, String path) throws OseParseException {
        if (array.values.isEmpty()) {
            throw new OseParseException(path + " must not be empty");
        }

        List<OseValue> values = new ArrayList<OseValue>(array.values.size());
        for (int i = 0; i < array.values.size(); i++) {
            values.add(toOseValue(array.values.get(i), path + "[" + i + "]"));
        }
        return values;
    }

    private static OseValue getRequiredOseValue(JsonObjectValue object, String objectName, String member)
            throws OseParseException {
        if (!object.contains(member)) {
            throw new OseParseException(objectName + "." + member + " is required");
        }
        return toOseValue(object.get(member), objectName + "." + member);
    }

    private static OseValue toOseValue(Object value, String path) throws OseParseException {
        if (value instanceof String) {
            return new OseString((String) value);
        }
        if (value instanceof Boolean) {
            return OseBoolean.valueOf(((Boolean) value).booleanValue());
        }
        if (value instanceof JsonNumberValue) {
            return new OseNumber(((JsonNumberValue) value).value);
        }
        if (value == JSON_NULL) {
            throw new OseParseException(path + " must not be null");
        }
        throw new OseParseException(path + " must be a JSON string, number, or boolean");
    }

    private static String getRequiredProperty(JsonObjectValue object, String objectName) throws OseParseException {
        String property = getRequiredString(object, objectName, "property");
        validateQualifiedName(property, objectName + ".property");
        return property;
    }

    private static String getRequiredString(JsonObjectValue object, String objectName, String member)
            throws OseParseException {
        if (!object.contains(member)) {
            throw new OseParseException(objectName + "." + member + " is required");
        }
        Object value = object.get(member);
        if (!(value instanceof String)) {
            throw new OseParseException(objectName + "." + member + " must be a string");
        }
        String string = (String) value;
        if (string.isEmpty()) {
            throw new OseParseException(objectName + "." + member + " must not be empty");
        }
        return string;
    }

    private static boolean getRequiredBoolean(JsonObjectValue object, String objectName, String member)
            throws OseParseException {
        if (!object.contains(member)) {
            throw new OseParseException(objectName + "." + member + " is required");
        }
        Object value = object.get(member);
        if (!(value instanceof Boolean)) {
            throw new OseParseException(objectName + "." + member + " must be a boolean");
        }
        return ((Boolean) value).booleanValue();
    }

    private static JsonObjectValue getRequiredObject(JsonObjectValue object, String objectName, String member)
            throws OseParseException {
        if (!object.contains(member)) {
            throw new OseParseException(objectName + "." + member + " is required");
        }
        Object value = object.get(member);
        if (!(value instanceof JsonObjectValue)) {
            throw new OseParseException(objectName + "." + member + " must be an object");
        }
        return (JsonObjectValue) value;
    }

    private static JsonArrayValue getRequiredArray(JsonObjectValue object, String objectName, String member)
            throws OseParseException {
        if (!object.contains(member)) {
            throw new OseParseException(objectName + "." + member + " is required");
        }
        Object value = object.get(member);
        if (!(value instanceof JsonArrayValue)) {
            throw new OseParseException(objectName + "." + member + " must be an array");
        }
        return (JsonArrayValue) value;
    }

    private static void requireOnlyMembers(JsonObjectValue object, String objectName, String... validMembers)
            throws OseParseException {
        Set<String> valid = new HashSet<String>(Arrays.asList(validMembers));
        for (String member : object.values.keySet()) {
            if (!valid.contains(member)) {
                throw new OseParseException(objectName + " contains invalid member: " + member);
            }
        }
    }

    private static void validateQualifiedName(String value, String path) throws OseParseException {
        if (value.indexOf(':') <= 0 || value.endsWith(":") || value.indexOf("::") >= 0) {
            throw new OseParseException(path + " must be a qualified name");
        }
    }

    private static Object readJsonValue(JsonParser parser) throws IOException, OseParseException {
        JsonToken token = parser.nextToken();
        if (token == null) {
            throw new OseParseException("Expected JSON value");
        }
        return readJsonValue(parser, token);
    }

    private static Object readJsonValue(JsonParser parser, JsonToken token) throws IOException, OseParseException {
        if (token == JsonToken.START_OBJECT) {
            Map<String, Object> values = new LinkedHashMap<String, Object>();
            while (parser.nextToken() != JsonToken.END_OBJECT) {
                if (parser.currentToken() != JsonToken.FIELD_NAME) {
                    throw error(parser, "Expected JSON object member name");
                }
                String name = parser.currentName();
                if (values.containsKey(name)) {
                    throw error(parser, "Duplicate JSON object member: " + name);
                }
                JsonToken valueToken = parser.nextToken();
                if (valueToken == null) {
                    throw error(parser, "Expected JSON value for member: " + name);
                }
                values.put(name, readJsonValue(parser, valueToken));
            }
            return new JsonObjectValue(values);
        }
        if (token == JsonToken.START_ARRAY) {
            List<Object> values = new ArrayList<Object>();
            while (parser.nextToken() != JsonToken.END_ARRAY) {
                if (parser.currentToken() == null) {
                    throw error(parser, "Expected JSON array value");
                }
                values.add(readJsonValue(parser, parser.currentToken()));
            }
            return new JsonArrayValue(values);
        }
        if (token == JsonToken.VALUE_STRING) {
            return parser.getText();
        }
        if (token == JsonToken.VALUE_NUMBER_INT || token == JsonToken.VALUE_NUMBER_FLOAT) {
            return new JsonNumberValue(parser.getText());
        }
        if (token == JsonToken.VALUE_TRUE) {
            return Boolean.TRUE;
        }
        if (token == JsonToken.VALUE_FALSE) {
            return Boolean.FALSE;
        }
        if (token == JsonToken.VALUE_NULL) {
            return JSON_NULL;
        }
        throw error(parser, "Unexpected JSON token: " + token);
    }

    private static OseParseException error(JsonParser parser, String message) {
        return new OseParseException(message + " at " + parser.currentLocation());
    }

    private static final class JsonObjectValue {

        private final Map<String, Object> values;

        private JsonObjectValue(Map<String, Object> values) {
            this.values = Collections.unmodifiableMap(values);
        }

        private boolean contains(String member) {
            return values.containsKey(member);
        }

        private Object get(String member) {
            return values.get(member);
        }

    }

    private static final class JsonArrayValue {

        private final List<Object> values;

        private JsonArrayValue(List<Object> values) {
            this.values = Collections.unmodifiableList(values);
        }

    }

    private static final class JsonNumberValue {

        private final String value;

        private JsonNumberValue(String value) {
            this.value = value;
        }

    }

}
