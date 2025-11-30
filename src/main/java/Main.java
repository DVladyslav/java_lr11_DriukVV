import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (Connection conn = DBConnector.getConnection(); Scanner scanner = new Scanner(System.in)) {

            DBService dbService = new DBService(conn);

            dbService.printConnectionInfo();
            System.out.println("\n--- Початковий стан бази даних ---");
            dbService.printTable("Departments");
            dbService.printTable("Employees");
            dbService.printTable("Tasks");
            System.out.println("----------------------------------");

            while (true) {
                printMenu();
                System.out.print("Введіть номер дії -> ");
                String choice = scanner.nextLine();
                try {
                    switch (choice) {
                        case "1":
                            dbService.getAllEmployees();
                            break;
                        case "2":
                            dbService.getAllTasks();
                            break;
                        case "3":
                            System.out.print("Введіть ID відділу: ");
                            int deptId = Integer.parseInt(scanner.nextLine());
                            dbService.getEmployeesByDept(deptId);
                            break;
                        case "4":
                            System.out.print("Введіть ID співробітника: ");
                            int empIdForAdd = Integer.parseInt(scanner.nextLine());
                            System.out.print("Введіть опис завдання: ");
                            String desc = scanner.nextLine();
                            dbService.addTaskForEmployee(desc, empIdForAdd);
                            break;
                        case "5":
                            System.out.print("Введіть ID співробітника: ");
                            int empIdForGet = Integer.parseInt(scanner.nextLine());
                            dbService.getTasksByEmployee(empIdForGet);
                            break;
                        case "6":
                            System.out.print("Введіть ID співробітника для видалення: ");
                            int empIdDel = Integer.parseInt(scanner.nextLine());
                            dbService.deleteEmployee(empIdDel);
                            break;
                        case "9":
                            System.out.println("\n--- Поточний стан бази даних ---");
                            dbService.printTable("Departments");
                            dbService.printTable("Employees");
                            dbService.printTable("Tasks");
                            System.out.println("----------------------------------");
                            break;
                        case "0":
                            System.out.println("Вихід з програми...");
                            return;
                        default:
                            System.out.println("Невірний вибір. Спробуйте ще раз.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("\n[ПОМИЛКА] Ви ввели текст замість числа! Спробуйте ще раз.");
                } catch (SQLException e) {
                    System.out.println("\n[ПОМИЛКА SQL] " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Помилка при підключенні: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n========================== МЕНЮ ==========================");
        System.out.println("1 - Отримати список всіх співробітників");
        System.out.println("2 - Отримати список всіх завдань");
        System.out.println("3 - Отримати список співробітників зазначеного відділу");
        System.out.println("4 - Додати завдання для деякого співробітника");
        System.out.println("5 - Отримати список завдань для зазначеного співробітника");
        System.out.println("6 - Видалити співробітника");
        System.out.println("9 - Показати поточний стан БД");
        System.out.println("0 - ВИХІД");
        System.out.println("==========================================================");
    }
}