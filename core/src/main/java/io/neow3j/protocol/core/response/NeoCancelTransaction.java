package io.neow3j.protocol.core.response;

import io.neow3j.protocol.core.Response;
import io.neow3j.protocol.exceptions.RpcResponseErrorException;

public class NeoCancelTransaction extends Response<TransactionOrSigningContext> {

    /**
     * Gets the transaction object returned by the RPC method. This represents the transaction sent to cancel the other
     * transaction. If the node's wallet could not provide all signatures, it is a signing context instead.
     *
     * @return the transaction or the signing context.
     * @see TransactionOrSigningContext#isSigningContext()
     * @throws RpcResponseErrorException if the Neo node returned an error.
     */
    public TransactionOrSigningContext getTransaction() {
        return getResult();
    }
}
