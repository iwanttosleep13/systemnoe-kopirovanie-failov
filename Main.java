import java.io.*;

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
        String file;
        CopyThread(String file) { this.file = file; }
        public void run() {
            try {
                copy(file, file + ".parallel");
            } catch (IOException e) {
                System.out.println("ошибка: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String first = "text1.txt", second = "text2.txt";
        if (args.length == 2) {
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
        long start = System.nanoTime();
        copy(first, first + ".seq");
        copy(second, second + ".seq");
        System.out.println("последовательно: " + (System.nanoTime() - start) / 1000 + " мкс");

        start = System.nanoTime();
        CopyThread t1 = new CopyThread(first);
        CopyThread t2 = new CopyThread(second);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("параллельно: " + (System.nanoTime() - start) / 1000 + " мкс");
    }
}
