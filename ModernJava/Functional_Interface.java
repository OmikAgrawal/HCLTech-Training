import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;


public class Functional_Interface{
    @FunctionalInterface
    interface flyable {
        void fly();
    }

    @FunctionalInterface 
    interface Running {
        String run(String r);
    }

    public static class Student {
        String name;
        int age;
        
        Student(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }
    public static void main(String[] args) {
         //Predicate
        Predicate<String> isValid = str -> str.length() > 4;
        System.out.println(isValid.test("omik"));

        Predicate<Double> eligible = percentage -> percentage >= 60;
        System.out.println(eligible.test(70.0));

        Predicate<Integer> p1 = n -> n % 2 == 0;
        Predicate<Integer> p2 = n -> n > 10;
        Predicate<Integer> resultAnd = p1.and(p2);
        Predicate<Integer> resultOr = p1.or(p2);

        List<Integer> numbers = Arrays.asList(10, 15, 20, 25, 30, 35);
        Predicate<Integer> isEven = n -> n % 2 == 0;

        numbers.stream().filter(isEven).forEach(System.out::println);

        //Function
        Function<String, Integer> length = str -> str.length();
        System.out.println(length.apply("omik Agrawal"));
        Function<Integer, Integer> sq = n -> n * n;
        System.out.println(sq.apply(5));

        //.andThen() & .compose()
        Function<Integer, Integer> multiply = n -> n * 2;
        Function<Integer, Integer> add = n -> n + 10;
        
        Function<Integer, Integer> ans = multiply.andThen(add); //current then supplied
        Function<Integer, Integer> ans1 = multiply.compose(add); //vice-versa 

        System.out.println(ans.apply(5));
    
        
        //Consumer
        Consumer<String> greet = name -> System.out.println("Hello " + name + "!");
        greet.accept("omik");
        

        Consumer<Student> display = s -> {
            System.out.println("Name : " + s.name);
            System.out.println("Age : " + s.age);
        };

        Student s = new Student("Adi", 20);
        display.accept(s);



        //Supplier
        Supplier<Integer> generateOTP = () -> (int) (Math.random() * 9000) + 1000;
        System.out.println(generateOTP.get());

        Supplier<Integer> randomNumber = () -> new Random().nextInt(100);
        System.out.println(randomNumber.get());

        Supplier<LocalDate> date = () -> LocalDate.now();
        System.out.println(date.get());

        Supplier<LocalDateTime> dateTime = () -> LocalDateTime.now();
        System.out.println(dateTime.get());



        // flyable f1 = () -> System.out.println("Flying");
        // f1.fly();
        // flyable f2 = () -> {
        //     System.out.print("flying ");
        //     System.out.println("High in Sky");
        // };
        // f2.fly();
        // Running r1 = animal -> animal + " is Running";
        // System.out.println(r1.run("dog"));


        //Method Referance 
        Function<String, Integer> convert = Integer::parseInt;

        System.out.println(convert.apply("100"));

        List<String> names = Arrays.asList("omik", "Adi", "Shivam", "Rahul");
        names.sort(String::compareToIgnoreCase);
        System.out.println(names);
    }
}