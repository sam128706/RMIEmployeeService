import java.rmi.Naming;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

// ---------- Remote Interface ----------
interface EmployeeInterface extends Remote {
    String getEmployeeDetails(int id) throws RemoteException;
}

// ---------- Implementation Class ----------
class EmployeeImpl extends UnicastRemoteObject implements EmployeeInterface {

    // In-memory "database"
    private Map<Integer, String[]> employeeDB = new HashMap<>();

    // Constructor
    protected EmployeeImpl() throws RemoteException {
        super();

        // Adding employee data manually
        employeeDB.put(101, new String[]{"Priya", "Developer", "45000"});
        employeeDB.put(102, new String[]{"Arjun", "Analyst", "40000"});
        employeeDB.put(103, new String[]{"Sneha", "Tester", "38000"});
        employeeDB.put(104, new String[]{"Rahul", "Manager", "60000"});

        System.out.println("✅ In-memory Employee Database initialized successfully!");
    }

    // Implementation of remote method
    public String getEmployeeDetails(int id) throws RemoteException {
        if (employeeDB.containsKey(id)) {
            String[] data = employeeDB.get(id);
            return "Employee ID: " + id +
                   "\nName: " + data[0] +
                   "\nDesignation: " + data[1] +
                   "\nSalary: " + data[2];
        } else {
            return "❌ Employee not found!";
        }
    }
}

// ---------- Main Class (Server + Client Combined) ----------
public class RMIEmployeeService {
    public static void main(String[] args) {
        try {
            // Step 1: Start RMI registry and bind service
            EmployeeImpl empService = new EmployeeImpl();
            LocateRegistry.createRegistry(1099);
            Naming.rebind("rmi://localhost:1099/EmployeeService", empService);
            System.out.println("🚀 Employee RMI Server is running...\n");

            // Step 2: Client lookup and call
            EmployeeInterface stub = (EmployeeInterface) Naming.lookup("rmi://localhost:1099/EmployeeService");

            // Display employee details
            System.out.println("----- Employee Details -----");
            System.out.println(stub.getEmployeeDetails(101));
            System.out.println("\n-----------------------------\n");
            System.out.println(stub.getEmployeeDetails(104));
            System.out.println("\n-----------------------------\n");
            System.out.println(stub.getEmployeeDetails(999)); // Not found

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
