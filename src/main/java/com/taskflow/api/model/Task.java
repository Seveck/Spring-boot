package com.taskflow.api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private boolean completed;

    @Column(nullable = false,length = 500)
    private String desciption;

    @Column(name = "created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;

    public Task( String title, String description){
        this.title = title;
        this.desciption = description;
        this.createdAt = LocalDateTime.now();
        this.completed = false;
    }

    @PrePersist
    protected void OnCreate(){
        if(this.createdAt == null){
            this.createdAt = LocalDateTime.now();
        }

    }
}
