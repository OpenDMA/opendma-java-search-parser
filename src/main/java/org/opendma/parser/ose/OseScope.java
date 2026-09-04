package org.opendma.parser.ose;

import java.util.Objects;

public final class OseScope {

    private final String id;

    private final boolean recursive;

    public OseScope(String id, boolean recursive) {
        if (id == null) {
            throw new NullPointerException("id");
        }
        if (id.isEmpty()) {
            throw new IllegalArgumentException("id must not be empty");
        }
        this.id = id;
        this.recursive = recursive;
    }

    public String getId() {
        return id;
    }

    public boolean isRecursive() {
        return recursive;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof OseScope)) {
            return false;
        }
        OseScope scope = (OseScope) other;
        return recursive == scope.recursive && id.equals(scope.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, recursive);
    }

    @Override
    public String toString() {
        return "Scope{id=\"" + id + "\", recursive=" + recursive + "}";
    }

}
