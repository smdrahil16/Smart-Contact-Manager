package com.example.Smart_Contact_Manager.repo;

import com.example.Smart_Contact_Manager.model.Contact;
import com.example.Smart_Contact_Manager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ContactRepo extends JpaRepository<Contact, Integer> {

    public List<Contact> findByNameContainingAndUser(String name, User user);

    @Query("from Contact as c where c.user.id = :userId")
    public Page<Contact> findContactsByUser(@Param("userId") int userId, Pageable pageable);
}
