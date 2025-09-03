import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

enum Category {
    PARTY("Festa"),
    SPORTS("Evento Esportivo"),
    CONCERT("Show"),
    THEATER("Teatro"),
    EXHIBITION("Exposicao"),
    CONFERENCE("Conferencia"),
    WORKSHOP("Workshop"),
    OTHER("Outro");
    
    private final String displayName;
    
    Category(String displayName) {
        this.displayName = displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}

class User {
    private static int nextId = 1;
    
    private int id;
    private String name;
    private String email;
    private String phone;
    private Set<Integer> registeredEvents;
    
    public User(String name, String email, String phone) {
        this.id = nextId++;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.registeredEvents = new HashSet<>();
    }
    
    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Set<Integer> getRegisteredEvents() { return registeredEvents; }
    
    public void registerForEvent(int eventId) {
        registeredEvents.add(eventId);
    }
    
    public void cancelRegistration(int eventId) {
        registeredEvents.remove(eventId);
    }
    
    public boolean isRegisteredForEvent(int eventId) {
        return registeredEvents.contains(eventId);
    }
    
    @Override
    public String toString() {
        return "User [id=" + id + ", name=" + name + ", email=" + email + ", phone=" + phone + "]";
    }
    
    public String toDataString() {
        StringBuilder sb = new StringBuilder();
        sb.append(id).append("|")
          .append(name).append("|")
          .append(email).append("|")
          .append(phone).append("|");
        
        for (int eventId : registeredEvents) {
            sb.append(eventId).append(",");
        }
        
        if (!registeredEvents.isEmpty()) {
            sb.deleteCharAt(sb.length() - 1); // Remove a última vírgula
        }
        
        return sb.toString();
    }
    
    public static User fromDataString(String data) {
        String[] parts = data.split("\\|");
        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        String email = parts[2];
        String phone = parts[3];
        
        User user = new User(name, email, phone);
        user.id = id;
        
        if (parts.length > 4 && !parts[4].isEmpty()) {
            String[] eventIds = parts[4].split(",");
            for (String eventId : eventIds) {
                user.registeredEvents.add(Integer.parseInt(eventId));
            }
        }
        
        if (id >= nextId) {
            nextId = id + 1;
        }
        
        return user;
    }
}

class Event {
    private static int nextId = 1;
    
    private int id;
    private String name;
    private String address;
    private Category category;
    private LocalDateTime datetime;
    private String description;
    
    public Event(String name, String address, Category category, LocalDateTime datetime, String description) {
        this.id = nextId++;
        this.name = name;
        this.address = address;
        this.category = category;
        this.datetime = datetime;
        this.description = description;
    }
    
    public int getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Category getCategory() { return category; }
    public LocalDateTime getDatetime() { return datetime; }
    public String getDescription() { return description; }
    
    public boolean isOccurringNow() {
        LocalDateTime now = LocalDateTime.now();
        return !datetime.isAfter(now) && !datetime.plusHours(2).isBefore(now);
    }
    
    public boolean isPastEvent() {
        return datetime.isBefore(LocalDateTime.now());
    }
    
    public boolean isFutureEvent() {
        return datetime.isAfter(LocalDateTime.now());
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String status = "";
        if (isOccurringNow()) status = " [OCORRENDO AGORA]";
        else if (isPastEvent()) status = " [JÁ OCORREU]";
        
        return "Evento #" + id + ": " + name + " (" + category + ")" +
               "\nData: " + datetime.format(formatter) +
               "\nLocal: " + address +
               "\nDescricao: " + description + status;
    }
    
    public String toDataString() {
        return id + "|" + name + "|" + address + "|" + category.name() + "|" + 
               datetime.toString() + "|" + description.replace("|", "\\|");
    }
    
    public static Event fromDataString(String data) {
        String[] parts = data.split("\\|", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].replace("\\|", "|");
        }
        
        int id = Integer.parseInt(parts[0]);
        String name = parts[1];
        String address = parts[2];
        Category category = Category.valueOf(parts[3]);
        LocalDateTime datetime = LocalDateTime.parse(parts[4]);
        String description = parts[5];
        
