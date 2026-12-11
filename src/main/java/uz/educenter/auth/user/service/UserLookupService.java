package uz.educenter.auth.user.service;

import uz.educenter.auth.user.entity.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Read access to user entities for other features of this service (auth, parent links).
 */
public interface UserLookupService {

    Optional<User> findByLogin(String login);

    User getRequired(UUID id);
}
