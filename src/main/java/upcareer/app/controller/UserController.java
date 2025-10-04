package upcareer.app.controller;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.security.PermitAll;
import upcareer.app.model.Role;
import upcareer.app.model.User;
import upcareer.app.request.UserDetailsUpdateRequest;
import upcareer.app.request.UserRequest;
import upcareer.app.response.AuthUserResponse;
import upcareer.app.response.UserDetailsResponse;
import upcareer.app.service.UserService;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER', 'MARKETER')") 
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/getAllUsers")
    @PermitAll
    public ResponseEntity<?> getAllUsers() {
        try {
            List<AuthUserResponse> users = userService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error while updating website type: " + e.getMessage());
        }
    }

    @DeleteMapping("/deleteUser/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<?> deleteUser(@PathVariable UUID userId) {
        userService.deleteUserId(userId);
        return ResponseEntity.ok("User deleted succesfully");
    }

    @GetMapping("/getUserDetails/{userId}")
    public ResponseEntity<?> getUserDetails(@PathVariable UUID userId) {
        UserDetailsResponse user = userService.getUserByID(userId);
            return ResponseEntity.ok(user);
    }

    @GetMapping("/getUserRoles")
    public ResponseEntity<List<Role>> getUserRoles() {
        List<Role> roles = Arrays.asList(Role.values());
        return ResponseEntity.ok(roles);
    }

    @PatchMapping("/updateUserDetails/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable UUID userId, @RequestBody UserDetailsUpdateRequest updatedUser) {
        UserDetailsResponse user = userService.updateUserDetails(userId, updatedUser);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(404).body("User not found");
        }
    }
    @GetMapping("/download-cv/{cvId}")
    public ResponseEntity<Resource> downloadCV(@PathVariable UUID cvId){
        return userService.downloadByFullPath(cvId);
    }
    @PostMapping("/user/create-user")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'DEVELOPER')") 
    public ResponseEntity<User> createUser(@RequestBody UserRequest request){
        return ResponseEntity.ok(userService.createNewUser(request));
    }
    @GetMapping("/getUsersWithInterviewVideos")
    public ResponseEntity<List<User>> getUsersWithInterviewVideos() {
        return ResponseEntity.ok(userService.findAllUsersWithInterviewVideos());
    }
    @GetMapping("/getUsersWithRecordVideos")
    public ResponseEntity<List<User>> getUsersWithRecordVideos() {
        return ResponseEntity.ok(userService.findAllUsersWithRecordVideos());
    }
    @GetMapping("/getUserWithInterviewVideos/{userId}")
    public ResponseEntity<User> getUserWithInterviewVideosById(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.findUserWithInterviewVideosById(userId));
    }
    @GetMapping("/getUserWithRecordVideos/{userId}")
    public ResponseEntity<User> getUserWithRecordVideosById(@PathVariable UUID userId) {
        return ResponseEntity.ok(userService.findUserWithRecordVideosById(userId));
    }


}
