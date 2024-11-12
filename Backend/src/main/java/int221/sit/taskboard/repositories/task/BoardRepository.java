package int221.sit.taskboard.repositories.task;

import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.SharedBoard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BoardRepository extends JpaRepository<Boards, String> {
    @Query("SELECT c.board FROM SharedBoard c WHERE c.owner.userListId = :userId")
    List<Boards> findAllByOwnerId(@Param("userId") String userId);

    Boards findByBoardId(String boardId);


    @Query("SELECT b FROM Boards b WHERE b.ownerId = :userId")
    List<Boards> findAllBoardByUserId(@Param("userId") String userId);

    @Query("SELECT s FROM SharedBoard s WHERE s.board.boardId = :boardId")
    SharedBoard findSharedBoardByBoardId(@Param("boardId") String boardId);
}
