package io.neow3j.protocol.core;

import io.neow3j.crypto.Base64;
import io.neow3j.protocol.Neow3j;
import io.neow3j.protocol.Neow3jConfig;
import io.neow3j.protocol.Neow3jService;
import io.neow3j.protocol.OfflineService;
import io.neow3j.protocol.core.response.NeoBlock;
import io.neow3j.protocol.core.response.NeoBlockCount;
import io.neow3j.protocol.core.response.NeoBlockHash;
import io.neow3j.protocol.core.response.NeoBlockHeaderCount;
import io.neow3j.protocol.core.response.NeoCalculateNetworkFee;
import io.neow3j.protocol.core.response.NeoCancelTransaction;
import io.neow3j.protocol.core.response.NeoCloseWallet;
import io.neow3j.protocol.core.response.NeoConnectionCount;
import io.neow3j.protocol.core.response.NeoDumpPrivKey;
import io.neow3j.protocol.core.response.NeoFindStates;
import io.neow3j.protocol.core.response.NeoFindStorage;
import io.neow3j.protocol.core.response.NeoGetApplicationLog;
import io.neow3j.protocol.core.response.NeoGetBlock;
import io.neow3j.protocol.core.response.NeoGetCommittee;
import io.neow3j.protocol.core.response.NeoGetContractState;
import io.neow3j.protocol.core.response.NeoGetMemPool;
import io.neow3j.protocol.core.response.NeoGetNativeContracts;
import io.neow3j.protocol.core.response.NeoGetNep11Balances;
import io.neow3j.protocol.core.response.NeoGetNep11Properties;
import io.neow3j.protocol.core.response.NeoGetNep11Transfers;
import io.neow3j.protocol.core.response.NeoGetNep17Balances;
import io.neow3j.protocol.core.response.NeoGetNep17Transfers;
import io.neow3j.protocol.core.response.NeoGetNewAddress;
import io.neow3j.protocol.core.response.NeoGetNextBlockValidators;
import io.neow3j.protocol.core.response.NeoGetPendingTransaction;
import io.neow3j.protocol.core.response.NeoGetPendingValidUntilRelay;
import io.neow3j.protocol.core.response.NeoGetPeers;
import io.neow3j.protocol.core.response.NeoGetProof;
import io.neow3j.protocol.core.response.NeoGetRawBlock;
import io.neow3j.protocol.core.response.NeoGetRawMemPool;
import io.neow3j.protocol.core.response.NeoGetRawPendingTransaction;
import io.neow3j.protocol.core.response.NeoGetRawTransaction;
import io.neow3j.protocol.core.response.NeoGetState;
import io.neow3j.protocol.core.response.NeoGetStateHeight;
import io.neow3j.protocol.core.response.NeoGetStateRoot;
import io.neow3j.protocol.core.response.NeoGetStorage;
import io.neow3j.protocol.core.response.NeoGetTransaction;
import io.neow3j.protocol.core.response.NeoGetTransactionHeight;
import io.neow3j.protocol.core.response.NeoGetUnclaimedGas;
import io.neow3j.protocol.core.response.NeoGetVersion;
import io.neow3j.protocol.core.response.NeoGetWalletBalance;
import io.neow3j.protocol.core.response.NeoGetWalletUnclaimedGas;
import io.neow3j.protocol.core.response.NeoImportPrivKey;
import io.neow3j.protocol.core.response.NeoInvokeContractVerify;
import io.neow3j.protocol.core.response.NeoInvokeFunction;
import io.neow3j.protocol.core.response.NeoInvokeScript;
import io.neow3j.protocol.core.response.NeoListAddress;
import io.neow3j.protocol.core.response.NeoListPlugins;
import io.neow3j.protocol.core.response.NeoOpenWallet;
import io.neow3j.protocol.core.response.NeoRelay;
import io.neow3j.protocol.core.response.NeoSendFrom;
import io.neow3j.protocol.core.response.NeoSendMany;
import io.neow3j.protocol.core.response.NeoSendRawTransaction;
import io.neow3j.protocol.core.response.NeoSendToAddress;
import io.neow3j.protocol.core.response.NeoSign;
import io.neow3j.protocol.core.response.NeoSignMessage;
import io.neow3j.protocol.core.response.NeoSubmitBlock;
import io.neow3j.protocol.core.response.NeoTerminateSession;
import io.neow3j.protocol.core.response.NeoTraverseIterator;
import io.neow3j.protocol.core.response.NeoValidateAddress;
import io.neow3j.protocol.core.response.NeoVerifyMessage;
import io.neow3j.protocol.core.response.NeoVerifyProof;
import io.neow3j.protocol.core.response.Transaction;
import io.neow3j.protocol.core.response.TransactionSendToken;
import io.neow3j.protocol.core.response.TransactionSigner;
import io.neow3j.protocol.rx.JsonRpc2_0Rx;
import io.neow3j.transaction.ContractParametersContext;
import io.neow3j.transaction.Signer;
import io.neow3j.transaction.Witness;
import io.neow3j.types.ContractParameter;
import io.neow3j.types.Hash160;
import io.neow3j.types.Hash256;
import io.reactivex.Observable;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static java.util.Arrays.asList;
import static java.util.Arrays.stream;
import static java.util.Collections.emptyList;

/**
 * JSON-RPC 2.0 factory implementation.
 */
public class JsonRpc2_0Neow3j extends Neow3j {

    protected final Neow3jService neow3jService;
    private final JsonRpc2_0Rx neow3jRx;

    /**
     * Constructs a new JsonRpc2_0Neow3j instance.
     * <p>
     * If the service is an offline service, this instance will not be able to perform any requests to a Neo node. If
     * it is not, configuration values that do not have a default value and have not been set manually in the
     * provided {@link Neow3jConfig} parameter will be set based on the connected Neo node's protocol.
     *
     * @param neow3jService a neow3j service.
     * @param config        the configuration to use.
     * @throws IOException if the service is not an offline service and there was a problem fetching information from
     *                     the Neo node.
     */
    public JsonRpc2_0Neow3j(Neow3jService neow3jService, Neow3jConfig config) throws IOException {
        super(config);
        this.neow3jService = neow3jService;
        this.neow3jRx = new JsonRpc2_0Rx(this, getScheduledExecutorService());

        // If the service is an offline service, this instance will not be able to perform any requests to a Neo node.
        // Thus, we cannot initialize it.
        if (!(this.neow3jService instanceof OfflineService)) {
            super.setConfigFromNodeProtocol();
        }
    }

    /**
     * Constructs a new JsonRpc2_0Neow3j instance.
     * <p>
     * Does not require a connection to a Neo node.
     *
     * @param neow3jService the neow3j service.
     * @param config        the configuration to use.
     * @param protocol      the protocol to use.
     */
    public JsonRpc2_0Neow3j(Neow3jService neow3jService, Neow3jConfig config,
            NeoGetVersion.NeoVersion.Protocol protocol) {
        super(config);
        this.neow3jService = neow3jService;
        this.neow3jRx = new JsonRpc2_0Rx(this, getScheduledExecutorService());

        super.setConfigFromProtocol(protocol);
    }

    // region Blockchain Methods

