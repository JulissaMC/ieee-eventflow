import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class EventFlowApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final EventRepository repository = new EventRepository(Paths.get("data"));

    public static void main(String[] args) throws Exception {
        repository.bootstrap();
        while (true) {
            System.out.println("\n=== IEEE EventFlow ===");
            System.out.println("1. Registrar evento");
            System.out.println("2. Registrar voluntario");
            System.out.println("3. Asignar tarea");
            System.out.println("4. Ver resumen");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            String option = scanner.nextLine();
            switch (option) {
                case "1" -> createEvent();
                case "2" -> createVolunteer();
                case "3" -> createTask();
                case "4" -> repository.printSummary();
                case "0" -> { return; }
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private static void createEvent() throws IOException {
        System.out.print("Nombre del evento: ");
        String name = scanner.nextLine();
        System.out.print("Fecha YYYY-MM-DD: ");
        LocalDate date = LocalDate.parse(scanner.nextLine());
        System.out.print("Área técnica: ");
        String track = scanner.nextLine();
        repository.addEvent(new Event(name, date, track));
    }

    private static void createVolunteer() throws IOException {
        System.out.print("Nombre del voluntario: ");
        String name = scanner.nextLine();
        System.out.print("Rol: ");
        String role = scanner.nextLine();
        repository.addVolunteer(new Volunteer(name, role));
    }

    private static void createTask() throws IOException {
        System.out.print("Evento: ");
        String event = scanner.nextLine();
        System.out.print("Responsable: ");
        String owner = scanner.nextLine();
        System.out.print("Descripción de tarea: ");
        String description = scanner.nextLine();
        repository.addTask(new Task(event, owner, description, "Pendiente"));
    }
}

record Event(String name, LocalDate date, String track) {}
record Volunteer(String name, String role) {}
record Task(String event, String owner, String description, String status) {}

class EventRepository {
    private final Path folder;
    private final Path events;
    private final Path volunteers;
    private final Path tasks;

    EventRepository(Path folder) {
        this.folder = folder;
        this.events = folder.resolve("events.csv");
        this.volunteers = folder.resolve("volunteers.csv");
        this.tasks = folder.resolve("tasks.csv");
    }

    void bootstrap() throws IOException {
        Files.createDirectories(folder);
        createIfMissing(events, "name,date,track\nComputer Society Workshop,2026-06-10,Software\n");
        createIfMissing(volunteers, "name,role\nJaneth Molina,Coordinación\n");
        createIfMissing(tasks, "event,owner,description,status\nComputer Society Workshop,Janeth Molina,Confirmar agenda técnica,Pendiente\n");
    }

    private void createIfMissing(Path file, String seed) throws IOException {
        if (!Files.exists(file)) Files.writeString(file, seed);
    }

    void addEvent(Event event) throws IOException {
        append(events, String.join(",", safe(event.name()), event.date().toString(), safe(event.track())));
        System.out.println("Evento registrado.");
    }

    void addVolunteer(Volunteer volunteer) throws IOException {
        append(volunteers, String.join(",", safe(volunteer.name()), safe(volunteer.role())));
        System.out.println("Voluntario registrado.");
    }

    void addTask(Task task) throws IOException {
        append(tasks, String.join(",", safe(task.event()), safe(task.owner()), safe(task.description()), safe(task.status())));
        System.out.println("Tarea registrada.");
    }

    void printSummary() throws IOException {
        System.out.println("\nEventos registrados: " + (Files.readAllLines(events).size() - 1));
        System.out.println("Voluntarios registrados: " + (Files.readAllLines(volunteers).size() - 1));
        System.out.println("Tareas registradas: " + (Files.readAllLines(tasks).size() - 1));
        System.out.println("\nÚltimas tareas:");
        Files.readAllLines(tasks).stream().skip(1).limit(5).forEach(line -> System.out.println("- " + line));
    }

    private void append(Path file, String line) throws IOException {
        Files.writeString(file, line + System.lineSeparator(), StandardOpenOption.APPEND);
    }

    private String safe(String value) {
        return value.replace(",", " ").trim();
    }
}
