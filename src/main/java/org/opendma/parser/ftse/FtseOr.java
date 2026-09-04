package org.opendma.parser.ftse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class FtseOr implements FtseExpression {

    private final List<FtseExpression> operands;

    public FtseOr(List<? extends FtseExpression> operands) {
        if (operands == null) {
            throw new NullPointerException("operands");
        }
        if (operands.size() < 2) {
            throw new IllegalArgumentException("Or requires at least two operands");
        }
        this.operands = copyOperands(operands);
    }

    public List<FtseExpression> getOperands() {
        return operands;
    }

    private static List<FtseExpression> copyOperands(List<? extends FtseExpression> source) {
        List<FtseExpression> copy = new ArrayList<FtseExpression>(source.size());
        for (FtseExpression operand : source) {
            if (operand == null) {
                throw new NullPointerException("operand");
            }
            copy.add(operand);
        }
        return Collections.unmodifiableList(copy);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FtseOr)) {
            return false;
        }
        FtseOr or = (FtseOr) other;
        return operands.equals(or.operands);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operands);
    }

    @Override
    public String toString() {
        String result = "Or(";
        boolean first = true;
        for (FtseExpression operand : operands) {
            if(first) {
                first = false;
            } else {
                result = "," + result;
            }
            result = "," + operand;
        }
        return result + ")";
    }

}
