package org.knnk.pos.loyalty.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull; import java.util.UUID;
public class LoyaltyDtos {
    public record CreateCustomerRequest(@NotBlank String firstName, @NotBlank String lastName, String email, String phone) {}
    public record CustomerResponse(UUID id, String firstName, String lastName, String email, String phone) {}
    public record LoyaltyAccountResponse(UUID id, UUID customerId, long points, String tier) {}
    public record PointsRequest(@NotNull UUID customerId, long points, @NotBlank String type, UUID referenceId) {}
    public record PointsTransactionResponse(UUID id, UUID loyaltyAccountId, long points, String type, UUID referenceId) {}
}
