package org.opendma.parser.ose;

import java.util.Objects;

public final class OsePropertyPredicate implements OseExpression {

    private final String op;

    private final String property;

    public OsePropertyPredicate(String op, String property) {
        if (op == null) {
            throw new NullPointerException("op");
        }
        if (property == null) {
            throw new NullPointerException("property");
        }
        this.op = op;
        this.property = property;
    }

    public String getOp() {
        return op;
    }

    public String getProperty() {
        return property;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OsePropertyPredicate)) {
            return false;
        }
        OsePropertyPredicate predicate = (OsePropertyPredicate) other;
        return op.equals(predicate.op) && property.equals(predicate.property);
    }

    @Override
    public int hashCode() {
        return Objects.hash(op, property);
    }

    @Override
    public String toString() {
        return "PropertyPredicate{op=\"" + op + "\", property=\"" + property + "\"}";
    }

}
