package org.opendma.parser.ose;

import java.util.Objects;

public final class OseString implements OseValue {

    private final String value;

    public OseString(String value) {
        if (value == null) {
            throw new NullPointerException("value");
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
        if (!(other instanceof OseString)) {
            return false;
        }
        OseString string = (OseString) other;
        return value.equals(string.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "String{\"" + value + "\"}";
    }

}
