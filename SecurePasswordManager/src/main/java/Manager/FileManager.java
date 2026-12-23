    package Manager;

    import Entity.Credentials;
    import org.json.JSONArray;

    import java.io.*;
    import javax.crypto.*;
    import javax.crypto.spec.GCMParameterSpec;
    import javax.crypto.spec.IvParameterSpec;

    import java.io.FileWriter;
    import java.io.PrintWriter;
    import java.nio.file.Files;
    import java.util.ArrayList;
    import java.util.Base64;

    import org.json.JSONObject;

    public class FileManager {
        private static final String fileName="passwords.json";

        public static void saveToFile(ArrayList<Credentials> credentials, SecretKey key) {
            JSONArray jsonArray=new JSONArray();

            for(Credentials credential:credentials) {
                JSONObject jsonObject=new JSONObject(new java.util.LinkedHashMap<>());
                jsonObject.put("website",credential.getWebsite());
                jsonObject.put("username",credential.getUsername());
                jsonObject.put("password",credential.getPassword());
                jsonArray.put(jsonObject);
            }
            String jsonContent=jsonArray.toString();
            byte[]iv=EncryptionManager.generateIV();
            byte[]encryptedData=EncryptionManager.encrypt(jsonContent,key,iv);

            try(FileOutputStream fos=new FileOutputStream(fileName)){
                fos.write(iv);
                fos.write(encryptedData);
            }catch(IOException _) {
                throw new RuntimeException("Could not save to file");
            }
            System.out.println("Saved to file: "+fileName);
        }

        public static ArrayList<Credentials> loadFromFile(SecretKey key) {

                ArrayList<Credentials> credentials = new ArrayList<>();

                File file = new File(fileName);

                if (!file.exists()) {
                    return credentials;
                }
            try(FileInputStream fis=new FileInputStream(file)){
                byte[]iv=new byte[12];
                int bytesRead=fis.read(iv);
                if(bytesRead!=12) throw new RuntimeException("Invalid IV in file "+fileName);
                byte[]encryptedData=fis.readAllBytes();
                String jsonContent=EncryptionManager.decrypt(encryptedData,key,iv);
                JSONArray jsonArray=new JSONArray(jsonContent);
                for(int i=0;i<jsonArray.length();i++) {
                    JSONObject jsonObject=jsonArray.getJSONObject(i);
                    String website=jsonObject.getString("website");
                    String username=jsonObject.getString("username");
                    String password=jsonObject.getString("password");
                    credentials.add(new Credentials(website,username,password));
                }
            }catch(IOException _) {
                throw new RuntimeException("Could not load from file");
            }
            return credentials;


        }

        public static void exportBackup(ArrayList<Credentials> credentials, SecretKey key){

            try {
                byte[] iv = EncryptionManager.generateIV();
                GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
                    oos.writeObject(credentials);
                }
                byte[] serializedData = baos.toByteArray();
                byte[] encryptedData = cipher.doFinal(serializedData);

                try(FileOutputStream fos=new FileOutputStream("backup.dat")) {

                    fos.write(iv);
                    fos.write(encryptedData);
                    System.out.println("Encrypted backup saved to backup.dat");
                }
            } catch (Exception _) {
                throw new RuntimeException("Could not export backup");
            }
        }

        public static ArrayList<Credentials> loadBackup(SecretKey key){
            try(FileInputStream fis=new FileInputStream("backup.dat")){
                byte[]iv=new byte[16];
                int bytesRead=fis.read(iv);
                if(bytesRead!=16) throw new IOException("Invalid IV in backup file.");

                byte[]encryptedData=fis.readAllBytes();

                GCMParameterSpec gcmSpec=new GCMParameterSpec(128,iv);
                Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.DECRYPT_MODE,key,gcmSpec);

                byte[]decryptedData=cipher.doFinal(encryptedData);
                try(ObjectInputStream ois=new ObjectInputStream(new ByteArrayInputStream(decryptedData))){
                    return (ArrayList<Credentials>) ois.readObject();
                }
            } catch (Exception _) {
                System.out.println("Could not load backup");
                return new ArrayList<>();
            }
        }


    }
