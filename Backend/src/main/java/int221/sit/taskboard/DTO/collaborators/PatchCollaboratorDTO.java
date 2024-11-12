package int221.sit.taskboard.DTO.collaborators;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class PatchCollaboratorDTO {
    private String id;
    private String accessRight;
    private String boardId;
}
