package com.skillbridge.skillbridge_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "answer_votes",
       uniqueConstraints = @UniqueConstraint(columnNames = {"answer_id", "user_id"}))
public class AnswerVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_id", nullable = false)
    private Answer answer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Long getId() { return id; }
    public Answer getAnswer() { return answer; }
    public void setAnswer(Answer answer) { this.answer = answer; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
