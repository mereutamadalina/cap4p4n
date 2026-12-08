package com.example.cap4p4n;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;

public class Draw2 extends Activity {
    // datele primare din Lab 8
    double[] xp = {2, 9, 13};
    double[] yp = {5, 11, 2};
    int mode = 1;   // 1 = circumscris + inaltimi; 2 = + bisectoare + cerc inscris

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mode = getIntent().getIntExtra("mode", 1);
        setContentView(new MyView(this));
    }

    class MyView extends View {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float u, x0, y0;   // u = pixeli per unitate; (x0,y0) = originea pe ecran

        public MyView(Context context) {
            super(context);
        }

        // ---- transformare coordonate matematice -> coordonate ecran ----
        float sx(double x) { return (float) (x0 + x * u); }
        float sy(double y) { return (float) (y0 - y * u); }

        // ---- metode ajutatoare de desenare ----
        void line(Canvas c, double ax, double ay, double bx, double by, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4);
            paint.setColor(color);
            c.drawLine(sx(ax), sy(ay), sx(bx), sy(by), paint);
        }

        void dot(Canvas c, double x, double y, int color, float rad) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            c.drawCircle(sx(x), sy(y), rad, paint);
        }

        void circle(Canvas c, double x, double y, double r, int color) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4);
            paint.setColor(color);
            c.drawCircle(sx(x), sy(y), (float) (r * u), paint);
        }

        double dist(int i, int j) {
            return Math.hypot(xp[i] - xp[j], yp[i] - yp[j]);
        }

        // inaltimea din varful i pe latura jk
        void altitude(Canvas c, int i, int j, int k) {
            double dx = xp[k] - xp[j], dy = yp[k] - yp[j];
            double t = ((xp[i] - xp[j]) * dx + (yp[i] - yp[j]) * dy) / (dx * dx + dy * dy);
            double fx = xp[j] + t * dx, fy = yp[j] + t * dy;   // piciorul inaltimii
            line(c, xp[i], yp[i], fx, fy, Color.BLUE);
            dot(c, fx, fy, Color.BLUE, 9);
        }

        // bisectoarea din varful i pana pe latura jk
        void bisector(Canvas c, int i, int j, int k) {
            double b = dist(i, j), cc = dist(i, k);
            double dx = (b * xp[k] + cc * xp[j]) / (b + cc);
            double dy = (b * yp[k] + cc * yp[j]) / (b + cc);
            line(c, xp[i], yp[i], dx, dy, Color.rgb(0, 150, 0));
            dot(c, dx, dy, Color.rgb(0, 150, 0), 8);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(Color.WHITE);

            // 1) centrul si raza cercului circumscris (intersectia mediatoarelor)
            double ax = xp[0], ay = yp[0], bx = xp[1], by = yp[1], cx = xp[2], cy = yp[2];
            double d = 2 * (ax * (by - cy) + bx * (cy - ay) + cx * (ay - by));
            double a2 = ax * ax + ay * ay, b2 = bx * bx + by * by, c2 = cx * cx + cy * cy;
            double xc = (a2 * (by - cy) + b2 * (cy - ay) + c2 * (ay - by)) / d;
            double yc = (a2 * (cx - bx) + b2 * (ax - cx) + c2 * (bx - ax)) / d;
            double R = Math.hypot(xc - ax, yc - ay);

            // 2) limitele desenului (triunghi + cerc circumscris) si scara
            double minx = Math.min(xc - R, Math.min(ax, Math.min(bx, cx)));
            double maxx = Math.max(xc + R, Math.max(ax, Math.max(bx, cx)));
            double miny = Math.min(yc - R, Math.min(ay, Math.min(by, cy)));
            double maxy = Math.max(yc + R, Math.max(ay, Math.max(by, cy)));
            float m = 40;
            float w = getWidth(), h = getHeight();
            u = (float) Math.min((w - 2 * m) / (maxx - minx), (h - 2 * m) / (maxy - miny));
            x0 = (float) (m + (w - 2 * m - u * (maxx - minx)) / 2 - minx * u);
            y0 = (float) (m + (h - 2 * m - u * (maxy - miny)) / 2 + maxy * u);

            // 3) cercul circumscris + centrul lui
            circle(canvas, xc, yc, R, Color.BLUE);
            dot(canvas, xc, yc, Color.BLACK, 10);

            // 4) laturile triunghiului
            line(canvas, ax, ay, bx, by, Color.MAGENTA);
            line(canvas, bx, by, cx, cy, Color.MAGENTA);
            line(canvas, cx, cy, ax, ay, Color.MAGENTA);

            // 5) inaltimile (aceeasi metoda de 3 ori)
            altitude(canvas, 0, 1, 2);
            altitude(canvas, 1, 0, 2);
            altitude(canvas, 2, 0, 1);
            // ortocentrul H = A + B + C - 2*O
            dot(canvas, ax + bx + cx - 2 * xc, ay + by + cy - 2 * yc, Color.RED, 10);

            // 6) bisectoare + cerc inscris (doar in modul 2)
            if (mode == 2) {
                bisector(canvas, 0, 1, 2);
                bisector(canvas, 1, 0, 2);
                bisector(canvas, 2, 0, 1);
                double la = dist(1, 2), lb = dist(0, 2), lc = dist(0, 1);   // laturile a, b, c
                double p = la + lb + lc;
                double xi = (la * ax + lb * bx + lc * cx) / p;
                double yi = (la * ay + lb * by + lc * cy) / p;
                double area = Math.abs((bx - ax) * (cy - ay) - (cx - ax) * (by - ay)) / 2;
                double r = area / (p / 2);   // raza = Aria / semiperimetru
                circle(canvas, xi, yi, r, Color.rgb(0, 150, 0));
                dot(canvas, xi, yi, Color.rgb(0, 150, 0), 10);
            }

            // 7) varfurile + etichete
            String[] nm = {"A", "B", "C"};
            paint.setTextSize(44);
            for (int i = 0; i < 3; i++) {
                dot(canvas, xp[i], yp[i], Color.RED, 11);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(Color.BLACK);
                canvas.drawText(nm[i], sx(xp[i]) + 14, sy(yp[i]) - 14, paint);
            }
        }
    }
}