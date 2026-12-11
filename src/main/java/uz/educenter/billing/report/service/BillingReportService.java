package uz.educenter.billing.report.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.educenter.billing.charge.dto.ChargeResponse;
import uz.educenter.billing.payment.dto.PaymentResponse;
import uz.educenter.billing.report.dto.BinaryFile;
import uz.educenter.billing.report.dto.DebtorRow;
import uz.educenter.billing.report.dto.StatusRow;
import uz.educenter.billing.report.dto.StudentDebtResponse;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

public interface BillingReportService {

    /** Admins see amounts; a teacher sees only the badges of own group (BR-15). */
    List<StatusRow> statuses(UUID groupId, YearMonth period);

    Page<DebtorRow> debtors(UUID groupId, YearMonth period, int minDays, Pageable pageable);

    BinaryFile debtorsCsv(UUID groupId, YearMonth period, int minDays);

    BinaryFile receipt(UUID paymentId);

    List<PaymentResponse> studentPayments(UUID studentId);

    List<ChargeResponse> paymentCalendar(UUID studentId);

    StudentDebtResponse studentDebt(UUID studentId);
}
