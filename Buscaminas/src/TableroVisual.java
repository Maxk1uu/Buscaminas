import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.*;

public class TableroVisual extends JFrame {
    private JPanel contentPane;
    private JPanel panelEstadisticas;
    private JPanel panelTablero;
    private JLabel labelBomba;
    private JPanel panelMinas;
    private int tamaño;

    //Array
    JButton[][] tabCasillas;

    //Relaciones
    private Tablero tablero;
    private MenuFinal menuFinal;

    public TableroVisual(int tamanio) {
        tamaño = tamanio;
        setContentPane(contentPane);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Buscaminas");

        tablero = new Tablero(tamanio);
        tabCasillas = new JButton[tamanio][tamanio];
        panelTablero.setLayout(new GridLayout(tamanio, tamanio, 5, 5));
        generaTablero();

        pack();
        labelBomba.setText(String.valueOf(tablero.getMinas()));
        iniciaJuego();

        pack();
        setLocationRelativeTo(null);

    }

    //Metodos
    private void actualizar(int x, int y) {
        labelBomba.setText(String.valueOf(tablero.getMinas() - tablero.getBanderasUsadas()));
        pintarCasillas();
        if(tablero.isGameOver()){
            pintarCasillas();
            tablero.guardarTiempoRecord();
            menuFinal = new MenuFinal(tablero.isGameWon(), tablero, this);
            menuFinal.setVisible(true);
        }
    }

    private JButton getCasilla(int x, int y) {
        return tabCasillas[x - 1][y - 1];
    }

    private void generaTablero() {
        Casilla[][] tab = tablero.getTablero();
        for (int x = 1; x <= tab.length; x++) {
            for (int y = 1; y <= tab.length; y++) {
                JButton buttonCasilla = new JButton();
                buttonCasilla.setPreferredSize(new Dimension(30, 30));
                buttonCasilla.setMargin(new Insets(0, 0, 0, 0));
                tabCasillas[x - 1][y - 1] = buttonCasilla;
                panelTablero.add(buttonCasilla);
            }
        }
    }

    private void iniciaJuego() {
        for (int x = 1; x <= tamaño; x++) {
            for (int y = 1; y <= tamaño; y++) {
                int finalY = y;
                int finalX = x;
                getCasilla(x, y).addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if(e.getButton() == MouseEvent.BUTTON1) {
                            tablero.revelarCasilla(finalX-1, finalY-1);
                            actualizar(finalX, finalY);
                        }
                        if(e.getButton() == MouseEvent.BUTTON3 && !tablero.getCasilla(finalX-1, finalY-1).isRevelado()) {
                            tablero.ponerBandera(finalX-1, finalY-1);
                            actualizar(finalX, finalY);
                        }
                    }
                });
            }
        }
    }

    private void pintarCasillas() {
        for (int x = 0; x < tabCasillas.length; x++) {
            for (int y = 0; y < tabCasillas.length; y++) {
                if (tablero.getCasilla(x, y).isRevelado()) {
                    tabCasillas[x][y].setBackground(Color.LIGHT_GRAY);
                    tabCasillas[x][y].setEnabled(false);
                    tabCasillas[x][y].setBorderPainted(false);
                    if (tablero.getCasilla(x, y).getNum() == -1 || tablero.getCasilla(x, y).getNum() == 0) {
                        tabCasillas[x][y].setText("");
                    }
                    if (tablero.getCasilla(x, y).getNum() > 0 && tablero.getCasilla(x, y).getNum() < 9) {
                        tabCasillas[x][y].setText(String.valueOf(tablero.getCasilla(x, y).getNum()));
                    }
                    if (tablero.getCasilla(x, y).getNum() == 9) {
                        tabCasillas[x][y].setBackground(Color.RED);
                        tabCasillas[x][y].setText("X");
                    }
                }
                if(tablero.getCasilla(x, y).isFlag()) {
                    tabCasillas[x][y].setText("|>");
                    tabCasillas[x][y].setForeground(Color.BLUE);
                }
                if(!tablero.getCasilla(x, y).isFlag() && !tablero.getCasilla(x, y).isRevelado()) {
                    tabCasillas[x][y].setText("");
                }
                if(tablero.isGameOver() && tablero.getCasilla(x, y).getNum() == 9 && tablero.getCasilla(x, y).isFlag()) {
                    tabCasillas[x][y].setBackground(Color.GREEN);
                }
                if(tablero.isGameOver() && tablero.getCasilla(x, y).getNum() != 9 && tablero.getCasilla(x, y).isFlag()) {
                    tabCasillas[x][y].setBackground(Color.ORANGE);
                }
            }
        }
    }
}
