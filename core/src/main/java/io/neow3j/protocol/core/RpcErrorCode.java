package io.neow3j.protocol.core;

/**
 * Error codes returned by Neo nodes in JSON-RPC error responses.
 * <p>
 * The codes follow the Neo RPC error code specification (neo-project/proposals#156) as implemented by the RpcServer
 * plugin of the C# node ({@code RpcError}) and by neo-go. Older node versions used {@code -100} for most errors,
 * which has no constant here.
 */
public enum RpcErrorCode {

    /**
     * The JSON sent is not a valid request object.
     */
    INVALID_REQUEST(-32600),

    /**
     * The requested method does not exist or is not available.
     */
    METHOD_NOT_FOUND(-32601),

    /**
     * The method parameters are invalid.
     */
    INVALID_PARAMS(-32602),

    /**
     * An internal error occurred on the node.
     */
    INTERNAL_SERVER_ERROR(-32603),

    /**
     * The request could not be parsed.
     */
    BAD_REQUEST(-32700),

    /**
     * The requested block is unknown.
     */
    UNKNOWN_BLOCK(-101),

    /**
     * The requested contract is unknown.
     */
    UNKNOWN_CONTRACT(-102),

    /**
     * The requested transaction is unknown.
     */
    UNKNOWN_TRANSACTION(-103),

    /**
     * The requested storage item is unknown.
     */
    UNKNOWN_STORAGE_ITEM(-104),

    /**
     * The requested script container is unknown.
     */
    UNKNOWN_SCRIPT_CONTAINER(-105),

    /**
     * The requested state root is unknown.
     */
    UNKNOWN_STATE_ROOT(-106),

    /**
     * The requested iterator session is unknown.
     */
    UNKNOWN_SESSION(-107),

    /**
     * The requested iterator is unknown.
     */
    UNKNOWN_ITERATOR(-108),

    /**
     * The requested block height is unknown.
     */
    UNKNOWN_HEIGHT(-109),

    /**
     * The opened wallet has insufficient funds.
     */
    INSUFFICIENT_FUNDS_WALLET(-300),

    /**
     * The transaction fee exceeds the wallet's fee limit.
     */
    WALLET_FEE_LIMIT(-301),

    /**
     * No wallet is opened on the node.
     */
    NO_OPENED_WALLET(-302),

    /**
     * The wallet file was not found.
     */
    WALLET_NOT_FOUND(-303),

    /**
     * The wallet type is not supported.
     */
    WALLET_NOT_SUPPORTED(-304),

    /**
     * The requested account is not in the opened wallet.
     */
    UNKNOWN_ACCOUNT(-305),

    /**
     * The inventory verification failed.
     */
    VERIFICATION_FAILED(-500),

    /**
     * The inventory already exists.
     */
    ALREADY_EXISTS(-501),

    /**
     * The memory pool capacity has been reached.
     */
    MEMPOOL_CAP_REACHED(-502),

    /**
     * The transaction is already in the memory pool.
     */
    ALREADY_IN_POOL(-503),

    /**
     * The network fee of the transaction is insufficient.
     */
    INSUFFICIENT_NETWORK_FEE(-504),

    /**
     * The transaction failed a policy check.
     */
    POLICY_FAILED(-505),

    /**
     * The transaction script is invalid.
     */
    INVALID_SCRIPT(-506),

    /**
     * A transaction attribute is invalid.
     */
    INVALID_ATTRIBUTE(-507),

    /**
     * A signature is invalid.
     */
    INVALID_SIGNATURE(-508),

    /**
     * The inventory size is invalid.
     */
    INVALID_SIZE(-509),

    /**
     * The transaction has expired.
     */
    EXPIRED_TRANSACTION(-510),

    /**
     * The sender has insufficient funds to pay the fees.
     */
    INSUFFICIENT_FUNDS(-511),

    /**
     * The contract has no valid verification method.
     */
    INVALID_CONTRACT_VERIFICATION(-512),

    /**
     * Access to the method was denied.
     */
    ACCESS_DENIED(-600),

    /**
     * Iterator sessions are disabled on the node.
     */
    SESSIONS_DISABLED(-601),

    /**
     * The oracle service is disabled on the node.
     */
    ORACLE_DISABLED(-602),

    /**
     * The oracle request has already been finished.
     */
    ORACLE_REQUEST_FINISHED(-603),

    /**
     * The oracle request was not found.
     */
    ORACLE_REQUEST_NOT_FOUND(-604),

    /**
     * The node is not a designated oracle node.
     */
    ORACLE_NOT_DESIGNATED_NODE(-605),

    /**
     * The requested old state is not supported by the node.
     */
    UNSUPPORTED_STATE(-606),

    /**
     * The state proof is invalid.
     */
    INVALID_PROOF(-607),

    /**
     * The contract execution failed.
     */
    EXECUTION_FAILED(-608);

    private final int code;

    RpcErrorCode(int code) {
        this.code = code;
    }

    /**
     * @return the numeric error code.
     */
    public int getCode() {
        return code;
    }

    /**
     * Gets the error code constant for the given numeric code.
     *
     * @param code the numeric error code.
     * @return the matching error code, or null if the code is not part of the specification.
     */
    public static RpcErrorCode fromCode(int code) {
        for (RpcErrorCode e : RpcErrorCode.values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }

}
