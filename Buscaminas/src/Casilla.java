public class Casilla {
    //Atributos
    private int num=0;
    private final int x;
    private final int y;
    private boolean flag = false;
    private boolean revelado = false;

    //Relaciones
    private Tablero tablero;

    //Constructor
    public Casilla(int x, int y){
        this.x = x;
        this.y = y;
    }

    //Metodos
    public void setNum(int num) {
        if(this.num == 0 || this.num == -1) {
            this.num = num;
        }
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

    public void setRevelado(boolean revelado) {
        this.revelado = revelado;
    }
}

