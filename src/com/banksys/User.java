package com.banksys;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class User {
    private Connection connection;
    private Scanner scanner;

    public User(Connection connection,Scanner scanner){
        this.connection=connection;
        this.scanner=scanner;
    }

    public void register(){
        scanner.nextLine();
        System.out.println("Full Name:");
        String name=scanner.nextLine();
        System.out.println("Email:");
        String email=scanner.nextLine();
        System.out.println("Password:");
        String password=scanner.nextLine();
        if(user_exist(email)){
            System.out.println("com.banksys.User already exists!");
            return;
        }
        String query="INSERT INTO user(full_name,email,password) VALUES(?,?,?)";
        try{
            PreparedStatement prest=connection.prepareStatement(query);
            prest.setString(1,name);
            prest.setString(2,email);
            prest.setString(3,password);
            int affrows=prest.executeUpdate();
            if(affrows>0){
                System.out.println("Registration Successful!");
            }
            else{
                System.out.println("Registration Failed!");
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }

    public String login(){
        scanner.nextLine();
        System.out.println("Email:");
        String email=scanner.nextLine();
        System.out.println("Password:");
        String password=scanner.nextLine();
        String query="SELECT* FROM user WHERE email=? AND password=?";
        try{
            PreparedStatement prest=connection.prepareStatement(query);
            prest.setString(1,email);
            prest.setString(2,password);
            ResultSet rs=prest.executeQuery();
            if(rs.next()){
                return email;
            }
            else{
                return null;
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return null;
    }

    public boolean user_exist(String email){
        String query="SELECT* FROM user WHERE email=?";
        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            preparedStatement.setString(1,email);
            ResultSet rs=preparedStatement.executeQuery();
            if(rs.next()){
                return true;
            }
            else{
                return false;
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}