package org.opendma.parser.ftse;

import java.util.Objects;

public final class FtseNot implements FtseExpression {

    private final FtseExpression operand;

    public FtseNot(FtseExpression operand) {
        if (operand == null) {
            throw new NullPointerException("operand");
        }
        this.operand = operand;
    }

    public FtseExpression getOperand() {
        return operand;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FtseNot)) {
            return false;
        }
        FtseNot not = (FtseNot) other;
        return operand.equals(not.operand);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operand);
    }

    @Override
    public String toString() {
        return "Not(" + operand + ")";
    }

}
