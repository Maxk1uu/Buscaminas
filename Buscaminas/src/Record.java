import java.io.*;

public class Record implements Serializable {
    //Metodos
    public static void saveRecord(Object record){
        try(FileOutputStream fos = new FileOutputStream("record.obj");
            ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(record);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Object loadRecord(){
        try(FileInputStream fis = new FileInputStream("record.obj") ;
            ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Long) ois.readObject();
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
