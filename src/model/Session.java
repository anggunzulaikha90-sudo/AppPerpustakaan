/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ANGGUN Z
 */
public class Session {
    public static String namaPengguna = "";
    public static String idUser, username, password, role;
    
    public static boolean isLogin(){
        return idUser != null;
    }
    
    
    public static void clear(){
        idUser = null;
        username = null;
        password = null;
        role = null;
    }
}