    /**
     * Gets the hash of the latest block in the blockchain.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoBlockHash> getBestBlockHash() {
        return new Request<>(
                "getbestblockhash",
                emptyList(),
                neow3jService,
                NeoBlockHash.class);
    }

    /**
     * Gets the block hash of the corresponding block based on the specified block index.
     *
     * @param blockIndex the block index.
     * @return the request object.
     */
    @Override
    public Request<?, NeoBlockHash> getBlockHash(BigInteger blockIndex) {
        return new Request<>(
                "getblockhash",
                asList(blockIndex),
                neow3jService,
                NeoBlockHash.class);
    }

    /**
     * Gets the corresponding block information according to the specified block hash.
     *
     * @param blockHash                    the block hash.
     * @param returnFullTransactionObjects whether to get block information with all transaction objects or just the
     *                                     block header.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetBlock> getBlock(Hash256 blockHash,
            boolean returnFullTransactionObjects) {
        if (returnFullTransactionObjects) {
            return new Request<>(
                    "getblock",
                    asList(blockHash, 1),
                    neow3jService,
                    NeoGetBlock.class);
        } else {
            return getBlockHeader(blockHash);
        }
    }

    /**
     * Gets the corresponding block information for the specified block hash.
     *
     * @param blockHash the block hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawBlock> getRawBlock(Hash256 blockHash) {
        return new Request<>(
                "getblock",
                asList(blockHash, 0),
                neow3jService,
                NeoGetRawBlock.class);
    }

    /**
     * Gets the corresponding block information according to the specified block index.
     *
     * @param blockIndex                   the block index.
     * @param returnFullTransactionObjects whether to get block information with all transaction objects or just the
     *                                     block header.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetBlock> getBlock(BigInteger blockIndex,
            boolean returnFullTransactionObjects) {
        if (returnFullTransactionObjects) {
            return new Request<>(
                    "getblock",
                    asList(blockIndex, 1),
                    neow3jService,
                    NeoGetBlock.class);
        } else {
            return getBlockHeader(blockIndex);
        }
    }

    /**
     * Gets the corresponding block information according to the specified block index.
     *
     * @param blockIndex the block index.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawBlock> getRawBlock(BigInteger blockIndex) {
        return new Request<>(
                "getblock",
                asList(blockIndex, 0),
                neow3jService,
                NeoGetRawBlock.class);
    }

    /**
     * Gets the block header count of the blockchain.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoBlockHeaderCount> getBlockHeaderCount() {
        return new Request<>(
                "getblockheadercount",
                emptyList(),
                neow3jService,
                NeoBlockHeaderCount.class);
    }

    /**
     * Gets the block count of the blockchain.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoBlockCount> getBlockCount() {
        return new Request<>(
                "getblockcount",
                emptyList(),
                neow3jService,
                NeoBlockCount.class);
    }

    /**
     * Gets the corresponding block header information according to the specified block hash.
     *
     * @param blockHash the block hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetBlock> getBlockHeader(Hash256 blockHash) {
        return new Request<>(
                "getblockheader",
                asList(blockHash, 1),
                neow3jService,
                NeoGetBlock.class);
    }

    /**
     * Gets the corresponding block header information according to the specified index.
     *
     * @param blockIndex the block index.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetBlock> getBlockHeader(BigInteger blockIndex) {
        return new Request<>(
                "getblockheader",
                asList(blockIndex, 1),
                neow3jService,
                NeoGetBlock.class);
    }

    /**
     * Gets the corresponding block header information according to the specified block hash.
     *
     * @param blockHash the block hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawBlock> getRawBlockHeader(Hash256 blockHash) {
        return new Request<>(
                "getblockheader",
                asList(blockHash, 0),
                neow3jService,
                NeoGetRawBlock.class);
    }

    /**
     * Gets the corresponding block header information according to the specified block index.
     *
     * @param blockIndex the block index.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawBlock> getRawBlockHeader(BigInteger blockIndex) {
        return new Request<>(
                "getblockheader",
                asList(blockIndex, 0),
                neow3jService,
                NeoGetRawBlock.class);
    }

    /**
     * Gets the native contracts list, which includes the basic information of native contracts and the contract
     * descriptive file {@code manifest.json}.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNativeContracts> getNativeContracts() {
        return new Request<>(
                "getnativecontracts",
                emptyList(),
                neow3jService,
                NeoGetNativeContracts.class);
    }

    /**
     * Gets the contract information.
     *
     * @param contractHash the contract script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetContractState> getContractState(Hash160 contractHash) {
        return new Request<>(
                "getcontractstate",
                asList(contractHash),
                neow3jService,
                NeoGetContractState.class);
    }

    /**
     * Gets the contract information.
     *
     * @param contractId the contract id.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetContractState> getContractState(BigInteger contractId) {
        return new Request<>(
                "getcontractstate",
                asList(contractId),
                neow3jService,
                NeoGetContractState.class);
    }

    /**
     * Gets the native contract information by its name.
     * <p>
     * This RPC only works for native contracts.
     *
     * @param nativeContractName the name of the native contract.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetContractState> getNativeContractState(String nativeContractName) {
        return new Request<>(
                "getcontractstate",
                asList(nativeContractName),
                neow3jService,
                NeoGetContractState.class);
    }

    /**
     * Gets a list of unconfirmed or confirmed transactions in memory.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetMemPool> getMemPool() {
        return new Request<>(
                "getrawmempool",
                asList(1),
                neow3jService,
                NeoGetMemPool.class);
    }

    /**
     * Gets a list of confirmed transactions in memory.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawMemPool> getRawMemPool() {
        return new Request<>(
                "getrawmempool",
                emptyList(),
                neow3jService,
                NeoGetRawMemPool.class);
    }

    /**
     * Gets the corresponding transaction information based on the specified transaction hash.
     *
     * @param txHash the transaction hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetTransaction> getTransaction(Hash256 txHash) {
        return new Request<>(
                "getrawtransaction",
                asList(txHash, 1),
                neow3jService,
                NeoGetTransaction.class);
    }

    /**
     * Gets the corresponding transaction information based on the specified transaction hash.
     *
     * @param txHash the transaction hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawTransaction> getRawTransaction(Hash256 txHash) {
        return new Request<>(
                "getrawtransaction",
                asList(txHash, 0),
                neow3jService,
                NeoGetRawTransaction.class);
    }

    /**
     * Gets the stored value according to the contract hash and the key.
     *
     * @param contractHash the contract hash.
     * @param keyHexString the key to look up in storage as a hexadecimal string.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetStorage> getStorage(Hash160 contractHash, String keyHexString) {
        return new Request<>(
                "getstorage",
                asList(contractHash, Base64.encode(keyHexString)),
                neow3jService,
                NeoGetStorage.class);
    }

    /**
     * Finds storage entries of a contract based on the prefix, starting at the first entry.
     * <p>
     * The result might be truncated. You can check this with {@link NeoFindStorage.FoundStorage#isTruncated()}. If
     * it is, use the value of {@link NeoFindStorage.FoundStorage#getNextKeyHex()} as start key and perform another
     * request with {@link Neow3j#findStorage(Hash160, String, String)} to find further values.
     *
     * @param contractHash    the contract hash.
     * @param prefixHexString the prefix to filter the storage entries.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStorage> findStorage(Hash160 contractHash, String prefixHexString) {
        return new Request<>(
                "findstorage",
                asList(contractHash, Base64.encode(prefixHexString)),
                neow3jService,
                NeoFindStorage.class);
    }

    /**
     * Finds storage entries of a contract based on the prefix and a start index.
     * <p>
     * Only works with nodes that page by index (Neo up to 3.10.2, NeoGo up to 0.123.0). Later versions page by
     * storage key and reject a start index.
     * <p>
     * The result might be truncated. You can check this with {@link NeoFindStorage.FoundStorage#isTruncated()}. If
     * it is you can use the value {@link NeoFindStorage.FoundStorage#getNext()} as starting index to perform another
     * request to find further values.
     *
     * @param contractHash    the contract hash.
     * @param prefixHexString the prefix to filter the storage entries.
     * @param startIndex      the start index.
     * @return the request object.
     * @deprecated Since 3.25.2, use {@link #findStorage(Hash160, String, String)}. Scheduled for removal in 3.26.0.
     */
    @Deprecated
    @Override
    public Request<?, NeoFindStorage> findStorage(Hash160 contractHash, String prefixHexString, BigInteger startIndex) {
        return new Request<>(
                "findstorage",
                asList(contractHash, Base64.encode(prefixHexString), startIndex),
                neow3jService,
                NeoFindStorage.class);
    }

