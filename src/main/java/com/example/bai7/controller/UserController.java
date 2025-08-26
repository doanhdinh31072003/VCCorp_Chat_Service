package com.example.bai7.controller;

import com.example.bai7.dto.MakeFriendDto;
import com.example.bai7.dto.UserDto;
import com.example.bai7.entity.ChatMessage;
import com.example.bai7.response.ApiResponse;
import com.example.bai7.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JOSEException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.ParseException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

@RestController
public class UserController {

    @Autowired
    ObjectMapper objectMapper;
@Autowired
    UserService userService;

@PostMapping("/user/register")
    ApiResponse<?> registerUser(@RequestBody UserDto userDto){
    return this.userService.createNewUser(userDto);
}
@PostMapping("/user/login")
    ApiResponse<?> loginUser(@RequestBody UserDto userDto){

    return this.userService.login(userDto);
}
    @GetMapping("/user/logout")
    public ApiResponse<?> logoutUser(HttpServletRequest request) throws ParseException, JOSEException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return userService.logout(token);
        }
        return new ApiResponse<>(403, "Missing token", null);
    }
@PostMapping("/make-friend")
    ApiResponse<?> makeFriend(@RequestBody MakeFriendDto makeFriendDto){
 return  this.userService.makeNewFriend(makeFriendDto);
}
@GetMapping("/user/friends")
    ApiResponse <?> getListFriend(){
    return this.userService.getALlFriends();
}
    @PostMapping(value = "/user/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Integer> sendMessage(@RequestParam("receiver") String receiver,
                                              @RequestParam(value = "file", required = false) MultipartFile file,
                                              @RequestParam(value = "text", required = false) String text) throws IOException {
if(text!=null){
 return ResponseEntity.status(HttpStatus.OK)
         .body(this.userService.sendText(receiver,text));
}
else{
   return ResponseEntity.status(HttpStatus.OK)
            .body(this.userService.sendFile(receiver,file));
    }
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<?> downloadFile(
            @PathVariable String filename
          ) throws IOException {
        // Lấy username từ token
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        // Thư mục lưu file riêng của user hiện tại
        Path userDir = Paths.get("storage", username).toAbsolutePath().normalize();
        //đường dẫn đến file cần tải,
        Path filePath = userDir.resolve(filename).normalize();
        // Kiểm tra file có nằm trong thư mục của user không (tránh path traversal attack) /etc/password
        if (!filePath.startsWith(userDir)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("you dont have permission to access for this file");
        }
        if (!Files.exists(filePath)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("you dont have permission to access for this file");
        }
        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(Files.probeContentType(filePath) != null
                        //Files.probeContentType(filePath) sẽ tự động detect kiểu file
                        ? MediaType.parseMediaType(Files.probeContentType(filePath))
                        : MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);

    }



@GetMapping("/user/messages")
public ResponseEntity<?> getMessage () throws ExecutionException, InterruptedException, TimeoutException {
   return this.userService.getMessage();
}

}
