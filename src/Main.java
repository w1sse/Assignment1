import java.util.Scanner;
class Student {
    private String name;
    private int bagsize;
    public Student(String name, int bagsize){
        if(name==null || name.trim().isEmpty()){
            throw new IllegalArgumentException("a student name cannot be empty");
        }
        setbagsize(bagsize);
        this.name=name;
    }
    public void setbagsize(int size){
        if(size<1||size>100){
            throw new IllegalArgumentException("a bag must have 1-100 l");
        };
        bagsize=size;
    }
    public String getname(){
        return name;
    }
    public int getbagsize(){
        return bagsize;
    }
}
class locker{
    private int number;
    private int size;
    private Student owner;
    public locker(int number,int size){
        if(number<1){
            throw new IllegalArgumentException("a locker number must be possitive");
        }
        if(size<1|| size>100){
            throw new IllegalArgumentException("a locker size must me 1-100");
        }
        this.number=number;
        this.size=size;
        owner=null;
    }
    public boolean isfree(){
        return owner == null;
    }
    public boolean put(Student student){
        if(student == null||!isfree()||student.getbagsize()>size){
            return false;
        }
        owner=student;
        return true;
    }
    public Student take(){
        Student oldowner=owner;
        owner=null;
        return oldowner;
    }
    public int getemptyspace(){
        if(isfree()){
            return size;
        }
        return size - owner.getbagsize();
    }
    public int getNumber(){
        return number;
    }
    public int getSize(){
        return size;
    }
    public Student getOwner(){
        return owner;
    }
}
class lockerroom {
    private locker[] lockers;
    private int count;

    public lockerroom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        lockers = new locker[capacity];
        count = 0;
    }

    public boolean addlocker(int size) {
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a locker size must be 1-100");
        }
        if (count == lockers.length) {
            throw new IllegalArgumentException("locker room is full");
        }
        lockers[count] = new locker(count + 1, size);
        count++;
        return true;
    }

    public locker put(Student student) {
        if (student == null) {
            return null;
        }
        if (findlocker(student.getname()) != null) {
            return null;
        }
        locker bestlocker = null;
        for (int i = 0; i < count; i++) {
            locker current = lockers[i];
            if (current.isfree() && current.getSize() >= student.getbagsize()) {
                if (bestlocker == null || current.getSize() < bestlocker.getSize()) {
                    bestlocker = current;
                }
            }
        }
        if (bestlocker != null) {
            bestlocker.put(student);
        }
        return bestlocker;
    }

    public locker take(String name) {
        locker locker = findlocker(name);
        if (locker != null) {
            locker.take();
        }
        return locker;
    }

    public locker findlocker(String name) {
        if (name == null) {
            return null;
        }
        for (int i = 0; i < count; i++) {
            Student owner = lockers[i].getOwner();
            if (owner != null && owner.getname().equals(name)) {
                return lockers[i];
            }
        }
        return null;
    }

    public void printStatus() {
        for (int i = 0; i < count; i++) {
            locker locker = lockers[i];
            System.out.print("Locker " + locker.getNumber() + " (" + locker.getSize() + " l): ");
            if (locker.isfree()) {
                System.out.println("free");
            } else {
                Student student = locker.getOwner();
                System.out.println(student.getname() + ", bag" + student.getbagsize() + " l");
            }
        }
    }

    public void printreport() {
        int occupiedCount = 0;
        int freevolume = 0;
        int bagvolume = 0;
        int emptyoccupiedvolume = 0;
        int occupiedVolume = 0;
        for (int i = 0; i < count; i++) {
            locker locker = lockers[i];
            if (locker.isfree()) {
                System.out.println("Locker " + locker.getNumber() + " (" + locker.getSize() + " l): free");
                freevolume += locker.getSize();
            } else {
                Student student = locker.getOwner();
                int empty = locker.getemptyspace();
                System.out.println("Locker " + locker.getNumber() + " (" + locker.getSize()
                        + " l): " + student.getname() + ", bag " + student.getbagsize()
                        + " l, empty " + empty + " l");
                occupiedCount++;
                occupiedVolume += locker.getSize();
                bagvolume += student.getbagsize();
                emptyoccupiedvolume += empty;
            }
        }
        System.out.println("Occupied lockers: " + occupiedCount + " of " + count);
        System.out.println("Free volume: " + freevolume + " l");
        System.out.println("Occupied volume: " + occupiedVolume + " l (bags "
                + bagvolume + " l, empty " + emptyoccupiedvolume + " l)");
    }
}
public class Main{
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        try{
            int capacity=scanner.nextInt();
            lockerroom room = new lockerroom(capacity);
            for(int i=0;i<capacity;i++){
                int size= scanner.nextInt();
                try{
                    room.addlocker(size);
                }catch(IllegalArgumentException e){
                    System.out.print("Error: "+e.getMessage());
                }
            }
            scanner.nextLine();
            while(scanner.hasNextLine()){
                String line= scanner.nextLine().trim();
                if(line.isEmpty()){
                    continue;
                }
                String[] words= line.split("\\s+");
                String command = words[0].toLowerCase();
                if(command.equals("exit")){
                    break;
                }else if(command.equals("put")){
                    if(words.length!=3){
                        System.out.println("Error: use put name size");
                        continue;
                    }
                    try{
                        int bagsize= Integer.parseInt(words[2]);
                        Student student = new Student(words[1],bagsize);
                        if(room.findlocker(student.getname()) != null){
                            System.out.println("Error: " + student.getname() + " already has a locker");
                        }else{
                            locker locker =room.put(student) ;
                            if(locker == null){
                                System.out.println("Error: no free locker for "+student.getname());
                            }else{
                                System.out.println(student.getname()+" -> locker"+locker.getNumber()+" ("+locker.getSize()+" l)");
                            }
                        }
                    }catch(NumberFormatException e){
                        System.out.println("Error: a bag size must be a number");
                    }catch(IllegalArgumentException e){
                        System.out.println("Error: "+e.getMessage());
                    }
                }else if(command.equals("take")){
                    if(words.length != 2){
                        System.out.println("Error:use take name");
                        continue;
                    }
                    locker locker = room.take(words[1]);
                    if (locker == null) {
                        System.out.println("Error: " + words[1] + " has no locker");
                    } else {
                        System.out.println(words[1] + " took the bag from locker " + locker.getNumber());
                    }
                } else if (command.equals("where")) {
                    if (words.length != 2) {
                        System.out.println("Error: use where name");
                        continue;
                    }
                    locker locker = room.findlocker(words[1]);
                    if (locker == null) {
                        System.out.println("Error: " + words[1] + " has no locker");
                    } else {
                        System.out.println(words[1] + ": locker " + locker.getNumber());
                    }
                } else if (command.equals("status")) {
                    room.printStatus();
                } else if (command.equals("report")) {
                    room.printreport();
                } else {
                    System.out.println("Error: unknown command");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: invalid initial input");
        }
        scanner.close();
    }
}