package com.mycompany.trainbooking;

import javax.swing.SwingUtilities;


public class TrainBooking {

    public static void main(String[] args) {
       SwingUtilities.invokeLater(() -> {
            TrainBookingGUI gui = new TrainBookingGUI();
            gui.setVisible(true);
 });
}
}