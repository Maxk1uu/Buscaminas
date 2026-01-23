import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;

public class Tablero{
    //Atributos
    private int tamanio; //filas y columnas (5x5)
    private int minasTotales;
    private int minasRestantes;
    private int banderasUsadas = 0;
    private boolean gameOver = false;
    private boolean gameWon = false;
    private Instant tiempoInicio;
    private Instant tiempoFin;
    private boolean primerClick = true;
    private boolean isTiempoRecord = false;
    private boolean primerClickBomba = true;

    //Relaciones
    Casilla[][] tablero;
    ArrayList<Record> records = new ArrayList<>();

    //Singleton
    private static Tablero instance = null;
    private Tablero() {}
    public static Tablero getInstance() {
        if(instance == null) {
            instance = new Tablero();
        }
        return instance;
    }
    public static void resetInstance() {
        instance = null;
    }

    //Metodos
    public int getMinas() {
        return minasTotales;
    }
    public int getTamanio() {
        return tamanio;
    }
    public int getBanderasUsadas() {
        return banderasUsadas;
    }
    public long getTiempo() {
        return Duration.between(tiempoInicio, tiempoFin).getSeconds();
    }
    public boolean isTiempoRecord() {
        return isTiempoRecord;
    }
    public boolean isGameWon() {
        return gameWon;
    }
    public Casilla getCasilla(int x, int y) {
        return tablero[x][y];
    }
    public Casilla[][] getTablero() {
        return tablero;
    }
    public boolean isGameOver() {
        return gameOver;
    }
    public boolean setTamanio(int tamanio) {
        this.tamanio = tamanio;
        return true;
    }

    public void generarCasillas(int tamaño) {
        this.tamanio = tamaño;
        minasTotales = (tamanio * tamanio) / 5;
        minasRestantes = minasTotales;

        tablero = new Casilla[tamanio][tamanio];
        for(int i = 0; i < tamanio; i++) {
            for(int j = 0; j < tamanio; j++) {
                tablero[i][j] = new Casilla();
            }
        }
        cargarRecords();
    }

    public void generarMinas(int x, int y) { //Los parametros son la casilla donde se hizo el primer click
        //Esto es para que no hayan minas alrededor del primer click
        generarEspacioSeguro(x, y);

        //Genera las minas en lugares randoms
        int minasRestantesTemp = minasTotales;
        while(minasRestantesTemp > 0) {
            int xRandom = (int)(Math.random() * tamanio);
            int yRandom =  (int)(Math.random() * tamanio);

            if(getCasilla(xRandom, yRandom).getNum() != 9 && getCasilla(xRandom, yRandom).getNum() != -1) {
                getCasilla(xRandom, yRandom).setNum(9);
                minasRestantesTemp--;
            }
        }

        //Esto revela las casillas que estan en el borde de la zona segura
        for(int a = 0; a < tamanio; a++){
            for(int b = 0; b < tamanio; b++){
                if(getCasilla(a, b).getNum() == -1) {
                    revelarAlrededor(a, b);
                }

            }
        }
        contarMinasAlrededor();

        revelarAlrededorDeCero();

        tiempoInicio = Instant.now();
    }

    public void revelarAlrededorDeCero() {
        for(int a = 0; a < tamanio; a++){
            for(int b = 0; b < tamanio; b++){
                if(getCasilla(a, b).getNum() == 0 && getCasilla(a, b).isRevelado()) {
                    for (int c = -1; c <= 1; c++) {
                        if (esCasillaValida(a - 1, b + c) && getCasilla(a - 1, b + c).getNum() != 9) {
                            getCasilla(a - 1, b + c).setRevelado(true);
                        }
                        if (esCasillaValida(a, b + c) && getCasilla(a, b + c).getNum() != 9) {
                            getCasilla(a, b + c).setRevelado(true);
                        }
                        if (esCasillaValida(a + 1, b + c) && getCasilla(a + 1, b + c).getNum() != 9) {
                            getCasilla(a + 1, b + c).setRevelado(true);
                        }

                    }
                }
            }
        }
    }

    public void revelarMinas() {
        for(int i = 0; i < tamanio; i++) {
            for(int j = 0; j < tamanio; j++) {
                if(getCasilla(i, j).getNum() == 9) {
                    getCasilla(i, j).setRevelado(true);
                }
            }
        }
    }

    public void gameOver() {
        int contador = 0;
        int casillasTotales = tamanio * tamanio;
        for(int i = 0; i < tamanio; i++) {
            for (int j = 0; j < tamanio; j++) {
                if (getCasilla(i, j).getNum() != 9 && getCasilla(i, j).isRevelado()
                        || getCasilla(i, j).isFlag() && getCasilla(i, j).getNum() == 9) {
                    contador++;
                }
                if(getCasilla(i, j).getNum() == 9 && getCasilla(i, j).isRevelado()) {
                    gameWon = false;
                    gameOver = true;
                    revelarMinas();
                    tiempoFin = Instant.now();
                    break;
                }
            }
        }
        if(contador == casillasTotales) {
           tiempoFin = Instant.now();
           guardarTiempoRecord();
           gameOver = true;
           gameWon = true;
       }
    }

