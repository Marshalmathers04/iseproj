import java.util.ArrayList;
import java.util.List;

public class TestPagination {
    public static void main(String[] args) {
        int TasksHistoryCount = 0;
        List<String> tasks = new ArrayList<>();
        for(int i=0; i<12; i++) tasks.add("Task " + i);
        
        System.out.println("First call:");
        int TasksHistoryCountNext = Math.min(TasksHistoryCount + 10, tasks.size());
        for (int j = TasksHistoryCount; j<TasksHistoryCountNext; j++) {
            System.out.println("Adding " + tasks.get(j));
        }
        TasksHistoryCount = TasksHistoryCountNext;
        
        System.out.println("\nSecond call (MORE):");
        TasksHistoryCountNext = Math.min(TasksHistoryCount + 10, tasks.size());
        for (int j = TasksHistoryCount; j<TasksHistoryCountNext; j++) {
            System.out.println("Adding " + tasks.get(j));
        }
        TasksHistoryCount = TasksHistoryCountNext;
    }
}
