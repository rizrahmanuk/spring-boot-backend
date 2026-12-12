package com.jira.research;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.stream.Collectors.*;


public class CollectionExample {

    @MyAnnotation(times=5)
    public Collection<CollectionRecord> findEvenNumbers(Collection<CollectionRecord> collectionRecords) {
        Predicate<CollectionRecord> streamsPredicate = item -> item.id() % 2 == 0;

        return collectionRecords.stream()
                .filter(streamsPredicate)
                .collect(toList());
    }

    @MyAnnotation(times=3)
    public Map<Integer, List<CollectionRecord>> findEvenNumbersAfterGrouping(
            Collection<CollectionRecord> baseCollection) {

        Function<CollectionRecord, Integer> getQuantityOfDigits = CollectionRecord::id;

        return baseCollection.stream()
                .collect(groupingBy(
                        getQuantityOfDigits,
                        filtering(item -> item.id() % 2 == 0, toList())));
    }

    public static void main(String[] args) {
        CollectionExample collectionExample = new CollectionExample();
        Collection<CollectionRecord> baseCollection = new ArrayList<>();

        baseCollection.add(new CollectionRecord(100, "OneHundred"));
        baseCollection.add(new CollectionRecord(2, "Two"));
        baseCollection.add(new CollectionRecord(3, "Three"));
        baseCollection.add(new CollectionRecord(40, "Forty"));
        baseCollection.add(new CollectionRecord(7, "Seven"));
//        Collection<CollectionRecord> evenNumbers = collectionExample.findEvenNumbers(baseCollection);
//        evenNumbers.forEach(evenNumber -> {
//            System.out.println(evenNumber.id() + " " + evenNumber.intByName());
//        });

            for (Method method : collectionExample.getClass().getDeclaredMethods()) {
                if (method.isAnnotationPresent(MyAnnotation.class)) {
                    System.out.println("Method=" + method.getName());
                    try {
                        if (method.getName().equals("findEvenNumbers")) {
                            Collection<CollectionRecord> evenNumbers = (Collection<CollectionRecord>) method.invoke(collectionExample, baseCollection);
                            evenNumbers.forEach(evenNumber -> {
                                System.out.println(evenNumber.id() + " " + evenNumber.intByName());
                            });
                            MyAnnotation myAnnotation = method.getAnnotation(MyAnnotation.class);
                            System.out.println("times=" +myAnnotation.times());
                        }
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

//            Map<Integer, List<CollectionRecord>> evenNumbersMap = collectionExample.findEvenNumbersAfterGrouping(baseCollection);
//            System.out.println(evenNumbersMap);
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MyAnnotation{

        int times() default 0;
    }


}