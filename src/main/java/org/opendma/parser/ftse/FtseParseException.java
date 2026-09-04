package org.opendma.parser.ftse;

public final class FtseParseException extends Exception {

    private static final long serialVersionUID = -8410270238812080640L;

    private final int position;

    public FtseParseException(String message, int position) {
        super(message + " at position " + position);
        this.position = position;
    }

    public int getPosition() {
        return position;
    }

}
