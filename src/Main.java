import functions.*;
import functions.basic.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {

        testBasicFunctions();
        testTabulation();
        testText();
        testBinary();
    }

    //Sin и Cos
    private static void testBasicFunctions() {

        Function sin = new Sin();
        Function cos = new Cos();

        System.out.println("Значения sin(x) и cos(x) на [0, 2π] с шагом 0.1:");
        System.out.println("  x      sin(x)     cos(x)");

        for (double x = 0; x <= 2*Math.PI; x += 0.1) {
            System.out.printf("%5.2f   %7.4f    %7.4f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
        }
    }

    //Табулирование  sin и cos
    private static void testTabulation() {
        System.out.println("\nТабулирование  sin и cos");

        //табулированные sin и cos
        TabulatedFunction tabSin = TabulatedFunctions.tabulate(new Sin(), 0, 2*Math.PI, 10);
        TabulatedFunction tabCos = TabulatedFunctions.tabulate(new Cos(), 0, 2*Math.PI, 10);

        System.out.println("Сравнение sin(x) и cos(x) с табулированными sin(x) и cos(x):");
        System.out.println("                  sin(x)                 |                  cos(x) ");
        System.out.println("  x      оригинал   табулир.   разница   |    оригинал   табулир.   разница");

        for (double x = 0; x <= 2*Math.PI; x += 0.1) {
            double sinOriginal = Math.sin(x);
            double sinTabulated = tabSin.getFunctionValue(x);
            double sinDiff = Math.abs(sinOriginal - sinTabulated);

            double cosOriginal = Math.cos(x);
            double cosTabulated = tabCos.getFunctionValue(x);
            double cosDiff = Math.abs(cosOriginal - cosTabulated);
            System.out.printf("%5.2f   %7.4f    %7.4f    %8.6f   |   %7.4f    %7.4f    %8.6f%n",
                    x, sinOriginal, sinTabulated, sinDiff, cosOriginal, cosTabulated, cosDiff);
        }

        //сумма квадратов синуса и косинуса
        Function sinSquared = Functions.power(tabSin, 2);
        Function cosSquared = Functions.power(tabCos, 2);
        Function sumSquares = Functions.sum(sinSquared, cosSquared);

        System.out.println("\nПроверка тождества sin²(x) + cos²(x) = 1:");
        System.out.println("  x      sin²(x)   cos²(x)   сумма");

        for (double x = 0; x <= 2*Math.PI; x += 0.1) {
            double sin2 = sinSquared.getFunctionValue(x);
            double cos2 = cosSquared.getFunctionValue(x);
            double sum = sumSquares.getFunctionValue(x);
            System.out.printf("%5.2f   %7.4f   %7.4f   %7.4f%n", x, sin2, cos2, sum);
        }

        //влияние количества точек
        System.out.println("\nВлияние количества точек на точность:");
        System.out.println("Точек   макс. отклонение");

        int[] pointCounts = {5, 15, 30, 60};

        for (int idx = 0; idx < pointCounts.length; idx++) {
            int n = pointCounts[idx];
            TabulatedFunction testTabSin = TabulatedFunctions.tabulate(new Sin(), 0, Math.PI, n);
            TabulatedFunction testTabCos = TabulatedFunctions.tabulate(new Cos(), 0, Math.PI, n);

            Function testSinSquared = Functions.power(testTabSin, 2);
            Function testCosSquared = Functions.power(testTabCos, 2);
            Function testSumSquares = Functions.sum(testSinSquared, testCosSquared);

            double maxError = 0; //максимальное отклонение

            // Проверяем в 60 точках на отрезке [0, 2π]
            for (int i = 0; i <= 60; i++) {
                double x = i * (2*Math.PI / 60);
                double sum = testSumSquares.getFunctionValue(x);
                double error = Math.abs(1 - sum);
                if (error > maxError) {
                    maxError = error;
                }
            }

            System.out.printf("%5d   %11.8f%n", n, maxError);
        }
    }

    private static void testText() {
        System.out.println("\nТестирование текстового ввода и вывода");

        try {
            //табулированная экспонента
            Function exp = new Exp();
            TabulatedFunction tabExp = TabulatedFunctions.tabulate(exp, 0, 10, 11);

            // Записываем в текстовый файл
            String textFile = "exp_text.txt";
            try (Writer writer = new FileWriter(textFile)) {
                TabulatedFunctions.writeTabulatedFunction(tabExp, writer);
                System.out.println("\nФункция записана в файл: " + textFile);
            }

            // Читаем из текстового файла
            TabulatedFunction readExp;
            try (Reader reader = new FileReader(textFile)) {
                readExp = TabulatedFunctions.readTabulatedFunction(reader);
                System.out.println("Функция прочитана из файла: " + textFile);
            }

            compareFunctions(tabExp, readExp, "Экспонента");

            File file = new File(textFile);
            System.out.println("\nРазмер файла: " + file.length() + " байт\n");

        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }

    private static void testBinary() {
        System.out.println("Тестирование бинарного ввода и вывода");

        try {
            Function ln = new Log(Math.E);
            //табулированный ln
            TabulatedFunction tabLog = TabulatedFunctions.tabulate(ln, 0, 10, 11);

            // Записываем в бинарный файл
            String binFile = "log_binary.bin";
            try (OutputStream out = new FileOutputStream(binFile)) {
                TabulatedFunctions.outputTabulatedFunction(tabLog, out);
                System.out.println("\nФункция записана в бинарный файл: " + binFile);
            }

            // Читаем из бинарного файла
            TabulatedFunction readLog;
            try (InputStream in = new FileInputStream(binFile)) {
                readLog = TabulatedFunctions.inputTabulatedFunction(in);
                System.out.println("Функция прочитана из бинарного файла: " + binFile);
            }

            compareFunctions(tabLog, readLog, "Натуральный логарифм");

            //Сравнение файлов
            File file = new File(binFile);
            File textFile = new File("exp_text.txt");

            System.out.println("\nСравнение форматов файлов:");
            System.out.println("Текстовый файл: " + textFile.length() + " байт");
            System.out.println("Бинарный файл:  " + file.length() + " байт");

        } catch (IOException e) {
            System.err.println("Ошибка при работе с файлами: " + e.getMessage());
        }
    }

    //вспомогательный метод сравнения значений для экспоненты и логарифма
    private static void compareFunctions(TabulatedFunction original, TabulatedFunction restored, String title) {
        System.out.println("\n" + title);
        System.out.println("Сравнение исходной и считанной функций:");
        System.out.println("  x      исходная    считанная     разница");

        double x = 0;
        for (int i = 0; i < 11; i++) {

            double originalValue = original.getPointY(i);
            double restoredValue = restored.getPointY(i);
            double diff = Math.abs(originalValue - restoredValue);
            System.out.printf("%5.1f   %9.4f   %11.4f   %10.6f%n", x, originalValue, restoredValue, diff);
            x++;
        }
    }
}