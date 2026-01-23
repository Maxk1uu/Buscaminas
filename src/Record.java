public class Record {
    //Atributos
    private long tiempo;
    private int tamaño;

    //Constructor
    public Record(int tamaño, long tiempo) {
        this.tiempo = tiempo;
        this.tamaño = tamaño;
    }

    //Metodos
    public long getTiempo() {
        return tiempo;
    }
    public int getTamaño() {
        return tamaño;
    }

    @Override
    public String toString() {
        return tamaño+";"+tiempo;
    }
}
