package com.rainbowforest.userservice.service;

import com.rainbowforest.userservice.entity.User;
import com.rainbowforest.userservice.entity.UserRole;
import com.rainbowforest.userservice.repository.UserRepository;
import com.rainbowforest.userservice.repository.UserRoleRepository;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User getUserByName(String userName) {
        return userRepository.findByUserName(userName);
    }

    @Override
    public User saveUser(User user) {
        user.setActive(1);

        // 👇 CHỈ MÃ HÓA NẾU MẬT KHẨU CHƯA ĐƯỢC MÃ HÓA (BCrypt thường bắt đầu bằng $2a$)
        if (user.getUserPassword() != null && !user.getUserPassword().startsWith("$2a$")) {
            String hashedPassword = BCrypt.hashpw(user.getUserPassword(), BCrypt.gensalt(10));
            user.setUserPassword(hashedPassword);
        }

        // CHỈ GÁN ROLE_USER NẾU CHƯA CÓ ROLE (Tránh làm mất quyền ADMIN khi update)
        if (user.getRole() == null) {
            UserRole role = userRoleRepository.findUserRoleByRoleName("ROLE_USER");
            user.setRole(role);
        }
        
        return userRepository.save(user);
    }
    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
