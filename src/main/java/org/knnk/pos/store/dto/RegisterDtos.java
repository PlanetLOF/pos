package org.knnk.pos.store.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public class RegisterDtos {
    public record CreateRegisterRequest(@NotNull UUID storeId, @NotBlank String code, @NotBlank String name) {}
    public record RegisterResponse(UUID id, UUID storeId, String code, String name, boolean active) {}
}