    /**
     * Finds storage entries of a contract based on the prefix, starting after the given storage key.
     * <p>
     * Only works with nodes that page by storage key (Neo 3.11 and later, NeoGo 0.124.0 and later). Earlier
     * versions page by index, see {@link #findStorage(Hash160, String, BigInteger)}.
     * <p>
     * The result might be truncated. You can check this with {@link NeoFindStorage.FoundStorage#isTruncated()}. If
     * it is, use the value of {@link NeoFindStorage.FoundStorage#getNextKeyHex()} as start key to perform another
     * request to find further values.
     *
     * @param contractHash      the contract hash.
     * @param prefixHexString   the prefix to filter the storage entries.
     * @param startKeyHexString the storage key to start after as a hexadecimal string. It must start with the prefix
     *                          and is itself not part of the result.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStorage> findStorage(Hash160 contractHash, String prefixHexString,
            String startKeyHexString) {
        return new Request<>(
                "findstorage",
                asList(contractHash, Base64.encode(prefixHexString), Base64.encode(startKeyHexString)),
                neow3jService,
                NeoFindStorage.class);
    }

    /**
     * Finds storage entries of a contract based on the prefix, starting at the first entry.
     * <p>
     * The result might be truncated. You can check this with {@link NeoFindStorage.FoundStorage#isTruncated()}. If
     * it is, use the value of {@link NeoFindStorage.FoundStorage#getNextKeyHex()} as start key and perform another
     * request with {@link JsonRpc2_0Neow3j#findStorage(BigInteger, String, String)} to find further values.
     *
     * @param contractId      the contract id.
     * @param prefixHexString the prefix to filter the storage entries.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStorage> findStorage(BigInteger contractId, String prefixHexString) {
        return new Request<>(
                "findstorage",
                asList(contractId, Base64.encode(prefixHexString)),
                neow3jService,
                NeoFindStorage.class);
    }

    /**
     * Finds storage entries of a contract based on the prefix and a start index.
     * <p>
     * Only works with nodes that page by index (Neo up to 3.10.2, NeoGo up to 0.123.0). Later versions page by
     * storage key and reject a start index.
     * <p>
     * The result might be truncated. You can check this with {@link NeoFindStorage.FoundStorage#isTruncated()}. If
     * it is you can use the value {@link NeoFindStorage.FoundStorage#getNext()} as start index to perform another
     * request to find further values.
     *
     * @param contractId      the contract id.
     * @param prefixHexString the prefix to filter the storage entries.
     * @param startIndex      the start index.
     * @return the request object.
     * @deprecated Since 3.25.2, use {@link #findStorage(BigInteger, String, String)}. Scheduled for removal in 3.26.0.
     */
    @Deprecated
    @Override
    public Request<?, NeoFindStorage> findStorage(BigInteger contractId, String prefixHexString,
            BigInteger startIndex) {
        return new Request<>(
                "findstorage",
                asList(contractId, Base64.encode(prefixHexString), startIndex),
                neow3jService,
                NeoFindStorage.class);
    }

    /**
     * Finds storage entries of a contract based on the prefix, starting after the given storage key.
     * <p>
     * Only works with nodes that page by storage key (Neo 3.11 and later, NeoGo 0.124.0 and later). Earlier
     * versions page by index, see {@link #findStorage(BigInteger, String, BigInteger)}.
     * <p>
     * The result might be truncated. You can check this with {@link NeoFindStorage.FoundStorage#isTruncated()}. If
     * it is, use the value of {@link NeoFindStorage.FoundStorage#getNextKeyHex()} as start key to perform another
     * request to find further values.
     *
     * @param contractId        the contract id.
     * @param prefixHexString   the prefix to filter the storage entries.
     * @param startKeyHexString the storage key to start after as a hexadecimal string. It must start with the prefix
     *                          and is itself not part of the result.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStorage> findStorage(BigInteger contractId, String prefixHexString,
            String startKeyHexString) {
        return new Request<>(
                "findstorage",
                asList(contractId, Base64.encode(prefixHexString), Base64.encode(startKeyHexString)),
                neow3jService,
                NeoFindStorage.class);
    }

    /**
     * Gets the transaction height with the specified transaction hash.
     *
     * @param txHash the transaction hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetTransactionHeight> getTransactionHeight(Hash256 txHash) {
        return new Request<>(
                "gettransactionheight",
                asList(txHash),
                neow3jService,
                NeoGetTransactionHeight.class);
    }

    /**
     * Gets the validators of the next block.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNextBlockValidators> getNextBlockValidators() {
        return new Request<>(
                "getnextblockvalidators",
                emptyList(),
                neow3jService,
                NeoGetNextBlockValidators.class);
    }

    /**
     * Gets the public key list of current Neo committee members.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetCommittee> getCommittee() {
        return new Request<>(
                "getcommittee",
                emptyList(),
                neow3jService,
                NeoGetCommittee.class);
    }

    // endregion Blockchain Methods
    // region Node Methods

    /**
     * Gets the current number of connections for the node.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoConnectionCount> getConnectionCount() {
        return new Request<>(
                "getconnectioncount",
                emptyList(),
                neow3jService,
                NeoConnectionCount.class);
    }

    /**
     * Gets a list of nodes that the node is currently connected or disconnected from.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetPeers> getPeers() {
        return new Request<>(
                "getpeers",
                emptyList(),
                neow3jService,
                NeoGetPeers.class);
    }

    /**
     * Gets the version information of the node.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetVersion> getVersion() {
        return new Request<>(
                "getversion",
                emptyList(),
                neow3jService,
                NeoGetVersion.class);
    }

    /**
     * Broadcasts a transaction over the NEO network.
     *
     * @param rawTransactionHex the raw transaction in hexadecimal.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendRawTransaction> sendRawTransaction(String rawTransactionHex) {
        return new Request<>(
                "sendrawtransaction",
                asList(Base64.encode(rawTransactionHex)),
                neow3jService,
                NeoSendRawTransaction.class);
    }

    /**
     * Relays a completed transaction {@link ContractParametersContext} to the network.
     *
     * @param context the completed transaction signature context to relay.
     * @return the request object that returns the relayed transaction hash.
     */
    @Override
    public Request<?, NeoRelay> relay(ContractParametersContext context) {
        return new Request<>(
                "relay",
                asList(context),
                neow3jService,
                NeoRelay.class);
    }

