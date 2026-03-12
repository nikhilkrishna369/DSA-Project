import java.util.*;

/*
 * ================================================
 *   TravelPro - Console Based Booking System
 *   DSA Project
 * ================================================
 *
 * DSA Concepts Used:
 * ------------------
 * 1. Linked List   - Stores booking history
 * 2. Stack         - Undo cancelled bookings (array-based)
 * 3. Queue         - Payment processing (circular array)
 * 4. Hash Table    - Stores user info entered at startup
 * 5. Bubble Sort   - Sort bookings by price (basic)
 * 6. Merge Sort    - Sort bookings by price (advanced)
 * 7. Linear Search - Search booking by price
 * 8. Binary Search - Search booking by price (on sorted array)
 */

public class TravelPro {

    // =============================================
    //  BOOKING CLASS
    // =============================================
    static class Booking {
        static int nextId = 1;
        int id;
        String type;
        String detail;
        double price;
        String date;

        Booking(String type, String detail, double price, String date) {
            this.id     = nextId++;
            this.type   = type;
            this.detail = detail;
            this.price  = price;
            this.date   = date;
        }

        public String toString() {
            return "ID:" + id + "  " + type + "  " + detail + "  $" + price + "  " + date;
        }
    }

    // =============================================
    //  1. LINKED LIST - Booking History
    // =============================================
    static class Node {
        Booking data;
        Node next;
        Node(Booking b) {
            data = b;
            next = null;
        }
    }

    static Node head = null;

    // Insert at end
    static void insert(Booking b) {
        Node newNode = new Node(b);
        if (head == null) {
            head = newNode;
        } else {
            Node temp = head;
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newNode;
        }
    }

    // Delete by booking ID
    static boolean delete(int id) {
        if (head == null) return false;
        if (head.data.id == id) {
            head = head.next;
            return true;
        }
        Node temp = head;
        while (temp.next != null) {
            if (temp.next.data.id == id) {
                temp.next = temp.next.next;
                return true;
            }
            temp = temp.next;
        }
        return false;
    }

    // Search by ID
    static Booking searchById(int id) {
        Node temp = head;
        while (temp != null) {
            if (temp.data.id == id) return temp.data;
            temp = temp.next;
        }
        return null;
    }

    // Traverse and print all bookings
    static void printHistory() {
        if (head == null) {
            System.out.println("  No bookings found.");
            return;
        }
        Node temp = head;
        int count = 1;
        while (temp != null) {
            System.out.println("  " + count + ". " + temp.data);
            temp = temp.next;
            count++;
        }
    }

    // Reverse the linked list
    static void reverseList() {
        Node prev = null;
        Node current = head;
        Node next = null;
        while (current != null) {
            next = current.next;
            current.next = prev;
            prev = current;
            current = next;
        }
        head = prev;
    }

    // Convert linked list to array
    static Booking[] toArray() {
        int count = 0;
        Node temp = head;
        while (temp != null) { count++; temp = temp.next; }
        Booking[] arr = new Booking[count];
        temp = head;
        for (int i = 0; i < count; i++) {
            arr[i] = temp.data;
            temp = temp.next;
        }
        return arr;
    }

    // =============================================
    //  2. STACK - Undo Cancelled Bookings
    // =============================================
    static final int STACK_SIZE = 20;
    static Booking[] stackArr = new Booking[STACK_SIZE];
    static int top = -1;

    // Push
    static void push(Booking b) {
        if (top == STACK_SIZE - 1) {
            System.out.println("  Stack is full.");
            return;
        }
        top++;
        stackArr[top] = b;
        System.out.println("  Booking pushed to undo stack.");
    }

    // Pop
    static Booking pop() {
        if (top == -1) {
            System.out.println("  Nothing to undo.");
            return null;
        }
        Booking b = stackArr[top];
        top--;
        return b;
    }

