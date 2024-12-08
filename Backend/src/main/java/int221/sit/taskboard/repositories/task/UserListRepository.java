package int221.sit.taskboard.repositories.task;

import int221.sit.taskboard.entities.itbkk_db.UserList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserListRepository extends JpaRepository<UserList, String> {
    UserList findByUsername(String username);

    @Query("SELECT c FROM UserList c WHERE c.userListId = :userId")
    UserList findByUserId(String userId);

    UserList findByUserListId(String userListId);

    Optional<UserList> findByEmail(String email);
}
