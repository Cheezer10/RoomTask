import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.*;

class EncodingFix {
    static {
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
            System.setErr(new PrintStream(System.err, true, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }
}

abstract class Room {
    private final int roomNumber;
    private final int maxPeople;
    private final int pricePerNight;
    private boolean isReserved;

    public Room(int roomNumber, int maxPeople, int pricePerNight) {
        this.roomNumber = roomNumber;
        this.maxPeople = maxPeople;
        this.pricePerNight = pricePerNight;
        this.isReserved = false;
    }

    public int getRoomNumber() { return roomNumber; }
    public int getMaxPeople() { return maxPeople; }
    public int getPricePerNight() { return pricePerNight; }
    public boolean isReserved() { return isReserved; }
    public void setReserved(boolean reserved) { isReserved = reserved; }

    @Override
    public String toString() {
        return "Комната №" + roomNumber +
                " (макс. " + maxPeople + " чел., " +
                pricePerNight + " руб./ночь, " +
                (isReserved ? "забронирована" : "свободна") + ")";
    }
}

// Классы-наследники
class EconomyRoom extends Room {
    public EconomyRoom(int roomNumber) {
        super(roomNumber, 1, 1000);
    }
}

abstract class ProRoom extends Room {
    public ProRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }
}

class StandardRoom extends ProRoom {
    public StandardRoom(int roomNumber) {
        super(roomNumber, 2, 2000);
    }
}

class LuxRoom extends ProRoom {
    public LuxRoom(int roomNumber) {
        super(roomNumber, 3, 3500);
    }
}

class UltraLuxRoom extends LuxRoom {
    public UltraLuxRoom(int roomNumber) {
        super(roomNumber);
    }
}

class RoomAlreadyReservedException extends RuntimeException {
    public RoomAlreadyReservedException(String message) {
        super(message);
    }
}

interface RoomService<T extends Room> {
    void clean(T room);
    void reserve(T room);
    void free(T room);
}

// Реализация сервиса
class HotelService<T extends Room> implements RoomService<T> {
    @Override
    public void clean(T room) {
        System.out.println("✓ Комната " + room.getRoomNumber() + " убрана");
    }

    @Override
    public void reserve(T room) {
        if (room.isReserved()) {
            throw new RoomAlreadyReservedException(
                    "Ошибка: Комната " + room.getRoomNumber() + " уже забронирована!"
            );
        }
        room.setReserved(true);
        System.out.println("✓ Комната " + room.getRoomNumber() + " успешно забронирована");
        System.out.println("Информация о комнате:");
        System.out.println("  - Номер: " + room.getRoomNumber());
        System.out.println("  - Максимум человек: " + room.getMaxPeople());
        System.out.println("  - Цена за ночь: " + room.getPricePerNight() + " руб.");
        System.out.println("  - Тип: " + room.getClass().getSimpleName());
    }

    @Override
    public void free(T room) {
        room.setReserved(false);
        System.out.println("✓ Комната " + room.getRoomNumber() + " освобождена");
    }
}

public class RoomTask {
    private static Scanner scanner = new Scanner(System.in);
    private static HotelService<Room> service = new HotelService<>();
    private static List<Room> rooms = new ArrayList<>();

    public static void main(String[] args) {
        EncodingFix fix = new EncodingFix();
        showMainMenu();
    }

