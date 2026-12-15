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


//ELIPSA
class MyEllipse extends MyShape {
    private double a;
    private double b;

    public MyEllipse(double a, double b, Color color) {
        super(color);
        this.a = a;
        this.b = b;
    }

    @Override
    public double getArea(){
        return a*b*Math.PI;
    }

    @java.lang.Override
    public String getCategory(){
        return "Ellipse";
    }

    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        gc.setFill(color);
        gc.fillOval(x, y, a * 2, b * 2);
        gc.setStroke(Color.BLACK);
        gc.strokeOval(x, y, a * 2, b * 2);
    }
}

//1. KOŁO
class MyCircle extends MyShape {
    private double radius;

    public MyCircle(double radius, Color color) {
        super(color);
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

    public MyRectangle(double width, double height, Color color) {
        super(color);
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
    public MySquare(double side, Color color) {
        super(side, side, color);
    }

    @Override
    public String getCategory() {
        return "Square";
    }
}

// 4. TRÓJKĄT (równoramienny na podstawie szerokości i wysokości)
class MyTriangle extends MyShape {
    protected double base;
    protected double height;

    public MyTriangle(double base, double height, Color color) {
        super(color);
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


// TRÓJKĄT RÓWNOBOCZNY
class MyEquilateralTriangle extends MyTriangle {
    public MyEquilateralTriangle(double side, Color color) {
        // Wysokość trójkąta równobocznego: h = (a * sqrt(3)) / 2
        super(side, (side * Math.sqrt(3)) / 2.0, color);
    }
}


// TRÓJKĄT RÓWNORAMIENNY
class MyIsoscelesTriangle extends MyTriangle {
    public MyIsoscelesTriangle(double base, double height, Color color) {
        super(base, height, color);
    }
}

// TRÓJKĄT PROSTOKĄTNY
class MyRightTriangle extends MyTriangle {
    public MyRightTriangle(double a, double b, Color color) {
        super(a, b, color); // a = podstawa, b = wysokość
    }

    // Nadpisujemy draw(), aby narysować kąt prosty w lewym dolnym rogu
    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        double[] xPoints = { x, x, x + base };
        double[] yPoints = { y, y + height, y + height };

        gc.setFill(color);
        gc.fillPolygon(xPoints, yPoints, 3);
        gc.setStroke(Color.BLACK);
        gc.strokePolygon(xPoints, yPoints, 3);
    }
}