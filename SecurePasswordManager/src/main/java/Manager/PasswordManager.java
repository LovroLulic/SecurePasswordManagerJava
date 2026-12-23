package Manager;

import Entity.Credentials;

import java.io.*;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PasswordManager {
    private static final Logger LOGGER = Logger.getLogger(PasswordManager.class.getName());

    private ArrayList<Credentials> credentials=new ArrayList<>();

    public void PressEnterToContinue(){
        System.out.println("Press Enter to continue...");

        try{
            System.in.read();
        }catch(IOException _){

        }
    }


    public void addCredential(String website, String username, String password) {
        credentials.add(new Credentials(website, username, password));
    }

    public void viewCredentials() {
        if(credentials.isEmpty()) {
            LOGGER.log(Level.INFO, "No credentials found");
            return;
        }
        for(int i=0;i<credentials.size();i++) {
            LOGGER.log(Level.INFO, (i+1)+". "+credentials.get(i));
        }
    }

    public boolean deleteCredential(int index) {
        if(index>0 && index<=credentials.size()) {
            credentials.remove(index-1);
            return true;



        }
        else {
            LOGGER.log(Level.INFO, "Invalid index");
            return false;
        }
    }

    public void searchByWebsite(String website) {
        boolean found=false;
        if(credentials.isEmpty()) {
            LOGGER.log(Level.INFO, "\nNo credentials found");
            PressEnterToContinue();
            return;
        }
        for(int i=0; i<credentials.size();i++) {
            if(credentials.get(i).getWebsite().toLowerCase().contains(website.toLowerCase())) {
                LOGGER.log(Level.INFO, (i+1)+". "+credentials.get(i));
                found=true;
            }
        }
        if(!found) {
            System.out.println("\nNo credentials found");
        }
        PressEnterToContinue();

    }

    public void searchByUsername(String username) {
        boolean found=false;
        if(credentials.isEmpty()) {
            System.out.println("\nNo credentials found");
            PressEnterToContinue();
            return;
        }
        for(int i=0; i<credentials.size();i++) {
            if(credentials.get(i).getUsername().toLowerCase().contains(username.toLowerCase())) {
                System.out.println();
                System.out.println((i+1)+". "+credentials.get(i));
                found=true;
            }
        }
        if(!found) {
            System.out.println("\nNo credentials found");
        }
        PressEnterToContinue();
    }

    public boolean credentialExists(String website, String username){
        for(Credentials c:credentials){
            if(c.getWebsite().equalsIgnoreCase(website) && c.getUsername().equalsIgnoreCase(username)){
                return true;
            }
        }
        return false;
    }

    public void editCredential(int index, String website, String username, String password) {
        if(index>0 && index<=credentials.size()) {
            Credentials cred = credentials.get(index-1);
            String newWebsite=(website!=null) ? website : cred.getWebsite();
            String newUsername=(username!=null) ? username : cred.getUsername();
            String newPassword=(password!=null) ? password : cred.getPassword();
            credentials.set(index-1, new Credentials(newWebsite, newUsername, newPassword));
        }
        else {
            System.out.println("Invalid index");
        }
    }

    public ArrayList<Credentials> getCredentials() {
        return credentials;
    }
}