    private static void showMainMenu() {
        while (true) {
            System.out.println("\n=== СИСТЕМА УПРАВЛЕНИЯ ОТЕЛЕМ ===");
            System.out.println("1. Забронировать комнату");
            System.out.println("2. Освободить комнату");
            System.out.println("3. Очистить комнату");
            System.out.println();
            System.out.println();
            System.out.println("4. Показать забронированные комнаты");
            System.out.println("5. Список комнат");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    reserveRoomMenu();
                    break;
                case 2:
                    freeRoom();
                    break;
                case 3:
                    cleanRoom();
                    break;
                case 4:
                    showReservedRooms();
                    break;
                case 5:
                    showAllRooms();
                    break;
                case 0:
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static void showReservedRooms() {
        System.out.println("\n--- ЗАБРОНИРОВАННЫЕ КОМНАТЫ ---");
        List<Room> reservedRooms = new ArrayList<>();
        for (Room room : rooms) {
            if (room.isReserved()) {
                reservedRooms.add(room);
            }
        }

        if (reservedRooms.isEmpty()) {
            System.out.println("Забронированных комнат нет");
            return;
        }

        for (int i = 0; i < reservedRooms.size(); i++) {
            System.out.println((i + 1) + ". " + reservedRooms.get(i));
        }
    }

    private static void showAllRooms() {
        System.out.println("\n--- СПИСОК ВСЕХ КОМНАТ ---");
        if (rooms.isEmpty()) {
            System.out.println("Комнат нет");
            return;
        }

        for (int i = 0; i < rooms.size(); i++) {
            System.out.println((i + 1) + ". " + rooms.get(i));
        }
    }

    private static void reserveRoomMenu() {
        System.out.println("\n--- БРОНИРОВАНИЕ КОМНАТЫ ---");
        System.out.println("Выберите тип комнаты:");
        System.out.println("1. Economy Room");
        System.out.println("2. Pro Room");
        System.out.print("Ваш выбор: ");

        int type = scanner.nextInt();
        scanner.nextLine();

        switch (type) {
            case 1:
                reserveEconomyRoom();
                break;
            case 2:
                reserveProRoom();
                break;
            default:
                System.out.println("Неверный выбор!");
        }
    }

    private static void reserveEconomyRoom() {
        System.out.print("Введите номер комнаты: ");
        int roomNumber = scanner.nextInt();
        scanner.nextLine();


        Room existingRoom = findRoomByNumber(roomNumber);
        if (existingRoom != null) {
            if (existingRoom.isReserved()) {
                System.out.println("Ошибка: Комната №" + roomNumber + " уже забронирована!");
            } else {
                System.out.println("Комната №" + roomNumber + " уже существует и свободна. Бронируем...");
                try {
                    service.reserve(existingRoom);
                } catch (RoomAlreadyReservedException e) {
                    System.out.println(e.getMessage());
                }
            }
            return;
        }

        Room room = new EconomyRoom(roomNumber);
        rooms.add(room);

        try {
            service.reserve(room);
        } catch (RoomAlreadyReservedException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void reserveProRoom() {
        System.out.println("\n--- ВЫБОР PRO КОМНАТЫ ---");
        System.out.println("1. Standard Room");
        System.out.println("2. Lux Room");
        System.out.print("Ваш выбор: ");

        int proType = scanner.nextInt();
        scanner.nextLine();

        switch (proType) {
            case 1:
                reserveStandardRoom();
                break;
            case 2:
                reserveLuxRoomMenu();
                break;
            default:
                System.out.println("Неверный выбор!");
        }
    }

    private static void reserveStandardRoom() {
        System.out.print("Введите номер комнаты: ");
        int roomNumber = scanner.nextInt();
        scanner.nextLine();

        Room existingRoom = findRoomByNumber(roomNumber);
        if (existingRoom != null) {
            if (existingRoom.isReserved()) {
                System.out.println("Ошибка: Комната №" + roomNumber + " уже забронирована!");
            } else {
                System.out.println("Комната №" + roomNumber + " уже существует и свободна. Бронируем...");
                try {
                    service.reserve(existingRoom);
                } catch (RoomAlreadyReservedException e) {
                    System.out.println(e.getMessage());
                }
            }
            return;
        }

        Room room = new StandardRoom(roomNumber);
        rooms.add(room);

        try {
            service.reserve(room);
        } catch (RoomAlreadyReservedException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void reserveLuxRoomMenu() {
        System.out.println("\n--- ВЫБОР LUX КОМНАТЫ ---");
        System.out.println("1. Lux Room");
        System.out.println("2. Ultra Lux Room");
        System.out.print("Ваш выбор: ");

        int luxType = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Введите номер комнаты: ");
        int roomNumber = scanner.nextInt();
        scanner.nextLine();

        Room existingRoom = findRoomByNumber(roomNumber);
        if (existingRoom != null) {
            if (existingRoom.isReserved()) {
                System.out.println("Ошибка: Комната №" + roomNumber + " уже забронирована!");
            } else {
                System.out.println("Комната №" + roomNumber + " уже существует и свободна. Бронируем...");
                try {
                    service.reserve(existingRoom);
                } catch (RoomAlreadyReservedException e) {
                    System.out.println(e.getMessage());
                }
            }
            return;
        }

        Room room;
        if (luxType == 1) {
            room = new LuxRoom(roomNumber);
        } else if (luxType == 2) {
            room = new UltraLuxRoom(roomNumber);
        } else {
            System.out.println("Неверный выбор!");
            return;
        }

        rooms.add(room);

        try {
            service.reserve(room);
        } catch (RoomAlreadyReservedException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void freeRoom() {
        List<Room> reservedRooms = new ArrayList<>();
        for (Room room : rooms) {
            if (room.isReserved()) {
                reservedRooms.add(room);
            }
        }

        if (reservedRooms.isEmpty()) {
            System.out.println("Нет забронированных комнат для освобождения");
            return;
        }

        System.out.println("\n--- ОСВОБОЖДЕНИЕ КОМНАТЫ ---");
        for (int i = 0; i < reservedRooms.size(); i++) {
            System.out.println((i + 1) + ". " + reservedRooms.get(i));
        }

        System.out.print("Выберите номер комнаты для освобождения: ");
        int roomIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (roomIndex < 0 || roomIndex >= reservedRooms.size()) {
            System.out.println("Неверный номер комнаты!");
            return;
        }

        Room room = reservedRooms.get(roomIndex);
        service.free(room);
    }

    private static void cleanRoom() {
        if (rooms.isEmpty()) {
            System.out.println("Нет комнат для уборки");
            return;
        }

        System.out.println("\n--- УБОРКА КОМНАТЫ ---");
        for (int i = 0; i < rooms.size(); i++) {
            System.out.println((i + 1) + ". " + rooms.get(i));
        }

        System.out.print("Выберите номер комнаты для уборки: ");
        int roomIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (roomIndex < 0 || roomIndex >= rooms.size()) {
            System.out.println("Неверный номер комнаты!");
            return;
        }

        Room room = rooms.get(roomIndex);
        service.clean(room);
    }

    private static Room findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }
}