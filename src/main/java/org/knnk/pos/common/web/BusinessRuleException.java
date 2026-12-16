package org.knnk.pos.common.web;

/** A request that is well-formed but violates a business rule (e.g. insufficient stock). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
