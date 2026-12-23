package Manager;
import javax.crypto.SecretKey;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;

public class MasterPasswordManager {

    private static final String HASH_FILE="master.hash";

    public boolean masterExists(){
        return new File(HASH_FILE).exists();
    }

    /**
     * Creates the master password hash using PBKDF2 with the provided salt.
     */
    public void createMasterPassword(String password, byte[] salt)  {
        SecretKey key = EncryptionManager.deriveKey(password, salt);
        byte[]hash=key.getEncoded();

        try(FileOutputStream fos=new FileOutputStream(HASH_FILE)) {
            fos.write(hash);
        }catch(IOException _) {
            throw new RuntimeException("Could not write to master.hash");
        }
    }

    /**
     * Verifies the entered password against the stored PBKDF2 hash using the provided salt.
     */
    public boolean verifyMasterPassword(String password, byte[] salt) {
        try{
            SecretKey key=EncryptionManager.deriveKey(password,salt);
            byte[]enteredHash=key.getEncoded();

            byte[]storedHash=Files.readAllBytes(new File(HASH_FILE).toPath());

            return Arrays.equals(enteredHash,storedHash);
        }catch(IOException _) {
            return false;
        }
    }


}
