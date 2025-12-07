package functions;
import static functions.DoubleComparison.*;
import java.io.*;

public class TabulatedFunctions {

    private TabulatedFunctions() {}

    //получает функцию и возвращает  её табулированный аналог
    public static TabulatedFunction tabulate(Function f, double leftX, double rightX, int pointsCount) {

        if (doubleLess(leftX, f.getLeftDomainBorder()) || doubleGreater(rightX, f.getRightDomainBorder())) {
            throw new IllegalArgumentException("Границы табулирования выходят за область определения функции");
        }

        if (pointsCount < 2) {
            throw new IllegalArgumentException("Количество точек табулирования должно быть не менее 2");
        }

        double[] values = new double[pointsCount];
        double step = (rightX - leftX) / (pointsCount - 1);

        for (int i = 0; i < pointsCount; i++) {
            double x = leftX + i * step;
            values[i] = f.getFunctionValue(x);
        }

        return new ArrayTabulatedFunction(leftX, rightX, values);

    }

    //Вывод табулированной функции в байтовый поток
    public static void outputTabulatedFunction(TabulatedFunction function, OutputStream out) {
        try (DataOutputStream dataOut = new DataOutputStream(out)) {

            int count = function.getPointsCount();
            dataOut.writeInt(count);

            for (int i = 0; i < count; i++) {
                dataOut.writeDouble(function.getPointX(i));
                dataOut.writeDouble(function.getPointY(i));
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка вывода табулированной функции", e);
        }
    }

    //Ввод табулированной функции из байтового потока
    public static TabulatedFunction inputTabulatedFunction(InputStream in) {
        try (DataInputStream dataIn = new DataInputStream(in)) {

            int count = dataIn.readInt();
            FunctionPoint[] points = new FunctionPoint[count];

            for (int i = 0; i < count; i++) {
                double x = dataIn.readDouble();
                double y = dataIn.readDouble();
                points[i] = new FunctionPoint(x, y);
            }

            return new ArrayTabulatedFunction(points);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка ввода табулированной функции", e);
        }
    }

    //Запись табулированной функции в символьный поток
    public static void writeTabulatedFunction(TabulatedFunction function, Writer out) {
        try {
            int count = function.getPointsCount();
            out.write(Integer.toString(count));

            for (int i = 0; i < count; i++) {
                out.write(" " + function.getPointX(i) + " " + function.getPointY(i));
            }

            out.flush();

        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи табулированной функции", e);
        }
    }

    //Чтение табулированной функции из символьного потока
    public static TabulatedFunction readTabulatedFunction(Reader in) {
        try {
            StreamTokenizer tokenizer = new StreamTokenizer(in);

            tokenizer.nextToken();
            int count = (int) tokenizer.nval;

            FunctionPoint[] points = new FunctionPoint[count];

            for (int i = 0; i < count; i++) {
                tokenizer.nextToken();
                double x = tokenizer.nval;

                tokenizer.nextToken();
                double y = tokenizer.nval;

                points[i] = new FunctionPoint(x, y);
            }

            return new ArrayTabulatedFunction(points);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения табулированной функции", e);
        }
    }
}