    // Parentheses checker - Stack application
    static boolean checkParentheses(String expr) {
        char[] s = new char[expr.length()];
        int t = -1;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '(' || c == '[' || c == '{') {
                t++;
                s[t] = c;
            } else if (c == ')') {
                if (t < 0 || s[t] != '(') return false;
                t--;
            } else if (c == ']') {
                if (t < 0 || s[t] != '[') return false;
                t--;
            } else if (c == '}') {
                if (t < 0 || s[t] != '{') return false;
                t--;
            }
        }
        return t == -1;
    }

    // =============================================
    //  3. QUEUE - Payment Processing (Circular)
    // =============================================
    static final int QUEUE_SIZE = 20;
    static Booking[] queueArr = new Booking[QUEUE_SIZE];
    static int qFront = 0, qRear = 0, qCount = 0;

    // Enqueue
    static void enqueue(Booking b) {
        if (qCount == QUEUE_SIZE) {
            System.out.println("  Queue is full.");
            return;
        }
        queueArr[qRear] = b;
        qRear = (qRear + 1) % QUEUE_SIZE;
        qCount++;
        System.out.println("  Added to payment queue.");
    }

    // Dequeue
    static void dequeue() {
        if (qCount == 0) {
            System.out.println("  Payment queue is empty.");
            return;
        }
        Booking b = queueArr[qFront];
        qFront = (qFront + 1) % QUEUE_SIZE;
        qCount--;
        System.out.println("  Payment processed for: " + b.detail);
    }

    // Print queue
    static void printQueue() {
        if (qCount == 0) {
            System.out.println("  Queue is empty.");
            return;
        }
        System.out.println("  Pending payments:");
        for (int i = 0; i < qCount; i++) {
            System.out.println("    - " + queueArr[(qFront + i) % QUEUE_SIZE]);
        }
    }

    // =============================================
    //  4. HASH TABLE - Store User Info
    // =============================================
    static final int TABLE_SIZE = 10;
    static String[][] userTable = new String[TABLE_SIZE][3]; // {name, email, password}
    static boolean[] occupied   = new boolean[TABLE_SIZE];

    // Hash function
    static int hashFunc(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = (hash * 31 + key.charAt(i)) % TABLE_SIZE;
        }
        if (hash < 0) hash = -hash;
        return hash;
    }

    // Insert user into hash table
    static void storeUser(String name, String email, String pass) {
        int index = hashFunc(email);
        for (int i = 0; i < TABLE_SIZE; i++) {
            int pos = (index + i) % TABLE_SIZE;
            if (!occupied[pos]) {
                userTable[pos][0] = name;
                userTable[pos][1] = email;
                userTable[pos][2] = pass;
                occupied[pos] = true;
                System.out.println("  User info stored.");
                return;
            }
        }
    }

    // Search user by email
    static String[] findUser(String email) {
        int index = hashFunc(email);
        for (int i = 0; i < TABLE_SIZE; i++) {
            int pos = (index + i) % TABLE_SIZE;
            if (occupied[pos] && userTable[pos][1].equals(email)) {
                return userTable[pos];
            }
        }
        return null;
    }

    // =============================================
    //  5. BUBBLE SORT
    // =============================================
    static void bubbleSort(Booking[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arr[j].price > arr[j + 1].price) {
                    Booking temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
    }

    // =============================================
    //  6. MERGE SORT
    // =============================================
    static void mergeSort(Booking[] arr, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(arr, left, mid);
        mergeSort(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    static void merge(Booking[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;
        Booking[] L = new Booking[n1];
        Booking[] R = new Booking[n2];
        for (int i = 0; i < n1; i++) L[i] = arr[left + i];
        for (int i = 0; i < n2; i++) R[i] = arr[mid + 1 + i];
        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (L[i].price <= R[j].price) arr[k++] = L[i++];
            else                           arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }

    // =============================================
    //  7. LINEAR SEARCH
    // =============================================
    static int linearSearch(Booking[] arr, double price) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].price == price) return i;
        }
        return -1;
    }

    // =============================================
    //  8. BINARY SEARCH
    // =============================================
    static int binarySearch(Booking[] arr, double price) {
        int lo = 0, hi = arr.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            if (arr[mid].price == price)     return mid;
            else if (arr[mid].price < price) lo = mid + 1;
            else                             hi = mid - 1;
        }
        return -1;
    }

    // =============================================
    //  HELPERS
    // =============================================
    static Scanner sc = new Scanner(System.in);
    static String currentName = "";

    static String inputStr(String label) {
        System.out.print("  " + label + ": ");
        return sc.nextLine().trim();
    }

    static int inputInt(String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    static double inputDouble(String label) {
        while (true) {
            System.out.print("  " + label + ": ");
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    static void header(String title) {
        System.out.println("\n+------------------------------------------+");
        System.out.println("   " + title);
        System.out.println("+------------------------------------------+");
    }

    static void divider() {
        System.out.println("  ------------------------------------------");
    }

    // =============================================
    //  BOOKING SCREENS
    // =============================================
    static void bookFlight() {
        header("Book Flight");
        String from = inputStr("From (city)");
        String to   = inputStr("To (city)");
        String date = inputStr("Date (DD-MM-YYYY)");
        System.out.println("  1. Economy     - $300");
        System.out.println("  2. Business    - $700");
        System.out.println("  3. First Class - $1200");
        int choice = inputInt("Choose class");
        double price;
        String cls;
        if (choice == 2)      { price = 700;  cls = "Business"; }
        else if (choice == 3) { price = 1200; cls = "First Class"; }
        else                  { price = 300;  cls = "Economy"; }
        Booking b = new Booking("Flight", from + " to " + to + " (" + cls + ")", price, date);
        insert(b);
        enqueue(b);
        System.out.println("  Flight booked! " + b);
    }

    static void bookHotel() {
        header("Book Hotel");
        String city   = inputStr("City");
        String date   = inputStr("Check-in date (DD-MM-YYYY)");
        int    nights = inputInt("Number of nights");
        System.out.println("  1. Standard - $50/night");
        System.out.println("  2. Deluxe   - $100/night");
        System.out.println("  3. Suite    - $200/night");
        int choice = inputInt("Choose room");
        double rate;
        String room;
        if (choice == 2)      { rate = 100; room = "Deluxe"; }
        else if (choice == 3) { rate = 200; room = "Suite"; }
        else                  { rate = 50;  room = "Standard"; }
        double price = rate * nights;
        Booking b = new Booking("Hotel", city + " " + room + " x" + nights + " nights", price, date);
        insert(b);
        enqueue(b);
        System.out.println("  Hotel booked! " + b);
    }

    static void bookCar() {
        header("Book Car");
        String city = inputStr("City");
        String date = inputStr("Pick-up date (DD-MM-YYYY)");
        int    days = inputInt("Number of days");
        System.out.println("  1. Sedan  - $40/day");
        System.out.println("  2. SUV    - $70/day");
        System.out.println("  3. Luxury - $120/day");
        int choice = inputInt("Choose car");
        double rate;
        String car;
        if (choice == 2)      { rate = 70;  car = "SUV"; }
        else if (choice == 3) { rate = 120; car = "Luxury"; }
        else                  { rate = 40;  car = "Sedan"; }
        double price = rate * days;
        Booking b = new Booking("Car", city + " " + car + " x" + days + " days", price, date);
        insert(b);
        enqueue(b);
        System.out.println("  Car booked! " + b);
    }

    // =============================================
    //  HISTORY MENU
    // =============================================
    static void historyMenu() {
        while (true) {
            header("My Bookings");
            printHistory();
            divider();
            System.out.println("  1. Cancel a booking");
            System.out.println("  2. Undo last cancel");
            System.out.println("  3. Sort by price");
            System.out.println("  4. Search by price");
            System.out.println("  5. Reverse list");
            System.out.println("  6. View payment queue");
            System.out.println("  7. Process next payment");
            System.out.println("  8. Bracket checker");
            System.out.println("  0. Back");
            int choice = inputInt("Choice");

            switch (choice) {
                case 1:
                    int cid = inputInt("Enter booking ID to cancel");
                    Booking cb = searchById(cid);
                    if (cb == null) {
                        System.out.println("  Booking not found.");
                    } else {
                        delete(cid);
                        push(cb);
                        System.out.println("  Booking cancelled. You can undo this.");
                    }
                    break;

                case 2:
                    Booking restored = pop();
                    if (restored != null) {
                        insert(restored);
                        System.out.println("  Booking restored: " + restored);
                    }
                    break;

                case 3:
                    Booking[] arr1 = toArray();
                    if (arr1.length == 0) { System.out.println("  No bookings."); break; }
                    Booking[] arr2 = toArray();
                    bubbleSort(arr1);
                    mergeSort(arr2, 0, arr2.length - 1);
                    System.out.println("  Bubble Sort result:");
                    for (int i = 0; i < arr1.length; i++) {
                        System.out.println("    " + (i + 1) + ". " + arr1[i]);
                    }
                    System.out.println("  Merge Sort result:");
                    for (int i = 0; i < arr2.length; i++) {
                        System.out.println("    " + (i + 1) + ". " + arr2[i]);
                    }
                    break;

                case 4:
                    Booking[] arr3 = toArray();
                    if (arr3.length == 0) { System.out.println("  No bookings."); break; }
                    double p = inputDouble("Enter price to search");
                    int idx1 = linearSearch(arr3, p);
                    if (idx1 >= 0) System.out.println("  Linear Search  -> Found: " + arr3[idx1]);
                    else           System.out.println("  Linear Search  -> Not found.");
                    Booking[] arr4 = toArray();
                    mergeSort(arr4, 0, arr4.length - 1);
                    int idx2 = binarySearch(arr4, p);
                    if (idx2 >= 0) System.out.println("  Binary Search  -> Found: " + arr4[idx2]);
                    else           System.out.println("  Binary Search  -> Not found.");
                    break;

                case 5:
                    reverseList();
                    System.out.println("  List reversed.");
                    break;

                case 6:
                    printQueue();
                    break;

                case 7:
                    dequeue();
                    break;

                case 8:
                    String expr = inputStr("Enter expression (e.g. {[()]})");
                    if (checkParentheses(expr)) System.out.println("  Balanced!");
                    else                        System.out.println("  Not balanced.");
                    break;

                case 0:
                    return;

                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // =============================================
    //  MAIN MENU
    // =============================================
    static void mainMenu() {
        while (true) {
            header("TravelPro  |  " + currentName);
            System.out.println("  1. Book Flight");
            System.out.println("  2. Book Hotel");
            System.out.println("  3. Book Car");
            System.out.println("  4. My Bookings");
            System.out.println("  0. Exit");
            int choice = inputInt("Choice");

            switch (choice) {
                case 1: bookFlight();  break;
                case 2: bookHotel();   break;
                case 3: bookCar();     break;
                case 4: historyMenu(); break;
                case 0:
                    System.out.println("  Goodbye!");
                    return;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // =============================================
    //  MAIN
    // =============================================
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("     TravelPro - Console Booking App      ");
        System.out.println("     DSA Project                          ");
        System.out.println("==========================================");

        // Collect user info and store in hash table
        System.out.println("\n  Please enter your details to get started.");
        String name  = inputStr("Name");
        String email = inputStr("Email");
        String pass  = inputStr("Password");

        storeUser(name, email, pass);

        // Show stored user info from hash table
        String[] user = findUser(email);
        if (user != null) {
            System.out.println("  Hello, " + user[0] + "! Welcome to TravelPro.");
        }

        currentName = name;
        mainMenu();
    }
}
