/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ThinkPad
 */
public class modelAkunPengguna {
 

    private String idUser;
    private String username;
    private String password;
    private String role;
    private String idGuru;

    public modelAkunPengguna() {
    }

   public modelAkunPengguna(String idUser, String username, String password, String role, String idGuru) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.role = role;
        this.idGuru = idGuru;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }
}

