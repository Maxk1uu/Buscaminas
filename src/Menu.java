import javax.swing.*;
import java.awt.*;

public class Menu extends JFrame {
    private JTextField fieldTamaño;
    private JButton buttonPlay;
    private JPanel contentPane;
    private JLabel labelGato;
    private JPanel barraSuperior;
    private JButton buttonClose;
    private JButton buttonMinimize;
    private JLabel iconoVentana;
    private int xMouse = 0;
    private int yMouse = 0;

    //Relaciones
    private TableroVisual tableroVisual;
    private Tablero tablero = Tablero.getInstance();
    public Menu() {
        setContentPane(contentPane);
        setResizable(false);
        imagenGato();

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


        buttonPlay.addActionListener(e -> onPlay());
        tablero.cargarRecords();

        pack();
        setLocationRelativeTo(null);
    }

    //Metodos
    private void onPlay() {
        try {
            String tamaño = fieldTamaño.getText();
            int tamañoTab = Integer.parseInt(tamaño);
            if (tamaño.isBlank() || (tamañoTab > 50 || tamañoTab < 5)) {
                JOptionPane.showMessageDialog(null, "Debes Ingresar un Tamaño Válido", "Error", JOptionPane.ERROR_MESSAGE);
            } else if(tablero.setTamanio(tamañoTab)) {
                tableroVisual = new TableroVisual(tablero.getTamanio());
                tableroVisual.setVisible(true);
                dispose();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El Tamaño debe ser un Número Entero", "Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    public static void main(String[] args) {
        JFrame.setDefaultLookAndFeelDecorated(true);

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Menu menu = new Menu();
        menu.setVisible(true);
    }

    private void imagenGato() {
        ImageIcon imagenGato = new ImageIcon(getClass().getResource("Imagenes/gatito.jpeg"));
        Image imagen = imagenGato.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        ImageIcon imagenFinal = new ImageIcon(imagen);
        labelGato.setIcon(imagenFinal);
    }
}
