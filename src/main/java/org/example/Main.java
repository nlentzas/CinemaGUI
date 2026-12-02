package org.example;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private final boolean[] seats = new boolean[30];
    private final JButton[] buttons = new JButton[30];
    private final JLabel stats = new JLabel();
    private final JLabel selection = new JLabel();
    private final JLabel status = new JLabel("Select a seat to begin.");
    private final JProgressBar occupancy = new JProgressBar(0,100);
    private int selected = 8;
    private final Color available = new Color(205,232,214);
    private final Color reserved = new Color(190,77,77);

    private void show() {
        JFrame frame = new JFrame("Cinema Reservation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(12,12));
        root.setBorder(new EmptyBorder(18,18,18,18));
        JLabel screen = new JLabel("C I N E M A   S C R E E N", SwingConstants.CENTER);
        screen.setOpaque(true); screen.setBackground(new Color(51,65,85));
        screen.setForeground(Color.WHITE); screen.setPreferredSize(new Dimension(420,44));
        root.add(screen,BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(5,7,8,8));
        for (int r=0;r<5;r++) {
            grid.add(new JLabel(String.valueOf((char)('A'+r)),SwingConstants.CENTER));
            for(int c=0;c<6;c++) {
                final int i=r*6+c;
                JButton b=new JButton(String.valueOf(i+1));
                b.setPreferredSize(new Dimension(52,44));
                b.setOpaque(true); b.setContentAreaFilled(true); b.setFocusPainted(false);
                b.addActionListener(e->{selected=i; status.setText("Seat "+(i+1)+" selected."); refresh();});
                buttons[i]=b; grid.add(b);
            }
        }
        JPanel middle=new JPanel(new BorderLayout(8,8));
        middle.add(grid,BorderLayout.CENTER);
        middle.add(new JLabel("Green: available   |   Red: reserved   |   Blue border: selected",SwingConstants.CENTER),BorderLayout.SOUTH);
        root.add(middle,BorderLayout.CENTER);
        JPanel lower=new JPanel(new GridLayout(0,1,5,5));
        lower.add(stats); occupancy.setStringPainted(true); lower.add(occupancy); lower.add(selection);
        JPanel actions=new JPanel(new GridLayout(1,2,8,0));
        JButton reserve=new JButton("Reserve seat"), cancel=new JButton("Cancel reservation"), reset=new JButton("Reset cinema");
        reserve.addActionListener(e->{boolean ok=CinemaLogic.reserveSeat(seats,selected+1);status.setText(ok?"Reservation successful.":"Reservation rejected.");refresh();});
        cancel.addActionListener(e->{boolean ok=CinemaLogic.cancelReservation(seats,selected+1);status.setText(ok?"Reservation cancelled.":"Cancellation rejected.");refresh();});
        reset.addActionListener(e->{CinemaLogic.resetSeats(seats);status.setText("Reset requested.");refresh();});
        actions.add(reserve);actions.add(cancel);lower.add(actions);lower.add(reset);lower.add(status);
        root.add(lower,BorderLayout.SOUTH);
        frame.setContentPane(root);refresh();frame.pack();frame.setMinimumSize(frame.getSize());frame.setLocationRelativeTo(null);frame.setVisible(true);
    }
    private void refresh() {
        for(int i=0;i<seats.length;i++) {
            buttons[i].setBackground(seats[i]?reserved:available);
            buttons[i].setForeground(seats[i]?Color.WHITE:new Color(35,92,54));
            buttons[i].setBorder(BorderFactory.createLineBorder(i==selected?new Color(67,137,224):new Color(180,180,180),i==selected?3:1));
        }
        int free=CinemaLogic.countAvailableSeats(seats);
        double percent=CinemaLogic.calculateOccupancy(seats);
        stats.setText(String.format("Available: %d    Reserved: %d    Occupancy: %.1f%%",free,seats.length-free,percent));
        occupancy.setValue((int)Math.round(percent));
        selection.setText("Selected seat: "+(selected+1));
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch(Exception ignored) {} new CinemaGUI().show();});
    }
}