package int221.sit.taskboard.controller;

import int221.sit.taskboard.DTO.boards.BoardDTO;
import int221.sit.taskboard.DTO.collaborators.AddCollaboratorRequestDTO;
import int221.sit.taskboard.DTO.collaborators.BoardWithCollaboratorsDTO;
import int221.sit.taskboard.DTO.collaborators.CollaboratorListResponseDTO;
import int221.sit.taskboard.DTO.collaborators.CollaboratorResponseDTO;
import int221.sit.taskboard.Jwt.JwtTokenUtil;
import int221.sit.taskboard.entities.itbkk_db.Boards;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.exceptions.AccessDeniedException;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.exceptions.ConflictException;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.repositories.task.BoardRepository;
import int221.sit.taskboard.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v3/boards")
@CrossOrigin(origins = { "http://localhost:5173", "https://intproj23.sit.kmutt.ac.th"} )
public class CollaboratorController {
    @Autowired
    private CollaboratorService collaboratorService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private AccessControlService accessControlService;

    @Autowired
    private JwtUserDetailsService jwtUserDetailsService;

    @Autowired
    private AccessRightService accessRightService;

    @Autowired
    BoardRepository boardRepository;


    @GetMapping("/{board_id}/collabs")
    public ResponseEntity<CollaboratorListResponseDTO> getCollaborators(@PathVariable("board_id") String boardId,
                                                                              @RequestHeader(value = "Authorization", required = false) String token) {
        BoardDTO board = boardService.getBoardById(boardId);

        // ตรวจสอบการเข้าถึงผ่าน AccessControlService
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        boolean checkAccess = accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ);
        if (!checkAccess) {
            throw new AccessDeniedException("Access denied");
        }

        CollaboratorListResponseDTO response = collaboratorService.getCollaboratorsByBoardId(boardId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{board_id}/collabs/{collab_id}")
    public ResponseEntity<CollaboratorResponseDTO> getCollaboratorById(@PathVariable("board_id") String boardId,
                                                                       @PathVariable("collab_id") String collabId,
                                                                       @RequestHeader(value = "Authorization", required = false) String token) {
        BoardDTO board = boardService.getBoardById(boardId);

        // ตรวจสอบการเข้าถึงผ่าน AccessControlService
        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        boolean checkAccess = accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ);
        if (!checkAccess) {
            throw new AccessDeniedException("Access denied");
        }

        CollaboratorResponseDTO response = collaboratorService.getCollaboratorByCollabId(boardId, collabId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{board_id}/collabs")
    public ResponseEntity<BoardWithCollaboratorsDTO> addCollaborator(
            @PathVariable(value = "board_id", required = false) String boardId,
            @RequestBody(required = false) AddCollaboratorRequestDTO collaboratorRequest,
            @RequestHeader(value = "Authorization", required = false) String token) {

        String access_token = (token != null && !token.isEmpty()) ? token.substring(7) : null;
        String userId = (access_token != null) ? jwtTokenUtil.getUserIdFromToken(access_token) : null;

        BoardDTO board = boardService.getBoardById(boardId);

        String collaboratorEmail = collaboratorRequest.getEmail();
        if (collaboratorEmail == null || collaboratorEmail.isEmpty()) {
            throw new AccessDeniedException("Email cannot be empty.");
        }

        String accessRight = collaboratorRequest.getAccessRight();
        if (accessRight == null || accessRight.isEmpty()) {
            throw new BadRequestException("Access right cannot be empty.");
        }

        if (board.getOwner().getEmail().equalsIgnoreCase(collaboratorRequest.getEmail())) {
            throw new ConflictException("Owner cannot be added as a collaborator.");
        }

        // ตรวจสอบ accessRight
        Collaborator.AccessRight accessRightEnum = accessRightService.validateAccessRight(collaboratorRequest.getAccessRight());

        // ตรวจสอบการเข้าถึง
        boolean checkAccess = accessControlService.hasAccess(userId, boardId, token, accessRightEnum);
        if (!checkAccess) {
            throw new AccessDeniedException("Access denied");
        }

        CollaboratorResponseDTO collaboratorResponse = collaboratorService.addCollaborator(boardId, collaboratorEmail, accessRight);

        BoardWithCollaboratorsDTO responseDTO = new BoardWithCollaboratorsDTO();
        responseDTO.setBoardId(board.getId());
        responseDTO.setBoardName(board.getBoardName());

        CollaboratorListResponseDTO collaborators = collaboratorService.getCollaboratorsByBoardId(boardId);
        responseDTO.setCollaborators(collaborators.getCollaborators());

        return ResponseEntity.status(201).body(responseDTO);
    }
}