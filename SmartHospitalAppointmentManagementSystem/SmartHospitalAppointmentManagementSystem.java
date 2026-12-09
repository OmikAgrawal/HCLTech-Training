package SmartHospitalAppointmentManagementSystem;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class SmartHospitalAppointmentManagementSystem {

    record Doctor(int id, String name, String specialization, int fee) {}
    record Patient(int id, String name) {}
    enum Status { BOOKED, CANCELLED }
    record Appointment(int id, String patientName, String doctorName,
                       LocalDate date, LocalTime time, int fee, Status status) {}

    sealed interface BookingResult permits Success, Failure {}
    record Success(Appointment appointment) implements BookingResult {}
    record Failure(String message) implements BookingResult {}

    static final List<Doctor> doctors = List.of(
        new Doctor(101, "Dr. Amit", "Cardiologist", 800),
        new Doctor(102, "Dr. Priya", "Dermatologist", 600),
        new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
        new Doctor(104, "Dr. Neha", "Dentist", 500),
        new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    static final Map<Integer, Patient> patients = Map.of(
        201, new Patient(201, "Rahul"),
        202, new Patient(202, "Priya Sharma"),
        203, new Patient(203, "Amit Shah"),
        204, new Patient(204, "Neha Verma"),
        205, new Patient(205, "Karan Patel")
    );

    static final List<Appointment> appointments = new ArrayList<>();
    static final Scanner input = new Scanner(System.in);
    static int nextAppointmentId = 5001;

    public static void main(String[] args) {
        while (true) {
            System.out.print("""

                =====================================
                HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                1. Display All Doctors
                2. Search Doctor By Specialization
                3. Search Patient By ID
                4. Book Appointment
                5. Display All Appointments
                6. Search Appointment By ID
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Generate Hospital Report
                10. Generate Async Report
                11. Exit
                12. Filter Doctors With Fee Above Rs.600
                13. Sort Doctors By Fee

                Enter Your Choice: """);

            switch (input.nextLine().strip()) {
                case "1" -> printDoctors(doctors);
                case "2" -> searchDoctor();
                case "3" -> searchPatient();
                case "4" -> bookAppointment();
                case "5" -> printAppointments(appointments);
                case "6" -> searchAppointment();
                case "7" -> cancelAppointment();
                case "8" -> printAppointments(appointments.stream()
                    .filter(a -> a.date().equals(LocalDate.now())).toList());
                case "9" -> generateReport();
                case "10" -> generateAsyncReport();
                case "11" -> {
                    System.out.println("Thank you! Exiting application.");
                    return;
                }
                case "12" -> printDoctors(doctors.stream()
                    .filter(d -> d.fee() > 600).toList());
                case "13" -> printDoctors(doctors.stream()
                    .sorted(Comparator.comparingInt(Doctor::fee)).toList());
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static String read(String prompt) {
        System.out.print(prompt);
        return input.nextLine().strip();
    }

    static Integer readInt(String prompt) {
        try {
            return Integer.valueOf(read(prompt));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static void printDoctors(List<Doctor> list) {
        if (list.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        list.forEach(d -> System.out.printf(
            "ID: %d | Name: %s | Specialization: %s | Fee: Rs.%d%n",
            d.id(), d.name(), d.specialization(), d.fee()));
    }

    static void searchDoctor() {
        String specialization = read("Enter Specialization: ");
        Predicate<Doctor> match = d ->
            d.specialization().equalsIgnoreCase(specialization);
        printDoctors(doctors.stream().filter(match).toList());
    }

    static void searchPatient() {
        Integer id = readInt("Enter Patient ID: ");
        Optional.ofNullable(id).map(patients::get).ifPresentOrElse(
            p -> System.out.println("Patient ID: " + p.id() + " | Patient Name: " + p.name()),
            () -> System.out.println("Patient not found.")
        );
    }

    static void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        Integer patientId = readInt("Enter Patient ID: ");
        Integer doctorId = readInt("Enter Doctor ID: ");

        Optional<Patient> patient = Optional.ofNullable(
            patientId == null ? null : patients.get(patientId));
        Optional<Doctor> doctor = Optional.ofNullable(
            doctorId == null ? null : doctors.stream()
                .filter(d -> d.id() == doctorId).findFirst().orElse(null));

        if (patient.isEmpty()) {
            System.out.println("Invalid patient ID.");
            return;
        }
        if (doctor.isEmpty()) {
            System.out.println("Invalid doctor ID.");
            return;
        }

        LocalDate date;
        LocalTime time;
        try {
            date = LocalDate.parse(read("Enter Date (YYYY-MM-DD): "));
            time = LocalTime.parse(read("Enter Time (HH:mm): "));
        } catch (RuntimeException e) {
            System.out.println("Invalid date or time format.");
            return;
        }

        boolean duplicate = appointments.stream().anyMatch(a ->
            a.status() == Status.BOOKED
                && a.doctorName().equals(doctor.get().name())
                && a.date().equals(date) && a.time().equals(time));
        if (duplicate) {
            System.out.println("Duplicate booking: doctor is not available at this date and time.");
            return;
        }

        Appointment a = new Appointment(nextAppointmentId++, patient.get().name(),
            doctor.get().name(), date, time, doctor.get().fee(), Status.BOOKED);
        printBookingResult(new Success(a));
    }

    static void printBookingResult(BookingResult result) {
        switch (result) {
            case Success s -> {
                Appointment a = s.appointment();
                appointments.add(a);
                System.out.println("\n========== CONFIRMATION ==========");
                System.out.println("Appointment ID : " + a.id());
                System.out.println("Patient Name : " + a.patientName());
                System.out.println("Doctor Name : " + a.doctorName());
                System.out.println("Appointment : " +
                    a.date().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                System.out.println("Time : " +
                    a.time().format(DateTimeFormatter.ofPattern("hh:mm a")));
                System.out.println("Consultation Fee: Rs." + a.fee());
                System.out.println("Status : " + a.status());
                System.out.println("\nAppointment booked successfully!");
            }
            case Failure f -> System.out.println(f.message());
        }
    }

    static void printAppointments(List<Appointment> list) {
        if (list.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        list.forEach(a -> System.out.printf(
            "Appointment ID: %d | Patient: %s | Doctor: %s | Date: %s | Time: %s | Fee: Rs.%d | Status: %s%n",
            a.id(), a.patientName(), a.doctorName(),
            a.date().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
            a.time().format(DateTimeFormatter.ofPattern("hh:mm a")),
            a.fee(), a.status()));
    }

    static void searchAppointment() {
        Integer id = readInt("Enter Appointment ID: ");
        Optional.ofNullable(id)
            .flatMap(searchId -> appointments.stream()
                .filter(a -> a.id() == searchId).findFirst())
            .ifPresentOrElse(
                a -> printAppointments(List.of(a)),
                () -> System.out.println("Appointment not found."));
    }

    static void cancelAppointment() {
        Integer id = readInt("Enter Appointment ID to cancel: ");
        if (id == null) {
            System.out.println("Invalid Appointment ID.");
            return;
        }

        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            if (a.id() == id) {
                if (a.status() == Status.CANCELLED) {
                    System.out.println("Appointment is already cancelled.");
                    return;
                }
                appointments.set(i, new Appointment(a.id(), a.patientName(),
                    a.doctorName(), a.date(), a.time(), a.fee(), Status.CANCELLED));
                System.out.println("Appointment cancelled successfully.");
                return;
            }
        }
        System.out.println("Appointment not found.");
    }

    static void generateReport() {
        long total = appointments.size();
        long booked = appointments.stream()
            .filter(a -> a.status() == Status.BOOKED).count();
        long cancelled = appointments.stream()
            .filter(a -> a.status() == Status.CANCELLED).count();
        int revenue = appointments.stream()
            .filter(a -> a.status() == Status.BOOKED).mapToInt(Appointment::fee).sum();
        Map<String, Long> doctorCounts = appointments.stream()
            .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));

        System.out.println("\n========== HOSPITAL REPORT ==========");
        System.out.println("Total Appointments : " + total);
        System.out.println("Booked Appointments : " + booked);
        System.out.println("Cancelled : " + cancelled);
        System.out.println("\nTotal Revenue : Rs." + revenue);
        System.out.println("\nDoctor Wise Appointments:");
        doctorCounts.forEach((name, count) ->
            System.out.printf("%-12s : %d%n", name, count));
        doctorCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .ifPresent(entry -> System.out.println(
                "\nHighest Appointments: " + entry.getKey() + " (" + entry.getValue() + ")"));
        System.out.println("\nReport Generated Successfully!");
    }

    static void generateAsyncReport() {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Map<String, Long>> statistics = () -> Map.of(
                "total", (long) appointments.size(),
                "booked", appointments.stream()
                    .filter(a -> a.status() == Status.BOOKED).count(),
                "cancelled", appointments.stream()
                    .filter(a -> a.status() == Status.CANCELLED).count()
            );
            Callable<Integer> revenue = () -> appointments.stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToInt(Appointment::fee).sum();

            Future<Map<String, Long>> statsFuture = pool.submit(statistics);
            Future<Integer> revenueFuture = pool.submit(revenue);
            CompletableFuture<Map<String, Long>> statsAsync =
                CompletableFuture.supplyAsync(() -> {
                    try { return statsFuture.get(); }
                    catch (Exception e) { throw new RuntimeException(e); }
                }, pool);
            CompletableFuture<Integer> revenueAsync =
                CompletableFuture.supplyAsync(() -> {
                    try { return revenueFuture.get(); }
                    catch (Exception e) { throw new RuntimeException(e); }
                }, pool);

            statsAsync.thenCombine(revenueAsync, (stats, revenueValue) -> """

                ========= ASYNC HOSPITAL REPORT =========
                Total Appointments : %d
                Booked Appointments : %d
                Cancelled : %d

                Total Revenue : Rs.%d

                Report Generated Successfully!
                """.formatted(stats.get("total"), stats.get("booked"),
                    stats.get("cancelled"), revenueValue))
                .thenAccept(System.out::println).join();
        } finally {
            pool.shutdown();
        }
    }
}
