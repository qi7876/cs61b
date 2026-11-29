package core;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;

import java.io.File;
import java.awt.Color;
import java.awt.Font;

public class Main {
    private static final int WIDTH = 75;
    private static final int HEIGHT = 45;
    private static final Font TITLE_FONT = new Font("JetBrains Mono NL", Font.BOLD, 30);
    private static final Font MENU_FONT = new Font("JetBrains Mono NL", Font.PLAIN, 20);
    private static final Font HUD_FONT = new Font("JetBrains Mono NL", Font.PLAIN, 28);
    TERenderer ter = new TERenderer();
    String saveFilename = "save.txt";
    File saveFile = new File(saveFilename);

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

    private void drawLoadErrorMenu() {
        StdDraw.setPenColor(Color.white);
        StdDraw.setFont(TITLE_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 3 / 5, "CS61B: BYOW");

        StdDraw.setFont(MENU_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5, "No save file found!");
        ter.resetFont();
    }

    private void drawSeedMenu(String seedString) {
        StdDraw.setPenColor(Color.white);
        StdDraw.setFont(TITLE_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 3 / 5, "CS61B: BYOW");

        StdDraw.setFont(MENU_FONT);
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5, "Enter seed followed by S");
        StdDraw.text(WIDTH / 2, HEIGHT * 2 / 5 - 4, seedString);
        ter.resetFont();
    }

    private long getSeed() {
        char c;
        StringBuilder seedSB = new StringBuilder();
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);

                switch (c) {
                    case 's':
                        if (seedSB.length() == 0) {
                            return 42;
                        }
                        try {
                            return Long.parseLong(seedSB.toString());
                        } catch (NumberFormatException e) {
                            seedSB.setLength(0);
                            StdDraw.clear(Color.black);
                            drawSeedMenu("Please input a num!");
                            StdDraw.show();
                            StdDraw.pause(1500);
                        }
                        break;
                    default:
                        seedSB.append(c);
                        break;
                }
            }
            StdDraw.clear(Color.black);
            drawSeedMenu(seedSB.toString());
            StdDraw.show();
            StdDraw.pause(20);
        }
    }

    private void game(World world) {
        boolean isCommandMode = false;
        char c;
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);

                switch (c) {
                    case ':':
                        isCommandMode = true;
                        break;
                    case 'q':
                        if (isCommandMode) {
                            Out out = new Out(saveFilename);
                            world.saveWorld(out);
                            out.close();
                            System.exit(0);
                        }
                        isCommandMode = false;
                    default:
                        isCommandMode = false;
                        world.movePlayer(c);
                        break;
                }

            }
            int mouseX = (int) Math.floor(StdDraw.mouseX());
            int mouseY = (int) Math.floor(StdDraw.mouseY());
            String currTileString;
            if (0 <= mouseX && mouseX < WIDTH && 0 <= mouseY && mouseY < HEIGHT) {
                TETile currTile = world.getTiles()[mouseX][mouseY];
                currTileString = currTile.description();
            } else {
                currTileString = "None";
            }
            StdDraw.clear(Color.black);
            StdDraw.setFont(HUD_FONT);
            StdDraw.setPenColor(Color.white);
            StdDraw.text(WIDTH / 2, HEIGHT + 1, currTileString);
            if (isCommandMode) {
                StdDraw.textRight(WIDTH, HEIGHT + 1, "Command Mode");
            }
            ter.resetFont();
            ter.drawTiles(world.getTiles());
            StdDraw.show();
            StdDraw.pause(20);
        }
    }

    public void main(String[] args) {
        ter.initialize(WIDTH, HEIGHT);

        char c;
        World world;
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);

                switch (c) {
                    case 'n':
                        world = new World(WIDTH, HEIGHT, getSeed());
                        IO.println("Game Start!");
                        game(world);
                        break;
                    case 'l':
                        if (saveFile.exists()) {
                            In in = new In(saveFile);
                            if (in.hasNextLine()) {
                                long seed = Long.parseLong(in.readLine());
                                int playerX = Integer.parseInt(in.readLine());
                                int playerY = Integer.parseInt(in.readLine());
                                world = new World(WIDTH, HEIGHT, seed, playerX, playerY);
                                IO.println("Game Start!");
                                game(world);
                            }
                        } else {
                            StdDraw.clear(Color.black);
                            drawLoadErrorMenu();
                            StdDraw.show();
                            StdDraw.pause(1500);
                        }
                        break;
                    case 'q':
                        System.exit(0);
                        break;
                    default:
                        break;
                }
            }
            StdDraw.clear(Color.black);
            drawMainMenu();
            StdDraw.show();
            StdDraw.pause(20);
        }
    }
}
