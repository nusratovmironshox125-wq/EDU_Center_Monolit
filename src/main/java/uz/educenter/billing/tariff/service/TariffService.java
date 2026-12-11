package uz.educenter.billing.tariff.service;

import uz.educenter.billing.tariff.dto.TariffRequest;
import uz.educenter.billing.tariff.dto.TariffResponse;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface TariffService {

    List<TariffResponse> list();

    TariffResponse create(TariffRequest request);

    /** Tariff for the period, or the course price from the group replica. */
    BigDecimal monthlyPrice(UUID groupId, YearMonth period);
}