    /**
     * Broadcasts a new block over the NEO network.
     *
     * @param serializedBlockAsHex the block in hexadecimal.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSubmitBlock> submitBlock(String serializedBlockAsHex) {
        return new Request<>(
                "submitblock",
                asList(serializedBlockAsHex),
                neow3jService,
                NeoSubmitBlock.class);
    }

    // endregion Node Methods
    // region SmartContract Methods

    /**
     * Invokes the function with {@code functionName} of the smart contract with the specified contract hash.
     *
     * @param contractHash the contract hash to invoke.
     * @param functionName the function to invoke.
     * @param signers      the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeFunction> invokeFunction(Hash160 contractHash, String functionName, Signer... signers) {
        return invokeFunction(contractHash, functionName, asList(), signers);
    }

    /**
     * Invokes the function with {@code functionName} of the smart contract with the specified contract hash.
     *
     * @param contractHash   the contract hash to invoke.
     * @param functionName   the function to invoke.
     * @param contractParams the parameters of the function.
     * @param signers        the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeFunction> invokeFunction(Hash160 contractHash, String functionName,
            List<ContractParameter> contractParams, Signer... signers) {
        return invokeFunction(contractHash, functionName, contractParams, asList(signers), emptyList());
    }

    /**
     * Invokes the function with {@code functionName} of the smart contract with the specified contract hash.
     * <p>
     * The witnesses are attached to the signers at the same index. This allows, e.g., the {@code verify} method of a
     * contract signer to be evaluated during the invocation.
     *
     * @param contractHash   the contract hash to invoke.
     * @param functionName   the function to invoke.
     * @param contractParams the parameters of the function.
     * @param signers        the signers.
     * @param witnesses      the witnesses of the signers. Must be empty or have the same size as {@code signers}.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeFunction> invokeFunction(Hash160 contractHash, String functionName,
            List<ContractParameter> contractParams, List<Signer> signers, List<Witness> witnesses) {

        return new Request<>(
                "invokefunction",
                asList(contractHash, functionName, contractParams, toTransactionSigners(signers, witnesses)),
                neow3jService,
                NeoInvokeFunction.class);
    }

    /**
     * Invokes the function with {@code functionName} of the smart contract with the specified contract hash.
     * <p>
     * Includes diagnostics from the invocation.
     *
     * @param contractHash the contract hash to invoke.
     * @param functionName the function to invoke.
     * @param signers      the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeFunction> invokeFunctionDiagnostics(Hash160 contractHash, String functionName,
            Signer... signers) {
        return invokeFunctionDiagnostics(contractHash, functionName, asList(), signers);
    }

    /**
     * Invokes the function with {@code functionName} of the smart contract with the specified contract hash.
     * <p>
     * Includes diagnostics from the invocation.
     *
     * @param contractHash   the contract hash to invoke.
     * @param functionName   the function to invoke.
     * @param contractParams the parameters of the function.
     * @param signers        the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeFunction> invokeFunctionDiagnostics(Hash160 contractHash, String functionName,
            List<ContractParameter> contractParams, Signer... signers) {
        return invokeFunctionDiagnostics(contractHash, functionName, contractParams, asList(signers), emptyList());
    }

    /**
     * Invokes the function with {@code functionName} of the smart contract with the specified contract hash.
     * <p>
     * Includes diagnostics from the invocation. The witnesses are attached to the signers at the same index.
     *
     * @param contractHash   the contract hash to invoke.
     * @param functionName   the function to invoke.
     * @param contractParams the parameters of the function.
     * @param signers        the signers.
     * @param witnesses      the witnesses of the signers. Must be empty or have the same size as {@code signers}.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeFunction> invokeFunctionDiagnostics(Hash160 contractHash, String functionName,
            List<ContractParameter> contractParams, List<Signer> signers, List<Witness> witnesses) {

        return new Request<>(
                "invokefunction",
                asList(contractHash, functionName, contractParams, toTransactionSigners(signers, witnesses), true),
                neow3jService,
                NeoInvokeFunction.class);
    }

    /**
     * Invokes a script.
     *
     * @param scriptHex the script to invoke.
     * @param signers   the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeScript> invokeScript(String scriptHex, Signer... signers) {
        return invokeScript(scriptHex, asList(signers), emptyList());
    }

    /**
     * Invokes a script.
     * <p>
     * The witnesses are attached to the signers at the same index. This allows, e.g., the {@code verify} method of a
     * contract signer to be evaluated during the invocation.
     *
     * @param scriptHex the script to invoke.
     * @param signers   the signers.
     * @param witnesses the witnesses of the signers. Must be empty or have the same size as {@code signers}.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeScript> invokeScript(String scriptHex, List<Signer> signers, List<Witness> witnesses) {
        String scriptBase64 = Base64.encode(scriptHex);
        return new Request<>(
                "invokescript",
                asList(scriptBase64, toTransactionSigners(signers, witnesses)),
                neow3jService,
                NeoInvokeScript.class);
    }

    /**
     * Invokes a script.
     * <p>
     * Includes diagnostics from the invocation.
     *
     * @param scriptHex the script to invoke.
     * @param signers   the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeScript> invokeScriptDiagnostics(String scriptHex, Signer... signers) {
        return invokeScriptDiagnostics(scriptHex, asList(signers), emptyList());
    }

    /**
     * Invokes a script.
     * <p>
     * Includes diagnostics from the invocation. The witnesses are attached to the signers at the same index.
     *
     * @param scriptHex the script to invoke.
     * @param signers   the signers.
     * @param witnesses the witnesses of the signers. Must be empty or have the same size as {@code signers}.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeScript> invokeScriptDiagnostics(String scriptHex, List<Signer> signers,
            List<Witness> witnesses) {

        String scriptBase64 = Base64.encode(scriptHex);
        return new Request<>(
                "invokescript",
                asList(scriptBase64, toTransactionSigners(signers, witnesses), true),
                neow3jService,
                NeoInvokeScript.class);
    }

    private static List<TransactionSigner> toTransactionSigners(List<Signer> signers, List<Witness> witnesses) {
        if (witnesses.isEmpty()) {
            return signers.stream().map(TransactionSigner::new).collect(Collectors.toList());
        }
        if (witnesses.size() != signers.size()) {
            throw new IllegalArgumentException(String.format("The number of witnesses (%d) must match the number " +
                    "of signers (%d).", witnesses.size(), signers.size()));
        }
        return IntStream.range(0, signers.size())
                .mapToObj(i -> new TransactionSigner(signers.get(i), witnesses.get(i)))
                .collect(Collectors.toList());
    }

    /**
     * Returns the results from an iterator.
     * <p>
     * The results are limited to {@code count} items. If {@code count} is greater than {@code MaxIteratorResultItems}
     * in the Neo Node's configuration file, this request fails.
     * <p>
     * By sending the same request multiple times, the iterator advances and returns the remaining results. For
     * example, in case there are more than {@code count} items, sending the same request multiple times allows to
     * retrive all stack items in the iterator.
     * <p>
     * The session of an iterator is only available for a limited time. Since Neo 3.11, a Neo node expires a session
     * once it is older than {@code SessionExpirationTime} (RpcServer configuration, 60 seconds by default), at the
     * latest after twice that time. Traversing the iterator no longer extends its lifetime. A node also limits the
     * number of open sessions ({@code MaxSessions}, 100 by default) and refuses an invocation that would open
     * another one while the limit is reached. So, terminate sessions that are no longer needed.
     *
     * @param sessionId  the session id.
     * @param iteratorId the iterator id.
     * @param count      the maximal number of stack items returned.
     * @return the request object.
     */
    @Override
    public Request<?, NeoTraverseIterator> traverseIterator(String sessionId, String iteratorId, int count) {
        return new Request<>(
                "traverseiterator",
                asList(sessionId, iteratorId, count),
                neow3jService,
                NeoTraverseIterator.class);
    }

