package org.opendma.parser.ftse;

import java.util.Objects;

public final class FtsePhrase implements FtseExpression {

    private final String value;

    public FtsePhrase(String value) {
        if (value == null) {
            throw new NullPointerException("value");
        }
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Phrase value must not be empty");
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
        if (!(other instanceof FtsePhrase)) {
            return false;
        }
        FtsePhrase phrase = (FtsePhrase) other;
        return value.equals(phrase.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return "Phrase(\"" + value + "\")";
    }

}
