/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Session {

    public static String idPengguna;
    public static String namaPengguna;
    public static String userName;
    public static String password;
    public static String role;
    public static String idGuru;
    public static String namaGuru;

    public static void clear() {
        idPengguna = null;
        namaPengguna = null;
        userName = null;
        password = null;
        role = null;
        idGuru = null;
        namaGuru = null;
    }

    public static boolean isLoggedIn() {
        return idPengguna != null && !idPengguna.isBlank();
    }
}