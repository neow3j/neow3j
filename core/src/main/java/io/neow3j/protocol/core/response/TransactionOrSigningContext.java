package io.neow3j.protocol.core.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.neow3j.transaction.ContractParametersContext;

import java.util.Map;
import java.util.Objects;

/**
 * The result of the RPC methods {@code sendfrom}, {@code sendmany}, {@code sendtoaddress} and
 * {@code canceltransaction}.
 * <p>
 * If the node's wallet can provide all required signatures, the node relays the transaction and returns it. Otherwise,
 * it returns a signing context (a {@link ContractParametersContext}) that still needs further signatures. Use
 * {@link #isSigningContext()} to check which one was returned and {@link #getSigningContext()} to get the signing
 * context. The context can be passed to the RPC {@code sign} and {@code relay} methods.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionOrSigningContext extends Transaction {

    @JsonProperty("type")
    private String type;

    @JsonProperty("data")
    private String data;

    @JsonProperty("items")
    private Map<String, ContractParametersContext.ContextItem> items;

    @JsonProperty("network")
    private Long network;

    public TransactionOrSigningContext() {
    }

    /**
     * @return true if the node returned a signing context instead of a relayed transaction. False otherwise.
     */
    public boolean isSigningContext() {
        return type != null && data != null && items != null && network != null;
    }

    /**
     * Gets the signing context returned by the node if it could not provide all required signatures.
     *
     * @return the signing context.
     * @throws IllegalStateException if the node returned a transaction instead of a signing context.
     */
    public ContractParametersContext getSigningContext() {
        if (!isSigningContext()) {
            throw new IllegalStateException("The node returned a transaction, not a signing context.");
        }
        String hash = getHash() == null ? null : getHash().toString();
        return new ContractParametersContext(hash, data, items, network);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass() || !super.equals(o)) {
            return false;
        }
        TransactionOrSigningContext that = (TransactionOrSigningContext) o;
        return Objects.equals(type, that.type) &&
                Objects.equals(data, that.data) &&
                Objects.equals(items, that.items) &&
                Objects.equals(network, that.network);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), type, data, items, network);
    }

    @Override
    public String toString() {
        return "TransactionOrSigningContext{" +
                "transaction=" + super.toString() +
                ", type='" + type + '\'' +
                ", data='" + data + '\'' +
                ", items=" + items +
                ", network=" + network +
                '}';
    }

}
