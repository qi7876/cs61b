package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;

import java.awt.Color;
import java.awt.Font;

public class Main {
    private static final int WIDTH = 75;
    private static final int HEIGHT = 45;
    private static final Font TITLE_FONT = new Font("JetBrains Mono NL", Font.BOLD, 30);
    private static final Font MENU_FONT = new Font("JetBrains Mono NL", Font.PLAIN, 20);
    TERenderer ter = new TERenderer();
    TETile[][] tiles = new TETile[WIDTH][HEIGHT];

    private void drawMainMenu() {
        StdDraw.setPenColor(Color.white);
        StdDraw.setFont(TITLE_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 3 / 5, "CS61B: BYOW");

        StdDraw.setFont(MENU_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5, "(N) New Game");
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5 - 2, "(L) Load Game");
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5 - 4, "(Q) Quit Game");
        ter.resetFont();
    }

    private void drawSeedMenu(String seed_string) {
        StdDraw.setPenColor(Color.white);
        StdDraw.setFont(TITLE_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 3 / 5, "CS61B: BYOW");

        StdDraw.setFont(MENU_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5, "Enter seed followed by S");
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5 - 4, seed_string);
        ter.resetFont();
    }

    private int getSeed() {
        char c;
        StringBuilder seed_sb = new StringBuilder();
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);

                switch (c) {
                    case 's':
                        if (seed_sb.length() == 0) {
                            return 42;
                        }
                        try {
                            return Integer.parseInt(seed_sb.toString());
                        } catch (NumberFormatException e) {
                            seed_sb.setLength(0);
                            StdDraw.clear(Color.black);
                            drawSeedMenu("Please input a num!");
                            StdDraw.show();
                            StdDraw.pause(1500);
                        }
                        break;
                    default:
                        seed_sb.append(c);
                        break;
                }
            }
            StdDraw.clear(Color.black);
            drawSeedMenu(seed_sb.toString());
            StdDraw.show();
            StdDraw.pause(50);
        }
    }

    private void game() {
        char c;
        while (true) {
            StdDraw.clear(Color.black);
            ter.drawTiles(tiles);
            StdDraw.show();
            StdDraw.pause(50);
        }
    }

    public void main(String[] args) {
        ter.initialize(WIDTH, HEIGHT);
        StdDraw.clear(Color.black);
        drawMainMenu();
        StdDraw.show();

        char c;
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);

                switch (c) {
                    case 'n':
                        World.generateWorld(WIDTH, HEIGHT, getSeed(), ter, tiles);
                        IO.println("Game Start!");
                        game();
                        break;
                    case 'l':
                        break;
                    case 'q':
                        System.exit(0);
                        break;
                    default:
                        break;
                }
            }
            StdDraw.pause(50);
        }
    }
}
