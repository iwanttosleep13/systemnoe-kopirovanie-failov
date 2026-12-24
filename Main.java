import java.io.*;
import java.nio.file.*;

public class Main {
    static void copy(String from, String to) throws IOException {
        if (new File(from).getCanonicalFile().equals(new File(to).getCanonicalFile())) {
            throw new IOException("один и тот же файл");
        }
        try (FileInputStream in = new FileInputStream(from);
             FileOutputStream out = new FileOutputStream(to)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
        }
    }

    static class CopyThread extends Thread {
        String file, dest;
        CopyThread(String file, String dest) { this.file = file; this.dest = dest; }
        public void run() {
            try {
                copy(file, dest);
            } catch (IOException e) {
                System.out.println("ошибка: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String first = "text1.txt", second = "text2.txt";
        if (args.length >= 2) {
            first = args[0];
            second = args[1];
        } else {
            // создаём файлы для примера, если их ещё нет
            for (String file : new String[]{first, second}) {
                if (!new File(file).exists()) {
                    try (PrintWriter out = new PrintWriter(file)) {
                        for (int i = 0; i < 200000; i++) out.println("строка " + i);
                    }
                }
            }
        }
        Path folder = args.length >= 3 ? Path.of(args[2]) : Path.of(".");
        Files.createDirectories(folder);
        String s1 = folder.resolve("copy1.seq").toString();
        String s2 = folder.resolve("copy2.seq").toString();
        String p1 = folder.resolve("copy1.parallel").toString();
        String p2 = folder.resolve("copy2.parallel").toString();
        for (String dest : new String[]{s1, s2, p1, p2}) {
            if (new File(dest).getCanonicalFile().equals(new File(first).getCanonicalFile())
                    || new File(dest).getCanonicalFile().equals(new File(second).getCanonicalFile())) {
                System.out.println("путь копии совпадает с исходным файлом");
                return;
            }
        }
        long start = System.nanoTime();
        copy(first, s1);
        copy(second, s2);
        System.out.println("последовательно: " + (System.nanoTime() - start) / 1000 + " мкс");

        start = System.nanoTime();
        CopyThread t1 = new CopyThread(first, p1);
        CopyThread t2 = new CopyThread(second, p2);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("параллельно: " + (System.nanoTime() - start) / 1000 + " мкс");
    }
}
