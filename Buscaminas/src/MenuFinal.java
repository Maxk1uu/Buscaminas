import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuFinal extends JDialog {
    private JPanel contentPane;
    private JButton buttonReset;
    private JButton buttonExit;
    private JLabel labelTiempo;
    private JLabel labelResultado;
    private JLabel labelTiempoRecord;
    private JLabel labelMejorTiempo;
    private JButton buttonResetTime;

    //Relaciones
    private TableroVisual tableroVisual;
    private Tablero tablero;
    private Menu menu;

    public MenuFinal(boolean win, Tablero tablero, TableroVisual tableroVisual) {
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonReset);
        setAlwaysOnTop(true);
        this.tablero = tablero;
        this.tableroVisual = tableroVisual;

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

        if (win) {
            onWin();
        } else {
            onLose();
        }
        setLocationRelativeTo(null);
        setModal(true);
        pack();
    }

    //Metodos
    private void onReset() {
        menu = new Menu();
        menu.setVisible(true);
        menu.toFront();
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
        labelTiempo.setText(String.valueOf(tablero.getTiempo()));
        labelTiempoRecord.setText(String.valueOf(Record.loadRecord()));
        if(tablero.isTiempoRecord()) {
            labelMejorTiempo.setText("Nuevo Record!!: ");
            labelTiempoRecord.setForeground(Color.CYAN);
            labelMejorTiempo.setForeground(Color.CYAN);
        }
    }

    private void onLose() {
        setTitle("Game Over");
        labelResultado.setText("Has perdido! :(");
        labelTiempo.setText(String.valueOf(tablero.getTiempo()));
    }

    private void onResetTime() {
        Record.saveRecord(null);
        labelTiempoRecord.setText("--");
        labelTiempoRecord.setForeground(Color.RED);
    }
}