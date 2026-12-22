package fill;

import model.Point2D;

public class SeedFiller implements Filler {
    private Point2D seed;

    public SeedFiller() {

    }

    @Override
    public void fill() {
        seedFill(seed.getX(), seed.getY());
    }

    private void seedFill(int x, int y) {
        // 1. mám seed (x a y) - načtu barvu z rasteru na souřadnici x a y
        // pozn. podívat se na java optional
        // 2. dostal jsem barvu z pixelu a musím rozhodnout, jestli pixel chci obarvit
        // napřč. podmínka, jestli se barva pixelu rovná barvě pozadí
        // pokud se rozhodnu obarvit
        // 3. obarvím
        // 4. všechno udělám pro sousedy seedFill(x+1,y); seedFill(x-1,y);
    }

    public void setSeed(Point2D seed) {
        this.seed = seed;
    }
}
