package com.example.Smart_Contact_Manager.controller;

import com.example.Smart_Contact_Manager.model.Contact;
import com.example.Smart_Contact_Manager.model.User;
import com.example.Smart_Contact_Manager.repo.ContactRepo;
import com.example.Smart_Contact_Manager.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
public class SearchController {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ContactRepo contactRepo;

    @GetMapping("/search/{query}")
    public ResponseEntity<?> search(@PathVariable("query") String query, Principal principal)
    {
        String userName = principal.getName();
        User user = userRepo.findByUserName(userName);

        List<Contact> contacts = contactRepo.findByNameContainingAndUser(query, user);

        return ResponseEntity.ok(contacts);
    }

}
