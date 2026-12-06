package io.neow3j.protocol.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNull;

public class RpcErrorCodeTest {

    // Codes as defined by RpcError in the C# node's RpcServer plugin.
    @ParameterizedTest
    @CsvSource({
            "-32600, INVALID_REQUEST",
            "-32601, METHOD_NOT_FOUND",
            "-32602, INVALID_PARAMS",
            "-32603, INTERNAL_SERVER_ERROR",
            "-32700, BAD_REQUEST",
            "-101, UNKNOWN_BLOCK",
            "-102, UNKNOWN_CONTRACT",
            "-103, UNKNOWN_TRANSACTION",
            "-104, UNKNOWN_STORAGE_ITEM",
            "-105, UNKNOWN_SCRIPT_CONTAINER",
            "-106, UNKNOWN_STATE_ROOT",
            "-107, UNKNOWN_SESSION",
            "-108, UNKNOWN_ITERATOR",
            "-109, UNKNOWN_HEIGHT",
            "-300, INSUFFICIENT_FUNDS_WALLET",
            "-301, WALLET_FEE_LIMIT",
            "-302, NO_OPENED_WALLET",
            "-303, WALLET_NOT_FOUND",
            "-304, WALLET_NOT_SUPPORTED",
            "-305, UNKNOWN_ACCOUNT",
            "-500, VERIFICATION_FAILED",
            "-501, ALREADY_EXISTS",
            "-502, MEMPOOL_CAP_REACHED",
            "-503, ALREADY_IN_POOL",
            "-504, INSUFFICIENT_NETWORK_FEE",
            "-505, POLICY_FAILED",
            "-506, INVALID_SCRIPT",
            "-507, INVALID_ATTRIBUTE",
            "-508, INVALID_SIGNATURE",
            "-509, INVALID_SIZE",
            "-510, EXPIRED_TRANSACTION",
            "-511, INSUFFICIENT_FUNDS",
            "-512, INVALID_CONTRACT_VERIFICATION",
            "-600, ACCESS_DENIED",
            "-601, SESSIONS_DISABLED",
            "-602, ORACLE_DISABLED",
            "-603, ORACLE_REQUEST_FINISHED",
            "-604, ORACLE_REQUEST_NOT_FOUND",
            "-605, ORACLE_NOT_DESIGNATED_NODE",
            "-606, UNSUPPORTED_STATE",
            "-607, INVALID_PROOF",
            "-608, EXECUTION_FAILED"
    })
    public void testFromCode(int code, RpcErrorCode expected) {
        assertThat(RpcErrorCode.fromCode(code), is(expected));
        assertThat(expected.getCode(), is(code));
    }

    @Test
    public void testAllCodesCovered() {
        assertThat(RpcErrorCode.values().length, is(42));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -100, -32000, -513})
    public void testFromCode_unknownCode(int code) {
        assertNull(RpcErrorCode.fromCode(code));
    }

}
