import java.io.*;

public class Main {
    static void copy(String source, String target) throws IOException {
        if (new File(source).getCanonicalFile().equals(new File(target).getCanonicalFile())) {
            throw new IOException("один и тот же файл");
        }
        try (InputStream in = new FileInputStream(source);
             OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192];
            int length;
            // читаем кусок файла и сразу записываем его
            while ((length = in.read(buffer)) != -1) {
                out.write(buffer, 0, length);
            }
        }
    }

    static Thread worker(String source, String target) {
        return new Thread(() -> {
            try {
                copy(source, target);
                System.out.println("скопирован " + source);
            } catch (IOException e) {
                System.out.println("ошибка " + source + ": " + e.getMessage());
            }
        });
    }

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 2) {
            System.out.println("укажи два исходных файла");
            return;
        }
        try {
            long start = System.nanoTime();
            copy(args[0], args[0] + ".seq");
            copy(args[1], args[1] + ".seq");
            System.out.println("последовательно: " + (System.nanoTime() - start) / 1000 + " мкс");

            start = System.nanoTime();
            Thread first = worker(args[0], args[0] + ".parallel");
            Thread second = worker(args[1], args[1] + ".parallel");
            first.start();
            second.start();
            first.join();
            second.join();
            System.out.println("параллельно: " + (System.nanoTime() - start) / 1000 + " мкс");
        } catch (IOException e) {
            System.out.println("ошибка: " + e.getMessage());
        }
    }
}
