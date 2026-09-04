package org.opendma.parser.ose;

import java.util.Objects;

public final class OseNot implements OseExpression {

    private final OseExpression arg;

    public OseNot(OseExpression arg) {
        if (arg == null) {
            throw new NullPointerException("arg");
        }
        this.arg = arg;
    }

    public OseExpression getArg() {
        return arg;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseNot)) {
            return false;
        }
        OseNot not = (OseNot) other;
        return arg.equals(not.arg);
    }

    @Override
    public int hashCode() {
        return Objects.hash(arg);
    }

    @Override
    public String toString() {
        return "Not{" + arg + "}";
    }

}
