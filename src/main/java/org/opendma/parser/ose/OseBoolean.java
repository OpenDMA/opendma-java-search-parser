package org.opendma.parser.ose;

public final class OseBoolean implements OseValue {

    public static final OseBoolean TRUE = new OseBoolean(true);

    public static final OseBoolean FALSE = new OseBoolean(false);

    private final boolean value;

    private OseBoolean(boolean value) {
        this.value = value;
    }

    public static OseBoolean valueOf(boolean value) {
        return value ? TRUE : FALSE;
    }

    public boolean getValue() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof OseBoolean && value == ((OseBoolean) other).value;
    }

    @Override
    public int hashCode() {
        return Boolean.valueOf(value).hashCode();
    }

    @Override
    public String toString() {
        return "Boolean{" + value + "}";
    }

}