        Event event = new Event(name, address, category, datetime, description);
        event.id = id;
        
        if (id >= nextId) {
            nextId = id + 1;
        }
        
        return event;
    }
}

public class EventManager {
    private List<Event> events;
    private List<User> users;
    private User currentUser;
    private Scanner scanner;
    
    public EventManager() {
        this.events = new ArrayList<>();
        this.users = new ArrayList<>();
        this.scanner = new Scanner(System.in);
        loadData();
    }
    
    public void run() {
        System.out.println("=== SISTEMA DE CADASTRO E NOTIFICACAO DE EVENTOS ===");
        
        if (users.isEmpty()) {
            registerUser();
        } else {
            login();
        }
        
        boolean exit = false;
        while (!exit) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Cadastrar novo evento");
            System.out.println("2. Listar todos os eventos");
            System.out.println("3. Listar eventos futuros");
            System.out.println("4. Listar eventos passados");
            System.out.println("5. Participar de um evento");
            System.out.println("6. Visualizar meus eventos");
            System.out.println("7. Cancelar participacao em evento");
            System.out.println("8. Sair");
            System.out.print("Escolha uma opcao: ");
            
            int choice = getIntInput();
            
            switch (choice) {
                case 1:
                    addEvent();
                    break;
                case 2:
                    listEvents();
                    break;
                case 3:
                    listFutureEvents();
                    break;
                case 4:
                    listPastEvents();
                    break;
                case 5:
                    registerForEvent();
                    break;
                case 6:
                    listUserEvents();
                    break;
                case 7:
                    cancelRegistration();
                    break;
                case 8:
                    exit = true;
                    saveData();
                    System.out.println("Obrigado por usar o sistema!");
                    break;
                default:
                    System.out.println("Opcao invalida. Tente novamente.");
            }
        }
    }
    
    private void registerUser() {
        System.out.println("\n=== CADASTRO DE USUARIO ===");
        System.out.print("Nome: ");
        String name = scanner.nextLine();
        
        System.out.print("Email: ");
        String email = scanner.nextLine();
        
        System.out.print("Telefone: ");
        String phone = scanner.nextLine();
        
        currentUser = new User(name, email, phone);
        users.add(currentUser);
        
        System.out.println("Usuario cadastrado com sucesso!");
    }
    
    private void login() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Digite seu email: ");
        String email = scanner.nextLine();
        
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                currentUser = user;
                System.out.println("Login realizado com sucesso! Bem-vindo, " + user.getName() + "!");
                return;
            }
        }
        
        System.out.println("Usuario nao encontrado. Realizando cadastro...");
        registerUser();
    }
    
    private void addEvent() {
        System.out.println("\n=== CADASTRAR NOVO EVENTO ===");
        
        System.out.print("Nome do evento: ");
        String name = scanner.nextLine();
        
        System.out.print("Endereco: ");
        String address = scanner.nextLine();
        
        System.out.println("Categorias disponiveis:");
        for (int i = 0; i < Category.values().length; i++) {
            System.out.println((i + 1) + ". " + Category.values()[i]);
        }
        System.out.print("Escolha a categoria (numero): ");
        int categoryIndex = getIntInput() - 1;
        
        if (categoryIndex < 0 || categoryIndex >= Category.values().length) {
            System.out.println("Categoria invalida.");
            return;
        }
        Category category = Category.values()[categoryIndex];
        
        System.out.print("Data e hora (formato: dd/MM/yyyy HH:mm): ");
        String dateTimeStr = scanner.nextLine();
        
        LocalDateTime datetime;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            datetime = LocalDateTime.parse(dateTimeStr, formatter);
        } catch (DateTimeParseException e) {
            System.out.println("Formato de data/hora invalido. Use o formato dd/MM/yyyy HH:mm");
            return;
        }
        
        System.out.print("Descricao: ");
        String description = scanner.nextLine();
        
        Event event = new Event(name, address, category, datetime, description);
        events.add(event);
        
        System.out.println("Evento cadastrado com sucesso!");
    }
    
    private void listEvents() {
        System.out.println("\n=== TODOS OS EVENTOS ===");
        
        if (events.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        
        List<Event> sortedEvents = events.stream()
                .sorted(Comparator.comparing(Event::getDatetime))
                .collect(Collectors.toList());
        
        for (Event event : sortedEvents) {
            System.out.println("----------------------------------------");
            System.out.println(event);
            if (currentUser.isRegisteredForEvent(event.getId())) {
                System.out.println("✅ Voce esta registrado para este evento");
            }
        }
        System.out.println("----------------------------------------");
    }
    
    private void listFutureEvents() {
        System.out.println("\n=== EVENTOS FUTUROS ===");
        
        List<Event> futureEvents = events.stream()
                .filter(Event::isFutureEvent)
                .sorted(Comparator.comparing(Event::getDatetime))
                .collect(Collectors.toList());
        
        if (futureEvents.isEmpty()) {
            System.out.println("Nenhum evento futuro cadastrado.");
            return;
        }
        
        for (Event event : futureEvents) {
            System.out.println("----------------------------------------");
            System.out.println(event);
            if (currentUser.isRegisteredForEvent(event.getId())) {
                System.out.println("✅ Voce esta registrado para este evento");
            }
        }
        System.out.println("----------------------------------------");
    }
    
    private void listPastEvents() {
        System.out.println("\n=== EVENTOS PASSADOS ===");
        
        List<Event> pastEvents = events.stream()
                .filter(Event::isPastEvent)
                .sorted(Comparator.comparing(Event::getDatetime))
                .collect(Collectors.toList());
        
        if (pastEvents.isEmpty()) {
            System.out.println("Nenhum evento passado cadastrado.");
            return;
        }
        
        for (Event event : pastEvents) {
            System.out.println("----------------------------------------");
            System.out.println(event);
            if (currentUser.isRegisteredForEvent(event.getId())) {
                System.out.println("✅ Voce participou deste evento");
            }
        }
        System.out.println("----------------------------------------");
    }
    
    private void registerForEvent() {
        System.out.println("\n=== PARTICIPAR DE EVENTO ===");
        
        if (events.isEmpty()) {
            System.out.println("Nenhum evento disponivel.");
            return;
        }
        
        List<Event> futureEvents = events.stream()
                .filter(Event::isFutureEvent)
                .sorted(Comparator.comparing(Event::getDatetime))
                .collect(Collectors.toList());
        
        if (futureEvents.isEmpty()) {
            System.out.println("Nenhum evento futuro disponivel.");
            return;
        }
        
        for (Event event : futureEvents) {
            System.out.println("----------------------------------------");
            System.out.println("ID: " + event.getId());
            System.out.println(event.getName() + " - " + event.getDatetime().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            if (currentUser.isRegisteredForEvent(event.getId())) {
                System.out.println("✅ Voce ja esta registrado");
            }
        }
        System.out.println("----------------------------------------");
        
        System.out.print("Digite o ID do evento que deseja participar: ");
        int eventId = getIntInput();
        
        Event selectedEvent = events.stream()
                .filter(e -> e.getId() == eventId)
                .findFirst()
                .orElse(null);
        
        if (selectedEvent == null) {
            System.out.println("Evento nao encontrado.");
            return;
        }
        
        if (currentUser.isRegisteredForEvent(eventId)) {
            System.out.println("Voce ja esta registrado para este evento.");
            return;
        }
        
        if (selectedEvent.isPastEvent()) {
            System.out.println("Nao e possivel participar de um evento que ja ocorreu.");
            return;
        }
        
        currentUser.registerForEvent(eventId);
        System.out.println("Registro realizado com sucesso para o evento: " + selectedEvent.getName());
    }
    
    private void listUserEvents() {
        System.out.println("\n=== MEUS EVENTOS ===");
        
        Set<Integer> userEventIds = currentUser.getRegisteredEvents();
        List<Event> userEvents = events.stream()
                .filter(e -> userEventIds.contains(e.getId()))
                .sorted(Comparator.comparing(Event::getDatetime))
                .collect(Collectors.toList());
        
        if (userEvents.isEmpty()) {
            System.out.println("Voce nao esta registrado em nenhum evento.");
            return;
        }
        
        for (Event event : userEvents) {
            System.out.println("----------------------------------------");
            System.out.println(event);
            if (event.isOccurringNow()) {
                System.out.println("🎉 Este evento esta ocorrendo AGORA!");
            }
        }
        System.out.println("----------------------------------------");
    }
    
    private void cancelRegistration() {
        System.out.println("\n=== CANCELAR PARTICIPACAO ===");
        
        Set<Integer> userEventIds = currentUser.getRegisteredEvents();
        List<Event> userEvents = events.stream()
                .filter(e -> userEventIds.contains(e.getId()))
                .filter(Event::isFutureEvent)
                .sorted(Comparator.comparing(Event::getDatetime))
                .collect(Collectors.toList());
        
        if (userEvents.isEmpty()) {
            System.out.println("Voce nao possui registros em eventos futuros para cancelar.");
            return;
        }
        
        for (Event event : userEvents) {
            System.out.println("----------------------------------------");
            System.out.println("ID: " + event.getId());
            System.out.println(event.getName() + " - " + event.getDatetime().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }
        System.out.println("----------------------------------------");
        
        System.out.print("Digite o ID do evento que deseja cancelar a participacao: ");
        int eventId = getIntInput();
        
        if (!currentUser.isRegisteredForEvent(eventId)) {
            System.out.println("Voce nao esta registrado para este evento.");
            return;
        }
        
        Event selectedEvent = events.stream()
                .filter(e -> e.getId() == eventId)
                .findFirst()
                .orElse(null);
        
        if (selectedEvent == null) {
            System.out.println("Evento nao encontrado.");
            return;
        }
        
        if (selectedEvent.isPastEvent()) {
            System.out.println("Nao e possivel cancelar a participacao em um evento que ja ocorreu.");
            return;
        }
        
        currentUser.cancelRegistration(eventId);
        System.out.println("Participacao cancelada com sucesso para o evento: " + selectedEvent.getName());
    }
    
    private void loadData() {
        loadEvents();
        loadUsers();
    }
    
    private void saveData() {
        saveEvents();
        saveUsers();
    }
    
    private void loadEvents() {
        File file = new File("events.data");
        if (!file.exists()) {
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    Event event = Event.fromDataString(line);
                    events.add(event);
                } catch (Exception e) {
                    System.out.println("Erro ao carregar evento: " + e.getMessage());
                }
            }
            System.out.println("Eventos carregados com sucesso.");
        } catch (IOException e) {
            System.out.println("Erro ao carregar eventos: " + e.getMessage());
        }
    }
    
    private void saveEvents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("events.data"))) {
            for (Event event : events) {
                writer.println(event.toDataString());
            }
            System.out.println("Eventos salvos com sucesso.");
        } catch (IOException e) {
            System.out.println("Erro ao salvar eventos: " + e.getMessage());
        }
    }
    
    private void loadUsers() {
        File file = new File("users.data");
        if (!file.exists()) {
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    User user = User.fromDataString(line);
                    users.add(user);
                } catch (Exception e) {
                    System.out.println("Erro ao carregar usuario: " + e.getMessage());
                }
            }
            System.out.println("Usuarios carregados com sucesso.");
        } catch (IOException e) {
            System.out.println("Erro ao carregar usuarios: " + e.getMessage());
        }
    }
    
    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("users.data"))) {
            for (User user : users) {
                writer.println(user.toDataString());
            }
            System.out.println("Usuarios salvos com sucesso.");
        } catch (IOException e) {
            System.out.println("Erro ao salvar usuarios: " + e.getMessage());
        }
    }
    
    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Entrada invalida. Digite um numero: ");
            }
        }
    }
    
    public static void main(String[] args) {
        EventManager manager = new EventManager();
        manager.run();
    }
}