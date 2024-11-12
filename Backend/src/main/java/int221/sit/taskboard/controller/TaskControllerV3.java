package int221.sit.taskboard.controller;

import int221.sit.taskboard.DTO.boards.BoardDTO;
import int221.sit.taskboard.DTO.tasks.TaskAndStatusInt;
import int221.sit.taskboard.DTO.tasks.TaskAndStatusObject;
import int221.sit.taskboard.DTO.tasks.TaskListDetail;
import int221.sit.taskboard.DTO.tasks.TaskShortDetail;
import int221.sit.taskboard.Jwt.JwtTokenUtil;
import int221.sit.taskboard.entities.itbkk_db.Collaborator;
import int221.sit.taskboard.entities.itbkk_db.StatusList;
import int221.sit.taskboard.exceptions.AccessDeniedException;
import int221.sit.taskboard.exceptions.BadRequestException;
import int221.sit.taskboard.exceptions.ItemNotFoundException;
import int221.sit.taskboard.services.*;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v3/boards")
@CrossOrigin(origins = {"http://localhost:5173","http://ip23ssa3.sit.kmutt.ac.th", "https://intproj23.sit.kmutt.ac.th"})
public class TaskControllerV3 {
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private BoardService boardService;

    @Autowired
    private StatusServiceV3 statusService;

    @Autowired
    private TaskServiceV3 service;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private AccessRightService accessRightService;

    @Autowired
    private AccessControlService accessControlService;

    @PostMapping("/{board_id}/tasks")
    public ResponseEntity<TaskAndStatusObject> addNewTask(
            @PathVariable("board_id") String boardId,
            @Valid @RequestBody(required = false) TaskAndStatusInt newTask,
            @RequestHeader("Authorization") String token) {

        // ดึง userId จาก JWT token
        String jwtToken = token.substring(7); // ตัด "Bearer " ออก
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        // ตรวจสอบสิทธิ์การเข้าถึง
        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("You are not authorized to create a task on this board.");
        }

        // ตรวจสอบว่ามีข้อมูล task และ title หรือไม่
        if (newTask == null || newTask.getTitle() == null || newTask.getTitle().trim().isEmpty()) {
            throw new BadRequestException("Title must not be null or empty.");
        }

        // ตรวจสอบ description (สามารถเป็นค่าว่างหรือ null ได้)
        if (newTask.getDescription() != null && newTask.getDescription().trim().isEmpty()) {
            newTask.setDescription(null);
        }

        // ตรวจสอบ assignees (สามารถเป็นค่าว่างหรือ null ได้)
        if (newTask.getAssignees() != null && newTask.getAssignees().trim().isEmpty()) {
            newTask.setAssignees(null);
        }

        // ตรวจสอบสถานะ
        Integer status = newTask.getStatus();

        // สร้าง task ใหม่
        TaskAndStatusObject createdTask = service.createNewTask(newTask, boardId, status);

        // ส่ง response เมื่อสร้าง task สำเร็จ
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @GetMapping("/{board_id}/tasks")
    public ResponseEntity<Object> getAllTasks(
            @PathVariable("board_id") String boardId,
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(value = "status", required = false) List<String> statuses,
            @RequestParam(value = "sortDirection", defaultValue = "asc") String sortDirection,
            @RequestParam(value = "sortBy", defaultValue = "createdOn") String sortBy) {

        BoardDTO boardDTO = boardService.getBoardById(boardId);
        if (boardDTO == null) {
            throw new ItemNotFoundException("Board not found !!!");
        }

        String userId = null;
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            userId = jwtTokenUtil.getUserIdFromToken(jwtToken);
        }

        // ตรวจสอบสิทธิ์การเข้าถึงบอร์ดโดยใช้ AccessControlService
        boolean hasAccess = accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ);
        // ถ้าผู้ใช้ไม่มีสิทธิ์เข้าถึงบอร์ดนี้ ให้ส่ง response ว่า access denied
        if (!hasAccess) {
            throw new AccessDeniedException("Access denied!!");
        }

        // ถ้าผู้ใช้มีสิทธิ์เข้าถึงบอร์ดนี้ ให้ดึง task list และส่งข้อมูลกลับไป
        List<TaskShortDetail> tasks = service.getAllTasksSortedAndFilterForBoard(boardId, statuses, sortDirection, sortBy);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{board_id}/tasks/{task_id}")
    public ResponseEntity<Object> getTaskById(
            @PathVariable("board_id") String boardId,
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable("task_id") Integer taskId) {

        BoardDTO boardDTO = boardService.getBoardById(boardId);

        String userId = null;
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            userId = jwtTokenUtil.getUserIdFromToken(jwtToken);
        }

        // ตรวจสอบสิทธิ์การเข้าถึงบอร์ดโดยใช้ AccessControlService
        boolean hasAccess = accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.READ);
        // ถ้าผู้ใช้ไม่มีสิทธิ์เข้าถึงบอร์ดนี้ ให้ส่ง response ว่า access denied
        if (!hasAccess) {
            throw new AccessDeniedException("Access denied!!");
        }

        TaskListDetail task = service.getTaskById(boardId, taskId);
        if (task == null) {
            throw new ItemNotFoundException("Task not found !!!");
        }

        return ResponseEntity.ok(task);
    }


    @PutMapping("/{board_id}/tasks/{task_id}")
    public ResponseEntity<TaskAndStatusObject> updateTask(
            @Valid @PathVariable("board_id") String boardId,
            @PathVariable("task_id") String taskId,
            @RequestBody(required = false) TaskAndStatusInt taskLists,
            @RequestHeader("Authorization") String token) {

        BoardDTO boardDTO = boardService.getBoardById(boardId);
        String jwtToken = token.substring(7);
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("You are not authorized to update this task");
        }

        if (taskLists == null) {
            throw new BadRequestException("Task cannot be null");
        }

        Integer statusId = taskLists.getStatus();

        // ถ้า statusId เป็น null หรือเป็น 0 ให้ตั้งค่าเป็น "No Status"
        if (statusId == null || statusId == 0) {
            List<StatusList> noStatus = statusService.getStatusByNameAndBoardId(boardId, "No Status");
            if (noStatus != null && !noStatus.isEmpty()) {
                statusId = noStatus.get(0).getId();
            } else {
                throw new ItemNotFoundException("No Status not found in the system");
            }
        }

        TaskAndStatusObject updatedTask = service.updateTaskListById(boardId, Integer.valueOf(taskId), taskLists, statusId);

        if (updatedTask != null) {
            return ResponseEntity.ok(updatedTask);
        } else {
            throw new ItemNotFoundException("Task not found");
        }
    }

    @DeleteMapping("/{board_id}/tasks/{task_id}")
    public ResponseEntity<TaskShortDetail> deletedTaskListById(
            @Valid @PathVariable("board_id") String boardId,
            @PathVariable("task_id") String taskId,
            @RequestHeader("Authorization") String token) {

        BoardDTO boardDTO = boardService.getBoardById(boardId);
        String jwtToken = token.substring(7);
        String userId = jwtTokenUtil.getUserIdFromToken(jwtToken);

        if (boardDTO == null) {
            throw new ItemNotFoundException("Board not found");
        }

        if (!accessControlService.hasAccess(userId, boardId, token, Collaborator.AccessRight.WRITE)) {
            throw new AccessDeniedException("You are not authorized to delete this task");
        }

        TaskShortDetail deletedTaskListDto = service.removeTaskById(boardId, Integer.valueOf(taskId));
        return ResponseEntity.ok().body(deletedTaskListDto);
    }
}