    /**
     * Terminates an open session.
     *
     * @param sessionId the session id.
     * @return the request object.
     */
    @Override
    public Request<?, NeoTerminateSession> terminateSession(String sessionId) {
        return new Request<>(
                "terminatesession",
                asList(sessionId),
                neow3jService,
                NeoTerminateSession.class);
    }

    /**
     * Invokes a contract in verification mode.
     * <p>
     * Requires an open wallet on the Neo node that contains the accounts for the signers.
     *
     * @param contractHash the contract hash.
     * @param methodParams a list of parameters of the verify function.
     * @param signers      the signers.
     * @return the request object.
     */
    @Override
    public Request<?, NeoInvokeContractVerify> invokeContractVerify(Hash160 contractHash,
            List<ContractParameter> methodParams, Signer... signers) {

        if (methodParams == null) {
            methodParams = new ArrayList<>();
        }
        List<TransactionSigner> txSigners = stream(signers)
                .map(TransactionSigner::new)
                .collect(Collectors.toList());
        return new Request<>(
                "invokecontractverify",
                asList(contractHash, methodParams, txSigners),
                neow3jService,
                NeoInvokeContractVerify.class);
    }

    /**
     * Gets the unclaimed GAS of the account with the specified script hash.
     *
     * @param scriptHash the account's script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetUnclaimedGas> getUnclaimedGas(Hash160 scriptHash) {
        return new Request<>(
                "getunclaimedgas",
                asList(scriptHash.toAddress()),
                neow3jService,
                NeoGetUnclaimedGas.class);
    }

    // endregion SmartContract Methods
    // region Utilities Methods

    /**
     * Gets a list of plugins loaded by the node.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoListPlugins> listPlugins() {
        return new Request<>(
                "listplugins",
                emptyList(),
                neow3jService,
                NeoListPlugins.class);
    }

    /**
     * Verifies whether the address is a valid NEO address.
     *
     * @param address the address to verify.
     * @return the request object.
     */
    @Override
    public Request<?, NeoValidateAddress> validateAddress(String address) {
        return new Request<>(
                "validateaddress",
                asList(address),
                neow3jService,
                NeoValidateAddress.class);
    }

    // endregion Utilities Methods
    // region Wallet Methods

    /**
     * Closes the current wallet.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoCloseWallet> closeWallet() {
        return new Request<>(
                "closewallet",
                emptyList(),
                neow3jService,
                NeoCloseWallet.class);
    }

    /**
     * Exports the private key of the specified script hash.
     *
     * @param scriptHash the account's script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoDumpPrivKey> dumpPrivKey(Hash160 scriptHash) {
        return new Request<>(
                "dumpprivkey",
                asList(scriptHash.toAddress()),
                neow3jService,
                NeoDumpPrivKey.class);
    }

    /**
     * Gets the wallet balance of the corresponding token.
     *
     * @param tokenHash the token hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetWalletBalance> getWalletBalance(Hash160 tokenHash) {
        return new Request<>(
                "getwalletbalance",
                asList(tokenHash),
                neow3jService,
                NeoGetWalletBalance.class);
    }

    /**
     * Creates a new address.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNewAddress> getNewAddress() {
        return new Request<>(
                "getnewaddress",
                emptyList(),
                neow3jService,
                NeoGetNewAddress.class);
    }

    /**
     * Gets the amount of unclaimed GAS in the wallet.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetWalletUnclaimedGas> getWalletUnclaimedGas() {
        return new Request<>(
                "getwalletunclaimedgas",
                emptyList(),
                neow3jService,
                NeoGetWalletUnclaimedGas.class);
    }

    /**
     * Imports a private key to the wallet.
     *
     * @param privateKeyInWIF the private key in WIF-format.
     * @return the request object.
     */
    @Override
    public Request<?, NeoImportPrivKey> importPrivKey(String privateKeyInWIF) {
        return new Request<>(
                "importprivkey",
                asList(privateKeyInWIF),
                neow3jService,
                NeoImportPrivKey.class);
    }

    /**
     * Calculates the network fee for the specified transaction.
     *
     * @param txHex the transaction in hexadecimal.
     * @return the request object.
     */
    @Override
    public Request<?, NeoCalculateNetworkFee> calculateNetworkFee(String txHex) {
        return new Request<>(
                "calculatenetworkfee",
                asList(Base64.encode(txHex)),
                neow3jService,
                NeoCalculateNetworkFee.class);
    }

    /**
     * Lists all the addresses in the current wallet.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoListAddress> listAddress() {
        return new Request<>(
                "listaddress",
                emptyList(),
                neow3jService,
                NeoListAddress.class);
    }

    /**
     * Signs a message with all standard accounts in the opened wallet.
     * <p>
     * This signs the generated message payload directly. Use {@link #signMessage(String, boolean)} with
     * {@code avoidSignatureReplay} set to {@code true} to sign a network-specific replay-protected digest instead.
     * The payload is built from the UTF-8 bytes of the generated salt concatenated with {@code message}.
     *
     * @param message the message to sign.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSignMessage> signMessage(String message) {
        return signMessage(message, false);
    }

    /**
     * Signs a message with all standard accounts in the opened wallet.
     * <p>
     * If {@code avoidSignatureReplay} is {@code false}, the node signs the generated message payload directly. If it
     * is {@code true}, the node signs a network-specific digest instead, equivalent to
     * {@code SHA256(network || Hash256(payload))}. This prevents the produced signatures from being replayed on a
     * different Neo network. The payload is built from the UTF-8 bytes of the generated salt concatenated with
     * {@code message}.
     *
     * @param message              the message to sign.
     * @param avoidSignatureReplay whether to sign a network-specific replay-protected digest instead of the raw
     *                             payload.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSignMessage> signMessage(String message, boolean avoidSignatureReplay) {
        return new Request<>(
                "signmsg",
                asList(message, avoidSignatureReplay),
                neow3jService,
                NeoSignMessage.class);
    }

    /**
     * Verifies a message signature generated by {@link #signMessage(String)}.
     * <p>
     * This verifies the signature against the generated message payload directly. Use
     * {@link #verifyMessage(String, String, String, String, boolean)} with {@code avoidSignatureReplay} set to
     * {@code true} to verify a network-specific replay-protected digest instead. The payload is rebuilt from the UTF-8
     * bytes of {@code salt} concatenated with {@code message}.
     *
     * @param message   the original message that was signed.
     * @param signature the signature in hexadecimal format.
     * @param publicKey the compressed public key in hexadecimal format.
     * @param salt      the salt in hexadecimal format.
     * @return the request object.
     */
    @Override
    public Request<?, NeoVerifyMessage> verifyMessage(String message, String signature, String publicKey, String salt) {
        return verifyMessage(message, signature, publicKey, salt, false);
    }