    public void ponerBandera(int x, int y) {
        if(getCasilla(x, y).isFlag()) {
            getCasilla(x, y).setFlag(false);
            banderasUsadas--;
            if(getCasilla(x, y).getNum() == 9) {
                minasRestantes++;
            }
        } else {
            getCasilla(x, y).setFlag(true);
            banderasUsadas++;
            if(getCasilla(x, y).getNum() == 9) {
                minasRestantes--;
                if(minasRestantes == 0) {
                    gameOver();
                }
            }
        }
    }
    
    public void revelarCasilla(int x, int y) {
        if(!getCasilla(x, y).isFlag()) {
            getCasilla(x, y).setRevelado(true);
            if (primerClick) {
                primerClick = false;
                generarMinas(x, y);
            }
            if(getCasilla(x, y).getNum() == 9 && primerClickBomba) {
                getCasilla(x, y).setPrimeraBomba(true);
                primerClickBomba = false;
            }
            for(int a=0; a<tamanio; a++){
                for(int b=0; b<tamanio; b++){
                    if(getCasilla(a, b).isRevelado() && getCasilla(a, b).isFlag()) {
                        getCasilla(a, b).setFlag(false);
                        banderasUsadas--;
                    }
                }
            }
            gameOver();
        }
    }

    public void resetRecords() {
        records.clear();
        RecordIO.saveRecord(records.toArray(new Record[0]));
    }

    public void guardarTiempoRecord() {
        Record newRecord = new Record(getTamanio(), getTiempo());
        Record recordAntiguo = records.stream()
                .filter(r -> r.getTamaño() == getTamanio()).findFirst().orElse(null);
        if(recordAntiguo != null && recordAntiguo.getTiempo() > newRecord.getTiempo()) {
            isTiempoRecord = true;
            records.add(newRecord);
            records.remove(recordAntiguo);
            RecordIO.saveRecord(records.toArray(new Record[0]));
            System.out.println("oo");
        }
        if(recordAntiguo == null) {
            records.add(newRecord);
            isTiempoRecord = true;
            RecordIO.saveRecord(records.toArray(new Record[0]));
        }
    }

    public void cargarRecords() {
        records.addAll(Arrays.asList(RecordIO.loadRecord()));
    }

    public long getMejorTiempo(int tamanio) {
        Record time = records.stream().filter(r -> r.getTamaño() == tamanio).findFirst().orElse(null);
        if(time != null) {
            return time.getTiempo();
        }
        return -1;
    }

