package org.knnk.pos.payments.gateway;

public record GatewayResult(String providerReference, Status status, String message) {

    public enum Status {
        CAPTURED,
        DECLINED,
        UNAVAILABLE
    }
}
