package Main;

import config.dbConnect;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final dbConnect con = new dbConnect();

    // ----------------------- View helpers (reuse dbConnect.viewRecords) -----------------------
    public static void viewCustomers() {
        String Query = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user WHERE u_type = 'Customer'";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        con.viewRecords(Query, headers, cols);
    }

    public static void viewUsersAll() {
        String Query = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        con.viewRecords(Query, headers, cols);
    }

    public static void viewResorts() {
        String Query = "SELECT r_id, r_name, r_location, r_desc FROM tbl_resort";
        String[] headers = {"Resort ID", "Name", "Location", "Description"};
        String[] cols = {"r_id", "r_name", "r_location", "r_desc"};
        con.viewRecords(Query, headers, cols);
    }

    public static void viewRooms() {
        String Query = "SELECT rm_id, r_id, rm_number, rm_type, rm_price, rm_status FROM tbl_room";
        String[] headers = {"Room ID", "Resort ID", "Room No", "Type", "Price", "Status"};
        String[] cols = {"rm_id", "r_id", "rm_number", "rm_type", "rm_price", "rm_status"};
        con.viewRecords(Query, headers, cols);
    }

    public static void viewBookings() {
        String Query = "SELECT b.b_id, b.customer_id, u.u_name AS customer_name, b.room_id, rm.rm_number, b.checkin, b.checkout, b.status "
                     + "FROM tbl_booking b "
                     + "JOIN tbl_user u ON b.customer_id = u.u_id "
                     + "JOIN tbl_room rm ON b.room_id = rm.rm_id";
        String[] headers = {"Booking ID", "Customer ID", "Customer Name", "Room ID", "Room No", "Check-in", "Check-out", "Status"};
        String[] cols = {"b_id", "customer_id", "customer_name", "room_id", "rm_number", "checkin", "checkout", "status"};
        con.viewRecords(Query, headers, cols);
    }

    public static void viewPayments() {
        String Query = "SELECT p.p_id, p.booking_id, p.amount, p.method, p.status FROM tbl_payment p";
        String[] headers = {"Payment ID", "Booking ID", "Amount", "Method", "Status"};
        String[] cols = {"p_id", "booking_id", "amount", "method", "status"};
        con.viewRecords(Query, headers, cols);
    }

    // ----------------------- Add / Create actions -----------------------
    public static void addCustomer() {
        System.out.print("Enter customer name: ");
        String name = sc.next();
        System.out.print("Enter customer email: ");
        String email = sc.next();
        // ensure unique email
        while (true) {
            String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
            List<Map<String, Object>> res = con.fetchRecords(qry, email);
            if (res.isEmpty()) break;
            System.out.print("Email exists. Enter another email: ");
            email = sc.next();
        }
        System.out.print("Enter password: ");
        String pass = sc.next();
        String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, name, email, "Customer", "Approved", pass);
        System.out.println("Customer added.");
    }

    public static void addUserStaffOrAdmin() {
        System.out.print("Enter name: ");
        String name = sc.next();
        System.out.print("Enter email: ");
        String email = sc.next();
        while (true) {
            String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
            if (con.fetchRecords(qry, email).isEmpty()) break;
            System.out.print("Email exists. Enter another email: ");
            email = sc.next();
        }
        System.out.print("Type (1-Admin, 2-Staff): ");
        int t = sc.nextInt();
        while (t < 1 || t > 2) {
            System.out.print("Invalid. Choose 1 or 2: ");
            t = sc.nextInt();
        }
        String tp = (t == 1) ? "Admin" : "Staff";
        System.out.print("Enter password: ");
        String pass = sc.next();
        String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, name, email, tp, "Approved", pass);
        System.out.println(tp + " user added.");
    }

    public static void addResort() {
        System.out.print("Enter resort name: ");
        String name = sc.next();
        System.out.print("Enter location: ");
        String loc = sc.next();
        System.out.print("Enter short description: ");
        String desc = sc.next();
        String sql = "INSERT INTO tbl_resort(r_name, r_location, r_desc) VALUES (?, ?, ?)";
        con.addRecord(sql, name, loc, desc);
        System.out.println("Resort added.");
    }

    public static void addRoom() {
        viewResorts();
        System.out.print("Enter Resort ID to add room to: ");
        int rid = sc.nextInt();
        System.out.print("Enter room number: ");
        String number = sc.next();
        System.out.print("Enter room type (e.g., Standard, Deluxe): ");
        String type = sc.next();
        System.out.print("Enter price per night (numeric): ");
        double price = sc.nextDouble();
        String sql = "INSERT INTO tbl_room(r_id, rm_number, rm_type, rm_price, rm_status) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, rid, number, type, price, "Available");
        System.out.println("Room added.");
    }

    public static void addBooking() {
        System.out.println("Choose customer:");
        viewCustomers();
        System.out.print("Enter Customer ID: ");
        int custId = sc.nextInt();

        System.out.println("Available rooms:");
        // simple query to show available rooms
        String q = "SELECT rm_id, r_id, rm_number, rm_type, rm_price FROM tbl_room WHERE rm_status = 'Available'";
        con.viewRecords(q, new String[]{"Room ID", "Resort ID", "Room No", "Type", "Price"}, new String[]{"rm_id","r_id","rm_number","rm_type","rm_price"});
        System.out.print("Enter Room ID to book: ");
        int roomId = sc.nextInt();
        System.out.print("Enter check-in date (YYYY-MM-DD): ");
        String checkin = sc.next();
        System.out.print("Enter check-out date (YYYY-MM-DD): ");
        String checkout = sc.next();
        String sql = "INSERT INTO tbl_booking(customer_id, room_id, checkin, checkout, status) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, custId, roomId, checkin, checkout, "Booked");
        // mark room as not available
        String updateRoom = "UPDATE tbl_room SET rm_status = ? WHERE rm_id = ?";
        con.updateRecord(updateRoom, "Occupied", roomId);
        System.out.println("Booking added.");
    }

    public static void addPayment() {
        viewBookings();
        System.out.print("Enter Booking ID to add payment for: ");
        int bid = sc.nextInt();
        System.out.print("Enter amount: ");
        double amt = sc.nextDouble();
        System.out.print("Enter method (Cash/Card/Online): ");
        String method = sc.next();
        String sql = "INSERT INTO tbl_payment(booking_id, amount, method, status) VALUES (?, ?, ?, ?)";
        con.addRecord(sql, bid, amt, method, "Paid");
        // optionally update booking status to Confirmed
        String up = "UPDATE tbl_booking SET status = ? WHERE b_id = ?";
        con.updateRecord(up, "Confirmed", bid);
        System.out.println("Payment recorded and booking confirmed.");
    }

    // ----------------------- Simple login flow with role routing -----------------------
    public static void loginFlow() {
        System.out.print("Enter email: ");
        String em = sc.next();
        System.out.print("Enter password: ");
        String pas = sc.next();
        String qry = "SELECT * FROM tbl_user WHERE u_email = ? AND u_pass = ?";
        List<Map<String, Object>> result = con.fetchRecords(qry, em, pas);
        if (result.isEmpty()) {
            System.out.println("INVALID CREDENTIALS");
            return;
        }
        Map<String, Object> user = result.get(0);
        String stat = user.get("u_status").toString();
        String type = user.get("u_type").toString();
        if (stat.equalsIgnoreCase("Pending")) {
            System.out.println("Account is Pending. Contact Admin.");
            return;
        }
        System.out.println("LOGIN SUCCESS!");
        if (type.equalsIgnoreCase("Admin")) {
            adminDashboard();
        } else if (type.equalsIgnoreCase("Staff")) {
            staffDashboard();
        } else { // Customer
            customerDashboard(Integer.parseInt(user.get("u_id").toString()));
        }
    }

    // ----------------------- Dashboards -----------------------
    public static void adminDashboard() {
        char c;
        do {
            System.out.println("===== ADMIN DASHBOARD =====");
            System.out.println("1. View All Users");
            System.out.println("2. Add Staff/Admin");
            System.out.println("3. Approve Pending Accounts");
            System.out.println("4. View Resorts");
            System.out.println("5. Add Resort");
            System.out.println("6. View Rooms");
            System.out.println("7. Add Room");
            System.out.println("8. View Bookings");
            System.out.println("9. View Payments");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1: viewUsersAll(); break;
                case 2: addUserStaffOrAdmin(); break;
                case 3:
                    System.out.println("Pending accounts:");
                    String q = "SELECT u_id, u_name, u_email FROM tbl_user WHERE u_status = 'Pending'";
                    con.viewRecords(q, new String[]{"ID","Name","Email"}, new String[]{"u_id","u_name","u_email"});
                    System.out.print("Enter ID to approve: ");
                    int id = sc.nextInt();
                    String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
                    con.updateRecord(sql, "Approved", id);
                    System.out.println("Account approved.");
                    break;
                case 4: viewResorts(); break;
                case 5: addResort(); break;
                case 6: viewRooms(); break;
                case 7: addRoom(); break;
                case 8: viewBookings(); break;
                case 9: viewPayments(); break;
                default: System.out.println("Invalid choice.");
            }
            System.out.print("Back to Admin Dashboard? (Y/N): ");
            c = sc.next().charAt(0);
        } while (c == 'Y' || c == 'y');
    }

    public static void staffDashboard() {
        char c;
        do {
            System.out.println("===== STAFF DASHBOARD =====");
            System.out.println("1. View Resorts");
            System.out.println("2. View Rooms");
            System.out.println("3. View Bookings");
            System.out.println("4. Add Booking (on behalf of customer)");
            System.out.println("5. Add Payment");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1: viewResorts(); break;
                case 2: viewRooms(); break;
                case 3: viewBookings(); break;
                case 4: addBooking(); break;
                case 5: addPayment(); break;
                default: System.out.println("Invalid choice.");
            }
            System.out.print("Back to Staff Dashboard? (Y/N): ");
            c = sc.next().charAt(0);
        } while (c == 'Y' || c == 'y');
    }

    public static void customerDashboard(int customerId) {
        char c;
        do {
            System.out.println("===== CUSTOMER DASHBOARD =====");
            System.out.println("1. View Resorts");
            System.out.println("2. View Available Rooms");
            System.out.println("3. My Bookings");
            System.out.println("4. Make Booking");
            System.out.println("5. Make Payment");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            switch (ch) {
                case 1: viewResorts(); break;
                case 2:
                    String q = "SELECT rm_id, r_id, rm_number, rm_type, rm_price FROM tbl_room WHERE rm_status = 'Available'";
                    con.viewRecords(q, new String[]{"Room ID", "Resort ID", "Room No", "Type", "Price"}, new String[]{"rm_id","r_id","rm_number","rm_type","rm_price"});
                    break;
                case 3:
                    String qb = "SELECT b_id, room_id, checkin, checkout, status FROM tbl_booking WHERE customer_id = ?";
                    con.viewRecords(qb, new String[]{"Booking ID","Room ID","Checkin","Checkout","Status"}, new String[]{"b_id","room_id","checkin","checkout","status"});
                    break;
                case 4: addBooking(); break;
                case 5: addPayment(); break;
                default: System.out.println("Invalid choice.");
            }
            System.out.print("Back to Customer Dashboard? (Y/N): ");
            c = sc.next().charAt(0);
        } while (c == 'Y' || c == 'y');
    }

    // ----------------------- Main method & top-level menu -----------------------
    public static void main(String[] args) {
        con.connectDB();
        char cont;
        do {
            System.out.println("===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register (Customer)");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    loginFlow();
                    break;
                case 2:
                    // Register customer (pending by default)
                    System.out.print("Enter user name: ");
                    String name = sc.next();
                    System.out.print("Enter user email: ");
                    String email = sc.next();
                    while (true) {
                        String qry = "SELECT * FROM tbl_user WHERE u_email = ?";
                        List<Map<String, Object>> result = con.fetchRecords(qry, email);
                        if (result.isEmpty()) break;
                        System.out.print("Email already exists, Enter other Email: ");
                        email = sc.next();
                    }
                    System.out.print("Enter Password: ");
                    String pass = sc.next();
                    String sql = "INSERT INTO tbl_user(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(sql, name, email, "Customer", "Pending", pass);
                    System.out.println("Registration submitted. Wait for admin approval.");
                    break;
                case 3:
                    System.out.println("Exiting application.");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);
        } while (cont == 'Y' || cont == 'y');
        System.out.println("Thank you! Program ended.");
    }
}
