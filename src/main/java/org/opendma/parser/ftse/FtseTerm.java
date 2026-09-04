package org.opendma.parser.ftse;

import java.util.Objects;

public final class FtseTerm implements FtseExpression {

    private final String value;

    public FtseTerm(String value) {
        if (value == null) {
            throw new NullPointerException("value");
        }
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Term value must not be empty");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FtseTerm)) {
            return false;
        }
        FtseTerm term = (FtseTerm) other;
        return value.equals(term.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "Term(\"" + value + "\")";
    }

}
