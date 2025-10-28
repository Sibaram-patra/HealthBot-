package com.HackSih.HealthBot.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users") 
public class User {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String phoneNumber;
    private String Name;
    public User() {}
	public User(Long id, String phoneNumber, String name) {
		this.id = id;
		this.phoneNumber = phoneNumber;
		Name = name;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getName() {
		return Name;
	}
	public void setName(String name) {
		Name = name;
	}
}
