package uz.educenter.billing.report.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.educenter.billing.charge.dto.ChargeResponse;
import uz.educenter.billing.charge.service.ChargeService;
import uz.educenter.billing.config.BusinessCalendar;
import uz.educenter.billing.domain.Money;
import uz.educenter.billing.payment.dto.PaymentResponse;
import uz.educenter.billing.payment.service.PaymentService;
import uz.educenter.billing.report.dto.BinaryFile;
import uz.educenter.billing.report.dto.DebtorRow;
import uz.educenter.billing.report.dto.StatusRow;
import uz.educenter.billing.report.dto.StudentDebtResponse;
import uz.educenter.billing.report.service.BillingReportService;
import uz.educenter.common.exception.BusinessException;
import uz.educenter.common.groupdirectory.GroupAccessGuard;
import uz.educenter.common.groupdirectory.GroupDirectory;
import uz.educenter.common.groupdirectory.GroupRef;
import uz.educenter.common.groupdirectory.GroupStudent;
import uz.educenter.common.directory.UserDirectory;
import uz.educenter.common.directory.UserProfile;
import uz.educenter.common.security.AuthenticatedUser;
import uz.educenter.common.security.CurrentUserProvider;
import uz.educenter.common.security.Role;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillingReportServiceImpl implements BillingReportService {

    private static final int EXPORT_LIMIT = 10_000;
    private static final String CSV = "text/csv; charset=UTF-8";

    private final ChargeService charges;
    private final PaymentService payments;
    private final GroupDirectory groups;
    private final GroupAccessGuard access;
    private final UserDirectory users;
    private final CurrentUserProvider currentUser;
    private final BusinessCalendar calendar;
    private final ReceiptHtmlRenderer receiptRenderer;
    private final DebtorsCsvWriter csvWriter;

    @Override
    @Transactional(readOnly = true)
    public List<StatusRow> statuses(UUID groupId, YearMonth period) {
        AuthenticatedUser user = currentUser.current();
        YearMonth month = period == null ? calendar.currentPeriod() : period;
        boolean admin = user.hasRole(Role.ADMIN);
        if (!admin && groupId == null) {
            throw new BusinessException("groupId is required");
        }
        if (groupId != null) {
            access.assertStaff(groupId);
        }
        List<ChargeResponse> list = groupId == null ? charges.ofPeriod(month) : charges.ofGroup(groupId, month);
        Map<UUID, ChargeResponse> byStudentAndGroup = new LinkedHashMap<>();
        list.forEach(c -> byStudentAndGroup.put(c.enrollmentId(), c));
        List<StatusRow> rows = new ArrayList<>();
        Map<UUID, UserProfile> profiles = users.findAll(list.stream().map(ChargeResponse::studentId).toList());
        for (ChargeResponse c : byStudentAndGroup.values()) {
            rows.add(row(c.studentId(), profiles.get(c.studentId()), c.groupId(), month, c, admin));
        }
        if (groupId != null) {
            List<GroupStudent> withoutCharge = groups.enrollmentsOfGroup(groupId).stream()
                    .filter(GroupStudent::isActive)
                    .filter(e -> !byStudentAndGroup.containsKey(e.getEnrollmentId()))
                    .toList();
            Map<UUID, UserProfile> others = users.findAll(withoutCharge.stream().map(e -> e.getId().studentId())
                    .toList());
            withoutCharge.forEach(e -> rows.add(row(e.getId().studentId(), others.get(e.getId().studentId()),
                    groupId, month, null, admin)));
        }
        rows.sort(Comparator.comparing(r -> String.valueOf(r.fullName()), String.CASE_INSENSITIVE_ORDER));
        return rows;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DebtorRow> debtors(UUID groupId, YearMonth period, int minDays, Pageable pageable) {
        Page<ChargeResponse> page = charges.debtors(groupId, period, minDays, pageable);
        Map<UUID, UserProfile> profiles = users.findAll(page.map(ChargeResponse::studentId).toList());
        Map<UUID, String> groupNames = groupNames(page.getContent());
        return page.map(c -> debtor(c, profiles.get(c.studentId()), groupNames.get(c.groupId())));
    }

    @Override
    @Transactional(readOnly = true)
    public BinaryFile debtorsCsv(UUID groupId, YearMonth period, int minDays) {
        List<DebtorRow> rows = debtors(groupId, period, minDays,
                PageRequest.of(0, EXPORT_LIMIT, Sort.by("period", "dueDate"))).getContent();
        return new BinaryFile("debtors-" + calendar.today() + ".csv", CSV, csvWriter.write(rows));
    }

    @Override
    @Transactional(readOnly = true)
    public BinaryFile receipt(UUID paymentId) {
        PaymentResponse payment = payments.get(paymentId);
        access.assertCanViewStudent(payment.studentId());
        return new BinaryFile("receipt-" + paymentId + ".html", "text/html; charset=UTF-8", receiptRenderer.render(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> studentPayments(UUID studentId) {
        access.assertCanViewStudent(studentId);
        return payments.ofStudent(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargeResponse> paymentCalendar(UUID studentId) {
        access.assertCanViewStudent(studentId);
        return charges.ofStudent(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDebtResponse studentDebt(UUID studentId) {
        access.assertCanViewStudent(studentId);
        List<ChargeResponse> open = charges.ofStudent(studentId).stream()
                .filter(c -> c.debt().signum() > 0)
                .toList();
        BigDecimal total = open.stream().map(ChargeResponse::debt).reduce(Money.ZERO, BigDecimal::add);
        BigDecimal credit = payments.ofStudent(studentId).stream().map(PaymentResponse::unallocated)
                .reduce(Money.ZERO, BigDecimal::add);
        long maxOverdue = open.stream().mapToLong(ChargeResponse::overdueDays).max().orElse(0);
        return new StudentDebtResponse(studentId, total, credit, maxOverdue, open);
    }

    private Map<UUID, String> groupNames(List<ChargeResponse> list) {
        return list.stream().map(ChargeResponse::groupId).distinct()
                .collect(Collectors.toMap(id -> id,
                        id -> groups.findGroup(id).map(GroupRef::getName).orElse("")));
    }

    private static StatusRow row(UUID studentId, UserProfile profile, UUID groupId, YearMonth period,
                                 ChargeResponse charge, boolean admin) {
        return new StatusRow(studentId, profile == null ? null : profile.getFullName(), groupId, period.toString(),
                charge == null ? null : charge.status(),
                admin && charge != null ? charge.debt() : null,
                admin && charge != null ? charge.overdueDays() : null);
    }

    private static DebtorRow debtor(ChargeResponse c, UserProfile profile, String groupName) {
        return new DebtorRow(c.studentId(), profile == null ? null : profile.getFullName(), c.groupId(), groupName,
                c.period(), c.amount(), c.paidAmount(), c.debt(), c.dueDate(), c.overdueDays());
    }
}
