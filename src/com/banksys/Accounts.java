package com.banksys;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class Accounts {
    private Connection connection;
    private Scanner scanner;

    public Accounts(Connection connection,Scanner scanner){
        this.connection=connection;
        this.scanner=scanner;
    }

    public long open_acc(String email){
        if(!acc_exists(email)){
            String query="INSERT INTO accounts(account_number,full_name,email,balance,security_pin) VALUES(?,?,?,?,?)";
            scanner.nextLine();
            System.out.println("Enter Name:");
            String name=scanner.nextLine();
            System.out.println("Enter Initial account:");
            double bal=scanner.nextDouble();
            scanner.nextLine();
            System.out.println("Enter Security Pin:");
            String sec_pin=scanner.nextLine();
            try {
                long acc_no=genAccountNo();
                PreparedStatement ps=connection.prepareStatement(query);
                ps.setLong(1,acc_no);
                ps.setString(2,name);
                ps.setString(3,email);
                ps.setDouble(4,bal);
                ps.setString(5,sec_pin);
                int rowaffected=ps.executeUpdate();
                if(rowaffected>0){
                    return acc_no;
                }
                else {
                    throw new RuntimeException("Account creation failed!");
                }
            }
            catch (SQLException e){
                e.printStackTrace();
            }
        }
        throw new RuntimeException("Account Already Exists!");
    }

    public boolean acc_exists(String email){
        String query="SELECT account_number from accounts WHERE email=?";
        try{
            PreparedStatement ps=connection.prepareStatement(query);
            ps.setString(1,email);
            ResultSet rs=ps.executeQuery();
            if(rs.next()){
                return true;
            }
            else {
                return false;
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }

    private long genAccountNo(){
        String query="SELECT account_number FROM accounts ORDER BY account_number DESC LIMIT 1";
        try{
            Statement st=connection.createStatement();
            ResultSet rs=st.executeQuery(query);
            if(rs.next()){
                long l_acc_no=rs.getLong("account_number");
                return l_acc_no+1;
            }
            else {
                return 10000100;
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return 10000100;
    }

    public long getAccount_No(String email){
        String query="SELECT account_number FROM accounts WHERE email=?";
        try{
            PreparedStatement pt=connection.prepareStatement(query);
            pt.setString(1,email);
            ResultSet rs=pt.executeQuery();
            if(rs.next()){
                return rs.getLong("account_number");
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        throw new RuntimeException("Account Number Doesn't Exist!");
    }
}