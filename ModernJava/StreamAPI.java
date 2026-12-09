import java.util.*;
import java.util.stream.Stream;

public class StreamAPI{
    public static void main(String[] args){
        //CREATING STREAMS

        // List.stream() creates a stream from a list
        List<Integer> list = Arrays.asList(5,6,7,9,12);
        Stream<Integer> listStream = list.stream();

        // Arrays.stream() creates a stream from an array
        int[] arr = {1,2,3,4};
        Arrays.stream(arr).forEach(System.out::println);

        // Stream.of() creates a stream from the given values
        Stream.of("John", "Jane", "Jack").forEach(System.out::println);

        // Stream.empty() returns an empty stream
        System.out.println(Stream.empty().count());

        // Stream.iterate() creates an infinite stream by applying a function to the previous element
        Stream.iterate(3, n -> n*2).limit(3).forEach(System.out::println);

        //Stream.builder() creates a stream by adding elements to a builder
        Stream.Builder<String> builder = Stream.builder();
        builder.add("A");
        builder.add("B");
        builder.add("C");
        Stream<String> stream = builder.build();
        // stream.forEach(System.out::println);

        // Stream.generate() creates an infinite stream by generating elements using a supplier
        Stream.generate(() -> "HEY THERE").limit(3).forEach(System.out::println);

        // Stream.parallel() creates a parallel stream that can process elements in parallel
        List<Integer> values = Arrays.asList(1,2,3,4,5);
        values.parallelStream().forEach(System.out::println);

        //INTERMEDIATE OPERATIONS

        listStream.peek(System.out::println).filter(n -> n%2 == 0).map(n -> n*3).sorted(Comparator.reverseOrder()).distinct().forEach(System.out::println);

        stream.skip(1).limit(1).forEach(System.out::println);



    }
}