package org.opendma.parser.ose;

public final class OseParseException extends Exception {

    private static final long serialVersionUID = 3644759206104879067L;

    public OseParseException(String message) {
        super(message);
    }

    public OseParseException(String message, Throwable cause) {
        super(message, cause);
    }

}
