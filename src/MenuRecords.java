import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.Comparator;

import static java.util.Arrays.stream;

public class MenuRecords extends JFrame{
    private JPanel barraSuperior;
    private JButton buttonX;
    private JButton buttonMinimize;
    private JLabel labelLogoApp;
    private JTable tableRecords;
    private DefaultTableModel tableModel;
    private JPanel contentPane;
    private JLabel labelNoHayRegistros;
    private JButton buttonVolver;
    private JScrollPane jScrollRecords;
    private JPanel jPanelRecords;
    private int xMouse = 0;
    private int yMouse = 0;
    private int tamañoHeader = tableRecords.getTableHeader().getHeight();
    private int tamañoFilas = tableRecords.getRowHeight() * tableRecords.getRowCount();

    //Relaciones
    private final Tablero tablero = Tablero.getInstance();
    private final MenuFinal menuFinal;
    private final TableroVisual tableroVisual;

    public MenuRecords(MenuFinal menuFinal, TableroVisual tableroVisual) {
        setContentPane(contentPane);
        setUndecorated(true);

        this.menuFinal = menuFinal;
        this.tableroVisual = tableroVisual;

        buttonX.addActionListener(e -> System.exit(0));
        buttonMinimize.addActionListener(e -> setState(ICONIFIED));


        //Componentes de la tabla
        Record[] records = RecordIO.loadRecord();
        if(records.length != 0) {
            labelNoHayRegistros.setVisible(false);
            String[] columnas = {"Tamaño", "Tiempo"};
            String[][] datos = stream(records)
                    .sorted(Comparator.comparingInt(Record::getTamaño))
                    .map(r -> {
                        String[] d = r.toString().split(";");
                        d[0] = r.getTamaño() + " x " + r.getTamaño();
                        d[1] = r.getTiempo() + " segundos";
                        return d;
                    })
                    .toArray(String[][]::new);
            tableModel = new DefaultTableModel(datos, columnas);
            tableRecords.setModel(tableModel);

            //Tamaño del ScrollPane
            jPanelRecords.setMinimumSize(null);
            Dimension dimensionTabla = tableRecords.getPreferredSize();
            dimensionTabla.height += tamañoHeader + tamañoFilas;
            dimensionTabla.width += 125;
            jScrollRecords.setPreferredSize(dimensionTabla);
        } else {
            jScrollRecords.setVisible(false);
        }


        //Movimiento de la ventana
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

        buttonVolver.addActionListener(e -> onVolver());

        setResizable(false);
        setLocationRelativeTo(null);;
        pack();

    }

    //Metodos
    private void onVolver() {
        setVisible(false);
        tableroVisual.setVisible(true);
        menuFinal.setVisible(true);
        menuFinal.setAlwaysOnTop(true);
        this.dispose();
    }

}
