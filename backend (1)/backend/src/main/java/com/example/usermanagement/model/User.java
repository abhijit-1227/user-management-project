package com.example.usermanagement.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password;

    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;


    // getters setters
    public Long getId() {
        return id; }
    public String getName() {
        return name; }
    public String getEmail() {
        return email; }
    public String getPassword() {
        return password; }
    public Role getRole() {
        return role; }
    //setter
    public void setId(Long id) {
        this.id = id; }
    public void setName(String name) {
        this.name = name; }
    public void setEmail(String email) {
        this.email = email; }
    public void setPassword(String password) {
        this.password = password; }
    public void setRole(Role role) {
        this.role = role; }
}
