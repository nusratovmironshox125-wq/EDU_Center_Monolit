package uz.educenter.auth.user.mapper;

import org.mapstruct.Mapper;
import uz.educenter.auth.user.dto.UserResponse;
import uz.educenter.auth.user.entity.User;

@Mapper
public interface UserMapper {

    UserResponse toResponse(User user);
}
