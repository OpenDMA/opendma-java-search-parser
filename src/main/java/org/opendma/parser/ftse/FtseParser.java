package org.opendma.parser.ftse;

import java.util.ArrayList;
import java.util.List;

public final class FtseParser {

    private final String input;

    private int position;

    private FtseParser(String input) {
        if (input == null) {
            throw new NullPointerException("input");
        }
        this.input = input;
    }

    public static FtseExpression parse(String input) throws FtseParseException {
        FtseParser parser = new FtseParser(input);
        FtseExpression expression = parser.parseQuery();
        if (!parser.containsPositiveExpression(expression)) {
            throw parser.error("Expression must contain at least one positive term, phrase, or group");
        }
        return expression;
    }

    private FtseExpression parseQuery() throws FtseParseException {
        skipWhitespace();
        if (isEnd()) {
            throw error("Expected expression");
        }
        FtseExpression expression = parseOrExpression();
        skipWhitespace();
        if (!isEnd()) {
            throw error("Unexpected character '" + currentChar() + "'");
        }
        return expression;
    }

    private FtseExpression parseOrExpression() throws FtseParseException {
        List<FtseExpression> operands = new ArrayList<FtseExpression>();
        operands.add(parseAndExpression());

        while (true) {
            int beforeWhitespace = position;
            if (!skipRequiredWhitespace()) {
                break;
            }
            if (!startsWithOrKeyword()) {
                position = beforeWhitespace;
                break;
            }

            position += 2;
            if (!skipRequiredWhitespace()) {
                throw error("OR operator must be followed by whitespace");
            }
            if (isEnd() || currentChar() == ')') {
                throw error("Expected expression after OR");
            }
            operands.add(parseAndExpression());
        }

        if (operands.size() == 1) {
            return operands.get(0);
        }
        return new FtseOr(operands);
    }

    private FtseExpression parseAndExpression() throws FtseParseException {
        List<FtseExpression> operands = new ArrayList<FtseExpression>();
        operands.add(parseClause());

        while (true) {
            int beforeWhitespace = position;
            if (!skipRequiredWhitespace()) {
                break;
            }

            if (isEnd() || currentChar() == ')') {
                position = beforeWhitespace;
                break;
            }
            if (startsWithOrKeyword()) {
                position = beforeWhitespace;
                break;
            }

            operands.add(parseClause());
        }

        if (operands.size() == 1) {
            return operands.get(0);
        }
        return new FtseAnd(operands);
    }

    private FtseExpression parseClause() throws FtseParseException {
        if (isEnd()) {
            throw error("Expected clause");
        }

        char current = currentChar();
        if (current == '(') {
            return parseGroup();
        }
        if (current == '"') {
            return parsePhrase();
        }
        if (current == '-') {
            return parseExclusion();
        }
        if (current == ')') {
            throw error("Unexpected closing parenthesis");
        }
        return parseTerm();
    }

    private FtseExpression parseGroup() throws FtseParseException {
        position++;
        skipWhitespace();
        if (isEnd() || currentChar() == ')') {
            throw error("Expected expression in group");
        }

        FtseExpression expression = parseOrExpression();
        skipWhitespace();
        if (isEnd() || currentChar() != ')') {
            throw error("Expected closing parenthesis");
        }
        position++;
        return expression;
    }

    private FtseExpression parseExclusion() throws FtseParseException {
        position++;
        if (isEnd()) {
            throw error("Expected term or phrase after exclusion operator");
        }

        char current = currentChar();
        if (current == '"') {
            return new FtseNot(parsePhrase());
        }
        if (current == '(') {
            throw error("Exclusion cannot be applied to a group");
        }
        if (isWhitespace(current)) {
            throw error("Exclusion operator must be followed immediately by a term or phrase");
        }
        if (current == ')') {
            throw error("Expected term or phrase after exclusion operator");
        }
        return new FtseNot(parseTerm());
    }

    private FtseTerm parseTerm() throws FtseParseException {
        StringBuilder value = new StringBuilder();

        while (!isEnd()) {
            char current = currentChar();
            if (isWhitespace(current) || current == '"' || current == '(' || current == ')') {
                break;
            }
            if (current == '\\') {
                value.append(parseEscapeSequence());
            } else {
                value.append(current);
                position++;
            }
        }

        if (value.length() == 0) {
            throw error("Expected term");
        }
        if ("OR".contentEquals(value) && (isEnd() || isWhitespace(currentChar()) || currentChar() == ')')) {
            throw error("OR cannot be used as an unquoted term");
        }
        return new FtseTerm(value.toString());
    }

    private FtsePhrase parsePhrase() throws FtseParseException {
        position++;
        StringBuilder value = new StringBuilder();

        while (!isEnd()) {
            char current = currentChar();
            if (current == '"') {
                position++;
                if (value.length() == 0) {
                    throw error("Phrase must not be empty");
                }
                return new FtsePhrase(value.toString());
            }
            if (current == '\\') {
                value.append(parseEscapeSequence());
            } else {
                value.append(current);
                position++;
            }
        }

        throw error("Unterminated phrase");
    }

    private char parseEscapeSequence() throws FtseParseException {
        int escapePosition = position;
        position++;
        if (isEnd()) {
            throw new FtseParseException("Unterminated escape sequence", escapePosition);
        }

        char escaped = currentChar();
        if (escaped == '"' || escaped == '\\' || escaped == '(' || escaped == ')') {
            position++;
            return escaped;
        }
        throw new FtseParseException("Invalid escape sequence '\\" + escaped + "'", escapePosition);
    }

    private boolean containsPositiveExpression(FtseExpression expression) {
        if (expression instanceof FtseTerm || expression instanceof FtsePhrase) {
            return true;
        }
        if (expression instanceof FtseNot) {
            return false;
        }
        if (expression instanceof FtseAnd) {
            return containsAnyPositive(((FtseAnd) expression).getOperands());
        }
        if (expression instanceof FtseOr) {
            return containsAnyPositive(((FtseOr) expression).getOperands());
        }
        return false;
    }

    private boolean containsAnyPositive(List<FtseExpression> expressions) {
        for (FtseExpression expression : expressions) {
            if (containsPositiveExpression(expression)) {
                return true;
            }
        }
        return false;
    }

    private boolean startsWithOrKeyword() {
        return input.startsWith("OR", position)
                && (position + 2 == input.length()
                || isWhitespace(input.charAt(position + 2))
                || input.charAt(position + 2) == ')');
    }

    private boolean skipRequiredWhitespace() {
        if (isEnd() || !isWhitespace(currentChar())) {
            return false;
        }
        skipWhitespace();
        return true;
    }

    private void skipWhitespace() {
        while (!isEnd() && isWhitespace(currentChar())) {
            position++;
        }
    }

    private boolean isWhitespace(char value) {
        return Character.isWhitespace(value);
    }

    private boolean isEnd() {
        return position >= input.length();
    }

    private char currentChar() {
        return input.charAt(position);
    }

    private FtseParseException error(String message) {
        return new FtseParseException(message, position);
    }

}
