import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    private static final int ROUTES_NIMBER = 1000;
    private static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) {
        try (ExecutorService es = Executors.newCachedThreadPool()) {
            Thread maxDisplaying = new Thread(Main::findPrintMax);

            maxDisplaying.start();

            for (int i = 0; i < ROUTES_NIMBER; i++) {
                es.execute(
                        () -> {
                            String route = generateRoute("RLRFR", 100);

                            int letterRepetitionsNumber = 0;

                            for (int j = 0; j < route.length(); j++) {
                                if (route.charAt(j) == 'R') {
                                    letterRepetitionsNumber++;
                                }
                            }

                            synchronized (sizeToFreq) {
                                sizeToFreq.compute(letterRepetitionsNumber, (k, v) -> v == null ? 1 : v + 1);

                                sizeToFreq.notify();
                            }
                        }
                );
            }

            maxDisplaying.interrupt();
        }

        System.out.println("Полученные размеры:");

        for (Map.Entry<Integer, Integer> element : sizeToFreq.entrySet()) {
            System.out.printf("- %d (%d раз)\n", element.getKey(), element.getValue());
        }
    }

    private static void findPrintMax() {
        while (!Thread.interrupted()) {
            synchronized (sizeToFreq) {
                try {
                    sizeToFreq.wait();
                } catch (InterruptedException e) {
                    return;
                }

                int mostRepeated = 0;
                int maxRepetitionsCount = 0;

                for (Map.Entry<Integer, Integer> element : sizeToFreq.entrySet()) {
                    if (element.getValue() > maxRepetitionsCount) {
                        mostRepeated = element.getKey();
                        maxRepetitionsCount = element.getValue();
                    }
                }

                System.out.printf("Самое частое количество повторений %d (встретилось %d раз)\n", mostRepeated, maxRepetitionsCount);
            }
        }
    }

    private static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }
}
