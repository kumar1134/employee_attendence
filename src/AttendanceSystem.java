import java.sql.*;
import java.time.LocalTime;
import java.util.Scanner;

public class AttendanceSystem {

    // Add Employee
    public void addEmployee(int empId, String name, String dept, String role) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "INSERT INTO Employees(emp_id, name, department, role) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, empId);
            ps.setString(2, name);
            ps.setString(3, dept);
            ps.setString(4, role);
            ps.executeUpdate();
            System.out.println(" Employee added successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //  Mark Attendance
    public void markAttendance(int empId, String status) {
        String insertQuery = "INSERT INTO attendance(emp_id, status, in_time, out_time) VALUES (?, ?, ?, ?)";
        String updateQuery = "UPDATE attendance SET out_time = ? WHERE emp_id = ? AND date = CURDATE() AND out_time IS NULL";

        try (Connection con = DBConnection.getConnection()) {
            if (status.equalsIgnoreCase("Present")) {
                // First check if an entry already exists without checkout
                try (PreparedStatement ps = con.prepareStatement(updateQuery)) {
                    ps.setTime(1, java.sql.Time.valueOf(LocalTime.now()));
                    ps.setInt(2, empId);
                    int updated = ps.executeUpdate();

                    if (updated == 0) {
                        // No row found → insert new "check-in"
                        try (PreparedStatement ps2 = con.prepareStatement(insertQuery)) {
                            ps2.setInt(1, empId);
                            ps2.setString(2, "Present");
                            ps2.setTime(3, java.sql.Time.valueOf(LocalTime.now())); // in_time
                            ps2.setNull(4, java.sql.Types.TIME); // out_time NULL
                            ps2.executeUpdate();
                            System.out.println("✅ Employee " + empId + " checked in!");
                        }
                    } else {
                        System.out.println("✅ Employee " + empId + " checked out!");
                    }
                }
            } else if (status.equalsIgnoreCase("Absent")) {
                // Insert with both times as NULL
                try (PreparedStatement ps = con.prepareStatement(insertQuery)) {
                    ps.setInt(1, empId);
                    ps.setString(2, "Absent");
                    ps.setNull(3, java.sql.Types.TIME);
                    ps.setNull(4, java.sql.Types.TIME);
                    ps.executeUpdate();
                    System.out.println("⚠️ Employee " + empId + " marked as Absent");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // View Attendance
    public void viewAttendance(int empId) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT date, status, in_time, out_time FROM Attendance WHERE emp_id = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            System.out.println("📋 Attendance for Employee " + empId + ":");
            while (rs.next()) {
                System.out.println("Date: " + rs.getDate("date") +
                        " | Status: " + rs.getString("status") +
                        " | In: " + rs.getTime("in_time") +
                        " | Out: " + rs.getTime("out_time"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //  Monthly Report
    public void monthlyReport(int empId, int month) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT COUNT(*) AS present_days " +
                    "FROM Attendance WHERE emp_id=? AND status='Present' AND MONTH(date)=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, empId);
            ps.setInt(2, month);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("📊 Employee " + empId + " was present for " +
                        rs.getInt("present_days") + " days in month " + month);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //  Main Menu
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AttendanceSystem sys = new AttendanceSystem();
        int choice;

        do {
            System.out.println("\n===== Employee Attendance System =====");
            System.out.println("1. Add Employee");
            System.out.println("2. Mark Attendance");
            System.out.println("3. View Attendance");
            System.out.println("4. Monthly Report");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Employee ID: ");
                    int empId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Department: ");
                    String dept = sc.nextLine();
                    System.out.print("Enter Role: ");
                    String role = sc.nextLine();
                    sys.addEmployee(empId, name, dept, role);
                    break;

                case 2:
                    System.out.print("Enter Employee ID: ");
                    empId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Status (Present/Absent/Late): ");
                    String status = sc.nextLine();
                    sys.markAttendance(empId, status);
                    break;

                case 3:
                    System.out.print("Enter Employee ID: ");
                    empId = sc.nextInt();
                    sys.viewAttendance(empId);
                    break;

                case 4:
                    System.out.print("Enter Employee ID: ");
                    empId = sc.nextInt();
                    System.out.print("Enter Month (1-12): ");
                    int month = sc.nextInt();
                    sys.monthlyReport(empId, month);
                    break;

                case 5:
                    System.out.println("Exiting... Goodbye!");
                    break;

                default:
                    System.out.println(" Invalid choice. Try again!");
            }
        } while (choice != 5);

        sc.close();
    }
}
