package com.example.Smart_Contact_Manager.repo;

import com.example.Smart_Contact_Manager.model.User;
import jakarta.annotation.security.PermitAll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User, Integer> {

    @Query("select u from User u where u.email= :email")
    public User findByUserName(@Param("email") String email);

}
