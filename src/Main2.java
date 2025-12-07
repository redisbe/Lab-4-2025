import functions.*;
import functions.basic.*;
import java.io.*;

public class Main2 {
    public static void main(String[] args) {
        try {
            Function exp = new Exp();
            Function ln = new Log(Math.E);

            Function composed = Functions.composition(ln, exp); //ln(exp(x))

            //Табулированная функция
            TabulatedFunction arrayFunc = TabulatedFunctions.tabulate(composed, 0, 10,11);

            System.out.println("Исходная функция ln(exp(x))");
            System.out.println("   x         y");
            for (int i = 0; i < 11; i++) {
                System.out.printf("%5.1f   %9.4f%n", arrayFunc.getPointX(i), arrayFunc.getPointY(i));
            }

            //Serializable
            System.out.println("\nSERIALIZABLE-------");

            // Сериализуем в файл
            File fileSer = new File("serializable_task9.bin");

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileSer))) {
                out.writeObject(arrayFunc);
                System.out.println("Функция сериализована в файл: " + fileSer);
            }
            // Десериализуем из файла
            TabulatedFunction deserializedFunc;
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileSer))) {
                deserializedFunc = (TabulatedFunction) in.readObject();
                System.out.println("Функция десериализована из файла: " + fileSer);
            }

            compareFunctions(arrayFunc, deserializedFunc, "ArrayTabulatedFunction (Serializable)");

            //Externalizable
            System.out.println("\nEXTERNALIZABLE-------");
            int pointsCount = arrayFunc.getPointsCount();
            FunctionPoint[] points = new FunctionPoint[pointsCount];

            for (int i = 0; i < pointsCount; i++) {
                points[i] = arrayFunc.getPoint(i);
            }

            TabulatedFunction listFunc = new LinkedListTabulatedFunction(points);

            // Сериализуем в файл
            File fileExt = new File("externalizable_task9.bin");

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileExt))) {
                out.writeObject(listFunc);
                System.out.println("Функция сериализована в файл: " + fileExt);
            }

            // Десериализуем из файла
            TabulatedFunction restoredFunc;
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileExt))) {
                restoredFunc = (TabulatedFunction) in.readObject();
                System.out.println("Функция десериализована из файла: " + fileExt);
            }

            compareFunctions(listFunc, restoredFunc,  "LinkedListTabulatedFunction (Externalizable)");

            System.out.println("\nсравнение размеров файлов:");
            System.out.printf("Serializable файл:  %,d байт%n", fileSer.length());
            System.out.printf("Externalizable файл: %,d байт%n", fileExt.length());

            long diff = fileSer.length() - fileExt.length();
            if (diff > 0) {
                System.out.printf("Externalizable на %,d байт меньше", diff);
            } else if (diff < 0) {
                System.out.printf("Serializable на %,d байт меньше", -diff);
            } else {
                System.out.println("Файлы одинакового размера");
            }
        } catch (IOException| ClassNotFoundException e) {
            System.err.println("Ошибка при сериализации: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void compareFunctions(TabulatedFunction original, TabulatedFunction restored, String title) {
        System.out.println("\n" + title);
        System.out.println("Сравнение исходной и десериализованной функций:");
        System.out.println("  x      исходная     восстанов.     разница");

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
