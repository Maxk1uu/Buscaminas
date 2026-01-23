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
    private JPanel barraSuperior;
    private JButton buttonClose;
    private JButton buttonMinimize;
    private JLabel iconoVentana;
    private int tamaño;
    private int xMouse = 0;
    private int yMouse = 0;

    //Array
    JButton[][] tabCasillas;

    //Relaciones
    private Tablero tablero;
    private MenuFinal menuFinal;

    public TableroVisual(int tamanio) {
        tamaño = tamanio;
        setContentPane(contentPane);

        //Barra Superior
        setUndecorated(true);
        buttonClose.setBorderPainted(false);
        buttonMinimize.setBorderPainted(false);
        buttonClose.addActionListener(e -> System.exit(0));
        buttonMinimize.addActionListener(e -> setState(ICONIFIED));

        barraSuperior.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                xMouse = evt.getX();
                yMouse = evt.getY();
            }
        });

        barraSuperior.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                int x = evt.getXOnScreen();
                int y = evt.getYOnScreen();
                setLocation(x - xMouse, y - yMouse);
            }
        });

        tablero = Tablero.getInstance();
        tablero.generarCasillas(tamaño);
        tabCasillas = new JButton[tamanio][tamanio];
        panelTablero.setLayout(new GridLayout(tamanio, tamanio, 1, 1));
        generaTablero();

        labelBomba.setText(String.valueOf(tablero.getMinas()));
        iniciaJuego();

        pack();
        setLocationRelativeTo(null);

    }

    //Metodos
    private void actualizar() {
        labelBomba.setText(String.valueOf(tablero.getMinas() - tablero.getBanderasUsadas()));
        pintarCasillas();
        if(tablero.isGameOver()){
            pintarCasillas();
            menuFinal = new MenuFinal(tablero.isGameWon(), this);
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
                buttonCasilla.setPreferredSize(new Dimension(40, 40));
                buttonCasilla.setMargin(new Insets(0, 0, 0, 0));
                buttonCasilla.setFont(new Font("Arial", Font.BOLD, 11));
                buttonCasilla.setBackground(Color.decode("#5EA866"));
                buttonCasilla.setForeground(Color.decode("#262B28"));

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
                        if(e.getButton() == MouseEvent.BUTTON1 && !tablero.getCasilla(finalX-1, finalY-1).isRevelado()) {
                            tablero.revelarCasilla(finalX-1, finalY-1);
                            actualizar();
                        }
                        if(e.getButton() == MouseEvent.BUTTON3 && !tablero.getCasilla(finalX-1, finalY-1).isRevelado()) {
                            tablero.ponerBandera(finalX-1, finalY-1);
                            actualizar();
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
                    tabCasillas[x][y].setBackground(Color.decode("#93A891"));
                    tabCasillas[x][y].setBorderPainted(false);
                    if (tablero.getCasilla(x, y).getNum() == -1 || tablero.getCasilla(x, y).getNum() == 0) {
                        tabCasillas[x][y].setText("");
                    }
                    if (tablero.getCasilla(x, y).getNum() > 0 && tablero.getCasilla(x, y).getNum() < 9) {
                        tabCasillas[x][y].setText(String.valueOf(tablero.getCasilla(x, y).getNum()));
                    }
                    if (tablero.getCasilla(x, y).getNum() == 9) {
                        tabCasillas[x][y].setBackground(Color.decode("#8B3A3A"));
                        ponerImagenEnCasilla("/Imagenes/Mina.png", tabCasillas[x][y], 25);
                        if(tablero.getCasilla(x, y).isPrimeraBomba()) {
                            ponerImagenEnCasilla("/Imagenes/Explosion.png", tabCasillas[x][y], 40);
                        }
                    }
                }
                if(tablero.getCasilla(x, y).isFlag()) {
                    tabCasillas[x][y].setText("|>");
                    tabCasillas[x][y].setForeground(Color.decode("#4A6D8C"));
                }
                if(!tablero.getCasilla(x, y).isFlag() && !tablero.getCasilla(x, y).isRevelado()) {
                    tabCasillas[x][y].setText("");
                }
                if(tablero.isGameOver() && tablero.getCasilla(x, y).getNum() == 9 && tablero.getCasilla(x, y).isFlag()) {
                    tabCasillas[x][y].setIcon(null);
                    tabCasillas[x][y].setBackground(Color.decode("#00FF7F"));
                }
                if(tablero.isGameOver() && tablero.getCasilla(x, y).getNum() != 9 && tablero.getCasilla(x, y).isFlag()) {
                    tabCasillas[x][y].setBackground(Color.decode("#C5A059"));
                }
            }
        }
    }

    private void ponerImagenEnCasilla(String ruta, JButton casilla, int tamaño) {
        casilla.setBorder(null);
        casilla.setBorderPainted(false);
        ImageIcon imagenOriginal = new ImageIcon(getClass().getResource(ruta));
        Image imagenRedimensionada = imagenOriginal.getImage().getScaledInstance(tamaño, tamaño, Image.SCALE_SMOOTH);
        ImageIcon imagenFinal = new ImageIcon(imagenRedimensionada);
        casilla.setIcon(imagenFinal);
    }
}
