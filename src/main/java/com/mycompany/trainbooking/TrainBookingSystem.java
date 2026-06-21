package com.mycompany.trainbooking;

import java.util.LinkedList;
import java.util.ListIterator;

public class TrainBookingSystem {

    private LinkedList<Passenger> passengerList;
    private LinkedList<Passenger> cancelledList;
    private static int ticketCounter = 1000;

    public TrainBookingSystem() {
        this.passengerList = new LinkedList<>();
        this.cancelledList = new LinkedList<>();
    }

    public boolean isCnicDuplicate(String cnic) {
        for (Passenger p : passengerList) {
            if (p.getCnic().equalsIgnoreCase(cnic)) return true;
        }
        return false;
    }

    public Passenger addPassenger(String name, int age, String gender, String from, String to, String cnic, String date, String time) {
        String ticketNumber = "TKT-" + (++ticketCounter);
        Passenger passenger = new Passenger(name, age, gender, from, to, cnic, date, time, ticketNumber);
        passengerList.add(passenger);
        return passenger;
    }

    public Passenger searchPassengerByCnic(String cnic) {
        for (Passenger p : passengerList) {
            if (p.getCnic().equalsIgnoreCase(cnic)) {
                return p;
            }
        }
        return null;
    }

    public boolean deletePassengerByCnic(String cnic) {
        ListIterator<Passenger> iterator = passengerList.listIterator();
        while (iterator.hasNext()) {
            Passenger p = iterator.next();
            if (p.getCnic().equalsIgnoreCase(cnic)) {
                cancelledList.add(p);
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public LinkedList<Passenger> getPassengers() { return passengerList; }
    public LinkedList<Passenger> getCancelledPassengers() { return cancelledList; }
}