package ru.netology.cloudbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.netology.cloudbackend.model.User;
import ru.netology.cloudbackend.model.dto.*;
import ru.netology.cloudbackend.repository.UserRepository;
import ru.netology.cloudbackend.service.FileService;
import ru.netology.cloudbackend.service.TokenStorage;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final TokenStorage tokenStorage;
    private final UserRepository userRepository;

    // Вспомогательный метод для получения пользователя по токену
    private User getCurrentUser(String token) {

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);  // Убираем "Bearer, который во frontend " (7 символов)
        }

        Long userId = tokenStorage.getUserId(token);
        if (userId == null) throw new RuntimeException("Unauthorized");
        return userRepository.getReferenceById(userId);
    }

    @GetMapping("/list")
    public ResponseEntity<?> getList(@RequestHeader("auth-token") String token,
                                     @RequestParam(required = false) Integer limit) {
        try {
            User user = getCurrentUser(token);
            List<FileInResponse> files = fileService.listFiles(user, limit);
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(new ErrorResponse("Error getting file list", 500));
        }
    }

    @PostMapping("/file")
    public ResponseEntity<?> uploadFile(@RequestHeader("auth-token") String token,
                                        @RequestParam("filename") String filename,
                                        @RequestPart("file") MultipartFile file) {
        try {
            User user = getCurrentUser(token);
            fileService.uploadFile(user, filename, file);
            return ResponseEntity.ok().build();
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Error input data", 400));
        }
    }

    @GetMapping("/file")
    public ResponseEntity<?> downloadFile(@RequestHeader("auth-token") String token,
                                          @RequestParam("filename") String filename) {
        try {
            User user = getCurrentUser(token);
            FileSystemResource resource = fileService.downloadFile(user, filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(new ErrorResponse("Error upload file", 500));
        }
    }

    @DeleteMapping("/file")
    public ResponseEntity<?> deleteFile(@RequestHeader("auth-token") String token,
                                        @RequestParam("filename") String filename) {
        try {
            User user = getCurrentUser(token);
            fileService.deleteFile(user, filename);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(new ErrorResponse("Error upload file", 500));
        }
    }

    @PutMapping("/file")
    public ResponseEntity<?> renameFile(@RequestHeader("auth-token") String token,
                                        @RequestParam("filename") String oldName,
                                        @RequestBody @Valid RenameRequest request) {
        try {
            User user = getCurrentUser(token);
            fileService.renameFile(user, oldName, request.getFilename());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(new ErrorResponse("Error upload file", 500));
        }
    }
}
