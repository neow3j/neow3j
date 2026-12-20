package io.neow3j.protocol.core.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import io.neow3j.crypto.Base64;
import io.neow3j.protocol.core.Response;
import io.neow3j.protocol.exceptions.RpcResponseErrorException;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;

import static io.neow3j.utils.Numeric.toHexString;

public class NeoFindStorage extends Response<NeoFindStorage.FoundStorage> {

    /**
     * @return the result.
     * @throws RpcResponseErrorException if the Neo node returned an error.
     */
    public FoundStorage getFoundStorage() {
        return getResult();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FoundStorage {

        @JsonProperty("truncated")
        private Boolean truncated;

        // A number on nodes that page by index and a base64-encoded storage key on nodes that page by key.
        @JsonProperty("next")
        private JsonNode next;

        @JsonProperty("results")
        private List<ContractStorageEntry> storageEntries;

        public FoundStorage() {
        }

        /**
         * @return true, if the list of storageEntries is truncated. False, otherwise.
         */
        public Boolean isTruncated() {
            return truncated;
        }

        /**
         * Gets the index to start from to find more storage entries.
         * <p>
         * Only nodes that page by index return it (Neo up to 3.10.2, NeoGo up to 0.123.0). Nodes that page by
         * storage key return a key instead, see {@link #getNextKeyHex()}.
         *
         * @return the next index, or {@code null} if the node returned a storage key.
         * @deprecated Since 3.25.2, use {@link #getNextKeyHex()}. Scheduled for removal in 3.26.0.
         */
        @Deprecated
        public BigInteger getNext() {
            return next != null && next.isIntegralNumber() ? next.bigIntegerValue() : null;
        }

        /**
         * Gets the storage key to start after to find more storage entries. It is the key of the last returned
         * entry. Pass it as the start key in the next {@code findStorage} request.
         * <p>
         * Only nodes that page by storage key return it (Neo 3.11 and later, NeoGo 0.124.0 and later).
         * <p>
         * Only use the key if {@link #isTruncated()} is true. If a start key was given and no entries follow it,
         * the value depends on the node: a Neo node returns that start key again, while a NeoGo node returns it
         * without the prefix (nothing if the start key equals the prefix).
         *
         * @return the key as hexadecimal, or {@code null} if the node returned an index or no key.
         */
        public String getNextKeyHex() {
            if (next == null || !next.isTextual() || next.asText().isEmpty()) {
                return null;
            }
            return toHexString(Base64.decode(next.asText()));
        }

        /**
         * @return the found storage entries.
         */
        public List<ContractStorageEntry> getStorageEntries() {
            return storageEntries;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof FoundStorage)) return false;

            FoundStorage that = (FoundStorage) o;
            return Objects.equals(isTruncated(), that.isTruncated()) &&
                    Objects.equals(next, that.next) &&
                    Objects.equals(getStorageEntries(), that.getStorageEntries());
        }

        @Override
        public int hashCode() {
            return Objects.hash(isTruncated(), next, getStorageEntries());
        }

        @Override
        public String toString() {
            return "FoundStorage{" +
                    "truncated=" + isTruncated() +
                    ", next=" + next +
                    ", results=" + getStorageEntries() +
                    '}';
        }

    }

}
