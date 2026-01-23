import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class RecordIO implements Serializable {
    //Metodos
    public static void saveRecord(Record[] listaDeRecords){
        try {
            PrintStream archRecord = new PrintStream(new File("records.txt"));
            for(Record record : listaDeRecords) {
                archRecord.println(record);
            }
            archRecord.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Record[] loadRecord(){
        try {
            Scanner archRecord = new Scanner(new File("records.txt"));
            archRecord.useDelimiter("[\\r\\n;]+");
            ArrayList<Record> listaDeRecords = new ArrayList<>();

            while(archRecord.hasNext()) {
                int tamaño = Integer.parseInt(archRecord.next().trim());
                long tiempo = Long.parseLong(archRecord.next().trim());
                listaDeRecords.add(new Record(tamaño, tiempo));
            }
            archRecord.close();
            return listaDeRecords.toArray(new Record[0]);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            return new Record[0];
        }
    }
}
