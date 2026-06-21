package com.mycompany.trainbooking;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Passenger {
    private String name;
    private int age;
    private String gender;
    private String fromLoc;
    private String toLoc;
    private String cnic;
    private String dateStr;
    private String timeStr;
    private String ticketNumber;
    private LocalDateTime bookingTimestamp;

    public Passenger(String name, int age, String gender, String fromLoc, String toLoc, String cnic, String dateStr, String timeStr, String ticketNumber) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.fromLoc = fromLoc;
        this.toLoc = toLoc;
        this.cnic = cnic;
        this.dateStr = dateStr;
        this.timeStr = timeStr;
        this.ticketNumber = ticketNumber;
        this.bookingTimestamp = LocalDateTime.now();
    }

    public String getCnic() { return cnic; }
    public String getTicketNumber() { return ticketNumber; }
    public String getName() { return name; }


    public Object[] toRowData() {
        return new Object[]{ticketNumber, name, cnic, age, gender, fromLoc, toLoc, dateStr, timeStr};
    }


    public Object[] toCancelledRowData() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return new Object[]{ticketNumber, name, cnic, fromLoc + " -> " + toLoc, bookingTimestamp.format(formatter)};
    }


    public String getStyledHtml() {
        return "<html><body style='width: 300px; font-family: SansSerif; padding: 10px;'>" +
                "<div style='background-color: #003366; color: white; padding: 10px; text-align: center; border-radius: 5px 5px 0 0;'>" +
                "<h2 style='margin:0;'>PASSENGER TICKET</h2></div>" +
                "<div style='border: 1px solid #003366; padding: 15px; background-color: #f9f9f9;'>" +
                "<p><b>Ticket No:</b> <span style='color: #cc0000;'>" + ticketNumber + "</span></p>" +
                "<p><b>Name:</b> " + name.toUpperCase() + "</p>" +
                "<p><b>CNIC:</b> " + cnic + "</p>" +
                "<hr>" +
                "<p><b>From:</b> " + fromLoc + " <br><b>To:</b> " + toLoc + "</p>" +
                "<p><b>Date:</b> " + dateStr + " <br><b>Time:</b> " + timeStr + "</p>" +
                "</div></body></html>";
    }

    public String getTicketDetails() {
        return "--------------------------------------------------\n" +
                "         RAILWAY TICKET CONFIRMATION        \n" +
                "--------------------------------------------------\n" +
                " Ticket No   : " + ticketNumber + "\n" +
                " Passenger   : " + name.toUpperCase() + "\n" +
                " CNIC / ID   : " + cnic + "\n" +
                "--------------------------------------------------\n" +
                " Departure   : " + fromLoc + "\n" +
                " Destination : " + toLoc + "\n" +
                " Date        : " + dateStr + "\n" +
                " Dep. Time   : " + timeStr + "\n" +
                "--------------------------------------------------\n" +
                " Status: CONFIRMED | Have a safe journey!\n" +
                "--------------------------------------------------";
    }
}