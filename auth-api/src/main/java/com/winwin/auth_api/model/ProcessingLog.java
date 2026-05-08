package com.winwin.auth_api.model;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;

@Entity
@Table(name = "processing_log")
public class ProcessingLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID log_id;

    @Column(name="input_text")
    private String inputText;

    @Column(name = "output_text")
    private String outputText;

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ProcessingLog() {}

    public ProcessingLog(User user, String inputText, String outputText) {
        this.user = user;
        this.inputText = inputText;
        this.outputText = outputText;
    }

    public UUID getId() { return log_id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getInputText() { return inputText; }
    public void setInputText(String inputText) { this.inputText = inputText; }
    public String getOutputText() { return outputText; }
    public void setOutputText(String outputText) { this.outputText = outputText; }
    public LocalDateTime getCreatedAt() { return creationTime; }
    public void setCreatedAt(LocalDateTime createdAt) { this.creationTime = createdAt;}


    }