    /**
     * Verifies a message signature generated by {@link #signMessage(String, boolean)}.
     * <p>
     * If {@code avoidSignatureReplay} is {@code false}, the node verifies the signature against the generated message
     * payload directly. If it is {@code true}, the node verifies the signature against a network-specific digest
     * instead, equivalent to {@code SHA256(network || Hash256(payload))}. The payload is rebuilt from the UTF-8 bytes
     * of {@code salt} concatenated with {@code message}.
     *
     * @param message              the original message that was signed.
     * @param signature            the signature in hexadecimal format.
     * @param publicKey            the compressed public key in hexadecimal format.
     * @param salt                 the salt in hexadecimal format.
     * @param avoidSignatureReplay whether to verify a network-specific replay-protected digest instead of the raw
     *                             payload.
     * @return the request object.
     */
    @Override
    public Request<?, NeoVerifyMessage> verifyMessage(String message, String signature, String publicKey, String salt,
            boolean avoidSignatureReplay) {
        return new Request<>(
                "verifymsg",
                asList(message, signature, publicKey, salt, avoidSignatureReplay),
                neow3jService,
                NeoVerifyMessage.class);
    }

    /**
     * Opens the specified wallet.
     *
     * @param walletPath the wallet file path.
     * @param password   the password for the wallet.
     * @return the request object.
     */
    @Override
    public Request<?, NeoOpenWallet> openWallet(String walletPath, String password) {
        return new Request<>(
                "openwallet",
                asList(walletPath, password),
                neow3jService,
                NeoOpenWallet.class);
    }

    /**
     * Transfers an amount of a token from an account to another account.
     *
     * @param tokenHash the token hash of the NEP-17 contract.
     * @param from      the transferring account's script hash.
     * @param to        the recipient.
     * @param amount    the transfer amount in base units.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendFrom> sendFrom(Hash160 tokenHash, Hash160 from, Hash160 to, BigInteger amount) {
        return new Request<>(
                "sendfrom",
                asList(tokenHash, from.toAddress(), to.toAddress(), amount),
                neow3jService,
                NeoSendFrom.class);
    }

    /**
     * Transfers an amount of a token from an account to another account.
     *
     * @param from        the transferring account's script hash.
     * @param txSendToken a {@link TransactionSendToken} object containing the token hash, the transferring account's
     *                    script hash and the transfer amount.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendFrom> sendFrom(Hash160 from, TransactionSendToken txSendToken) {
        return sendFrom(txSendToken.getToken(), from, Hash160.fromAddress(txSendToken.getAddress()),
                txSendToken.getValue());
    }

    /**
     * Initiates multiple transfers to multiple accounts from the open wallet in a transaction.
     *
     * @param txSendTokens a list of {@link TransactionSendToken} objects, that each contains the token hash, the
     *                     recipient and the transfer amount.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendMany> sendMany(List<TransactionSendToken> txSendTokens) {
        return new Request<>(
                "sendmany",
                asList(txSendTokens.stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList())),
                neow3jService,
                NeoSendMany.class);
    }

    /**
     * Initiates multiple transfers to multiple accounts from one specific account in a transaction.
     *
     * @param from         the transferring account's script hash.
     * @param txSendTokens a list of {@link TransactionSendToken} objects, that each contains the token hash, the
     *                     recipient and the transfer amount.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendMany> sendMany(Hash160 from, List<TransactionSendToken> txSendTokens) {
        return new Request<>(
                "sendmany",
                asList(from.toAddress(),
                        txSendTokens.stream()
                                .filter(Objects::nonNull)
                                .collect(Collectors.toList())),
                neow3jService,
                NeoSendMany.class);
    }

    /**
     * Transfers an amount of a token to another account.
     *
     * @param tokenHash the token hash of the NEP-17 contract.
     * @param to        the recipient.
     * @param amount    the transfer amount in base units.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendToAddress> sendToAddress(Hash160 tokenHash, Hash160 to, BigInteger amount) {
        return new Request<>(
                "sendtoaddress",
                Stream.of(tokenHash, to.toAddress(), amount)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()),
                neow3jService,
                NeoSendToAddress.class);
    }

    /**
     * Transfers an amount of a token asset to another address.
     *
     * @param txSendToken a {@link TransactionSendToken} object containing the token hash, the recipient and the
     *                    transfer amount.
     * @return the request object.
     */
    @Override
    public Request<?, NeoSendToAddress> sendToAddress(TransactionSendToken txSendToken) {
        return sendToAddress(txSendToken.getToken(), Hash160.fromAddress(txSendToken.getAddress()),
                txSendToken.getValue());
    }

    /**
     * Signs a transaction {@link ContractParametersContext} using the currently opened wallet.
     *
     * @param context the transaction signature context to sign.
     * @return the request object that returns the updated {@link ContractParametersContext}.
     */
    @Override
    public Request<?, NeoSign> sign(ContractParametersContext context) {
        return new Request<>(
                "sign",
                asList(context),
                neow3jService,
                NeoSign.class);
    }

    /**
     * Attempt to cancel a transaction that has been sent to the network if it is not yet confirmed. This is achieved by
     * creating a conflicting transaction (using the 'conflicts' transaction attribute). The conflicting transaction
     * has a minimally higher network fee than the transaction to cancel. You can also add an extra network fee to boost
     * priority. At least one of the signers has to overlap with the signers on the transaction to be cancelled.
     * The first signer will be used to pay for GAS costs.
     *
     * @param txHash   the hash of the transaction to cancel.
     * @param signers  the signers used to perform the cancellation.
     * @param extraFee an extra network fee to boost priority of the cancellation transaction. Pass the fee in fractions
     *                 of GAS. Pass null if you don't want to add an extra fee.
     * @return the request object.
     */
    public Request<?, NeoCancelTransaction> cancelTransaction(Hash256 txHash, List<Hash160> signers,
            BigInteger extraFee) {

        if (txHash == null) {
            throw new IllegalArgumentException("txHash must not be null");
        }
        if (signers.isEmpty()) {
            throw new IllegalArgumentException("signers must not be empty");
        }
        List<String> signerAddresses = signers.stream().map(Hash160::toAddress).collect(Collectors.toList());
        List<Object> params = asList(txHash, signerAddresses, extraFee != null ? extraFee.toString() : null);
        return new Request<>(
                "canceltransaction",
                params,
                neow3jService,
                NeoCancelTransaction.class);
    }

    // endregion Wallet Methods
    // region ApplicationLogs

