package com.banksys;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AccountManager {
    private Connection connection;
    private Scanner scanner;

    AccountManager(Connection connection,Scanner scanner){
        this.connection=connection;
        this.scanner=scanner;
    }

    public void credit_money(long acc_no) throws SQLException{
        scanner.nextLine();
        System.out.println("Enter Account:");
        double amount=scanner.nextDouble();
        scanner.nextLine();
        System.out.println("Enter Security Pin:");
        String sec_pin=scanner.nextLine();
        String query="SELECT* FROM accounts WHERE account_number=? AND security_pin=?";
        try {
            connection.setAutoCommit(false);
            if(acc_no!=0){
                PreparedStatement ps=connection.prepareStatement(query);
                ps.setLong(1,acc_no);
                ps.setString(2,sec_pin);
                ResultSet rs=ps.executeQuery();

                if(rs.next()){
                    String credit_query="UPDATE accounts SET balance=balance+? WHERE account_number=?";
                    PreparedStatement pst=connection.prepareStatement(credit_query);
                    pst.setDouble(1,amount);
                    pst.setLong(2,acc_no);

                    int rowsaffected=pst.executeUpdate();
                    if(rowsaffected>0){
                        System.out.println("₹"+amount+" credited Successfully!");
                        connection.commit();
                        connection.setAutoCommit(true);
                        return;
                    }
                    else{
                        System.out.println("Transaction Failed!");
                        connection.rollback();
                        connection.setAutoCommit(true);
                    }
                }
                else {
                    System.out.println("Invalid Pin!");
                }
            }else {
                System.out.println("Invalid Account Number!");
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        connection.setAutoCommit(true);
    }

    public void debit_money(long acc_no) throws SQLException{
        scanner.nextLine();
        System.out.println("Enter Account:");
        double amount=scanner.nextDouble();
        scanner.nextLine();
        System.out.println("Enter Security Pin:");
        String sec_pin=scanner.nextLine();
        String query="SELECT* FROM accounts WHERE account_number=? AND security_pin=?";
        try {
            connection.setAutoCommit(false);
            if(acc_no!=0){
                PreparedStatement ps=connection.prepareStatement(query);
                ps.setLong(1,acc_no);
                ps.setString(2,sec_pin);
                ResultSet rs=ps.executeQuery();

                if(rs.next()){
                    double cur_bal=rs.getDouble("balance");
                    if(amount<=cur_bal){
                        String debit_query="UPDATE accounts SET balance=balance-? WHERE account_number=?";
                        PreparedStatement pst=connection.prepareStatement(debit_query);
                        pst.setDouble(1,amount);
                        pst.setLong(2,acc_no);
                        int rowsaffected=pst.executeUpdate();
                        if (rowsaffected>0){
                            System.out.println("₹"+amount+" debited Successfully!");
                            connection.commit();
                            connection.setAutoCommit(true);
                            return;
                        }
                        else {
                            System.out.println("Transaction Failed!");
                            connection.rollback();
                            connection.setAutoCommit(true);
                        }
                    }else {
                        System.out.println("Insufficient Balance!");
                    }
                }
                else {
                    System.out.println("Invalid Pin!");
                }
            }else {
                System.out.println("Invalid Account Number!");
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
        connection.setAutoCommit(true);
    }

    public void transfer_money(long sender_Acc_no) throws SQLException{
        scanner.nextLine();
        System.out.println("Enter Receiver Account Number:");
        long rec_acc_number=scanner.nextLong();
        System.out.println("Enter Amount:");
        double amount=scanner.nextDouble();
        scanner.nextLine();
        System.out.println("Enter Security Pin:");
        String sec_pin=scanner.nextLine();
        String query="SELECT* FROM accounts WHERE account_number=? AND security_pin=?";
        try{
            connection.setAutoCommit(false);
            if(sender_Acc_no!=0 && rec_acc_number!=0){
                PreparedStatement ps=connection.prepareStatement(query);
                ps.setLong(1,sender_Acc_no);
                ps.setString(2,sec_pin);
                ResultSet rs= ps.executeQuery();

                if(rs.next()){
                    double cur_bal=rs.getDouble("balance");
                    if(amount<=cur_bal){
                        String debit_query="UPDATE accounts SET balance=balance-? WHERE account_number=?";
                        String credit_query="UPDATE accounts SET balance=balance+? WHERE account_number=?";
                        PreparedStatement creditps=connection.prepareStatement(credit_query);
                        creditps.setDouble(1,amount);
                        creditps.setLong(2,rec_acc_number);
                        PreparedStatement debitps=connection.prepareStatement(debit_query);
                        debitps.setDouble(1,amount);
                        debitps.setLong(2,sender_Acc_no);
                        int rowsaffected1=debitps.executeUpdate();
                        int rowsaffected2=creditps.executeUpdate();
                        if(rowsaffected1>0 && rowsaffected2>0){
                            System.out.println("Transaction Successful!");
                            System.out.println("₹"+amount+" Transferred Successfully!");
                            connection.commit();
                            connection.setAutoCommit(true);
                            return;
                        }else {
                            System.out.println("Transaction Failed!");
                            connection.rollback();
                            connection.setAutoCommit(true);
                        }
                    }else {
                        System.out.println("Insufficient Balance!");
                    }
                }else{
                    System.out.println("Invalid Security Pin!");
                }
            }else {
                System.out.println();
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        connection.setAutoCommit(true);
    }

    public void getBal(long account_number){
        scanner.nextLine();
        System.out.println("Enter Security Pin:");
        String sec_pin=scanner.nextLine();
        String query="SELECT balance FROM accounts WHERE account_number=? AND security_pin=?";
        try{
            PreparedStatement ps=connection.prepareStatement(query);
            ps.setLong(1,account_number);
            ps.setString(2,sec_pin);
            ResultSet rs= ps.executeQuery();
            if(rs.next()){
                double bal=rs.getDouble("balance");
                System.out.println("Balance:"+bal);
            }
            else {
                System.out.println("Invalid Pin!");
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }
}