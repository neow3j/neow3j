package io.neow3j.protocol.core.response;

import io.neow3j.protocol.core.Response;
import io.neow3j.protocol.exceptions.RpcResponseErrorException;

public class NeoSendMany extends Response<TransactionOrSigningContext> {

    /**
     * @return the relayed transaction or, if the node's wallet could not provide all signatures, the signing context.
     * @see TransactionOrSigningContext#isSigningContext()
     * @throws RpcResponseErrorException if the Neo node returned an error.
     */
    public TransactionOrSigningContext getSendMany() {
        return getResult();
    }

}