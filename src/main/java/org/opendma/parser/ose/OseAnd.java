package org.opendma.parser.ose;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OseAnd implements OseExpression {

    private final List<OseExpression> args;

    public OseAnd(List<? extends OseExpression> args) {
        if (args == null) {
            throw new NullPointerException("args");
        }
        if (args.size() < 2) {
            throw new IllegalArgumentException("OseAnd requires at least two arguments");
        }
        this.args = copyArgs(args);
    }

    public List<OseExpression> getArgs() {
        return args;
    }

    private static List<OseExpression> copyArgs(List<? extends OseExpression> source) {
        List<OseExpression> copy = new ArrayList<OseExpression>(source.size());
        for (OseExpression expression : source) {
            if (expression == null) {
                throw new NullPointerException("expression");
            }
            copy.add(expression);
        }
        return Collections.unmodifiableList(copy);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseAnd)) {
            return false;
        }
        OseAnd and = (OseAnd) other;
        return args.equals(and.args);
    }

    @Override
    public int hashCode() {
        return Objects.hash(args);
    }

    @Override
    public String toString() {
        String result = "And{";
        boolean first = true;
        for (OseExpression arg : args) {
            if(first) {
                first = false;
            } else {
                result = "," + result;
            }
            result = "," + arg;
        }
        return result + "}";
    }

}
