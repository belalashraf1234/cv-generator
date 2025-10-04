package upcareer.app.service;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import upcareer.app.exception.DatabaseOperationException;
import upcareer.app.exception.ResourceNotFoundException;
import upcareer.app.model.CV;
import upcareer.app.model.User;
import upcareer.app.model.UserData;
import upcareer.app.payment.model.PaymentUser;
import upcareer.app.repository.CvRepository;
import upcareer.app.repository.UserRepository;
import upcareer.app.request.UserDetailsUpdateRequest;
import upcareer.app.request.UserRequest;
import upcareer.app.response.AuthUserResponse;
import upcareer.app.response.UserDetailsResponse;
import upcareer.app.auth.model.AuthUser;
import upcareer.app.auth.repository.AuthUserRepository;


@Service
public class UserService {
    @Autowired
    private Environment env;
    @Autowired
    private AuthUserRepository authUserRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CvRepository cvRepository;

    public List<AuthUserResponse> getAllUsers(){
       List<AuthUser> authUsers = authUserRepository.findAll();
       List<AuthUserResponse> response = authUsers.stream()
       .map(AuthUserResponse::mapToAuthUserResponse)
       .collect(Collectors.toList());
    return response;
    }

    public void deleteUserId(UUID authUserId){
        Optional<User> userOptional = userRepository.findByAuthUser_AuthUserId(authUserId);
        if(userOptional.isPresent()){
            User user = userOptional.get();
            UUID userId = user.getUserId();
        try {
            userRepository.deleteById(userId);
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to delete user. Please try again later.");
        }} else{
            throw new ResourceNotFoundException("User with ID " + authUserId + " not found.");
        }
    }
    public User createNewUser(UserRequest request){
            if (!authUserRepository.existsByEmail(request.getEmail())) {
            PaymentUser paymentUser = new PaymentUser();
            paymentUser.setPayments(new ArrayList<>());
            AuthUser authUser = new AuthUser();
            authUser.setEmail(request.getEmail());
            authUser.setPassword(request.getPassword());
            authUser.setSub(request.getPassword());
            authUser.setRole(request.getRole());
            authUser.setName(request.getName());
            User user = new User(authUser, paymentUser);
            userRepository.save(user);
            return user;
        } else{
            throw new RuntimeException("User already exists");
        }
    }
    public UserDetailsResponse getUserByID(UUID authUserId){
        AuthUser authUser = authUserRepository.findById(authUserId)
        .orElseThrow(()-> new ResourceNotFoundException("User with id" + authUserId + " not found!"));
        authUser.setViewed(true);
        User user = userRepository.findByAuthUser_AuthUserId(authUserId)
        .orElseThrow(()-> new ResourceNotFoundException("User with id" + authUserId + " not found!"));
        UserData userData = user.getUserData();
        if (userData == null) {
            userData = new UserData();
            user.setUserData(userData);
            userRepository.save(user);
        }
            UserDetailsResponse userResponse= new UserDetailsResponse(user) ;
            return userResponse;
    }

    @Transactional
        public UserDetailsResponse updateUserDetails(UUID userId, UserDetailsUpdateRequest updateRequest) {
            AuthUser authUser = authUserRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            if (updateRequest.getEmail() != null) {
                authUser.setEmail(updateRequest.getEmail());
            }

            if (updateRequest.getName() != null) {
                authUser.setName(updateRequest.getName());
            }

            if (updateRequest.getPicture() != null) {
                authUser.setPicture(updateRequest.getPicture());
            }

            if (updateRequest.getRole() != null) {
                authUser.setRole(updateRequest.getRole());
            }

            authUserRepository.save(authUser);

            User user = userRepository.findByAuthUser_AuthUserId(authUser.getAuthUserId())
            .orElseThrow(()-> new ResourceNotFoundException("User with id "+authUser.getAuthUserId()+ " not found"));
            if(updateRequest.getComment() != null){
                user.getUserData().setComment(updateRequest.getComment());
            }
            userRepository.save(user);
            return new UserDetailsResponse(user);
        }

        public ResponseEntity<Resource> downloadByFullPath(UUID cvId) {
            CV cv = cvRepository.findById(cvId).orElseThrow(()-> new ResourceNotFoundException("CV not found"));
            String fullPath = cv.getCvUrl();
        try {
            Path filePath = Paths.get(fullPath).normalize();
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentDisposition = "attachment; filename=\"" + resource.getFilename() + "\"";

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    public List<User> findAllUsersWithInterviewVideos(){
        return userRepository.findAllUserWithInterviewVideos();
    }
    public List<User> findAllUsersWithRecordVideos(){
        return userRepository.findAllUserWithRecordVideos();
    }
    public User findUserWithInterviewVideosById(UUID userId){
        return userRepository.findUserWithInterviewVideosById(userId).orElse(null);
    }
    public User findUserWithRecordVideosById(UUID userId){
        return userRepository.findUserWithRecordVideosById(userId).orElse(null);
    }
    public User findUserByName(){
        try {
            String name = env.getProperty("admin.default.email");
            if (name == null || name.isEmpty()) {
                return null;
            }
            return userRepository.findByAuthUserEmail(name);
        } catch (Exception e) {
            // Log the exception
            System.out.println("Error finding admin user: " + e.getMessage());
            return null;
        }
    }

}
