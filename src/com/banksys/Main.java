package com.banksys;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Main {
    private static final Properties prop=loadProperties();
    private static final String url=prop.getProperty("db.url");
    private static final String username=prop.getProperty("db.username");
    private static final String password=prop.getProperty("db.password");

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try {
            FileInputStream fis = new FileInputStream("db.properties");
            properties.load(fis);
            fis.close();
        }catch (IOException e){
            throw new RuntimeException(e);
        }
        return properties;
    }
    public static void main(String[] args) throws ClassNotFoundException,SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }
        try{
            Connection con= DriverManager.getConnection(url,username,password);
            Scanner sc=new Scanner(System.in);
            User user=new User(con,sc);
            Accounts accounts=new Accounts(con,sc);
            AccountManager accountManager=new AccountManager(con,sc);

            String email;
            long account_number;

            while (true){
                System.out.println("*** WELCOME TO BANKING SYSTEM ***");
                System.out.println();
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.println("Enter your choice:");
                int choice= sc.nextInt();
                switch (choice){
                    case 1:
                        user.register();
                        break;
                    case 2:
                        email=user.login();
                        if(email!=null){
                            System.out.println();
                            System.out.println("com.banksys.User Logged In!");
                            if(!accounts.acc_exists(email)){
                                System.out.println();
                                System.out.println("1.Open a new Bank Account");
                                System.out.println("2. Exit");
                                if(sc.nextInt()==1){
                                    account_number=accounts.open_acc(email);
                                    System.out.println("Account Created Successfully!");
                                    System.out.println("Your Account Number is:"+account_number);
                                }else {
                                    break;
                                }
                            }
                            account_number=accounts.getAccount_No(email);
                            int choice2=0;
                            while (choice2!=5){
                                System.out.println();
                                System.out.println("1. Debit Money");
                                System.out.println("2. Credit Money");
                                System.out.println("3. Transfer Money");
                                System.out.println("4. Check Balance");
                                System.out.println("5. Log Out");
                                System.out.println("Enter your choice:");
                                choice2=sc.nextInt();
                                switch (choice2){
                                    case 1:
                                        accountManager.debit_money(account_number);
                                        break;
                                    case 2:
                                        accountManager.credit_money(account_number);
                                        break;
                                    case 3:
                                        accountManager.transfer_money(account_number);
                                        break;
                                    case 4:
                                        accountManager.getBal(account_number);
                                        break;
                                    case 5:
                                        break;
                                    default:
                                        System.out.println("Enter valid choice!");
                                        break;
                                }
                            }
                        }
                        else {
                            System.out.println("Incorrect email or password!");
                        }
                        break;
                    case 3:
                        System.out.println("THANK YOU FOR USING BANKING SYSTEM!!!");
                        System.out.println("Exiting System");
                        return;
                    default:
                        System.out.println("Enter Valid choice");
                        break;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}