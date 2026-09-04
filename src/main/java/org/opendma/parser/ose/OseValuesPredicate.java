package org.opendma.parser.ose;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OseValuesPredicate implements OseExpression {

    private final String op;

    private final String property;

    private final List<OseValue> values;

    public OseValuesPredicate(String op, String property, List<? extends OseValue> values) {
        if (op == null) {
            throw new NullPointerException("op");
        }
        if (property == null) {
            throw new NullPointerException("property");
        }
        if (values == null) {
            throw new NullPointerException("values");
        }
        if (values.isEmpty()) {
            throw new IllegalArgumentException("values must not be empty");
        }
        this.op = op;
        this.property = property;
        this.values = copyValues(values);
    }

    public String getOp() {
        return op;
    }

    public String getProperty() {
        return property;
    }

    public List<OseValue> getValues() {
        return values;
    }

    private static List<OseValue> copyValues(List<? extends OseValue> source) {
        List<OseValue> copy = new ArrayList<OseValue>(source.size());
        for (OseValue value : source) {
            if (value == null) {
                throw new NullPointerException("value");
            }
            copy.add(value);
        }
        return Collections.unmodifiableList(copy);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseValuesPredicate)) {
            return false;
        }
        OseValuesPredicate predicate = (OseValuesPredicate) other;
        return op.equals(predicate.op)
                && property.equals(predicate.property)
                && values.equals(predicate.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(op, property, values);
    }

    @Override
    public String toString() {
        return "ValuesPredicate{op=\"" + op + "\", property=\"" + property + "\", values=" + values + "}";
    }

}
