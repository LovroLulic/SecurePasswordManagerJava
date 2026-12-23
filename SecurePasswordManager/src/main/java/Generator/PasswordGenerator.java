package Generator;

import java.security.SecureRandom;
import java.util.Random;



public class PasswordGenerator {

    private static final int DEFAULT_LENGTH=30;
    private static final String CHARACTERS="abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%^&*()";
    private static final SecureRandom RANDOM=new SecureRandom();


    public static String generatePassword() {
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<DEFAULT_LENGTH;i++) {
            int index=RANDOM.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();

    }
}
