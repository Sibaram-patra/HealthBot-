package com.HackSih.HealthBot.model;

import com.HackSih.HealthBot.model.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Message {
      @Id
      @GeneratedValue(strategy=GenerationType.IDENTITY)
      private Long id;
      
      private String sender;
      private String content;
      private LocalDateTime timestamp;
      
      @ManyToOne
      @JoinColumn(name="user_id")
      private User user;
      public Message() {}
	  public Message(Long id, String sender, String content, LocalDateTime timestamp, User user) {
		this.id = id;
		this.sender = sender;
		this.content = content;
		this.timestamp = timestamp;
		this.user = user;
	  }
	  public Long getId() {
		  return id;
	  }
	  public void setId(Long id) {
		  this.id = id;
	  }
	  public String getSender() {
		  return sender;
	  }
	  public void setSender(String sender) {
		  this.sender = sender;
	  }
	  public String getContent() {
		  return content;
	  }
	  public void setContent(String content) {
		  this.content = content;
	  }
	  public LocalDateTime getTimestamp() {
		  return timestamp;
	  }
	  public void setTimestamp(LocalDateTime timestamp) {
		  this.timestamp = timestamp;
	  }
	  public User getUser() {
		  return user;
	  }
	  public void setUser(User user) {
		  this.user = user;
	  }
}
