package org.opendma.parser.ose;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.util.Arrays;

import org.junit.Test;
import org.opendma.parser.ftse.FtseAnd;
import org.opendma.parser.ftse.FtseExpression;
import org.opendma.parser.ftse.FtseTerm;

public class OseParserTest {

    @Test
    public void parsesClassOnlyQuery() throws Exception {
        assertParses("{\"class\":\"opendma:Document\"}",
                new OseQuery("opendma:Document", null, null, null));
    }

    @Test
    public void parsesScopeWithDefaultRecursiveFalse() throws Exception {
        assertParses("{\"class\":\"opendma:Document\",\"scope\":{\"id\":\"4711\"}}",
                new OseQuery("opendma:Document", new OseScope("4711", false), null, null));
    }

    @Test
    public void parsesScopeWithRecursiveTrue() throws Exception {
        assertParses("{\"class\":\"opendma:Document\",\"scope\":{\"id\":\"4711\",\"recursive\":true}}",
                new OseQuery("opendma:Document", new OseScope("4711", true), null, null));
    }

    @Test
    public void parsesSpecificationQueryExample() throws Exception {
        String json = "{"
                + "\"class\":\"acme:Invoice\","
                + "\"scope\":{\"id\":\"4711\",\"recursive\":true},"
                + "\"filter\":{\"op\":\"and\",\"args\":["
                + "{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"approved\"},"
                + "{\"op\":\"gt\",\"property\":\"acme:Amount\",\"value\":1000}"
                + "]},"
                + "\"fulltext\":\"contract renewal\""
                + "}";

        assertParses(json, new OseQuery("acme:Invoice",
                new OseScope("4711", true),
                new OseAnd(Arrays.asList(
                        new OseValuePredicate("eq", "acme:Status", string("approved")),
                        new OseValuePredicate("gt", "acme:Amount", number("1000")))),
                ftseAnd("contract", "renewal")));
    }

    @Test
    public void parsesAllSingleValuePredicates() throws Exception {
        assertFilter("{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"approved\"}",
                new OseValuePredicate("eq", "acme:Status", string("approved")));
        assertFilter("{\"op\":\"lt\",\"property\":\"acme:Priority\",\"value\":5}",
                new OseValuePredicate("lt", "acme:Priority", number("5")));
        assertFilter("{\"op\":\"le\",\"property\":\"acme:Priority\",\"value\":5}",
                new OseValuePredicate("le", "acme:Priority", number("5")));
        assertFilter("{\"op\":\"gt\",\"property\":\"acme:Priority\",\"value\":5}",
                new OseValuePredicate("gt", "acme:Priority", number("5")));
        assertFilter("{\"op\":\"ge\",\"property\":\"acme:Priority\",\"value\":5}",
                new OseValuePredicate("ge", "acme:Priority", number("5")));
    }

    @Test
    public void parsesBetweenPredicate() throws Exception {
        assertFilter("{\"op\":\"between\",\"property\":\"acme:InvoiceDate\","
                + "\"lower\":\"2026-01-01T00:00:00Z\",\"upper\":\"2026-12-31T23:59:59Z\"}",
                new OseBetween("acme:InvoiceDate",
                        string("2026-01-01T00:00:00Z"),
                        string("2026-12-31T23:59:59Z")));
    }

    @Test
    public void parsesInPredicate() throws Exception {
        assertFilter("{\"op\":\"in\",\"property\":\"acme:Status\",\"values\":[\"approved\",\"released\"]}",
                new OseValuesPredicate("in", "acme:Status", Arrays.asList(string("approved"), string("released"))));
    }

    @Test
    public void parsesIsNullPredicate() throws Exception {
        assertFilter("{\"op\":\"isNull\",\"property\":\"acme:DueDate\"}",
                new OsePropertyPredicate("isNull", "acme:DueDate"));
    }

    @Test
    public void parsesMultiValuePredicates() throws Exception {
        assertFilter("{\"op\":\"hasValue\",\"property\":\"acme:Tags\",\"value\":\"important\"}",
                new OseValuePredicate("hasValue", "acme:Tags", string("important")));
        assertFilter("{\"op\":\"hasAny\",\"property\":\"acme:Tags\",\"values\":[\"important\",\"legal\",\"finance\"]}",
                new OseValuesPredicate("hasAny", "acme:Tags",
                        Arrays.asList(string("important"), string("legal"), string("finance"))));
        assertFilter("{\"op\":\"isEmpty\",\"property\":\"acme:Tags\"}",
                new OsePropertyPredicate("isEmpty", "acme:Tags"));
    }

    @Test
    public void parsesBooleanFilterExpressions() throws Exception {
        OseExpression approved = new OseValuePredicate("eq", "acme:Status", string("approved"));
        OseExpression released = new OseValuePredicate("eq", "acme:Status", string("released"));
        OseExpression draft = new OseValuePredicate("eq", "acme:Status", string("draft"));

        assertFilter("{\"op\":\"or\",\"args\":["
                + "{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"approved\"},"
                + "{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"released\"}"
                + "]}",
                new OseOr(Arrays.asList(approved, released)));

        assertFilter("{\"op\":\"not\",\"arg\":{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"draft\"}}",
                new OseNot(draft));
    }

    @Test
    public void parsesValuesWithGenericNumberRepresentation() throws Exception {
        OseNumber number = number("1.25e+3");
        assertEquals(new BigDecimal("1.25e+3"), number.bigDecimalValue());
        assertEquals(1250L, number.longValue());
        assertFilter("{\"op\":\"eq\",\"property\":\"acme:Amount\",\"value\":1.25e+3}",
                new OseValuePredicate("eq", "acme:Amount", number));
    }

