package io.neow3j.compiler;

import io.neow3j.devpack.ByteString;
import io.neow3j.devpack.Iterator;
import io.neow3j.devpack.Iterator.Struct;
import io.neow3j.devpack.Runtime;
import io.neow3j.devpack.annotations.Permission;
import io.neow3j.devpack.constants.FindOptions;
import io.neow3j.devpack.constants.NativeContract;
import io.neow3j.devpack.contracts.TemporaryStorage;
import io.neow3j.protocol.core.response.InvocationResult;
import io.neow3j.protocol.core.stackitem.StackItem;
import io.neow3j.types.ContractParameter;
import io.neow3j.types.Hash160;
import io.neow3j.types.NeoVMStateType;
import io.neow3j.utils.Numeric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.io.IOException;
import java.math.BigInteger;
import java.util.List;

import static io.neow3j.devpack.StringLiteralHelper.hexToBytes;
import static io.neow3j.test.TestProperties.temporaryStorageContractHash;
import static io.neow3j.types.ContractParameter.byteArray;
import static io.neow3j.types.ContractParameter.hash160;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

public class TemporaryStorageIntegrationTest {

    private static final ContractParameter KEY = byteArray("0a01");
    private static final ContractParameter VALUE = byteArray("112233");

    private String testName;

    @RegisterExtension
    public static ContractTestExtension ct = new ContractTestExtension(
            TemporaryStorageIntegrationTestContract.class.getName());

    @BeforeEach
    void init(TestInfo testInfo) {
        testName = testInfo.getTestMethod().get().getName();
    }

