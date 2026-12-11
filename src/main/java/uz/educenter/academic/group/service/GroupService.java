package uz.educenter.academic.group.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.educenter.academic.group.dto.GroupRequest;
import uz.educenter.academic.group.dto.GroupResponse;
import uz.educenter.academic.group.dto.ScheduleRequest;
import uz.educenter.academic.group.entity.Group;
import uz.educenter.academic.group.entity.GroupStatus;

import java.util.UUID;

public interface GroupService {

    GroupResponse create(GroupRequest request);

    GroupResponse update(UUID id, GroupRequest request);

    GroupResponse replaceSchedule(UUID id, ScheduleRequest request);

    GroupResponse get(UUID id);

    Page<GroupResponse> search(UUID courseId, UUID teacherId, GroupStatus status, String query, Pageable pageable);

    Group getRequired(UUID id);
}