    /**
     * Gets the application logs of the specified transaction hash.
     *
     * @param txHash the transaction hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetApplicationLog> getApplicationLog(Hash256 txHash) {
        return new Request<>(
                "getapplicationlog",
                asList(txHash),
                neow3jService,
                NeoGetApplicationLog.class);
    }

    // endregion ApplicationLogs
    // region DeferredRelay

    /**
     * Returns NotYetValid transactions queued by the connected node's DeferredRelay plugin and its settings.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetPendingValidUntilRelay> getPendingValidUntilRelay() {
        return new Request<>(
                "getpendingvaliduntilrelay",
                emptyList(),
                neow3jService,
                NeoGetPendingValidUntilRelay.class);
    }

    /**
     * Gets a queued NotYetValid transaction by hash from the connected node's DeferredRelay queue.
     *
     * @param txHash the transaction hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetPendingTransaction> getPendingTransaction(Hash256 txHash) {
        return new Request<>(
                "getrawpendingtx",
                asList(txHash, true),
                neow3jService,
                NeoGetPendingTransaction.class);
    }

    /**
     * Gets a Base64-encoded queued NotYetValid transaction by hash from the connected node's DeferredRelay queue.
     *
     * @param txHash the transaction hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetRawPendingTransaction> getRawPendingTransaction(Hash256 txHash) {
        return new Request<>(
                "getrawpendingtx",
                asList(txHash, false),
                neow3jService,
                NeoGetRawPendingTransaction.class);
    }

    // endregion
    // region TokenTracker NEP-17

    /**
     * Gets the balance of all NEP-17 token assets in the specified script hash.
     *
     * @param scriptHash the account's script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep17Balances> getNep17Balances(Hash160 scriptHash) {
        return new Request<>(
                "getnep17balances",
                asList(scriptHash.toAddress()),
                neow3jService,
                NeoGetNep17Balances.class);
    }

    /**
     * Gets all the NEP-17 transaction information occurred in the specified script hash.
     *
     * @param scriptHash the account's script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep17Transfers> getNep17Transfers(Hash160 scriptHash) {
        return new Request<>(
                "getnep17transfers",
                asList(scriptHash.toAddress()),
                neow3jService,
                NeoGetNep17Transfers.class);
    }

    /**
     * Gets all the NEP17 transaction information occurred in the specified script hash since the specified time.
     *
     * @param scriptHash the account's script hash.
     * @param from       the timestamp transactions occurred since.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep17Transfers> getNep17Transfers(Hash160 scriptHash, Date from) {
        return new Request<>(
                "getnep17transfers",
                asList(scriptHash.toAddress(), from.getTime()),
                neow3jService,
                NeoGetNep17Transfers.class);
    }

    /**
     * Gets all the NEP17 transaction information occurred in the specified script hash in the specified time range.
     *
     * @param scriptHash the account's script hash.
     * @param from       the start timestamp.
     * @param until      the end timestamp.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep17Transfers> getNep17Transfers(Hash160 scriptHash, Date from, Date until) {
        return new Request<>(
                "getnep17transfers",
                asList(scriptHash.toAddress(), from.getTime(), until.getTime()),
                neow3jService,
                NeoGetNep17Transfers.class);
    }

    // endregion TokenTracker NEP-17
    // region TokenTracker NEP-11

    /**
     * Gets all NEP-11 balances of the specified account.
     *
     * @param scriptHash the account's script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep11Balances> getNep11Balances(Hash160 scriptHash) {
        return new Request<>(
                "getnep11balances",
                asList(scriptHash.toAddress()),
                neow3jService,
                NeoGetNep11Balances.class);
    }

    /**
     * Gets all NEP-11 transaction of the given account.
     *
     * @param scriptHash the account's script hash.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep11Transfers> getNep11Transfers(Hash160 scriptHash) {
        return new Request<>(
                "getnep11transfers",
                asList(scriptHash.toAddress()),
                neow3jService,
                NeoGetNep11Transfers.class);
    }

    /**
     * Gets all NEP-11 transaction of the given account since the given time.
     *
     * @param scriptHash the account's script hash.
     * @param from       the date from when to report transactions.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep11Transfers> getNep11Transfers(Hash160 scriptHash, Date from) {
        return new Request<>(
                "getnep11transfers",
                asList(scriptHash.toAddress(), from.getTime()),
                neow3jService,
                NeoGetNep11Transfers.class);
    }

    /**
     * Gets all NEP-11 transactions of the given account in the time span between {@code from} and {@code to}.
     *
     * @param scriptHash the account's script hash.
     * @param from       the start timestamp.
     * @param to         the end timestamp.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep11Transfers> getNep11Transfers(Hash160 scriptHash, Date from, Date to) {
        return new Request<>(
                "getnep11transfers",
                asList(scriptHash.toAddress(), from.getTime(), to.getTime()),
                neow3jService,
                NeoGetNep11Transfers.class);
    }

    /**
     * Gets the properties of the token with {@code tokenId} from the NEP-11 contract with {@code scriptHash}.
     * <p>
     * The properties are a mapping from the property name string to the value string. The value is plain text if the
     * key is one of the properties defined in the NEP-11 standard. Otherwise, the value is a Base64-encoded byte array.
     * <p>
     * To receive custom property values that consist of nested types (e.g., Maps or Arrays) use {@link #invokeFunction}
     * to directly invoke the method {@code properties} of the NEP-11 smart contract.
     *
     * @param scriptHash the script hash of the token contract.
     * @param tokenId    the ID of the token as a hexadecimal string.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetNep11Properties> getNep11Properties(Hash160 scriptHash, String tokenId) {
        return new Request<>(
                "getnep11properties",
                asList(scriptHash.toAddress(), tokenId),
                neow3jService,
                NeoGetNep11Properties.class);
    }

    // endregion TokenTracker NEP-11
    // region StateService

    /**
     * Gets the state root by the block height.
     *
     * @param blockIndex the block index.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetStateRoot> getStateRoot(Long blockIndex) {
        return new Request<>(
                "getstateroot",
                asList(blockIndex),
                neow3jService,
                NeoGetStateRoot.class);
    }

    /**
     * Gets the proof based on the root hash, the contract hash and the storage key.
     *
     * @param rootHash      the root hash.
     * @param contractHash  the contract hash.
     * @param storageKeyHex the storage key.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetProof> getProof(Hash256 rootHash, Hash160 contractHash, String storageKeyHex) {
        return new Request<>(
                "getproof",
                asList(rootHash, contractHash, Base64.encode(storageKeyHex)),
                neow3jService,
                NeoGetProof.class);
    }

    /**
     * Verifies the proof data and gets the value of the storage corresponding to the key.
     *
     * @param rootHash     the root hash.
     * @param proofDataHex the proof data of the state root.
     * @return the request object.
     */
    @Override
    public Request<?, NeoVerifyProof> verifyProof(Hash256 rootHash, String proofDataHex) {
        return new Request<>(
                "verifyproof",
                asList(rootHash, Base64.encode(proofDataHex)),
                neow3jService,
                NeoVerifyProof.class);
    }

    /**
     * Gets the state root height.
     *
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetStateHeight> getStateHeight() {
        return new Request<>(
                "getstateheight",
                emptyList(),
                neow3jService,
                NeoGetStateHeight.class);
    }

    /**
     * Gets the state.
     *
     * @param rootHash     the root hash.
     * @param contractHash the contract hash.
     * @param keyHex       the storage key.
     * @return the request object.
     */
    @Override
    public Request<?, NeoGetState> getState(Hash256 rootHash, Hash160 contractHash, String keyHex) {
        return new Request<>(
                "getstate",
                asList(rootHash, contractHash, Base64.encode(keyHex)),
                neow3jService,
                NeoGetState.class);
    }

