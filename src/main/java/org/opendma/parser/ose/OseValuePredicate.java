package org.opendma.parser.ose;

import java.util.Objects;

public final class OseValuePredicate implements OseExpression {

    private final String op;

    private final String property;

    private final OseValue value;

    public OseValuePredicate(String op, String property, OseValue value) {
        if (op == null) {
            throw new NullPointerException("op");
        }
        if (property == null) {
            throw new NullPointerException("property");
        }
        if (value == null) {
            throw new NullPointerException("value");
        }
        this.op = op;
        this.property = property;
        this.value = value;
    }

    public String getOp() {
        return op;
    }

    public String getProperty() {
        return property;
    }

    public OseValue getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseValuePredicate)) {
            return false;
        }
        OseValuePredicate predicate = (OseValuePredicate) other;
        return op.equals(predicate.op)
                && property.equals(predicate.property)
                && value.equals(predicate.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(op, property, value);
    }

    @Override
    public String toString() {
        return "ValuePredicate{op=\"" + op + "\", property=\"" + property + "\", value=" + value + "}";
    }

}
