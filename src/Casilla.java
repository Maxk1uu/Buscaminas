public class Casilla {
    //Atributos
    private int num;
    private boolean flag;
    private boolean revelado;
    private boolean primeraBomba = false;

    //Relaciones
    private Tablero tablero;

    //Constructor
    public Casilla(){
        flag = false;
        revelado = false;
        num = 0;
    }

    //Metodos
    public void setNum(int num) {
        if(this.num == 0 || this.num == -1) {
            this.num = num;
        }
    }
    public void setPrimeraBomba(boolean primeraBomba) {
        this.primeraBomba = primeraBomba;
    }

    public int getNum() {
        return num;
    }

    public boolean isFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    public boolean isRevelado() {
        return revelado;
    }
    public boolean isPrimeraBomba() {
        return primeraBomba;
    }

    public void setRevelado(boolean revelado) {
        this.revelado = revelado;
    }
}

