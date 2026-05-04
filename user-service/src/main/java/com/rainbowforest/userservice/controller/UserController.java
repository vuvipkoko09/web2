package com.rainbowforest.userservice.controller;

import com.rainbowforest.userservice.entity.User;
import com.rainbowforest.userservice.http.header.HeaderGenerator;
import com.rainbowforest.userservice.service.UserService;
import org.mindrot.jbcrypt.BCrypt; // 👉 Import thư viện mã hóa
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private HeaderGenerator headerGenerator;
    
    // --- LẤY DANH SÁCH USER ---
    @GetMapping (value = "/accounts")
    public ResponseEntity<List<User>> getAllUsers(){
        List<User> users =  userService.getAllUsers();
        if(!users.isEmpty()) {
            return new ResponseEntity<List<User>>(
                users,
                headerGenerator.getHeadersForSuccessGetMethod(),
                HttpStatus.OK);
        }
        return new ResponseEntity<List<User>>(
                headerGenerator.getHeadersForError(),
                HttpStatus.NOT_FOUND);
    }

    // --- TÌM USER THEO TÊN ---
    @GetMapping (value = "/accounts", params = "name")
    public ResponseEntity<User> getUserByName(@RequestParam("name") String userName){
        User user = userService.getUserByName(userName);
        if(user != null) {
            return new ResponseEntity<User>(
                    user,
                    headerGenerator.getHeadersForSuccessGetMethod(),
                    HttpStatus.OK);
        }
        return new ResponseEntity<User>(
                headerGenerator.getHeadersForError(),
                HttpStatus.NOT_FOUND);
    }

    // --- TÌM USER THEO ID ---
    @GetMapping (value = "/accounts/{id}")
    public ResponseEntity<User> getUserById(@PathVariable("id") Long id){
        User user = userService.getUserById(id);
        if(user != null) {
            return new ResponseEntity<User>(
                    user,
                    headerGenerator.getHeadersForSuccessGetMethod(),
                    HttpStatus.OK);
        }
        return new ResponseEntity<User>(
                headerGenerator.getHeadersForError(),
                HttpStatus.NOT_FOUND);
    }

    // --- THÊM USER MỚI (REGISTER / ADMIN ADD) ---
    @PostMapping (value = "/accounts")
    public ResponseEntity<User> addUser(@RequestBody User user, HttpServletRequest request){
        if(user != null) {
            try {
                // Nhớ đảm bảo trong UserService.saveUser đã có lệnh BCrypt.hashpw() nhé!
                userService.saveUser(user);
                return new ResponseEntity<User>(
                        user,
                        headerGenerator.getHeadersForSuccessPostMethod(request, user.getId()),
                        HttpStatus.CREATED);
            } catch (Exception e) {
                e.printStackTrace();
                return new ResponseEntity<User>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
        return new ResponseEntity<User>(HttpStatus.BAD_REQUEST);
    }

    // 👇 --- CẬP NHẬT USER (PUT) - MỚI THÊM --- 👇
    @PutMapping("/accounts/{id}")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody User userUpdate) {
        try {
            User existingUser = userService.getUserById(id);
            if (existingUser == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            
            // 1. Giữ nguyên ID và Role (nếu update không gửi role lên)
            userUpdate.setId(id);
            if (userUpdate.getRole() == null) {
                userUpdate.setRole(existingUser.getRole());
            }
            
            // 2. Xử lý Password: Nếu không gửi pass mới, giữ pass cũ
            if (userUpdate.getUserPassword() == null || userUpdate.getUserPassword().isEmpty()) {
                userUpdate.setUserPassword(existingUser.getUserPassword());
            }
            
            // 3. Xử lý UserDetails: Merge các trường nếu cần
            if (userUpdate.getUserDetails() != null && existingUser.getUserDetails() != null) {
                userUpdate.getUserDetails().setId(existingUser.getUserDetails().getId());
                // Nếu các trường trong userUpdate bị null, có thể lấy từ existingUser 
                // (Tùy logic frontend gửi full object hay chỉ gửi trường thay đổi)
                // Ở đây giả định frontend gửi full object thông tin cá nhân.
            }

            userService.saveUser(userUpdate);
            return new ResponseEntity<>(userUpdate, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 👇 --- XÓA USER (DELETE) - MỚI THÊM --- 👇
    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        try {
            userService.deleteUser(id); 
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 👇 --- ĐĂNG NHẬP (BCRYPT) --- 👇
    @PostMapping("/accounts/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        try {
            String userName = credentials.get("userName");
            String userPassword = credentials.get("userPassword");

            User user = userService.getUserByName(userName);

            if (user != null) {
                boolean match = false;
                try {
                    // Cố gắng so sánh bằng BCrypt
                    match = BCrypt.checkpw(userPassword, user.getUserPassword());
                } catch (IllegalArgumentException e) {
                    // QUAN TRỌNG: Nếu hash lưu trong CSDL là chuỗi bình thường (VD: "123123") thì BCrypt sẽ ném exception
                    // => Dùng fallback lùi về so sánh chữ thông thường
                    match = userPassword.equals(user.getUserPassword());
                }

                if (match) {
                    return new ResponseEntity<>(user, HttpStatus.OK);
                } else {
                    return new ResponseEntity<>("Sai tên đăng nhập hoặc mật khẩu", HttpStatus.UNAUTHORIZED);
                }
            } else {
                return new ResponseEntity<>("Sai tên đăng nhập hoặc mật khẩu", HttpStatus.UNAUTHORIZED);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Lỗi server", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}