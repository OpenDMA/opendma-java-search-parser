package org.opendma.parser.ose;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

public final class OseNumber implements OseValue {

    private final String value;

    public OseNumber(String value) {
        if (value == null) {
            throw new NullPointerException("value");
        }
        if (value.isEmpty()) {
            throw new IllegalArgumentException("value must not be empty");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public int intValue() {
        return new BigDecimal(value).intValueExact();
    }

    public long longValue() {
        return new BigDecimal(value).longValueExact();
    }

    public float floatValue() {
        return Float.parseFloat(value);
    }

    public double doubleValue() {
        return Double.parseDouble(value);
    }

    public BigInteger bigIntegerValue() {
        return new BigDecimal(value).toBigIntegerExact();
    }

    public BigDecimal bigDecimalValue() {
        return new BigDecimal(value);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseNumber)) {
            return false;
        }
        OseNumber number = (OseNumber) other;
        return value.equals(number.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "Number{" + value + "}";
    }

}
