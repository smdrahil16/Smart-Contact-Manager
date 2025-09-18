package com.example.Smart_Contact_Manager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name ="\"User\"")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @NotBlank(message = "Name is Required!!")
    @Size(min = 3, max = 20 ,message = "Minimum 3 and Maximum 20 letters are Required")
    private String name;

    @Column(unique = true)
//    @Pattern(regexp = "[^a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+$",message = "Invalid Email")
    private String email;

    @NotNull
    @Size(min=4,message = "Minimum 4 Characters allowed")
    private String password;

    private String role;
    private boolean enabled;
    private String imageUrl;

    @Column(length = 200)
    private String about;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "user", orphanRemoval = true)
    @ToString.Exclude
    private List<Contact> contacts=new ArrayList<>();
}
