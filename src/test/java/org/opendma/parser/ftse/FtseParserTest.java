package org.opendma.parser.ftse;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class FtseParserTest {
    @Test
    public void parsesSingleTerm() throws Exception {
        assertParses("invoice", term("invoice"));
    }

    @Test
    public void trimsLeadingAndTrailingWhitespace() throws Exception {
        assertParses(" \t invoice \r\n", term("invoice"));
    }

    @Test
    public void parsesSinglePhrase() throws Exception {
        assertParses("\"annual report\"", phrase("annual report"));
    }

    @Test
    public void parsesImplicitConjunction() throws Exception {
        assertParses("invoice contract", and(term("invoice"), term("contract")));
    }

    @Test
    public void parsesDisjunction() throws Exception {
        assertParses("invoice OR receipt", or(term("invoice"), term("receipt")));
    }

    @Test
    public void treatsLowercaseOrAsTerm() throws Exception {
        assertParses("war or peace", and(term("war"), term("or"), term("peace")));
    }

    @Test
    public void treatsAndAsTermBecauseAndOperatorIsNotDefined() throws Exception {
        assertParses("invoice AND contract", and(term("invoice"), term("AND"), term("contract")));
    }

    @Test
    public void parsesExclusionOfTerm() throws Exception {
        assertParses("invoice -draft", and(term("invoice"), not(term("draft"))));
    }

    @Test
    public void parsesExclusionOfPhrase() throws Exception {
        assertParses("invoice -\"internal use\"", and(term("invoice"), not(phrase("internal use"))));
    }

    @Test
    public void parsesGroupedExpression() throws Exception {
        assertParses("(invoice OR receipt) customer",
                and(or(term("invoice"), term("receipt")), term("customer")));
    }

    @Test
    public void parsesNestedGroups() throws Exception {
        assertParses("((invoice OR receipt) customer) archive",
                and(and(or(term("invoice"), term("receipt")), term("customer")), term("archive")));
    }

    @Test
    public void appliesAndPrecedenceBeforeOr() throws Exception {
        assertParses("alpha beta OR gamma -delta",
                or(and(term("alpha"), term("beta")), and(term("gamma"), not(term("delta")))));
    }

    @Test
    public void groupedOrHasHigherPrecedenceThanFollowingAnd() throws Exception {
        assertParses("(alpha OR beta) gamma",
                and(or(term("alpha"), term("beta")), term("gamma")));
    }

    @Test
    public void parsesSpecificationAstExample() throws Exception {
        assertParses("(\"annual report\" OR forecast) budget -draft",
                and(or(phrase("annual report"), term("forecast")), term("budget"), not(term("draft"))));
    }

    @Test
    public void parsesSpecificationTableExample() throws Exception {
        assertParses("(\"annual report\" OR forecast) 2025 -draft",
                and(or(phrase("annual report"), term("forecast")), term("2025"), not(term("draft"))));
    }

    @Test
    public void keepsMinusInsideTerms() throws Exception {
        assertParses("ISO-9001 state-of-the-art",
                and(term("ISO-9001"), term("state-of-the-art")));
    }

    @Test
    public void colonAndNativeSyntaxCharactersAreOrdinaryTermCharacters() throws Exception {
        assertParses("title:invoice alpha* beta~ amount>100",
                and(term("title:invoice"), term("alpha*"), term("beta~"), term("amount>100")));
    }

    @Test
    public void unescapesDefinedSequencesInTerms() throws Exception {
        assertParses("a\\\"b c\\\\d e\\(f\\)",
                and(term("a\"b"), term("c\\d"), term("e(f)")));
    }

    @Test
    public void unescapesDefinedSequencesInPhrases() throws Exception {
        assertParses("\"a \\\"quoted\\\" \\\\ path \\(x\\)\"",
                phrase("a \"quoted\" \\ path (x)"));
    }

    @Test
    public void preservesWhitespaceInsidePhrases() throws Exception {
        assertParses("\"annual   report\n2025\"", phrase("annual   report\n2025"));
    }

    @Test
    public void requiresWhitespaceAroundOrOperator() throws Exception {
        assertParses("invoice ORreceipt", and(term("invoice"), term("ORreceipt")));
        assertParses("invoiceOR receipt", and(term("invoiceOR"), term("receipt")));
    }

    @Test
    public void rejectsEmptyInput() {
        assertInvalid("");
        assertInvalid(" \t\r\n ");
    }

    @Test
    public void rejectsUnfinishedPhrase() {
        assertInvalid("\"unfinished phrase");
    }

    @Test
    public void rejectsUnclosedGroup() {
        assertInvalid("(invoice OR receipt");
    }

    @Test
    public void rejectsEmptyGroup() {
        assertInvalid("()");
        assertInvalid("( \t )");
    }

    @Test
    public void rejectsDanglingOr() {
        assertInvalid("invoice OR");
    }

    @Test
    public void rejectsLeadingOrOperator() {
        assertInvalid("OR invoice");
    }

    @Test
    public void rejectsUppercaseOrAsBareTerm() {
        assertInvalid("OR");
        assertParsesSuccessfully("\"OR\"");
    }

    @Test
    public void rejectsEmptyPhrase() {
        assertInvalid("\"\"");
    }

    @Test
    public void rejectsExclusionOnlyExpressions() {
        assertInvalid("-draft");
        assertInvalid("-draft -obsolete");
    }

    @Test
    public void rejectsInvalidEscapeSequences() {
        assertInvalid("invo\\xe");
        assertInvalid("abc\\");
        assertInvalid("\"abc\\n\"");
    }

    @Test
    public void rejectsUnescapedReservedCharactersInTerms() {
        assertInvalid("invoice(receipt)");
        assertInvalid("invoice\"receipt\"");
        assertInvalid("invoice\\receipt");
    }

    @Test
    public void rejectsExclusionOfGroup() {
        assertInvalid("invoice -(draft OR obsolete)");
    }

    @Test
    public void reportsErrorPosition() {
        try {
            FtseParser.parse("invoice OR");
            fail("Expected parse exception");
        } catch (FtseParseException exception) {
            assertTrue(exception.getPosition() >= "invoice OR".length() - 2);
        }
    }

    private static void assertParses(String input, FtseExpression expected) throws FtseParseException {
        assertEquals(expected, FtseParser.parse(input));
    }

    private static void assertParsesSuccessfully(String input) {
        try {
            FtseParser.parse(input);
        } catch (FtseParseException exception) {
            fail("Expected valid expression, got: " + exception.getMessage());
        }
    }

    private static void assertInvalid(String input) {
        try {
            FtseParser.parse(input);
            fail("Expected invalid expression: " + input);
        } catch (FtseParseException expected) {
            // Expected.
        }
    }

    private static FtseTerm term(String value) {
        return new FtseTerm(value);
    }

    private static FtsePhrase phrase(String value) {
        return new FtsePhrase(value);
    }

    private static FtseNot not(FtseExpression expression) {
        return new FtseNot(expression);
    }

    private static FtseAnd and(FtseExpression first, FtseExpression second, FtseExpression... rest) {
        return new FtseAnd(expressions(first, second, rest));
    }

    private static FtseOr or(FtseExpression first, FtseExpression second, FtseExpression... rest) {
        return new FtseOr(expressions(first, second, rest));
    }

    private static List<FtseExpression> expressions(FtseExpression first, FtseExpression second, FtseExpression... rest) {
        FtseExpression[] expressions = new FtseExpression[rest.length + 2];
        expressions[0] = first;
        expressions[1] = second;
        System.arraycopy(rest, 0, expressions, 2, rest.length);
        return Arrays.asList(expressions);
    }
}
