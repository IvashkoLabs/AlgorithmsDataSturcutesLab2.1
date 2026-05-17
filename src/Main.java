
import java.util.Scanner;

public class Main
{
    // 1 Підінтегральна функція
    public static double f1(double x) {
        return Math.sin(x) / Math.sqrt(Math.pow(x, 2) + 1);
    }

    // Алгебраїчне рівняння
    public static double f2(double x) {
        return Math.pow(x, 3) - 2 * Math.pow(x, 2) - 6 * x - 1;
    }

    // охідна алгебраїчного рівняння (для методу дотичних)
    public static double df2(double x) {
        return 3 * Math.pow(x, 2) - 4 * x - 6;
    }

    // Диференціальне рівняння y' = f(x, y)
    public static double f3(double x, double y) {
        return 2 * x - y;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        runLevel1(scanner);
        runLevel2(scanner);
        runLevel3(scanner);

        scanner.close();
    }

    public static void runLevel1(Scanner scanner)
    {
        System.out.println("\nчисельні інтегрування");
        System.out.print("Lower limit a(3): ");
        double a = scanner.nextDouble();
        System.out.print("Upper limit b(8): ");
        double b = scanner.nextDouble();
        System.out.print("Step h(1): ");
        double h = scanner.nextDouble();

        int n = (int) Math.round((b - a) / h);
        // Точне рішення (використовуємо метод Сімпсона з дуже малим кроком для еталона)
        double exact = calcSimpson(a, b, 10000);
        System.out.printf("\nЕталонне (наближене до точного) значення: %.6f\n", exact);

        System.out.printf("Метод прямокутників (середніх): %.6f\n", calcRectangles(a, b, n));
        System.out.printf("Метод трапецій:                 %.6f\n", calcTrapezoids(a, b, n));

        // Метод Сімпсона вимагає парної кількості відрізків
        if (n % 2 != 0)
        {
            System.out.println(" *Для методу Сімпсона кількість кроків має бути парною. Розрахунок для n+1:");
            System.out.printf("Метод Сімпсона:                 %.6f\n", calcSimpson(a, b, n + 1));
        }
        else
            System.out.printf("Метод Сімпсона:                 %.6f\n", calcSimpson(a, b, n));
    }

    public static double calcRectangles(double a, double b, int n)
    {
        double h = (b - a) / n;
        double sum = 0;
        for (int i = 0; i < n; i++) sum += f1(a + h / 2 + i * h);
        return sum * h;
    }

    public static double calcTrapezoids(double a, double b, int n)
    {
        double h = (b - a) / n;
        double sum = 0.5 * (f1(a) + f1(b));
        for (int i = 1; i < n; i++)  sum += f1(a + i * h);
        return sum * h;
    }

    public static double calcSimpson(double a, double b, int n)
    {
        double h = (b - a) / n;
        double sum = f1(a) + f1(b);
        for (int i = 1; i < n; i++)
        {
            if (i % 2 == 0) sum += 2 * f1(a + i * h);
            else            sum += 4 * f1(a + i * h);
        }
        return sum * h / 3.0;
    }

    public static void runLevel2(Scanner scanner)
    {
        System.out.println("\n-Equation: x^3 - 2x^2 - 6x - 1 = 0");
        System.out.println("(Arpox [-2, -1], [-1, 0] та [3, 4])");
        System.out.print("Interwal start (a): ");
        double a = scanner.nextDouble();
        System.out.print("Interwal end (b): ");
        double b = scanner.nextDouble();
        double eps = 1e-5;
        // Половинне ділення
        double rootBisect = bisection(a, b, eps);
        if (Double.isNaN(rootBisect))
            System.out.println("Метод дихотомії: На цьому інтервалі умова f(a)*f(b) < 0 не виконується.");

        else
            System.out.printf("Метод половинчастого ділення: x = %.5f\n", rootBisect);
        // Хорди
        double rootSecant = secant(a, b, eps);
        System.out.printf("Метод хорд:                   x = %.5f\n", rootSecant);
        // Дотичні (Ньютона)
        double rootNewton = newton(b, eps); // Починаємо з правого краю інтервалу
        System.out.printf("Метод дотичних (Ньютона):     x = %.5f\n", rootNewton);
    }

    public static double bisection(double a, double b, double eps)
    {
        if (f2(a) * f2(b) >= 0) return Double.NaN;
        double c = a;
        while ((b - a) / 2.0 > eps)
        {
            c = (a + b) / 2.0;
            if (f2(c) == 0.0) break;
            if (f2(a) * f2(c) < 0) b = c;
            else a = c;
        }
        return c;
    }

    public static double secant(double x0, double x1, double eps)
    {
        double x2 = 0;
        for (int i = 0; i < 100; i++)
        {
            if (Math.abs(f2(x1) - f2(x0)) < 1e-10) break;
            x2 = x1 - f2(x1) * (x1 - x0) / (f2(x1) - f2(x0));
            if (Math.abs(x2 - x1) < eps) return x2;
            x0 = x1;
            x1 = x2;
        }
        return x2;
    }

    public static double newton(double x0, double eps)
    {
        double x1 = 0;
        for (int i = 0; i < 100; i++)
        {
            double df = df2(x0);
            if (Math.abs(df) < 1e-10) break;
            x1 = x0 - f2(x0) / df;
            if (Math.abs(x1 - x0) < eps) return x1;
            x0 = x1;
        }
        return x1;
    }

    public static void runLevel3(Scanner scanner)
    {
        System.out.println("\n euler's method");
        System.out.println("equation: y' = 2x - y");

        System.out.print("x0: ");
        double x0 = scanner.nextDouble();
        System.out.print("y0: ");
        double y0 = scanner.nextDouble();
        System.out.print(" x_end: ");
        double xEnd = scanner.nextDouble();
        System.out.print("Step h: ");
        double h = scanner.nextDouble();

        System.out.println("\nResult:");
        System.out.println("-------------------------");
        System.out.printf("| %-8s | %-8s |\n", "x", "y");
        System.out.println("-------------------------");
        double x = x0;
        double y = y0;

        System.out.printf("| %-8.4f | %-8.4f |\n", x, y);//start point

        // Обчислення за методом Ейлера
        while (x < xEnd - 1e-9)
        { // 1e-9 для уникнення помилок округлення double
            y = y + h * f3(x, y);
            x = x + h;
            System.out.printf("| %-8.4f | %-8.4f |\n", x, y);
        }
        System.out.println("-------------------------");
    }
}