package com.fastcampus.zdecom.common;

import com.fastcampus.zdecom.model.OrderStatus;

import java.util.EnumMap;
import java.util.Set;

public class OrderStateTransition {

    // VALID_TRANSITION SPECIFICATION
    // Map<key, value> = Map<initialStatus, possibleStatusTarget>
    // PENDING => [CANCELLED, PAID, PAYMENT_FAILED]

    // use case: PENDING !=> SHIPPED ; impossible to work
    private static final EnumMap<OrderStatus, Set<OrderStatus>> VALID_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    // lets define the valid transition specification here
    static {
        VALID_TRANSITIONS.put(OrderStatus.PENDING, Set.of(OrderStatus.CANCELLED, OrderStatus.PAID, OrderStatus.PAYMENT_FAILED));
        VALID_TRANSITIONS.put(OrderStatus.PAID, Set.of(OrderStatus.PAID));
        VALID_TRANSITIONS.put(OrderStatus.CANCELLED, Set.of());
        VALID_TRANSITIONS.put(OrderStatus.SHIPPED, Set.of());
        VALID_TRANSITIONS.put(OrderStatus.PAYMENT_FAILED, Set.of());
    }

    // usecase:
    // PENDING & PAID => return true
    // PAID & SHIPPED => return false
    public static boolean isValidTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        Set<OrderStatus> validNextStates = VALID_TRANSITIONS.get(currentStatus);
        if (validNextStates == null) {
            return false;
        }

        return validNextStates.contains(newStatus);
    }
}
