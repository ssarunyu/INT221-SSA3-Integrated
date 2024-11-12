package int221.sit.taskboard.repositories.task;

import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CollaboratorRepository extends JpaRepository<Collaborator, String> {
    List<Collaborator> findByBoard(Boards board);
    List<Collaborator> findAllByUser_UserListId(String userListId);
    List<Collaborator> findByBoard_BoardId(String boardId);

    // ค้นหา Collaborator โดยใช้ boardId และ userId
    @Query("SELECT c FROM Collaborator c WHERE c.board.boardId = :boardId AND c.user.userListId = :userId")
    Collaborator findCollaboratorByBoardIdAndUserId(@Param("boardId") String boardId, @Param("userId") String userId);

    @Query("SELECT c FROM Collaborator c WHERE c.user.userListId = :collabId AND c.board.boardId = :boardId")
    Collaborator findCollaboratorByCollabIdAndBoardId(String collabId, String boardId);

    @Query("SELECT c FROM Collaborator c WHERE c.board.boardId = :boardId AND c.user.email = :email")
    Collaborator findByBoardIdAndUserEmail(@Param("boardId") String boardId, @Param("email") String email);

    boolean existsByUser_UserListIdAndBoard_BoardId(String userListId, String boardId);

    void deleteByUser_UserListIdAndBoard_BoardId(String userListId, String boardId);;
}
