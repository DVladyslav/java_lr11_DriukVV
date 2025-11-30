import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBService {
    private final Connection conn;
    public DBService(Connection conn) {
        this.conn = conn;
    }

    public void printConnectionInfo() throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        System.out.println("\n[INFO] Інформація про з'єднання:");
        System.out.println("СУБД: " + meta.getDatabaseProductName());
        System.out.println("Версія СУБД: " + meta.getDatabaseProductVersion());
        System.out.println("Драйвер: " + meta.getDriverName());
        System.out.println("URL: " + meta.getURL());
        System.out.println("Користувач: " + meta.getUserName());
    }

    public void printTable(String tableName) throws SQLException {
        System.out.println("\n====== Таблиця: " + tableName + " ======");
        String sql = "SELECT * FROM " + tableName;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();
            List<String[]> tableData = new ArrayList<>();
            String[] headers = new String[columnCount];
            int[] columnWidths = new int[columnCount];

            for (int i = 0; i < columnCount; i++) {
                headers[i] = rsmd.getColumnName(i + 1);
                columnWidths[i] = headers[i].length();
            }
            tableData.add(headers);

            while (rs.next()) {
                String[] row = new String[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    String val = rs.getString(i + 1);
                    if (val == null) val = "NULL";
                    row[i] = val.trim();
                    if (row[i].length() > columnWidths[i]) {
                        columnWidths[i] = row[i].length();
                    }
                }
                tableData.add(row);
            }

            for (int i = 0; i < columnCount; i++) columnWidths[i] += 2;

            for (int rowIndex = 0; rowIndex < tableData.size(); rowIndex++) {
                String[] row = tableData.get(rowIndex);
                for (int colIndex = 0; colIndex < columnCount; colIndex++) {
                    System.out.printf("%-" + columnWidths[colIndex] + "s", row[colIndex]);
                }
                System.out.println();
                if (rowIndex == 0) {
                    for (int w : columnWidths) {
                        for (int k = 0; k < w; k++) System.out.print("-");
                    }
                    System.out.println();
                }
            }
        }
    }

    public void getAllEmployees() throws SQLException {
        String sql = "SELECT * FROM Employees";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- Результат: Всі співробітники ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("EmpID") + " // " + rs.getString("Surname") + " " +
                        rs.getString("Name") + " (" + rs.getString("Position") + ")");
            }
        }
    }

    public void getAllTasks() throws SQLException {
        String sql = "SELECT Tasks.TaskID, Tasks.Description, Employees.Surname, Employees.Name " +
                "FROM Tasks " +
                "JOIN Employees ON Tasks.EmpID = Employees.EmpID";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- Результат: Всі завдання ---");
            while (rs.next()) {
                System.out.println("Task #" + rs.getInt("TaskID") + ": " +
                        rs.getString("Description") +
                        " (Виконавець: " + rs.getString("Surname") + " " + rs.getString("Name") + ")");
            }
        }
    }

    public void getEmployeesByDept(int deptId) throws SQLException {
        String sql = "SELECT Employees.Surname, Employees.Name, Employees.Position, Departments.Name AS DeptName " +
                "FROM Employees " +
                "JOIN Departments ON Employees.DeptID = Departments.DeptID " +
                "WHERE Employees.DeptID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean headerPrinted = false;
                boolean found = false;
                while (rs.next()) {
                    if (!headerPrinted) {
                        String deptName = rs.getString("DeptName").trim();
                        System.out.println("\n--- Результат: Співробітники відділу " + deptId + " (" + deptName + ") ---");
                        headerPrinted = true;
                    }
                    System.out.println("- " + rs.getString("Surname") + " " + rs.getString("Name") +
                            " (" + rs.getString("Position") + ")");
                    found = true;
                }
                if (!found) {
                    System.out.println("\n[!] У відділі №" + deptId + " співробітників не знайдено.");
                }
            }
        }
    }

    public void addTaskForEmployee(String description, int empId) throws SQLException {
        String sql = "INSERT INTO Tasks (Description, EmpID) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setInt(2, empId);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("[OK] Завдання додано!");
        }
    }

    public void getTasksByEmployee(int empId) throws SQLException {
        String sql = "SELECT Tasks.Description, Employees.Surname, Employees.Name, Employees.Position " +
                "FROM Tasks " +
                "JOIN Employees ON Tasks.EmpID = Employees.EmpID " +
                "WHERE Tasks.EmpID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean headerPrinted = false;
                boolean found = false;
                while (rs.next()) {
                    if (!headerPrinted) {
                        System.out.println("\n--- Результат: Завдання для співробітника ID = " + empId + " ---");
                        System.out.println("Виконавець: " + rs.getString("Surname") + " " +
                                rs.getString("Name") + " (" + rs.getString("Position") + ")");
                        headerPrinted = true;
                    }
                    System.out.println("- " + rs.getString("Description"));
                    found = true;
                }
                if (!found) {
                    System.out.println("\n[!] Для співробітника з ID = " + empId + " завдань не знайдено.");
                }
            }
        }
    }

    public void deleteEmployee(int empId) throws SQLException {
        String sql = "DELETE FROM Employees WHERE EmpID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("[OK] Співробітника видалено.");
            else System.out.println("[!] Співробітника з таким ID не знайдено.");
        }
    }
}