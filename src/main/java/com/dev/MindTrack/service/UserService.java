package com.dev.MindTrack.service;

import com.dev.MindTrack.DTO.request.UserRequest;
import com.dev.MindTrack.DTO.response.UserResponse;
import com.dev.MindTrack.entity.User;
import com.dev.MindTrack.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserResponse saveNewUser(UserRequest request) {

        User user = new User();

        user.setUserName(request.userName());
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepo.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getUserName()
        );
    }

    public void saveUser(User newUser) {
        userRepo.save(newUser);
    }

    public List<User> getAll() {
        return userRepo.findAll();
    }

    public void delById(UUID id) {
        userRepo.deleteById(id);
    }

    public User findByUserName(String userName) {
        return userRepo.findByUserName(userName);
    }

    public void delByUserName(String userName) {
        userRepo.deleteByUserName(userName);
    }

    public void saveAdmin(User user) {

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        userRepo.save(user);
    }
}
