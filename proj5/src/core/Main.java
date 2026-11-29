package core;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.io.File;
import java.awt.Color;
import java.awt.Font;

public class Main {
    private static final int WIDTH = 75;
    private static final int HEIGHT = 45;
    private static final long AUTO_MOVE_INTERVAL_MS = 60;
    private static final Font TITLE_FONT = new Font("JetBrains Mono NL", Font.BOLD, 30);
    private static final Font MENU_FONT = new Font("JetBrains Mono NL", Font.PLAIN, 20);
    private static final Font HUD_FONT = new Font("JetBrains Mono NL", Font.PLAIN, 28);
    TERenderer ter = new TERenderer();
    World world;
    String saveFilename = "save.txt";
    File saveFile = new File(saveFilename);
    Out out;
    StringBuilder operations;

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

    private void game() {
        boolean isCommandMode = false;
        boolean isAutoMode = false;
        boolean wasMousePressed = false;
        long lastAutoMoveTime = 0;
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
                            out.print("n");
                            out.print(world.getSeed());
                            out.print("s");
                            out.print(operations);
                            out.close();
                            System.exit(0);
                        }
                        isCommandMode = false;
                    default:
                        isCommandMode = false;
                        isAutoMode = false;
                        operations.append(c);
                        world.movePlayer(c);
                        break;
                }
            }

            int mouseX = (int) Math.floor(StdDraw.mouseX());
            int mouseY = (int) Math.floor(StdDraw.mouseY());
            String currTileString;

            boolean isMousePressed = StdDraw.isMousePressed();
            boolean justClicked = isMousePressed && !wasMousePressed;
            wasMousePressed = isMousePressed;
            if (0 <= mouseX && mouseX < WIDTH && 0 <= mouseY && mouseY < HEIGHT) {
                if (justClicked) {
                    if (world.getTiles()[mouseX][mouseY] == Tileset.TARGET) {
                        isAutoMode = true;
                    } else {
                        isAutoMode = false;
                        world.shortestPath(mouseX, mouseY);
                    }
                }
                TETile currTile = world.getTiles()[mouseX][mouseY];
                currTileString = currTile.description();
            } else {
                currTileString = "None";
            }

            if (isAutoMode) {
                long now = System.currentTimeMillis();
                if (now - lastAutoMoveTime >= AUTO_MOVE_INTERVAL_MS) {
                    char operation = world.autoMovePlayer();
                    if (operation == ' ') {
                        isAutoMode = false;
                    } else {
                        operations.append(operation);
                    }
                    lastAutoMoveTime = now;
                }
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
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                c = StdDraw.nextKeyTyped();
                c = Character.toLowerCase(c);
                switch (c) {
                    case 'n':
                        operations = new StringBuilder();
                        out = new Out(saveFilename);
                        world = new World(WIDTH, HEIGHT, getSeed());
                        game();
                        break;
                    case 'l':
                        if (saveFile.exists()) {
                            In in = new In(saveFile);
                            if (in.hasNextLine()) {
                                String save = in.readLine();
                                int sIndex = save.indexOf('s');
                                long seed;
                                if (sIndex > 1) {
                                    seed = Long.parseLong(save.substring(1, sIndex));
                                } else {
                                    seed = 42;
                                }
                                operations = new StringBuilder(save.substring(sIndex + 1));
                                out = new Out(saveFilename);
                                world = new World(WIDTH, HEIGHT, seed);
                                for (int i = 0; i < operations.length(); i++) {
                                    world.movePlayer(operations.charAt(i));
                                }
                                game();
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
