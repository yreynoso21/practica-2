import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * ArenaUSAC - versión simple para VS Code (sin package)
 */
public class ArenaUSAC extends JFrame {

    static class Personaje {
        int id;
        String nombre;
        String arma;
        int hp, ataque;
        static int NEXT_ID = 1;

        Personaje(String n, String a, int hp, int atk) {
            this.id = NEXT_ID++;
            this.nombre = n;
            this.arma = a;
            this.hp = hp;
            this.ataque = atk;
        }
    }

    private final List<Personaje> personajes = new ArrayList<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[]{"ID","Nombre","Arma","HP","Ataque"},0);
    private final JTable tabla = new JTable(modelo);
    private final JTextArea area = new JTextArea(8,60);

    public ArenaUSAC(){
        super("ArenaUSAC - VS Code");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600,400);
        setLocationRelativeTo(null);

        // botones
        JPanel top=new JPanel();
        JButton btnAgregar=new JButton("Agregar");
        JButton btnSimular=new JButton("Simular");
        top.add(btnAgregar);
        top.add(btnSimular);
        add(top,BorderLayout.NORTH);

        // tabla
        add(new JScrollPane(tabla),BorderLayout.CENTER);

        // bitácora
        area.setEditable(false);
        add(new JScrollPane(area),BorderLayout.SOUTH);

        btnAgregar.addActionListener(e->agregar());
        btnSimular.addActionListener(e->simular());

        // ejemplos
        personajes.add(new Personaje("Pikachu","Rayo",200,40));
        personajes.add(new Personaje("Charizard","Llama",300,55));
        refrescar();
    }

    private void refrescar(){
        modelo.setRowCount(0);
        for(Personaje p:personajes){
            modelo.addRow(new Object[]{p.id,p.nombre,p.arma,p.hp,p.ataque});
        }
    }

    private void agregar(){
        String n=JOptionPane.showInputDialog(this,"Nombre:");
        if(n==null||n.isEmpty())return;
        String a=JOptionPane.showInputDialog(this,"Arma:");
        personajes.add(new Personaje(n,a,200,30));
        area.append("Agregado "+n+"\n");
        refrescar();
    }

    private void simular(){
        if(personajes.size()<2){
            JOptionPane.showMessageDialog(this,"Necesitas al menos 2 personajes");
            return;
        }
        Personaje p1=personajes.get(0);
        Personaje p2=personajes.get(1);
        area.append("Batalla: "+p1.nombre+" vs "+p2.nombre+"\n");
        new Thread(()->{
            int hp1=p1.hp,hp2=p2.hp;
            while(hp1>0 && hp2>0){
                try{Thread.sleep(500);}catch(Exception ignored){}
                hp2-=p1.ataque/5;
                hp1-=p2.ataque/5;
                area.append(p1.nombre+" HP:"+hp1+" - "+p2.nombre+" HP:"+hp2+"\n");
            }
            area.append("Ganador: "+(hp1>hp2?p1.nombre:p2.nombre)+"\n");
        }).start();
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->new ArenaUSAC().setVisible(true));
    }
}