    /**
     * Gets a list of states that match the provided key prefix.
     * <p>
     * Includes proofs of the first and last entry.
     *
     * @param rootHash             the root hash.
     * @param contractHash         the contract hash.
     * @param keyPrefixHex         the key prefix.
     * @param startKeyHex          the start key.
     * @param countFindResultItems the number of results. An upper limit is defined in the Neo core.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStates> findStates(Hash256 rootHash, Hash160 contractHash, String keyPrefixHex,
            String startKeyHex, Integer countFindResultItems) {

        List<Comparable<? extends Comparable<?>>> parameters =
                asList(rootHash, contractHash, Base64.encode(keyPrefixHex));
        if (startKeyHex != null && countFindResultItems != null) {
            parameters = asList(rootHash, contractHash, Base64.encode(keyPrefixHex), Base64.encode(startKeyHex),
                    countFindResultItems);
        } else if (countFindResultItems != null) {
            parameters = asList(rootHash, contractHash, Base64.encode(keyPrefixHex), "", countFindResultItems);
        } else if (startKeyHex != null) {
            parameters = asList(rootHash, contractHash, Base64.encode(keyPrefixHex), Base64.encode(startKeyHex));
        }

        return new Request<>(
                "findstates",
                parameters,
                neow3jService,
                NeoFindStates.class);
    }

    /**
     * Gets a list of states that match the provided key prefix.
     * <p>
     * Includes proofs of the first and last entry.
     *
     * @param rootHash     the root hash.
     * @param contractHash the contract hash.
     * @param keyPrefixHex the key prefix.
     * @param startKeyHex  the start key.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStates> findStates(Hash256 rootHash, Hash160 contractHash, String keyPrefixHex,
            String startKeyHex) {
        return findStates(rootHash, contractHash, keyPrefixHex, startKeyHex, null);
    }

    /**
     * Gets a list of states that match the provided key prefix.
     * <p>
     * Includes proofs of the first and last entry.
     *
     * @param rootHash             the root hash.
     * @param contractHash         the contract hash.
     * @param keyPrefixHex         the key prefix.
     * @param countFindResultItems the number of results. An upper limit is defined in the Neo core.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStates> findStates(Hash256 rootHash, Hash160 contractHash, String keyPrefixHex,
            Integer countFindResultItems) {
        return findStates(rootHash, contractHash, keyPrefixHex, null, countFindResultItems);
    }

    /**
     * Gets a list of states that match the provided key prefix.
     * <p>
     * Includes proofs of the first and last entry.
     *
     * @param rootHash     the root hash.
     * @param contractHash the contract hash.
     * @param keyPrefixHex the key prefix.
     * @return the request object.
     */
    @Override
    public Request<?, NeoFindStates> findStates(Hash256 rootHash, Hash160 contractHash, String keyPrefixHex) {
        return findStates(rootHash, contractHash, keyPrefixHex, null, null);
    }

    // endregion TokenTracker NEP-11
    // region Neow3j Rx Convenience Methods

    /**
     * Creates an {@link Observable} that emits newly created blocks on the blockchain.
     *
     * @param fullTransactionObjects if full {@link Transaction} objects should be provided in the {@link NeoBlock}
     *                               responses.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> blockObservable(boolean fullTransactionObjects) {
        return neow3jRx.blockObservable(fullTransactionObjects, getPollingInterval());
    }

    /**
     * Creates an {@link Observable} that emits all blocks with a block number in the specified range.
     *
     * @param startBlock             the block number to commence with.
     * @param endBlock               the block number to finish with.
     * @param fullTransactionObjects if full {@link Transaction} objects should be provided in the {@link NeoBlock}
     *                               responses.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> replayBlocksObservable(BigInteger startBlock, BigInteger endBlock,
            boolean fullTransactionObjects) {
        return neow3jRx.replayBlocksObservable(startBlock, endBlock, fullTransactionObjects, true);
    }

    /**
     * Creates an {@link Observable} that emits all blocks with a block number in the specified range.
     *
     * @param startBlock             the block number to commence with.
     * @param endBlock               the block number to finish with.
     * @param fullTransactionObjects if true, provides transactions embedded in blocks, otherwise transaction hashes.
     * @param ascending              if true, emits blocks in ascending order between range, otherwise, in descending
     *                               order.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> replayBlocksObservable(BigInteger startBlock, BigInteger endBlock,
            boolean fullTransactionObjects, boolean ascending) {
        return neow3jRx.replayBlocksObservable(startBlock, endBlock, fullTransactionObjects, ascending);
    }

    /**
     * Creates an {@link Observable} that emits all blocks from the requested block number to the most current. Once
     * it has emitted the most current block, it starts emitting new blocks as they are produced by the Neo blockchain.
     *
     * @param startBlock             the block number we wish to request from.
     * @param fullTransactionObjects if full {@link Transaction} objects should be provided in the {@link NeoBlock}
     *                               responses.
     * @param onCompleteObservable   a subsequent Observable that should be run once the latest block was caught up
     *                               with.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> catchUpToLatestBlockObservable(BigInteger startBlock, boolean fullTransactionObjects,
            Observable<NeoGetBlock> onCompleteObservable) {
        return neow3jRx.catchUpToLatestBlockObservable(startBlock, fullTransactionObjects, onCompleteObservable);
    }

    /**
     * Creates an {@link Observable} that emits blocks starting at {@code startBlockNumber} up to the most recent
     * block and then stops.
     *
     * @param startBlock             the block number of the first block that should be emitted.
     * @param fullTransactionObjects if full {@link Transaction} objects should be provided in the {@link NeoBlock}
     *                               responses.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> catchUpToLatestBlockObservable(BigInteger startBlock,
            boolean fullTransactionObjects) {
        return neow3jRx.catchUpToLatestBlockObservable(startBlock, fullTransactionObjects, Observable.empty());
    }

    /**
     * Creates an {@link Observable} that emits all blocks from the requested block number to the most current. Once
     * it has emitted the most current block, it starts emitting new blocks as they are produced by the Neo blockchain.
     *
     * @param startBlock             the block number of the first block that should be emitted.
     * @param fullTransactionObjects if full {@link Transaction} objects should be provided in the {@link NeoBlock}
     *                               responses.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> catchUpToLatestAndSubscribeToNewBlocksObservable(BigInteger startBlock,
            boolean fullTransactionObjects) {
        return neow3jRx.catchUpToLatestAndSubscribeToNewBlocksObservable(startBlock, fullTransactionObjects,
                getPollingInterval());
    }

    /**
     * Creates an {@link Observable} that emits new blocks as they are produced by the Neo blockchain (starting from
     * the latest block).
     *
     * @param fullTransactionObjects if full {@link Transaction} objects should be provided in the {@link NeoBlock}
     *                               responses.
     * @return the {@link Observable}.
     */
    @Override
    public Observable<NeoGetBlock> subscribeToNewBlocksObservable(boolean fullTransactionObjects) {
        return neow3jRx.blockObservable(fullTransactionObjects, getPollingInterval());
    }

    /**
     * Shuts down the scheduled executor service and the neow3j service.
     */
    @Override
    public void shutdown() {
        getScheduledExecutorService().shutdown();
        try {
            neow3jService.close();
        } catch (IOException e) {
            throw new RuntimeException("Failed to close neow3j service", e);
        }
    }

    // endregion Neow3j Rx Convenience Methods

}
