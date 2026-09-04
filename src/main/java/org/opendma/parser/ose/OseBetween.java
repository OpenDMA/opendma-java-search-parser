package org.opendma.parser.ose;

import java.util.Objects;

public final class OseBetween implements OseExpression {

    private final String property;

    private final OseValue lower;

    private final OseValue upper;

    public OseBetween(String property, OseValue lower, OseValue upper) {
        if (property == null) {
            throw new NullPointerException("property");
        }
        if (lower == null) {
            throw new NullPointerException("lower");
        }
        if (upper == null) {
            throw new NullPointerException("upper");
        }
        this.property = property;
        this.lower = lower;
        this.upper = upper;
    }

    public String getProperty() {
        return property;
    }

    public OseValue getLower() {
        return lower;
    }

    public OseValue getUpper() {
        return upper;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseBetween)) {
            return false;
        }
        OseBetween between = (OseBetween) other;
        return property.equals(between.property)
                && lower.equals(between.lower)
                && upper.equals(between.upper);
    }

    @Override
    public int hashCode() {
        return Objects.hash(property, lower, upper);
    }

    @Override
    public String toString() {
        return "Between{property=\"" + property + "\", lower=" + lower + ", upper=" + upper + "}";
    }

}
