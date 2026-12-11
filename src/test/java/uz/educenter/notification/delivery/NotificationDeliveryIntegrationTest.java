package uz.educenter.notification.delivery;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import uz.educenter.common.security.Role;
import uz.educenter.notification.notification.entity.Notification;
import uz.educenter.notification.notification.entity.NotificationStatus;
import uz.educenter.notification.notification.entity.NotificationType;
import uz.educenter.notification.support.NotificationIntegrationTest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static uz.educenter.notification.notification.entity.NotificationChannel.EMAIL;
import static uz.educenter.notification.notification.entity.NotificationChannel.IN_APP;

/**
 * Event reactions create in-app messages and HTML emails (FreeMarker); every channel records its outcome.
 */
class NotificationDeliveryIntegrationTest extends NotificationIntegrationTest {

    @MockitoBean
    private JavaMailSender mail;

    private UUID teacher;
    private UUID student;
    private UUID parent;
    private UUID group;

    private String tag;
    private String parentEmail;

    @BeforeEach
    void setUp() {
        tag = java.util.UUID.randomUUID().toString().substring(0, 8);
        parentEmail = "parent-" + tag + "@example.com";
        when(mail.createMimeMessage()).thenAnswer(invocation -> new MimeMessage((Session) null));
        teacher = fx.user(Role.TEACHER, "teacher-" + tag + "@example.com");
        student = fx.user(Role.STUDENT, "student-" + tag + "@example.com");
        parent = fx.user(Role.PARENT, parentEmail);
        fx.link(parent, student);
        group = fx.group(teacher);
        fx.enroll(group, student);
    }

    @Test
    void absence_notifiesParentByEmailAndInApp() throws Exception {
        fx.deliver(fx.attendance(group, student, "ABSENT", null));

        List<Notification> sent = awaitDelivered(parent, 2);
        assertThat(sent).allSatisfy(n -> {
            assertThat(n.getType()).isEqualTo(NotificationType.ABSENCE);
            assertThat(n.getStatus()).isEqualTo(NotificationStatus.SENT);
            assertThat(n.getBody()).contains("12.10.2026", "IELTS-1", "darsga kelmadi");
        });
        assertThat(sent).extracting(Notification::getChannel).containsExactlyInAnyOrder(EMAIL, IN_APP);
        MimeMessage message = sentMail();
        assertThat(message.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo(parentEmail);
        assertThat(message.getContent().toString()).contains("<!DOCTYPE html>", "IELTS-1", "Kabinetga kirish");
        assertThat(of(student)).isEmpty();
    }

    @Test
    void presentOrRepeatedAbsence_sendsNothing() {
        fx.deliver(fx.attendance(group, student, "PRESENT", null));
        fx.deliver(fx.attendance(group, student, "ABSENT", "ABSENT"));

        assertThat(of(parent)).isEmpty();
    }

    @Test
    void parentWithoutEmail_getsOnlyInApp() {
        UUID otherParent = fx.user(Role.PARENT);
        fx.link(otherParent, student);

        fx.deliver(fx.attendance(group, student, "ABSENT", "PRESENT"));

        assertThat(awaitDelivered(otherParent, 1)).singleElement()
                .satisfies(n -> assertThat(n.getChannel()).isEqualTo(IN_APP));
    }

    @Test
    void riskRed_emailsTeacher_andTellsParents() throws Exception {
        fx.deliver(fx.riskChanged(group, student, "RED"));

        List<Notification> forTeacher = awaitDelivered(teacher, 2);
        assertThat(forTeacher).extracting(Notification::getChannel).containsExactlyInAnyOrder(IN_APP, EMAIL);
        assertThat(on(forTeacher, EMAIL).getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(on(forTeacher, EMAIL).getBody()).contains("qizil", "75", "ketma-ket");

        assertThat(awaitDelivered(parent, 2)).extracting(Notification::getChannel)
                .containsExactlyInAnyOrder(EMAIL, IN_APP);
    }

    @Test
    void riskYellow_sendsNothing() {
        fx.deliver(fx.riskChanged(group, student, "YELLOW"));

        assertThat(of(teacher)).isEmpty();
        assertThat(of(parent)).isEmpty();
    }

    @Test
    void paymentReceived_confirmsToParentOnAllChannels_andStudentInApp() {
        fx.deliver(fx.paymentReceived(student, "500000.00"));

        List<Notification> forParent = awaitDelivered(parent, 2);
        assertThat(forParent).extracting(Notification::getChannel).containsExactlyInAnyOrder(EMAIL, IN_APP);
        assertThat(forParent).allSatisfy(n -> assertThat(n.getBody()).contains("500 000"));
        assertThat(awaitDelivered(student, 1)).singleElement()
                .satisfies(n -> assertThat(n.getType()).isEqualTo(NotificationType.PAYMENT_CONFIRMED));
    }

    @Test
    void debtBecomesOverdue_remindsOnce() {
        fx.deliver(fx.paymentStatus(group, student, "OVERDUE", "PENDING"));
        fx.deliver(fx.paymentStatus(group, student, "OVERDUE", "OVERDUE"));

        assertThat(awaitDelivered(parent, 2)).allSatisfy(n ->
                assertThat(n.getType()).isEqualTo(NotificationType.DEBT_REMINDER));
    }

    @Test
    void newAssignment_tellsActiveStudents() {
        fx.deliver(fx.assignmentCreated(group));

        assertThat(awaitDelivered(student, 2)).extracting(Notification::getChannel)
                .containsExactlyInAnyOrder(IN_APP, EMAIL);
    }

    @Test
    void weeklyReport_summarisesForParents() {
        fx.deliver(fx.envelope("weekly-report.ready", student, Map.of("studentId", student,
                "groupId", group, "groupName", "IELTS-1", "week", "2026-10-12", "attendancePercent", 87.5,
                "averageGrade", 72.0, "paymentStatus", "PAID", "debt", 0, "riskLevel", "GREEN", "riskScore", 10)));

        List<Notification> forParent = awaitDelivered(parent, 2);
        assertThat(forParent).allSatisfy(n -> {
            assertThat(n.getType()).isEqualTo(NotificationType.WEEKLY_SUMMARY);
            assertThat(n.getBody()).contains("87.5%", "to'langan");
        });
    }

    @Test
    void mailFailure_isRecordedAsFailed_andInAppStillSent() {
        doThrow(new MailSendException("SMTP down")).when(mail).send(any(MimeMessage.class));

        fx.deliver(fx.paymentReceived(student, "100000"));

        List<Notification> forParent = awaitDelivered(parent, 2);
        assertThat(on(forParent, EMAIL).getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(on(forParent, EMAIL).getError()).contains("SMTP down");
        assertThat(on(forParent, IN_APP).getStatus()).isEqualTo(NotificationStatus.SENT);
    }

    private MimeMessage sentMail() {
        ArgumentCaptor<MimeMessage> message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mail).send(message.capture());
        return message.getValue();
    }
}
