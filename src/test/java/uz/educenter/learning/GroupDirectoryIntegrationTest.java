package uz.educenter.learning;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import uz.educenter.common.groupdirectory.GroupDirectory;
import uz.educenter.common.security.Role;
import uz.educenter.learning.support.LearningIntegrationTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The group directory (SQL views over the academic tables) follows enrollment changes.
 */
class GroupDirectoryIntegrationTest extends LearningIntegrationTest {

    @Autowired
    private GroupDirectory groups;

    @Test
    void enrollmentChanges_areVisibleThroughTheViews() {
        UUID teacher = support.user(Role.TEACHER);
        UUID groupId = support.group(teacher);
        UUID student = support.user(Role.STUDENT);

        support.enroll(groupId, student, "ACTIVE");
        support.enroll(groupId, student, "ACTIVE");
        assertThat(groups.activeStudentIds(groupId)).containsExactly(student);
        assertThat(groups.isStudentOfTeacher(student, teacher)).isTrue();

        support.enroll(groupId, student, "LEFT");
        assertThat(groups.isActiveStudent(groupId, student)).isFalse();
        assertThat(groups.isMember(groupId, student)).isTrue();
        assertThat(groups.requireGroup(groupId).getWeights()).containsKeys("ASSIGNMENT", "EXAM", "QUIZ");
    }
}
