package int221.sit.taskboard.entities.itbkk_db;

import int221.sit.taskboard.entities.itbkk_shared.Users;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Getter
@Setter
@Entity
@Table(name = "collaborators")
public class Collaborator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String collabId;

    @ManyToOne
    @JoinColumn(name = "userId", nullable = false)
    private UserList user;

    @ManyToOne
    @JoinColumn(name = "boardId", nullable = false)
    private Boards board;

    @Column(name = "added_on")
    private ZonedDateTime addedOn;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "access_right", nullable = false)
    private AccessRight accessRight = AccessRight.READ;

    public enum AccessRight {
        READ,
        WRITE,
        PENDING
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public enum Status {
        PENDING_INVITE,
        ACCEPTED,
        DECLINED,
        ACTIVE
        }
}
