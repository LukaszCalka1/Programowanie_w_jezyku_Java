import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;



public abstract class MyShape {
    protected Color color;

    public MyShape(Color color) {
        this.color = color;
    }

    // Każda figura musi umieć policzyć swoje pole
    public abstract double getArea();

    // Nazwa kategorii do sortowania "By Category"
    public abstract String getCategory();

    // Każda figura rysuje samą siebie w punkcie (x, y)
    public abstract void draw(GraphicsContext gc, double x, double y);
}



//1. KOŁO
class MyCircle extends MyShape {
    private double radius;

    public MyCircle(double radius) {
        super(Color.CORNFLOWERBLUE);  //na razie stały kolor
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public String getCategory() {
        return "Circle";
    }

    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        gc.setFill(color);
        gc.fillOval(x, y, radius * 2, radius * 2);
        gc.setStroke(Color.BLACK);
        gc.strokeOval(x, y, radius * 2, radius * 2);
    }
}



// 2. PROSTOKĄT
class MyRectangle extends MyShape {
    protected double width;
    protected double height;

    public MyRectangle(double width, double height) {
        super(Color.LIGHTGREEN);
        this.width = width;
        this.height = height;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public String getCategory() {
        return "Rectangle";
    }

    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        gc.setFill(color);
        gc.fillRect(x, y, width, height);
        gc.setStroke(Color.BLACK);
        gc.strokeRect(x, y, width, height);
    }
}

// 3. KWADRAT (dziedziczy po prostokącie!)
class MySquare extends MyRectangle {
    public MySquare(double side) {
        super(side, side);
        this.color = Color.ORANGE; // inny kolor dla odróżnienia
    }

    @Override
    public String getCategory() {
        return "Square";
    }
}

// 4. TRÓJKĄT (równoramienny na podstawie szerokości i wysokości)
class MyTriangle extends MyShape {
    private double base;
    private double height;

    public MyTriangle(double base, double height) {
        super(Color.SALMON);
        this.base = base;
        this.height = height;
    }

    @Override
    public double getArea() {
        return 0.5 * base * height;
    }

    @Override
    public String getCategory() {
        return "Triangle";
    }

    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        double[] xPoints = { x, x + base / 2.0, x + base };
        double[] yPoints = { y + height, y, y + height };

        gc.setFill(color);
        gc.fillPolygon(xPoints, yPoints, 3);
        gc.setStroke(Color.BLACK);
        gc.strokePolygon(xPoints, yPoints, 3);
    }
}