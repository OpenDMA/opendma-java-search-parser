package org.opendma.parser.ose;

import java.util.Objects;

import org.opendma.parser.ftse.FtseExpression;

public final class OseQuery {

    private final String className;

    private final OseScope scope;

    private final OseExpression filter;

    private final FtseExpression fulltext;

    public OseQuery(String className, OseScope scope, OseExpression filter, FtseExpression fulltext) {
        if (className == null) {
            throw new NullPointerException("className");
        }
        if (className.isEmpty()) {
            throw new IllegalArgumentException("className must not be empty");
        }
        this.className = className;
        this.scope = scope;
        this.filter = filter;
        this.fulltext = fulltext;
    }

    public String getClassName() {
        return className;
    }

    public OseScope getScope() {
        return scope;
    }

    public OseExpression getFilter() {
        return filter;
    }

    public FtseExpression getFulltext() {
        return fulltext;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseQuery)) {
            return false;
        }
        OseQuery query = (OseQuery) other;
        return className.equals(query.className)
                && Objects.equals(scope, query.scope)
                && Objects.equals(filter, query.filter)
                && Objects.equals(fulltext, query.fulltext);
    }

    @Override
    public int hashCode() {
        return Objects.hash(className, scope, filter, fulltext);
    }

    @Override
    public String toString() {
        return "Query{className=\"" + className + "\", scope=" + scope
                + ", filter=" + filter + ", fulltext=" + fulltext + "}";
    }

}