    @Test
    public void parsesStringNumberBooleanValues() throws Exception {
        assertFilter("{\"op\":\"in\",\"property\":\"acme:Mixed\",\"values\":[\"1\",1,true,false]}",
                new OseValuesPredicate("in", "acme:Mixed",
                        Arrays.asList(string("1"), number("1"), OseBoolean.TRUE, OseBoolean.FALSE)));
    }

    @Test
    public void parsesFulltextUsingFtseParser() throws Exception {
        assertParses("{\"class\":\"opendma:Document\",\"fulltext\":\"\\\"annual report\\\" hydrogen\"}",
                new OseQuery("opendma:Document", null, null,
                        new FtseAnd(Arrays.<FtseExpression>asList(
                                new org.opendma.parser.ftse.FtsePhrase("annual report"),
                                new FtseTerm("hydrogen")))));
    }

    @Test
    public void rejectsInvalidJsonAndRootShape() {
        assertInvalid("");
        assertInvalid("[]");
        assertInvalid("{");
    }

    @Test
    public void rejectsUnknownOrDuplicateQueryMembers() {
        assertInvalid("{\"class\":\"opendma:Document\",\"limit\":10}");
        assertInvalid("{\"class\":\"opendma:Document\",\"class\":\"acme:Invoice\"}");
    }

    @Test
    public void rejectsMissingOrInvalidClass() {
        assertInvalid("{}");
        assertInvalid("{\"class\":\"\"}");
        assertInvalid("{\"class\":\"Document\"}");
        assertInvalid("{\"class\":\"opendma:\"}");
        assertInvalid("{\"class\":\"open::Document\"}");
    }

    @Test
    public void rejectsInvalidScope() {
        assertInvalid("{\"class\":\"opendma:Document\",\"scope\":null}");
        assertInvalid("{\"class\":\"opendma:Document\",\"scope\":{}}");
        assertInvalid("{\"class\":\"opendma:Document\",\"scope\":{\"id\":\"4711\",\"recursive\":\"true\"}}");
        assertInvalid("{\"class\":\"opendma:Document\",\"scope\":{\"id\":\"4711\",\"extra\":true}}");
    }

    @Test
    public void rejectsUnknownOrMalformedFilterOperations() {
        assertFilterInvalid("{\"op\":\"ne\",\"property\":\"acme:Status\",\"value\":\"draft\"}");
        assertFilterInvalid("{\"property\":\"acme:Status\",\"value\":\"draft\"}");
        assertFilterInvalid("{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"draft\",\"extra\":true}");
        assertFilterInvalid("{\"op\":\"eq\",\"property\":\"Status\",\"value\":\"draft\"}");
    }

    @Test
    public void rejectsInvalidBooleanFilterArguments() {
        assertFilterInvalid("{\"op\":\"and\",\"args\":[]}");
        assertFilterInvalid("{\"op\":\"and\",\"args\":[{\"op\":\"isNull\",\"property\":\"acme:DueDate\"}]}");
        assertFilterInvalid("{\"op\":\"and\",\"args\":[{\"op\":\"isNull\",\"property\":\"acme:DueDate\"},true]}");
        assertFilterInvalid("{\"op\":\"not\",\"arg\":[{\"op\":\"isNull\",\"property\":\"acme:DueDate\"}]}");
    }

    @Test
    public void rejectsInvalidPredicateValues() {
        assertFilterInvalid("{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":null}");
        assertFilterInvalid("{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":[]}");
        assertFilterInvalid("{\"op\":\"between\",\"property\":\"acme:Amount\",\"lower\":1,\"upper\":null}");
        assertFilterInvalid("{\"op\":\"in\",\"property\":\"acme:Status\",\"values\":[]}");
        assertFilterInvalid("{\"op\":\"in\",\"property\":\"acme:Status\",\"values\":[\"approved\",null]}");
        assertFilterInvalid("{\"op\":\"hasAny\",\"property\":\"acme:Tags\",\"values\":[{}]}");
    }

    @Test
    public void rejectsFulltextInsideFilterAndInvalidFulltextSyntax() {
        assertFilterInvalid("{\"op\":\"eq\",\"property\":\"acme:Status\",\"value\":\"draft\",\"fulltext\":\"draft\"}");
        assertInvalid("{\"class\":\"opendma:Document\",\"fulltext\":\"-draft\"}");
    }

    private static void assertFilter(String filterJson, OseExpression expected) throws OseParseException {
        assertParses("{\"class\":\"opendma:Document\",\"filter\":" + filterJson + "}",
                new OseQuery("opendma:Document", null, expected, null));
    }

    private static void assertFilterInvalid(String filterJson) {
        assertInvalid("{\"class\":\"opendma:Document\",\"filter\":" + filterJson + "}");
    }

    private static void assertParses(String input, OseQuery expected) throws OseParseException {
        assertEquals(expected, OseParser.parse(input));
    }

    private static void assertInvalid(String input) {
        try {
            OseParser.parse(input);
            fail("Expected invalid expression: " + input);
        } catch (OseParseException expected) {
            // Expected.
        }
    }

    private static OseString string(String value) {
        return new OseString(value);
    }

    private static OseNumber number(String value) {
        return new OseNumber(value);
    }

    private static FtseAnd ftseAnd(String first, String second) {
        return new FtseAnd(Arrays.<FtseExpression>asList(new FtseTerm(first), new FtseTerm(second)));
    }

}
