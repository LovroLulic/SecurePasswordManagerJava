package org.passmanager;
import Entity.Credentials;
import Generator.PasswordGenerator;
import Manager.EncryptionManager;
import Manager.FileManager;
import Manager.MasterPasswordManager;
import Manager.PasswordManager;

import java.util.*;
import java.io.*;
import javax.crypto.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args)  {
        Scanner sc=new Scanner(System.in);


        SecretKey key=login(sc);
        if(key==null){
            System.out.println("Login Failed.");
            return;
        }


        PasswordManager passwordManager=new PasswordManager();
        passwordManager.getCredentials().addAll(FileManager.loadFromFile(key));
        System.out.println("Loaded "+passwordManager.getCredentials().size()+" credentials from file");

        boolean running=true;
        System.out.println("--------------------------------------------------");
        while(running) {
            System.out.println("1. Add Credentials");
            System.out.println("2. Delete Credentials");
            System.out.println("3. View Credentials");
            System.out.println("4. Edit Credentials");
            System.out.println("5. Search");
            System.out.println("6. Save");
            System.out.println("7. Backup Options");
            System.out.println("8. Exit");

            int choice=-1;
            while(true){
                System.out.print("Enter Choice: ");
                try {
                    choice=sc.nextInt();
                    if(choice>=1 && choice<=8) {
                        break;
                    }
                    else {
                        System.out.println("Invalid choice");
                    }
                }catch(Exception _) {
                System.out.println("Invalid choice, please enter a number between 1 and 6!");
                sc.nextLine();
                }
            }



            sc.nextLine();
            switch(choice){
                case 1:
                    System.out.println("--------------------------------------------------");
                    addCred(sc, passwordManager);
                    System.out.println("--------------------------------------------------");
                    break;
                case 2:
                    System.out.println("--------------------------------------------------");
                    deleteCred(sc, passwordManager);
                    System.out.println("--------------------------------------------------");
                    break;
                case 3:
                    System.out.println("--------------------------------------------------");
                    passwordManager.viewCredentials();
                    System.out.println("--------------------------------------------------");
                    break;
                case 4:
                    System.out.println("--------------------------------------------------");
                    editCred(passwordManager, sc);
                    System.out.println("--------------------------------------------------");
                    break;
                case 5:
                    System.out.println("--------------------------------------------------");
                    if (searchOption(sc, passwordManager)) continue;
                    System.out.println("--------------------------------------------------");
                    break;
                case 6:
                    System.out.println("--------------------------------------------------");
                    FileManager.saveToFile(passwordManager.getCredentials(), key);
                    System.out.println("--------------------------------------------------");
                    break;
                case 7:
                    System.out.println("--------------------------------------------------");
                    backupOptions(sc, passwordManager,key);
                    System.out.println("--------------------------------------------------");
                    break;
                case 8:
                    System.out.println("Saving and exiting...");
                    FileManager.saveToFile(passwordManager.getCredentials(),key);
                    running=false;
                    break;
            }
        }
    }

    private static boolean editCred(PasswordManager passwordManager, Scanner sc) {
        passwordManager.viewCredentials();
        System.out.println("--------------------------------------------------");
        System.out.println("--------------------------------------------------");
        System.out.println("1. Edit Website\n2. Edit Username\n3. Edit Password\n4. Back");
        int editChoice;
        try{
            editChoice= sc.nextInt();
            sc.nextLine();
        } catch (Exception _) {
            System.out.println("Invalid choice, please enter a number between 1 and 4!");
            sc.nextLine();
            return true;
        }
        
        if(editChoice==1) {
            System.out.println("Enter index of credentials to edit: ");
            int index;
            try {
                index = sc.nextInt();
                sc.nextLine();
            } catch (Exception _) {
                System.out.println("Invalid index format!");
                sc.nextLine();
                return true;
            }
            System.out.println("Enter new Website: ");
            String website= sc.nextLine();
            passwordManager.editCredential(index,website,null,null);
        }
        else if(editChoice==2) {
            System.out.println("Enter index of credentials to edit: ");
            int index;
            try {
                index = sc.nextInt();
                sc.nextLine();
            } catch (Exception _) {
                System.out.println("Invalid index format!");
                sc.nextLine();
                return true;
            }
            System.out.println("Enter new Username: ");
            String username= sc.nextLine();
            passwordManager.editCredential(index,null,username,null);
        }
        else if(editChoice==3) {
            System.out.println("Enter index of credentials to edit: ");
            int index;
            try {
                index = sc.nextInt();
                sc.nextLine();
            } catch (Exception _) {
                System.out.println("Invalid index format!");
                sc.nextLine();
                return true;
            }
            System.out.println("Enter new Password: ");
            String password= sc.nextLine();
            passwordManager.editCredential(index,null,null,password);
        }
        else if(editChoice==4) {
            System.out.println("Returning to main menu");
            System.out.println("--------------------------------------------------");
            return true;
        }
        else {
            System.out.println("Invalid choice");
        }
        return false;
    }

    private static boolean searchOption(Scanner sc, PasswordManager passwordManager) {
        System.out.print("1. Search by website.\n2. Search by username.\nChoice: ");
        int searchChoice;
        try {
            searchChoice = sc.nextInt();
            sc.nextLine();
        } catch (Exception _) {
            System.out.println("Invalid choice format! Please enter 1 or 2.");
            sc.nextLine();
            return true;
        }

        if(searchChoice!=1 && searchChoice!=2){
            System.out.println("Invalid choice. Please enter 1 or 2.");
            return true;
        }
        else{
            if(searchChoice==1){
                searchByWeb(sc, passwordManager);
            }
            else{
                searchByUsername(sc, passwordManager);
            }
        }
        return false;
    }

    private static void backupOptions(Scanner sc, PasswordManager passwordManager, SecretKey key) {
        System.out.print("1. Save backup.\n2. Load Backup.\nChoice: ");
        int exportChoice;
        try {
            exportChoice = sc.nextInt();
            sc.nextLine();
        } catch (Exception _) {
            System.out.println("Invalid choice format!");
            sc.nextLine();
            return;
        }

        if(exportChoice==1){
            FileManager.exportBackup(passwordManager.getCredentials(),key);
        }
        else if(exportChoice==2){
            ArrayList<Credentials> backupData=FileManager.loadBackup(key);
            if(!backupData.isEmpty()){
                passwordManager.getCredentials().clear();
                passwordManager.getCredentials().addAll(backupData);
                System.out.println("Backup loaded: "+backupData.size()+" credentials");
            }
        }
        else{
            System.out.println("No backup found.");
        }
    }

    private static SecretKey login(Scanner sc) {
        MasterPasswordManager masterPasswordManager=new MasterPasswordManager();
        byte[] salt;
        File saltFile=new File("salt.bin");
        if (!saltFile.exists()) {
            salt=EncryptionManager.generateSalt();
            try(var fos = new FileOutputStream(saltFile)) {
                fos.write(salt);
            }catch(IOException _) {
                throw new RuntimeException("Could not write to salt.bin");
            }
        }else{
            try(var fis=new FileInputStream(saltFile)){
                salt=fis.readAllBytes();
            }catch(IOException _) {
                throw new RuntimeException("Could not read from salt.bin");
            }

        }
        String masterpassword=null;
        if(!masterPasswordManager.masterExists()) {

            int tries=0;
            int maxTries=3;
            while(tries<maxTries) {
                System.out.print("Create Master Password: ");
                String password= sc.nextLine();
                if(password.length()<8){
                    System.out.println("Password must be at least 8 characters long");
                    tries++;
                    continue;
                }
                System.out.print("Enter Master Password Again: ");
                String confirmPassword= sc.nextLine();
                if(password.equals(confirmPassword) && !password.isBlank()) {
                    masterPasswordManager.createMasterPassword(password,salt);
                    System.out.println("Master Password Created ✓");
                    masterpassword=password;
                    break;
                }
                else {
                    tries++;
                    System.out.println("Passwords do not match, "+(maxTries-tries)+" tries remaining");

                }




            }
            if(tries==maxTries) {
                System.out.println("Maximum number of tries reached, exiting...");
                return null;
            }

        }
        else{
            int tries=0;
            int maxTries=3;
            while(tries<maxTries) {
                System.out.print("Enter Master Password: ");
                String password= sc.nextLine();
                if(!masterPasswordManager.verifyMasterPassword(password,salt)) {
                    tries++;
                    System.out.println("Incorrect Password, "+(maxTries-tries)+" tries remaining");
                }
                else{
                    System.out.println("Master Password Verified ✓");
                    masterpassword=password;
                    break;
                }
            }
            if(tries==maxTries) {
                System.out.println("Maximum number of tries reached, exiting...");
                return null;
            }

        }
        return EncryptionManager.deriveKey(masterpassword,salt);
    }

    private static void searchByWeb(Scanner sc, PasswordManager passwordManager) {
        System.out.println("Website: ");
        String website= sc.nextLine();
        passwordManager.searchByWebsite(website);
    }

    private static void searchByUsername(Scanner sc, PasswordManager passwordManager){
        System.out.println("Username: ");
        String username= sc.nextLine();
        passwordManager.searchByUsername(username);
    }

    private static void deleteCred(Scanner sc, PasswordManager passwordManager) {
        System.out.println("Enter index of credentials to delete: ");
        int index;
        try {
            index = sc.nextInt();
            sc.nextLine();
        } catch (Exception _) {
            System.out.println("Invalid index format!");
            sc.nextLine();
            return;
        }
        System.out.println("Are you sure you want to delete this credential? (y/n)");
        String confirm= sc.nextLine();
        if(confirm.equalsIgnoreCase("y")) {
            if(passwordManager.deleteCredential(index)){
                System.out.println("Credentials deleted successfully");
            }
        }
        else {
            System.out.println("Deletion cancelled");
        }



    }

    private static void addCred(Scanner sc, PasswordManager passwordManager) {
        System.out.println("Enter Website: ");
        String website= sc.nextLine();
        if(website.isBlank()) {
            System.out.println("Website cannot be empty");
            return;
        }
        System.out.println("Enter Username/Email: ");
        String username= sc.nextLine();
        if(username.isBlank()) {
            System.out.println("Username/Email cannot be empty");
            return;
        }

        if(passwordManager.credentialExists(website,username)){
            System.out.println("Credential already exists");
            return;
        }

        System.out.println("Generate Password: (y/n)");
        String confirm= sc.nextLine();
        if(!confirm.equalsIgnoreCase("y") && !confirm.equalsIgnoreCase("n")) {
            System.out.println("Invalid input");
            return;
        }
        if(confirm.equalsIgnoreCase("y")) {
            String password= PasswordGenerator.generatePassword();
            passwordManager.addCredential(website,username,password);
            System.out.println("Generated Password: "+password);
        }
        else{
            System.out.println("Enter Password: ");
            String password= sc.nextLine();
            if(password.isBlank()) {
                System.out.println("Password cannot be empty");
                return;
            }
            passwordManager.addCredential(website,username,password);
        }
        System.out.println("Credentials added successfully");

    }
}
