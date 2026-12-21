package io.neow3j.protocol.exceptions;

import io.neow3j.protocol.core.Response.Error;

import static java.lang.String.format;

public class RpcResponseErrorException extends RuntimeException {

    private final Error error;

    public RpcResponseErrorException(Error error) {
        super(format("The Neo node responded with an error: %s", error));
        this.error = error;
    }

    /**
     * @return the error returned by the Neo node.
     */
    public Error getError() {
        return error;
    }

}
