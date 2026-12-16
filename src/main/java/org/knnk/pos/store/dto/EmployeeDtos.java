package org.knnk.pos.store.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public class EmployeeDtos {
    public record CreateEmployeeRequest(@NotNull UUID storeId, @NotBlank String firstName, @NotBlank String lastName, @Email @NotBlank String email, @NotBlank String role) {}
    public record EmployeeResponse(UUID id, UUID storeId, String firstName, String lastName, String email, String role, boolean active) {}
}
