import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static java.awt.Frame.ICONIFIED;

public class MenuFinal extends JFrame {
    private JPanel contentPane;
    private JButton buttonReset;
    private JButton buttonExit;
    private JLabel labelTiempo;
    private JLabel labelResultado;
    private JLabel labelTiempoRecord;
    private JLabel labelMejorTiempo;
    private JButton buttonResetTime;
    private JLabel labelSegundos;
    private JButton buttonHistorial;
    private JPanel barraSuperior;
    private JButton buttonClose;
    private JButton buttonMinimize;
    private JLabel iconoVentana;
    private int xMouse = 0;
    private int yMouse = 0;

    //Relaciones
    private TableroVisual tableroVisual;
    private Tablero tablero = Tablero.getInstance();
    private Menu menu;

    public MenuFinal(boolean win, TableroVisual tableroVisual) {
        setContentPane(contentPane);

        setAlwaysOnTop(true);
        this.tableroVisual = tableroVisual;

        //Barra Superior
        setUndecorated(true);
        buttonClose.setBorderPainted(false);
        buttonMinimize.setBorderPainted(false);
        buttonClose.addActionListener(e -> System.exit(0));
        buttonMinimize.addActionListener(e -> setState(ICONIFIED));

        //Movimiento de la Ventana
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

        //Botones
        buttonReset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onReset();
            }
        });
        buttonExit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onExit();
            }
        });
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        buttonResetTime.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onResetTime();
            }
        });

        buttonHistorial.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onVerHistorial();
            }
        });

        if (win) {
            onWin();
        } else {
            onLose();
        }
        setLocationRelativeTo(null);
        setResizable(false);
        pack();
    }

    //Metodos
    private void onReset() {
        menu = new Menu();
        menu.setVisible(true);
        menu.toFront();
        Tablero.resetInstance();
        tableroVisual.dispose();
        dispose();
    }

    private void onExit() {
        tableroVisual.dispose();
        dispose();
    }

    private void onWin() {
        setTitle("Victoria Magistral!");
        labelResultado.setText("Has ganado! :D");
        labelResultado.setForeground(Color.decode("#738F70"));
        labelTiempo.setText(String.valueOf(tablero.getTiempo()));
        setTiempoRecord();
        if(tablero.isTiempoRecord()) {
            labelMejorTiempo.setText("Nuevo Record!! ");
            labelMejorTiempo.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 13));
            labelTiempoRecord.setText("");
            labelSegundos.setText("");
            labelMejorTiempo.setForeground(Color.decode("#93A891"));
        }
    }

    private void onLose() {
        setTitle("Game Over");
        labelResultado.setText("Has perdido! :(");
        labelResultado.setForeground(Color.decode("#8B3A3A"));
        setTiempoRecord();
    }

    private void setTiempoRecord() {
        long tiempoR = tablero.getMejorTiempo(tablero.getTamanio());
        if(tiempoR != -1) {
            labelTiempoRecord.setText(String.valueOf(tiempoR));
        } else {
            labelTiempoRecord.setText("--");
        }
    }

    private void onResetTime() {
        tablero.resetRecords();
        if(!tablero.isTiempoRecord()) {
            labelTiempoRecord.setText("--");
            labelTiempoRecord.setForeground(Color.decode("#8B3A3A"));
        }
    }

    private void onVerHistorial() {
        this.setVisible(false);
        tableroVisual.setVisible(false);
        MenuRecords menuRecords = new MenuRecords(this, tableroVisual);
        menuRecords.toFront();
        menuRecords.setVisible(true);
    }
}