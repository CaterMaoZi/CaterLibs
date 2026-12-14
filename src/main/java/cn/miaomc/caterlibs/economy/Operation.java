package cn.miaomc.caterlibs.economy;

import java.util.Objects;
import java.util.UUID;

/** Durable debit/refund protocol. IDs and bindings are persisted; a missing receipt is not a rejection. */
public final class Operation {
    public static final int ADAPTER_VERSION = 1;

    private Operation() {
    }

    public static void canonicalUuid(String id) {
        if (id == null || id.length() != 36 || !UUID.fromString(id).toString().equals(id)) {
            throw new IllegalArgumentException("Canonical lowercase UUID required");
        }
    }

    public static void currencyId(String currency) {
        if (currency == null || !currency.matches("[a-z0-9_]{1,32}")) {
            throw new IllegalArgumentException("Canonical currency required");
        }
    }

    public static final class Receipt {
        public final Request request;
        public final Status status;
        public final long balanceAfter;
        public final long recordedAt;

        public Receipt(Request request, Status status, long balanceAfter, long recordedAt) {
            this.request = Objects.requireNonNull(request);
            this.status = Objects.requireNonNull(status);
            if (balanceAfter < 0L || recordedAt <= 0L) {
                throw new IllegalArgumentException("Invalid receipt metadata");
            }
            if (request.kind == Kind.DEBIT && status != Status.OK && status != Status.INSUFFICIENT || request.kind == Kind.REFUND && status == Status.INSUFFICIENT) {
                throw new IllegalArgumentException("Status incompatible with request kind");
            }
            this.balanceAfter = balanceAfter;
            this.recordedAt = recordedAt;
        }
    }

    public static final class Request {
        public final Binding binding;
        public final String id;
        public final String currency;
        public final UUID account;
        public final Kind kind;
        public final long amount;
        public final String originalId;

        public Request(Binding binding, String id, String currency, String account, Kind kind, long amount, String originalId) {
            this.binding = Objects.requireNonNull(binding);
            Operation.canonicalUuid(id);
            Operation.currencyId(currency);
            Operation.canonicalUuid(account);
            this.kind = Objects.requireNonNull(kind);
            if (amount <= 0L) {
                throw new IllegalArgumentException("Positive operation amount required");
            }
            if (kind == Kind.DEBIT && originalId != null) {
                throw new IllegalArgumentException("Debit cannot link original");
            }
            if (kind == Kind.REFUND) {
                Operation.canonicalUuid(originalId);
                if (id.equals(originalId)) {
                    throw new IllegalArgumentException("Refund cannot link itself");
                }
            }
            this.id = id;
            this.currency = currency;
            this.account = UUID.fromString(account);
            this.amount = amount;
            this.originalId = originalId;
        }

        public boolean samePayload(Request request) {
            return this.binding.generation.equals(request.binding.generation) && this.binding.adapterVersion == request.binding.adapterVersion && this.id.equals(request.id) && this.currency.equals(request.currency) && this.account.equals(request.account) && this.kind == request.kind && this.amount == request.amount && Objects.equals(this.originalId, request.originalId);
        }
    }

    public static final class Binding {
        public final String generation;
        public final int adapterVersion;

        public Binding(String generation, int adapterVersion) {
            Operation.canonicalUuid(generation);
            if (adapterVersion != ADAPTER_VERSION) {
                throw new IllegalArgumentException("Unsupported adapter version");
            }
            this.generation = generation;
            this.adapterVersion = adapterVersion;
        }
    }

    public enum Status {
        OK,
        INSUFFICIENT,
        MAX_EXCEEDED,
        ORIGINAL_NOT_FOUND,
        ORIGINAL_MISMATCH,
        REFUND_LIMIT;

    }

    public enum Kind {
        DEBIT,
        REFUND;

    }
}
