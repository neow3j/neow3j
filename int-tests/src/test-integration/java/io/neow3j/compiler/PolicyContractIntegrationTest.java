package io.neow3j.compiler;

import io.neow3j.contract.GasToken;
import io.neow3j.contract.NeoToken;
import io.neow3j.devpack.Hash160;
import io.neow3j.devpack.Iterator;
import io.neow3j.devpack.annotations.Permission;
import io.neow3j.devpack.constants.AttributeType;
import io.neow3j.devpack.constants.NativeContract;
import io.neow3j.devpack.contracts.PolicyContract;
import io.neow3j.protocol.core.response.InvocationResult;
import io.neow3j.protocol.core.response.NeoInvokeFunction;
import io.neow3j.protocol.core.response.Notification;
import io.neow3j.protocol.core.stackitem.StackItem;
import io.neow3j.types.Hash256;
import io.neow3j.types.NeoVMStateType;
import io.neow3j.types.StackItemType;
import io.neow3j.utils.Numeric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.io.IOException;
import java.math.BigInteger;
import java.util.List;
import java.util.stream.Collectors;

import static io.neow3j.test.TestProperties.policyContractHash;
import static io.neow3j.types.ContractParameter.hash160;
import static io.neow3j.types.ContractParameter.integer;
import static io.neow3j.types.ContractParameter.string;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PolicyContractIntegrationTest {

    public static final long FEE_PER_BYTE = 1000L; // GAS fractions
    public static final int DEFAULT_EXEC_FEE_FACTOR = 30;
    public static final int DEFAULT_STORAGE_PRICE = 100000;
    public static final int DEFAULT_ATTRIBUTE_FEE = 0;

    private String testName;

    @RegisterExtension
    public static ContractTestExtension ct = new ContractTestExtension(
            PolicyContractIntegrationTestContract.class.getName());

    @BeforeEach
    void init(TestInfo testInfo) {
        testName = testInfo.getTestMethod().get().getName();
    }

    @Test
    public void setAndGetFeePerByte() throws IOException {
        int newFee = 1;
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(newFee));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(BigInteger.valueOf(FEE_PER_BYTE)));
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(newFee)));
    }

    @Test
    public void blockAndUnblockAccountAndIsBlocked() throws Throwable {
        io.neow3j.types.Hash160 accountToBlock = ct.getDefaultAccount().getScriptHash();
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction("isBlocked", hash160(accountToBlock));
        assertFalse(response.getInvocationResult().getStack().get(0).getBoolean());

        // Block the account
        Hash256 txHash = ct.invokeFunctionAndAwaitExecution("blockAccount", hash160(accountToBlock));
        assertTrue(ct.getNeow3j().getApplicationLog(txHash).send().getApplicationLog()
                .getExecutions().get(0).getStack().get(0).getBoolean());

        // Check if it was blocked.
        response = ct.callInvokeFunction("isBlocked", hash160(accountToBlock));
        assertTrue(response.getInvocationResult().getStack().get(0).getBoolean());

        // Check that it is part of the blocked accounts
        List<io.neow3j.types.Hash160> blockedAccounts = ct.callAndTraverseIterator("getBlockedAccounts")
                .stream()
                .map(a -> io.neow3j.types.Hash160.fromAddress(a.getAddress()))
                .collect(Collectors.toList());
        assertThat(blockedAccounts, hasSize(1));
        assertThat(blockedAccounts.get(0), is(accountToBlock));

        // Unblock the account
        txHash = ct.invokeFunctionAndAwaitExecution("unblockAccount", hash160(accountToBlock));
        assertTrue(ct.getNeow3j().getApplicationLog(txHash).send().getApplicationLog()
                .getExecutions().get(0).getStack().get(0).getBoolean());

        // Check if it was unblocked.
        response = ct.callInvokeFunction("isBlocked", hash160(accountToBlock));
        assertFalse(response.getInvocationResult().getStack().get(0).getBoolean());
    }

    @Test
    public void testWhitelistContracts() throws Throwable {
        // Assert initial state
        InvocationResult response = ct.callInvokeFunction("getWhitelistFeeContracts").getInvocationResult();
        assertThat(response.getFirstStackItem().getList(), hasSize(0));

        // Add two whitelist entries
        ct.signWithCommitteeAccount();
        ct.invokeFunctionAndAwaitExecution("setWhitelistFeeContract", hash160(NeoToken.SCRIPT_HASH), string("transfer"),
                integer(4),
                integer(4567));
        ct.invokeFunctionAndAwaitExecution("setWhitelistFeeContract", hash160(GasToken.SCRIPT_HASH), string("transfer"),
                integer(4), integer(123));

        // Verify that both were added and the getWhitelistFeeContracts function works as expected.
        response = ct.callInvokeFunction("getWhitelistFeeContracts").getInvocationResult();
        List<StackItem> list = response.getFirstStackItem().getList();
        assertThat(list, hasSize(8));
        assertThat(list.get(0).getAddress(), is(GasToken.SCRIPT_HASH.toAddress()));
        assertThat(list.get(1).getString(), is("transfer"));
        assertThat(list.get(2).getInteger().intValue(), is(4));
        assertThat(list.get(3).getInteger().intValue(), is(123));
        assertThat(list.get(4).getAddress(), is(NeoToken.SCRIPT_HASH.toAddress()));
        assertThat(list.get(5).getString(), is("transfer"));
        assertThat(list.get(6).getInteger().intValue(), is(4));
        assertThat(list.get(7).getInteger().intValue(), is(4567));

        // Clean up
        ct.invokeFunctionAndAwaitExecution("removeWhitelistFeeContract", hash160(NeoToken.SCRIPT_HASH),
                string("transfer"), integer(4));
        ct.invokeFunctionAndAwaitExecution("removeWhitelistFeeContract", hash160(GasToken.SCRIPT_HASH),
                string("transfer"), integer(4));
        response = ct.callInvokeFunction("getWhitelistFeeContracts").getInvocationResult();
        assertThat(response.getFirstStackItem().getList(), hasSize(0));
    }

    @Test
    public void testRecoverFund() throws Throwable {
        // No need to test the functionality of recoverFund here – only that the function exists in the native
        // PolicyContract.
        ct.signWithCommitteeAccount();
        io.neow3j.types.Hash160 anyAccount = new io.neow3j.types.Hash160("0xa400ff00ff00ff00ff00ff00ff00ff00ff00ff01");
        InvocationResult result = ct.callInvokeFunction("recoverFund", hash160(anyAccount),
                hash160(NeoToken.SCRIPT_HASH)).getInvocationResult();
        assertThat(result.getState(), is(NeoVMStateType.FAULT));
        assertThat(result.getException(), containsString("Request not found."));
    }

    @Test
    public void setAndGetExecFeeFactor() throws IOException {
        ct.signWithCommitteeAccount();
        // Starting with the Faun hard fork, the setter expects additional precision of 4 decimal places, while
        // getExecFeeFactor returns the floored value without the additional precision.
        // 995627 represents 99.5627 with 4 decimal places.
        // In order to get the full precise value, use getExecPicoFeeFactor().
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(995627));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(BigInteger.valueOf(DEFAULT_EXEC_FEE_FACTOR)));
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(99)));
        assertThat(res.get(2).getInteger(), is(BigInteger.valueOf(995627)));
    }

    @Test
    public void testExecFeeFactor() throws IOException {
        BigInteger execFeeFactor = ct.callInvokeFunction("getExecFeeFactor").getInvocationResult()
                .getFirstStackItem().getInteger();
        BigInteger execPicoFeeFactor = ct.callInvokeFunction("getExecPicoFeeFactor").getInvocationResult()
                .getFirstStackItem().getInteger();
        assertThat(execPicoFeeFactor, greaterThan(BigInteger.ZERO));
        assertThat(execPicoFeeFactor.divide(BigInteger.valueOf(10000)), is(execFeeFactor));
    }

    @Test
    public void setAndGetStoragePrice() throws IOException {
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(1000000));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(BigInteger.valueOf(DEFAULT_STORAGE_PRICE)));
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(1000000)));
    }

    @Test
    public void setAndGetMillisecondsPerBlock() throws IOException {
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(20000));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(BigInteger.valueOf(1000))); // Default value
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(20000))); // New value
    }

    @Test
    public void setAndGetMaxValidUntilBlockIncrement() throws IOException {
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(7000));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(BigInteger.valueOf(5760))); // Default value
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(7000))); // New value
    }

    @Test
    public void setAndGetMaxTraceableBlocks() throws IOException {
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(2000000));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(BigInteger.valueOf(2102400))); // Default value
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(2000000))); // New value
    }

    @Test
    public void setAndGetAttributeFee() throws IOException {
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(1345_0000));
        List<StackItem> feeList = response.getInvocationResult().getFirstStackItem().getList();
        assertThat(feeList, hasSize(3));
        assertThat(feeList.get(0).getInteger(), is(BigInteger.valueOf(DEFAULT_ATTRIBUTE_FEE)));
        assertThat(feeList.get(1).getInteger(), is(BigInteger.valueOf(1345_0000)));
        assertThat(feeList.get(2).getInteger(), is(BigInteger.valueOf(10_0000_0000)));
    }

    @Test
    public void getHardforkActivationHeight() throws IOException {
        // The test network activates all hard forks up to Huyao at block 0.
        NeoInvokeFunction response = ct.callInvokeFunction(testName, string("Huyao"));
        assertThat(response.getInvocationResult().getFirstStackItem().getInteger(), is(BigInteger.ZERO));

        response = ct.callInvokeFunction(testName, string("NotAHardfork"));
        assertThat(response.getInvocationResult().getFirstStackItem().getType(), is(StackItemType.ANY));
    }

    @Test
    public void activateHardforkAndGetActivationHeight() throws IOException {
        int activationDelay = 100000;
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, string("Iara"), integer(activationDelay));

        InvocationResult result = response.getInvocationResult();
        assertThat(result.getState(), is(NeoVMStateType.HALT));
        // The activation height is the height of the block that includes the invocation plus the delay.
        BigInteger activationHeight = result.getFirstStackItem().getInteger();
        assertThat(activationHeight, greaterThan(BigInteger.valueOf(activationDelay)));

        assertThat(result.getNotifications(), hasSize(1));
        Notification notification = result.getNotifications().get(0);
        assertThat(notification.getEventName(), is("HardforkActivationScheduled"));
        assertThat(notification.getState().getList().get(0).getString(), is("Iara"));
        assertThat(notification.getState().getList().get(1).getInteger(), is(activationHeight));
    }

    @Test
    public void setAndGetTemporaryStorageMaxTTL() throws IOException {
        ct.signWithCommitteeAccount();
        NeoInvokeFunction response = ct.callInvokeFunction(testName, integer(86400000));

        List<StackItem> res = response.getInvocationResult().getStack().get(0).getList();
        assertThat(res.get(0).getInteger(), is(new BigInteger("31536000000"))); // Default value, 365 days
        assertThat(res.get(1).getInteger(), is(BigInteger.valueOf(86400000))); // New value
    }

    @Test
    public void getHash() throws Throwable {
        NeoInvokeFunction response = ct.callInvokeFunction(testName);
        assertThat(response.getInvocationResult().getStack().get(0).getHexString(),
                is(Numeric.reverseHexString(policyContractHash())));
    }

    @Permission(nativeContract = NativeContract.PolicyContract, methods = "*")
    public static class PolicyContractIntegrationTestContract {

        static PolicyContract policyContract = new PolicyContract();

        public static int[] setAndGetFeePerByte(int newFee) {
            int[] sizes = new int[2];
            sizes[0] = policyContract.getFeePerByte();
            policyContract.setFeePerByte(newFee);
            sizes[1] = policyContract.getFeePerByte();
            return sizes;
        }

        public static boolean blockAccount(Hash160 scriptHash) {
            return policyContract.blockAccount(scriptHash);
        }

        public static Iterator<Hash160> getBlockedAccounts() {
            return policyContract.getBlockedAccounts();
        }

        public static boolean isBlocked(Hash160 scriptHash) {
            return policyContract.isBlocked(scriptHash);
        }

        public static void removeWhitelistFeeContract(Hash160 contract, String method, int argCount) {
            policyContract.removeWhitelistFeeContract(contract, method, argCount);
        }

        public static void setWhitelistFeeContract(Hash160 contract, String method, int argCount, int fixedFee) {
            policyContract.setWhitelistFeeContract(contract, method, argCount, fixedFee);
        }

        public static io.neow3j.devpack.List<Object> getWhitelistFeeContracts() {
            Iterator<PolicyContract.WhitelistFeeEntry> it = policyContract.getWhitelistFeeContracts();
            // Just to demonstrate that the iterator works.
            io.neow3j.devpack.List<Hash160> contracts = new io.neow3j.devpack.List<>();
            io.neow3j.devpack.List<String> methods = new io.neow3j.devpack.List<>();
            io.neow3j.devpack.List<Integer> argCounts = new io.neow3j.devpack.List<>();
            io.neow3j.devpack.List<Integer> fixedFees = new io.neow3j.devpack.List<>();
            while (it.next()) {
                PolicyContract.WhitelistFeeEntry entry = it.get();
                contracts.add(entry.contract);
                methods.add(entry.method);
                argCounts.add(entry.argCount);
                fixedFees.add(entry.fixedFee);
            }
            io.neow3j.devpack.List<Object> all = new io.neow3j.devpack.List<>();
            for (int i = 0; i < contracts.size(); i++) {
                all.add(contracts.get(i));
                all.add(methods.get(i));
                all.add(argCounts.get(i));
                all.add(fixedFees.get(i));
            }
            return all;
        }

        public static boolean recoverFund(Hash160 account, Hash160 token) {
            return policyContract.recoverFund(account, token);
        }

        public static boolean unblockAccount(Hash160 scriptHash) {
            return policyContract.unblockAccount(scriptHash);
        }

        public static Hash160 getHash() {
            return policyContract.getHash();
        }

        public static int[] setAndGetExecFeeFactor(int newFactor) {
            int[] factors = new int[3];
            factors[0] = policyContract.getExecFeeFactor();
            policyContract.setExecFeeFactor(newFactor);
            factors[1] = policyContract.getExecFeeFactor();
            factors[2] = policyContract.getExecPicoFeeFactor();
            return factors;
        }

        public static int getExecFeeFactor() {
            return policyContract.getExecFeeFactor();
        }

        public static int getExecPicoFeeFactor() {
            return policyContract.getExecPicoFeeFactor();
        }

        public static int[] setAndGetStoragePrice(int newPrice) {
            int[] prices = new int[2];
            prices[0] = policyContract.getStoragePrice();
            policyContract.setStoragePrice(newPrice);
            prices[1] = policyContract.getStoragePrice();
            return prices;
        }

        public static int[] setAndGetMillisecondsPerBlock(int newMilliseconds) {
            int[] values = new int[2];
            values[0] = policyContract.getMillisecondsPerBlock();
            policyContract.setMillisecondsPerBlock(newMilliseconds);
            values[1] = policyContract.getMillisecondsPerBlock();
            return values;
        }

        public static int[] setAndGetMaxValidUntilBlockIncrement(int newIncrement) {
            int[] values = new int[2];
            values[0] = policyContract.getMaxValidUntilBlockIncrement();
            policyContract.setMaxValidUntilBlockIncrement(newIncrement);
            values[1] = policyContract.getMaxValidUntilBlockIncrement();
            return values;
        }

        public static int[] setAndGetMaxTraceableBlocks(int newBlocks) {
            int[] values = new int[2];
            values[0] = policyContract.getMaxTraceableBlocks();
            policyContract.setMaxTraceableBlocks(newBlocks);
            values[1] = policyContract.getMaxTraceableBlocks();
            return values;
        }

        public static int[] setAndGetAttributeFee(int newFeeConflicts) {
            int[] fees = new int[3];
            fees[0] = policyContract.getAttributeFee(AttributeType.Conflicts);
            policyContract.setAttributeFee(AttributeType.Conflicts, newFeeConflicts);
            fees[1] = policyContract.getAttributeFee(AttributeType.Conflicts);
            policyContract.setAttributeFee(AttributeType.OracleResponse, PolicyContract.maxAttributeFee);
            fees[2] = policyContract.getAttributeFee(AttributeType.OracleResponse);
            return fees;
        }

        public static Integer getHardforkActivationHeight(String hardfork) {
            return policyContract.getHardforkActivationHeight(hardfork);
        }

        public static Integer activateHardforkAndGetActivationHeight(String hardfork, int activationDelay) {
            policyContract.activateHardfork(hardfork, activationDelay);
            return policyContract.getHardforkActivationHeight(hardfork);
        }

        public static int[] setAndGetTemporaryStorageMaxTTL(int newMaxTTL) {
            int[] values = new int[2];
            values[0] = policyContract.getTemporaryStorageMaxTTL();
            policyContract.setTemporaryStorageMaxTTL(newMaxTTL);
            values[1] = policyContract.getTemporaryStorageMaxTTL();
            return values;
        }

    }

}
