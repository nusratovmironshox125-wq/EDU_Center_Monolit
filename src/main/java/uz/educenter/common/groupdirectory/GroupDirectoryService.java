package uz.educenter.common.groupdirectory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.educenter.common.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Group and enrollment lookups for the learning, media, billing, insight and notification modules, read from
 * the SQL views {@code group_refs} and {@code group_students} over the academic tables.
 */
@Service
@RequiredArgsConstructor
public class GroupDirectoryService implements GroupDirectory {

    private final GroupRefRepository groups;
    private final GroupStudentRepository students;

    @Override
    @Transactional(readOnly = true)
    public Optional<GroupRef> findGroup(UUID groupId) {
        return groups.findById(groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupRef requireGroup(UUID groupId) {
        return groups.findById(groupId).orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActiveStudent(UUID groupId, UUID studentId) {
        return students.findById(new GroupStudentId(groupId, studentId)).map(GroupStudent::isActive).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isMember(UUID groupId, UUID studentId) {
        return students.existsById(new GroupStudentId(groupId, studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> activeStudentIds(UUID groupId) {
        return students.findStudentIds(groupId, GroupStudent.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> groupIdsOfStudent(UUID studentId) {
        return students.findGroupIds(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isStudentOfTeacher(UUID studentId, UUID teacherId) {
        return students.isStudentOfTeacher(studentId, teacherId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupRef> allGroups() {
        return groups.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupStudent> enrollmentsWithStatus(String status) {
        return students.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupStudent> enrollmentsOfGroup(UUID groupId) {
        return students.findByIdGroupId(groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GroupStudent> findEnrollment(UUID groupId, UUID studentId) {
        return students.findById(new GroupStudentId(groupId, studentId));
    }
}
