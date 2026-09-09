package com.dev.MindTrack.repo;

import com.dev.MindTrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserRepo extends JpaRepository<User, UUID> {
    User findByUserName(String userName);

    void deleteByUserName(String userName);



}
