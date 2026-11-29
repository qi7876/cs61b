package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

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
            StdDraw.pause(20);
        }
    }

    private void game(int x, int y) {
        char c;
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);
                switch (c) {
                    case 'w':
                        if (tiles[x][y + 1] == Tileset.FLOOR) {
                            tiles[x][y] = Tileset.FLOOR;
                            y = y + 1;
                        }
                        break;
                    case 'a':
                        if (tiles[x - 1][y] == Tileset.FLOOR) {
                            tiles[x][y] = Tileset.FLOOR;
                            x = x - 1;
                        }
                        break;
                    case 's':
                        if (tiles[x][y - 1] == Tileset.FLOOR) {
                            tiles[x][y] = Tileset.FLOOR;
                            y = y - 1;
                        }
                        break;
                    case 'd':
                        if (tiles[x + 1][y] == Tileset.FLOOR) {
                            tiles[x][y] = Tileset.FLOOR;
                            x = x + 1;
                        }
                        break;
                    default:
                        break;
                }
            }
            StdDraw.clear(Color.black);
            tiles[x][y] = Tileset.AVATAR;
            ter.drawTiles(tiles);
            StdDraw.show();
            StdDraw.pause(20);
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
                        int[] player_init_xy = World.generateWorld(WIDTH, HEIGHT, getSeed(), ter, tiles);
                        IO.println("Game Start!");
                        game(player_init_xy[0], player_init_xy[1]);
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
            StdDraw.pause(20);
        }
    }
}
