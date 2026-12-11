package uz.educenter.billing.discount.dto;

import uz.educenter.billing.discount.entity.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record DiscountResponse(UUID id, UUID studentId, DiscountType type, BigDecimal percent, LocalDate validFrom,
                               LocalDate validUntil, String note) {
}
