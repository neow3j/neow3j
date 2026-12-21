package io.neow3j.devpack.contracts;

import io.neow3j.devpack.ByteString;
import io.neow3j.devpack.Hash160;
import io.neow3j.devpack.Iterator;
import io.neow3j.devpack.annotations.CallFlags;
import io.neow3j.devpack.constants.FindOptions;
import io.neow3j.devpack.constants.NativeContract;

import static io.neow3j.devpack.constants.CallFlags.All;
import static io.neow3j.devpack.constants.CallFlags.ReadOnly;

/**
 * Represents an interface to the native TemporaryStorage contract that stores key-value pairs that expire.
 * <p>
 * Each contract has its own temporary storage. The methods without a contract hash parameter work on the temporary
 * storage of the contract that calls them. An entry is stored with an expiration timestamp. Once the timestamp of
 * the current block is greater than that timestamp, the entry can no longer be read, and the node removes it later.
 * <p>
 * Timestamps are in milliseconds and are of type {@code int}, like {@link io.neow3j.devpack.Runtime#getTime()}. In
 * a contract, an {@code int} is not limited to 32 bits, but the Java compiler computes constant expressions with 32
 * bits. A constant time to live of more than about 24.8 days in milliseconds, e.g.,
 * {@code 30 * 24 * 60 * 60 * 1000}, therefore overflows without an error. Write such a value with
 * {@link io.neow3j.devpack.StringLiteralHelper#stringToInt(String)}, e.g., {@code stringToInt("2592000000")}.
 * <p>
 * The contract is available since the Huyao hard fork (Neo 3.11).
 *
 * @since 3.25.2
 */
public class TemporaryStorage extends ContractInterface {

    /**
     * Initializes an interface to the native TemporaryStorage contract.
     */
    public TemporaryStorage() {
        super(NativeContract.TemporaryStorageScriptHash);
    }

    /**
     * Stores the value under the key in the temporary storage of the calling contract. An existing entry under the
     * key is replaced.
     * <p>
     * The invocation fails if {@code validTill} is smaller than the timestamp of the current block or greater than
     * that timestamp plus the maximum time to live set in the native PolicyContract
     * ({@code getTemporaryStorageMaxTTL()}).
     * <p>
     * The GAS cost depends on the size of the entry and on its lifetime.
     *
     * @param key       the key. Its maximum size is 64 bytes.
     * @param value     the value. Its maximum size is 65535 bytes.
     * @param validTill the timestamp in milliseconds until which the entry can be read. Use
     *                  {@link io.neow3j.devpack.Runtime#getTime()} to get the timestamp of the current block.
     */
    @CallFlags(All)
    public native void put(ByteString key, ByteString value, int validTill);

    /**
     * Gets the value stored under the key in the temporary storage of the calling contract.
     *
     * @param key the key.
     * @return the value, or {@code null} if no entry exists under the key or the entry has expired.
     */
    @CallFlags(ReadOnly)
    public native ByteString get(ByteString key);

    /**
     * Gets the value stored under the key in the temporary storage of the given contract.
     * <p>
     * The invocation fails if no contract with the given hash is deployed.
     *
     * @param contract the hash of the contract that owns the entry.
     * @param key      the key.
     * @return the value, or {@code null} if no entry exists under the key or the entry has expired.
     */
    @CallFlags(ReadOnly)
    public native ByteString get(Hash160 contract, ByteString key);

    /**
     * Gets the expiration timestamp of the entry stored under the key in the temporary storage of the calling
     * contract.
     *
     * @param key the key.
     * @return the timestamp in milliseconds until which the entry can be read, or 0 if no entry exists under the key
     * or the entry has expired.
     */
    @CallFlags(ReadOnly)
    public native int getExpiration(ByteString key);

    /**
     * Gets the expiration timestamp of the entry stored under the key in the temporary storage of the given
     * contract.
     * <p>
     * The invocation fails if no contract with the given hash is deployed.
     *
     * @param contract the hash of the contract that owns the entry.
     * @param key      the key.
     * @return the timestamp in milliseconds until which the entry can be read, or 0 if no entry exists under the key
     * or the entry has expired.
     */
    @CallFlags(ReadOnly)
    public native int getExpiration(Hash160 contract, ByteString key);

    /**
     * Deletes the entry stored under the key from the temporary storage of the calling contract. Does nothing if no
     * entry exists under the key.
     *
     * @param key the key.
     */
    @CallFlags(All)
    public native void delete(ByteString key);

    /**
     * Returns an iterator over the entries found under the given key prefix in the temporary storage of the calling
     * contract. Expired entries are left out.
     * <p>
     * The find options control the kind of iterator in the same way as in
     * {@link io.neow3j.devpack.Storage#find(io.neow3j.devpack.ByteStringType, int)}.
     *
     * @param prefix      the key prefix.
     * @param findOptions the find options to control the kind of iterator to return. Use the values of
     *                    {@link FindOptions}.
     * @return an iterator over key, values or key-value pairs found under the given prefix.
     */
    @CallFlags(ReadOnly)
    public native Iterator find(ByteString prefix, int findOptions);

    /**
     * Returns an iterator over the entries found under the given key prefix in the temporary storage of the given
     * contract. Expired entries are left out.
     * <p>
     * The find options control the kind of iterator in the same way as in
     * {@link io.neow3j.devpack.Storage#find(io.neow3j.devpack.ByteStringType, int)}.
     * <p>
     * The invocation fails if no contract with the given hash is deployed.
     *
     * @param contract    the hash of the contract that owns the entries.
     * @param prefix      the key prefix.
     * @param findOptions the find options to control the kind of iterator to return. Use the values of
     *                    {@link FindOptions}.
     * @return an iterator over key, values or key-value pairs found under the given prefix.
     */
    @CallFlags(ReadOnly)
    public native Iterator find(Hash160 contract, ByteString prefix, int findOptions);

    /**
     * Changes the expiration timestamp of the entry stored under the key in the temporary storage of the calling
     * contract. The new timestamp can be later or earlier than the current one.
     * <p>
     * The invocation fails if no entry exists under the key, if the entry has expired, or if {@code validTill} is
     * outside the range described in {@link #put(ByteString, ByteString, int)}.
     *
     * @param key       the key.
     * @param validTill the new timestamp in milliseconds until which the entry can be read.
     */
    @CallFlags(All)
    public native void renew(ByteString key, int validTill);

}
