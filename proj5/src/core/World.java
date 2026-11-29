package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.HashSet;
import java.util.Random;

import java.awt.Color;
import edu.princeton.cs.algs4.StdDraw;

public class World {
    private static int world_width;
    private static int world_height;
    private static Random random;
    private static TERenderer ter;
    private static TETile[][] tiles;
    private static final int MIN_ROOM_WIDTH = 5;
    private static final int MAX_ROOM_WIDTH = 10;
    private static final int MIN_ROOM_HEIGHT = 4;
    private static final int MAX_ROOM_HEIGHT = 8;
    private static final int MIN_HALLWAY_LENGTH = 4;
    private static final int MAX_HALLWAY_LENGTH = 6;
    private static final int FAIL_LIMIT = 10;

    public static int[] generateWorld(int width, int height, int seed, TERenderer ter, TETile[][] tiles) {
        World.world_width = width;
        World.world_height = height;
        World.random = new Random(seed);
        World.ter = ter;
        World.tiles = tiles;

        for (int x = 0; x < world_width; x++) {
            for (int y = 0; y < world_height; y++) {
                tiles[x][y] = Tileset.NOTHING;
            }
        }

        int[] player_init_xy = generateFloor();
        generateWall();
        return player_init_xy;
    }

    private enum Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT
    }

    private static Direction getRandomDirections() {
        int choice = random.nextInt(4);
        if (choice == 0) {
            return Direction.UP;
        } else if (choice == 1) {
            return Direction.DOWN;
        } else if (choice == 2) {
            return Direction.LEFT;
        } else {
            return Direction.RIGHT;
        }
    }

    private static boolean checkTile(TETile[][] tiles, int x, int y, int width, int height) {
        if (x <= 0 || x >= world_width || y <= 0 || y >= world_height) {
            return false;
        }
        if (x + width >= world_width || y + height >= world_height) {
            return false;
        }
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (tiles[x + i][y + j] != Tileset.NOTHING) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void fillTile(TETile[][] tiles, TETile tetile, int x, int y, int width, int height) {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                tiles[x + i][y + j] = tetile;
            }
        }
    }

    private static void generateHallwayAndRoom(TETile[][] tiles, int room_x, int zoom_y, int room_width,
            int room_height,
            HashSet<Direction> blocked_direction) {
        StdDraw.clear(Color.black);
        ter.drawTiles(tiles);
        StdDraw.show();
        StdDraw.pause(20);
        int hallway_fail_count = 0;
        while (hallway_fail_count < FAIL_LIMIT && blocked_direction.size() < 3) {
            Direction to = getRandomDirections();
            if (blocked_direction.contains(to)) {
                continue;
            }
            int hallway_width, hallway_height;
            if (to == Direction.UP || to == Direction.DOWN) {
                hallway_width = 1;
                hallway_height = random.nextInt(MIN_HALLWAY_LENGTH, MAX_HALLWAY_LENGTH);
            } else {
                hallway_width = random.nextInt(MIN_HALLWAY_LENGTH, MAX_HALLWAY_LENGTH);
                hallway_height = 1;
            }
            int hallway_x, hallway_y;
            if (to == Direction.UP) {
                hallway_x = random.nextInt(room_x + 1, room_x + room_width - 2);
                hallway_y = zoom_y + room_height;
            } else if (to == Direction.DOWN) {
                hallway_x = random.nextInt(room_x + 1, room_x + room_width - 2);
                hallway_y = zoom_y - hallway_height;
            } else if (to == Direction.LEFT) {
                hallway_x = room_x - hallway_width;
                hallway_y = random.nextInt(zoom_y + 1, zoom_y + room_height - 2);
            } else {
                hallway_x = room_x + room_width;
                hallway_y = random.nextInt(zoom_y + 1, zoom_y + room_height - 2);
            }

            if (checkTile(tiles, hallway_x, hallway_y, hallway_width, hallway_height)) {
                int room_fail_count = 0;
                while (room_fail_count < FAIL_LIMIT) {
                    int new_room_width = random.nextInt(MIN_ROOM_WIDTH, MAX_ROOM_WIDTH);
                    int new_room_height = random.nextInt(MIN_ROOM_HEIGHT, MAX_ROOM_HEIGHT);
                    int new_zoom_x, new_zoom_y;
                    if (to == Direction.UP) {
                        new_zoom_x = hallway_x - random.nextInt(new_room_width);
                        new_zoom_y = hallway_y + hallway_height;
                    } else if (to == Direction.DOWN) {
                        new_zoom_x = hallway_x - random.nextInt(new_room_width);
                        new_zoom_y = hallway_y - new_room_height;
                    } else if (to == Direction.LEFT) {
                        new_zoom_x = hallway_x - new_room_width;
                        new_zoom_y = hallway_y - random.nextInt(new_room_height);
                    } else {
                        new_zoom_x = hallway_x + hallway_width;
                        new_zoom_y = hallway_y - random.nextInt(new_room_height);
                    }

                    if (checkTile(tiles, new_zoom_x, new_zoom_y, new_room_width, new_room_height)) {
                        fillTile(tiles, Tileset.FLOOR, hallway_x, hallway_y, hallway_width, hallway_height);
                        fillTile(tiles, Tileset.FLOOR, new_zoom_x, new_zoom_y, new_room_width, new_room_height);
                        blocked_direction.add(to);
                        HashSet<Direction> new_blocked_direction = new HashSet<>();
                        new_blocked_direction.add(to);
                        generateHallwayAndRoom(tiles, new_zoom_x, new_zoom_y, new_room_width, new_room_height,
                                new_blocked_direction);
                        break;
                    } else {
                        room_fail_count += 1;
                    }
                }

                if (room_fail_count == FAIL_LIMIT) {
                    hallway_fail_count += 1;
                }
            } else {
                hallway_fail_count += 1;
            }
        }
    }

    private static int[] generateFloor() {
        // choose a random coordinate
        int room_x = random.nextInt((int) (world_width * 0.8));
        int room_y = random.nextInt((int) (world_height * 0.8));
        // randomly generate the first room
        int try_count = 0;
        while (try_count < FAIL_LIMIT) {
            int room_width = random.nextInt(MIN_ROOM_WIDTH, MAX_ROOM_WIDTH);
            int room_height = random.nextInt(MIN_ROOM_HEIGHT, MAX_ROOM_HEIGHT);
            if (checkTile(tiles, room_x, room_y, room_width, room_height)) {
                fillTile(tiles, Tileset.FLOOR, room_x, room_y, room_width, room_height);
                HashSet<Direction> blocked_direction = new HashSet<>();
                blocked_direction.add(getRandomDirections());
                generateHallwayAndRoom(tiles, room_x, room_y, room_width, room_height, blocked_direction);
                return new int[] { room_x, room_y };
            } else {
                try_count += 1;
            }
        }
        IO.println("Failed to generate the world!");
        System.exit(1);
        return null;
    }

    private static void generateWall() {
        for (int x = 0; x < world_width; x++) {
            for (int y = 0; y < world_height; y++) {
                if (tiles[x][y] == Tileset.FLOOR) {
                    if (y + 1 < world_height && tiles[x][y + 1] == Tileset.NOTHING) {
                        tiles[x][y + 1] = Tileset.WALL;
                    }
                    if (0 <= y - 1 && tiles[x][y - 1] == Tileset.NOTHING) {
                        tiles[x][y - 1] = Tileset.WALL;
                    }
                    if (0 <= x - 1 && tiles[x - 1][y] == Tileset.NOTHING) {
                        tiles[x - 1][y] = Tileset.WALL;
                    }
                    if (x + 1 < world_width && tiles[x + 1][y] == Tileset.NOTHING) {
                        tiles[x + 1][y] = Tileset.WALL;
                    }
                }
            }
        }
    }
}
