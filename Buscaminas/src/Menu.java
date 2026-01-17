import javax.swing.*;

public class Menu extends JFrame {
    private JTextField fieldTamaño;
    private JButton buttonPlay;
    private JPanel contentPane;

    //Relaciones
    private Mensajes mensajes = new Mensajes();
    private TableroVisual tableroVisual;
    private Tablero tablero = new Tablero(0);

    public Menu() {
        setContentPane(contentPane);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setTitle("Buscaminas");
        setLocationRelativeTo(null);
        setResizable(false);

        buttonPlay.addActionListener(e -> onPlay());

    }

    //Metodos
    private void onPlay() {
        try {
            String tamaño = fieldTamaño.getText();
            int tamañoTab = Integer.parseInt(tamaño);
            if (tamaño.isBlank() || (tamañoTab > 50 || tamañoTab < 5)) {
                mensajes.msgError("Debes ingresar un tamaño valido");
            } else if(tablero.setTamanio(tamañoTab)) {
                tableroVisual = new TableroVisual(tablero.getTamanio());
                tableroVisual.setVisible(true);
                dispose();
            }
        } catch (NumberFormatException e) {
            mensajes.msgError("El tamaño debe ser un numero entero");
        }

    }

    public static void main(String[] args) {
        Menu menu = new Menu();
        menu.setVisible(true);
    }
}