    //Metodos privados
    private void generarEspacioSeguro(int x, int y) {
        int arrIzq = (int)(Math.random() * (tamanio/1.5));
        int arriba = (int)(Math.random() * (tamanio/1.5));
        int arrDer = (int)(Math.random() * (tamanio/1.5));
        int izq = (int)(Math.random() * (tamanio/1.5));
        int der = (int)(Math.random() * (tamanio/1.5));
        int abaIzq = (int)(Math.random() * (tamanio/1.5));
        int abajo = (int)(Math.random() * (tamanio/1.5));
        int abaDer = (int)(Math.random() * (tamanio/1.5));

        for(int i = 0; i < arrIzq; i++) {
            if(esCasillaValida(x-i, y-i)) {
                getCasilla(x-i, y-i).setNum(-1);
                getCasilla(x-i, y-i).setRevelado(true);
            }

            if(arriba > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x-i+j, y-i)) {
                        getCasilla(x-i+j, y-i).setNum(-1);
                        getCasilla(x-i+j, y-i).setRevelado(true);
                    }
                }
            }

            if(izq > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x-i, y-i+j)) {
                        getCasilla(x - i, y - i + j).setNum(-1);
                        getCasilla(x - i, y - i + j).setRevelado(true);
                    }

                }
            }
        }

        for(int i = 0; i < arrDer; i++) {
            if(esCasillaValida(x+i, y-i)) {
                getCasilla(x + i, y - i).setNum(-1);
                getCasilla(x + i, y - i).setRevelado(true);
            }

            if(arriba > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x+i-j, y-i)) {
                        getCasilla(x+i-j, y-i).setNum(-1);
                        getCasilla(x+i-j, y-i).setRevelado(true);
                    }
                }
            }

            if(der > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x+i, y-i+j)) {
                        getCasilla(x+i, y-i+j).setNum(-1);
                        getCasilla(x+i, y-i+j).setRevelado(true);
                    }
                }
            }
        }

        for(int i = 0; i < abaIzq; i++) {
            if(esCasillaValida(x-i, y+i)) {
                getCasilla(x-i, y+i).setNum(-1);
                getCasilla(x-i, y+i).setRevelado(true);
            }

            if(abajo > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x-i+j, y+i)) {
                        getCasilla(x-i+j, y+i).setNum(-1);
                        getCasilla(x-i+j, y+i).setRevelado(true);
                    }
                }
            }

            if(izq > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x-i, y+i-j)) {
                        getCasilla(x-i, y+i-j).setNum(-1);
                        getCasilla(x-i, y+i-j).setRevelado(true);
                    }
                }
            }
        }

        for(int i = 0; i < abaDer; i++) {
            if(esCasillaValida(x+i, y+i)) {
                getCasilla(x+i, y+i).setNum(-1);
                getCasilla(x+i, y+i).setRevelado(true);
            }

            if(abajo > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x+i-j, y+i)) {
                        getCasilla(x+i-j, y+i).setNum(-1);
                        getCasilla(x+i-j, y+i).setRevelado(true);
                    }
                }
            }

            if(der > i) {
                for(int j = 1; j < i; j++) {
                    if(esCasillaValida(x+i, y+i-j)) {
                        getCasilla(x+i, y+i-j).setNum(-1);
                        getCasilla(x+i, y+i-j).setRevelado(true);
                    }
                }
            }
        }

        for(int i = 0; i < arriba; i++) {
            if(esCasillaValida(x, y-i)) {
                getCasilla(x, y-i).setNum(-1);
                getCasilla(x, y-i).setRevelado(true);
            }
        }

        for(int i = 0; i < izq; i++) {
            if(esCasillaValida(x-i, y)) {
                getCasilla(x-i, y).setNum(-1);
                getCasilla(x-i, y).setRevelado(true);
            }
        }
        for(int i = 0; i < der; i++) {
            if(esCasillaValida(x+i, y)) {
                getCasilla(x+i, y).setNum(-1);
                getCasilla(x+i, y).setRevelado(true);
            }
        }
        for(int i = 0; i < abajo; i++) {
            if(esCasillaValida(x, y+i)) {
                getCasilla(x, y+i).setNum(-1);
                getCasilla(x, y+i).setRevelado(true);
            }
        }

    }

    private boolean esCasillaValida(int x, int y) {
        return x >= 0 && x < tamanio && y >= 0 && y < tamanio;
    }
    
    private void revelarAlrededor(int x, int y) {
        //Izquierda
        if(esCasillaValida(x-1, y) && getCasilla(x-1, y).getNum() != 9) {
            getCasilla(x-1, y).setRevelado(true);

            //Superior Izquierda
            if(esCasillaValida(x-1, y-1) && getCasilla(x-1, y-1).getNum() != 9) {
                getCasilla(x-1, y-1).setRevelado(true);
            }

            //Inferior Izquierda
            if(esCasillaValida(x-1, y+1) && getCasilla(x-1, y+1).getNum() != 9) {
                getCasilla(x-1, y+1).setRevelado(true);
            }
        }

        //Derecha
        if(esCasillaValida(x+1, y) && getCasilla(x+1, y).getNum() != 9) {
            getCasilla(x+1, y).setRevelado(true);

            //Superior Derecha
            if(esCasillaValida(x+1, y-1) && getCasilla(x+1, y-1).getNum() != 9) {
                getCasilla(x+1, y-1).setRevelado(true);
            }

            //Inferior Derecha
            if(esCasillaValida(x+1, y+1) && getCasilla(x+1, y+1).getNum() != 9) {
                getCasilla(x+1, y+1).setRevelado(true);
            }
        }

        //Arriba
        if(esCasillaValida(x, y-1) && getCasilla(x, y-1).getNum() != 9) {
            getCasilla(x, y-1).setRevelado(true);

            //Superior Izquierda
            if(esCasillaValida(x-1, y-1) && getCasilla(x-1, y-1).getNum() != 9) {
                getCasilla(x-1, y-1).setRevelado(true);
            }

            //Superior Derecha
            if(esCasillaValida(x+1, y-1) && getCasilla(x+1, y-1).getNum() != 9) {
                getCasilla(x+1, y-1).setRevelado(true);
            }
        }

        //Abajo
        if(esCasillaValida(x, y+1) && getCasilla(x, y+1).getNum() != 9) {
            getCasilla(x, y+1).setRevelado(true);

            //Inferior Izquierda
            if(esCasillaValida(x-1, y+1) && getCasilla(x-1, y+1).getNum() != 9) {
                getCasilla(x-1, y+1).setRevelado(true);
            }


            //Inferior Derecha
            if(esCasillaValida(x+1, y+1) && getCasilla(x+1, y+1).getNum() != 9) {
                getCasilla(x+1, y+1).setRevelado(true);
            }
        }
    }
    
    private void contarMinasAlrededor() {
        for(int i=0; i<tamanio; i++) {
            for(int j=0; j<tamanio; j++) {
                int minasAlrededor = 0;
                Casilla casilla = getCasilla(i, j);
                for(int a = -1; a <= 1; a++) {
                    if(esCasillaValida(i-1, j+a) && getCasilla(i-1, j+a).getNum() == 9 ) {
                        minasAlrededor++;
                    }
                    if(esCasillaValida(i, j+a) && getCasilla(i, j+a).getNum() == 9) {
                        minasAlrededor++;
                    }
                    if(esCasillaValida(i+1, j+a) && getCasilla(i+1, j+a).getNum() == 9) {
                        minasAlrededor++;
                    }
                }
                casilla.setNum(minasAlrededor);
            }
        }
    }


}
