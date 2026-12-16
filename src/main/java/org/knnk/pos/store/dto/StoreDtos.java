package org.knnk.pos.store.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public class StoreDtos {
    public record CreateStoreRequest(@NotBlank String code, @NotBlank String name, String address, String timezone) {
    }

    public record StoreResponse(UUID id, String code, String name, String address, String timezone, boolean active) {
    }
}