    @Test
    public void putAndGet() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY, VALUE).getInvocationResult();
        assertThat(res.getStack().get(0).getHexString(), is("112233"));
    }

    @Test
    public void putAndGetWithContractHash() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY, VALUE).getInvocationResult();
        assertThat(res.getStack().get(0).getHexString(), is("112233"));
    }

    @Test
    public void getWithoutEntry() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY).getInvocationResult();
        assertThat(res.getStack().get(0).getValue(), is(nullValue()));
    }

    @Test
    public void putAndGetExpiration() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY, VALUE).getInvocationResult();
        List<StackItem> timestamps = res.getStack().get(0).getList();
        BigInteger validTill = timestamps.get(0).getInteger();
        assertThat(validTill, is(greaterThan(BigInteger.valueOf(60_000))));
        assertThat(timestamps.get(1).getInteger(), is(validTill));
        assertThat(timestamps.get(2).getInteger(), is(validTill));
    }

    @Test
    public void getExpirationWithoutEntry() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY).getInvocationResult();
        assertThat(res.getStack().get(0).getInteger(), is(BigInteger.ZERO));
    }

    @Test
    public void putAndDelete() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY, VALUE).getInvocationResult();
        assertThat(res.getStack().get(0).getValue(), is(nullValue()));
    }

    @Test
    public void find() throws IOException {
        List<StackItem> entries = ct.callAndTraverseIterator(testName);

        assertThat(entries, hasSize(2));
        assertThat(entries.get(0).getList().get(0).getHexString(), is("ab01"));
        assertThat(entries.get(0).getList().get(1).getHexString(), is("11"));
        assertThat(entries.get(1).getList().get(0).getHexString(), is("ab02"));
        assertThat(entries.get(1).getList().get(1).getHexString(), is("22"));
    }

    @Test
    public void findWithContractHash() throws IOException {
        List<StackItem> values = ct.callAndTraverseIterator(testName);

        assertThat(values, hasSize(2));
        assertThat(values.get(0).getHexString(), is("11"));
        assertThat(values.get(1).getHexString(), is("22"));
    }

    @Test
    public void renew() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY, VALUE).getInvocationResult();
        List<StackItem> timestamps = res.getStack().get(0).getList();
        BigInteger time = timestamps.get(0).getInteger();
        assertThat(timestamps.get(1).getInteger(), is(time.add(BigInteger.valueOf(120_000))));
    }

    @Test
    public void putWithExpiredValidTill() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY, VALUE).getInvocationResult();
        assertThat(res.getState(), is(NeoVMStateType.FAULT));
        assertThat(res.getException(), containsString("validTill has already expired"));
    }

    @Test
    public void renewWithoutEntry() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName, KEY).getInvocationResult();
        assertThat(res.getState(), is(NeoVMStateType.FAULT));
        assertThat(res.getException(), containsString("old record not found"));
    }

    @Test
    public void getWithContractHashNotDeployed() throws IOException {
        Hash160 notDeployed = new Hash160("0x0000000000000000000000000000000000000001");
        InvocationResult res = ct.callInvokeFunction(testName, hash160(notDeployed), KEY).getInvocationResult();
        assertThat(res.getState(), is(NeoVMStateType.FAULT));
        assertThat(res.getException(), containsString("calling contract not found"));
    }

    @Test
    public void getHash() throws IOException {
        InvocationResult res = ct.callInvokeFunction(testName).getInvocationResult();
        assertThat(res.getStack().get(0).getHexString(),
                is(Numeric.reverseHexString(temporaryStorageContractHash())));
    }

    @Permission(nativeContract = NativeContract.TemporaryStorage, methods = "*")
    public static class TemporaryStorageIntegrationTestContract {

        static TemporaryStorage temporaryStorage = new TemporaryStorage();

        public static ByteString putAndGet(ByteString key, ByteString value) {
            temporaryStorage.put(key, value, Runtime.getTime() + 60_000);
            return temporaryStorage.get(key);
        }

        public static ByteString putAndGetWithContractHash(ByteString key, ByteString value) {
            temporaryStorage.put(key, value, Runtime.getTime() + 60_000);
            return temporaryStorage.get(Runtime.getExecutingScriptHash(), key);
        }

        public static ByteString getWithoutEntry(ByteString key) {
            return temporaryStorage.get(key);
        }

        public static int[] putAndGetExpiration(ByteString key, ByteString value) {
            int[] timestamps = new int[3];
            timestamps[0] = Runtime.getTime() + 60_000;
            temporaryStorage.put(key, value, timestamps[0]);
            timestamps[1] = temporaryStorage.getExpiration(key);
            timestamps[2] = temporaryStorage.getExpiration(Runtime.getExecutingScriptHash(), key);
            return timestamps;
        }

        public static int getExpirationWithoutEntry(ByteString key) {
            return temporaryStorage.getExpiration(key);
        }

        public static ByteString putAndDelete(ByteString key, ByteString value) {
            temporaryStorage.put(key, value, Runtime.getTime() + 60_000);
            temporaryStorage.delete(key);
            return temporaryStorage.get(key);
        }

        public static Iterator<Struct<ByteString, ByteString>> find() {
            putEntriesForFind();
            return temporaryStorage.find(hexToBytes("ab"), FindOptions.None);
        }

        public static Iterator<ByteString> findWithContractHash() {
            putEntriesForFind();
            return temporaryStorage.find(Runtime.getExecutingScriptHash(), hexToBytes("ab"), FindOptions.ValuesOnly);
        }

        private static void putEntriesForFind() {
            int validTill = Runtime.getTime() + 60_000;
            temporaryStorage.put(hexToBytes("ab01"), hexToBytes("11"), validTill);
            temporaryStorage.put(hexToBytes("ab02"), hexToBytes("22"), validTill);
            temporaryStorage.put(hexToBytes("cd01"), hexToBytes("33"), validTill);
        }

        public static int[] renew(ByteString key, ByteString value) {
            int[] timestamps = new int[2];
            timestamps[0] = Runtime.getTime();
            temporaryStorage.put(key, value, timestamps[0] + 60_000);
            temporaryStorage.renew(key, timestamps[0] + 120_000);
            timestamps[1] = temporaryStorage.getExpiration(key);
            return timestamps;
        }

        public static void putWithExpiredValidTill(ByteString key, ByteString value) {
            temporaryStorage.put(key, value, Runtime.getTime() - 1);
        }

        public static void renewWithoutEntry(ByteString key) {
            temporaryStorage.renew(key, Runtime.getTime() + 60_000);
        }

        public static ByteString getWithContractHashNotDeployed(io.neow3j.devpack.Hash160 contract, ByteString key) {
            return temporaryStorage.get(contract, key);
        }

        public static io.neow3j.devpack.Hash160 getHash() {
            return temporaryStorage.getHash();
        }

    }

}
