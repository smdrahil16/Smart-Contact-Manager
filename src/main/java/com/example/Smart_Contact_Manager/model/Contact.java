package com.example.Smart_Contact_Manager.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int cId;

    private String name;
    private String nickName;
    private String work;
    private String email;
    private String phone;
    private String image;

    @Column(length = 200)
    private String description;

    @ManyToOne
    @JsonIgnore
    @ToString.Exclude
    private User user;

    @Override
    public boolean equals(Object obj){
        return this.cId == ((Contact)obj).getCId();
    }
}
